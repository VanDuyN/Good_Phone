package com.example.goodphone.ui.chat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.ChatMessages;
import com.example.goodphone.data.repo.ChatRepository;
import com.example.goodphone.data.repo.ChatStream;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.ArrayList;
import java.util.List;
import java.util.TreeMap;
import java.util.UUID;

import javax.inject.Inject;

/**
 * One chat, seen by the customer it belongs to or by staff.
 *
 * <p>Messages come from three places: the history, the stream and the answers to one's own
 * messages. {@link #syncedTo} marks up to where nothing is missing. Only the history and an
 * unbroken stream move it; after an interruption everything behind it is asked for again.
 */
@HiltViewModel
public class ChatViewModel extends SubmitViewModel implements ChatStream.Listener {
    /** Whose chat staff opened. Left out when customers open their own. */
    public static final String ARG_CUSTOMER = "customer_id";
    public static final String ARG_NAME = "customer_name";
    private static final String PENDING_TEXT = "pending_text";
    private static final String PENDING_ID = "pending_id";

    private final ChatRepository chats;
    private final SavedStateHandle state;
    @Nullable
    private final String customerId;

    private final MutableLiveData<UiState<List<ChatMessage>>> messages = new MutableLiveData<>();
    private final MutableLiveData<Integer> notice = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> sent = new MutableLiveData<>();

    /** By id, which is also the order. */
    private final TreeMap<Integer, ChatMessage> known = new TreeMap<>();
    private boolean loaded;
    private boolean loading;
    private boolean hasOlder;
    private boolean loadingOlder;
    private boolean olderStalled;

    /** Not null while the screen is visible. */
    @Nullable
    private ChatStream stream;
    private boolean open;
    private int syncedTo;
    /** The newest message of the stream that is open now. */
    private int streamedTo;
    private boolean catchingUp;
    private boolean catchUpAgain;
    private boolean behind;

    private int readUpTo;
    private boolean markingRead;

    @Inject
    public ChatViewModel(@NonNull ChatRepository chats, @NonNull SavedStateHandle state) {
        this.chats = chats;
        this.state = state;
        customerId = state.get(ARG_CUSTOMER);
    }

    public LiveData<UiState<List<ChatMessage>>> messages() {
        return messages;
    }

    /** String resource saying that new messages may be missing, or null when all is well. */
    public LiveData<Integer> notice() {
        return notice;
    }

    /** What was typed for a message that has arrived, so it can leave the text field. */
    public LiveData<Event<String>> sent() {
        return sent;
    }

    public boolean isStaff() {
        return customerId != null;
    }

    /** Name of the customer whose chat staff opened. */
    @Nullable
    public String customerName() {
        return state.get(ARG_NAME);
    }

    /** The screen is visible: loads what is missing and listens for more. */
    public void start() {
        if (stream != null) {
            return;
        }
        if (!loaded) {
            load();
        }
        stream = chats.listen(isStaff(), this);
        markRead();
    }

    /** The screen is hidden. */
    public void stop() {
        if (stream != null) {
            stream.close();
            stream = null;
        }
        open = false;
        tell(null);
    }

    @Override
    protected void onCleared() {
        stop();
    }

    public void load() {
        if (loading) {
            return;
        }
        loading = true;
        messages.setValue(UiState.loading());
        chats.latest(customerId, new ResultCallback<ChatMessages>() {
            @Override
            public void onSuccess(ChatMessages found) {
                loading = false;
                loaded = true;
                hasOlder = found.hasMore;
                add(found.items);
                syncedTo = lastId(found.items);
                publish();
                if (open) {
                    catchUp();
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                loading = false;
                messages.setValue(UiState.failed(error));
            }
        });
    }

    /** Called near the top of the list. */
    public void loadOlder() {
        if (!hasOlder || loadingOlder || olderStalled) {
            return;
        }
        loadingOlder = true;
        chats.before(customerId, known.firstKey(), new ResultCallback<ChatMessages>() {
            @Override
            public void onSuccess(ChatMessages found) {
                loadingOlder = false;
                hasOlder = found.hasMore;
                add(found.items);
                publish();
            }

            @Override
            public void onError(@NonNull AppError error) {
                loadingOlder = false;
                olderStalled = true;
                show(ErrorMessages.of(error));
            }
        });
    }

    /** After older messages failed, waits for the user's next gesture instead of looping. */
    public void allowRetry() {
        olderStalled = false;
    }

    /** The user does not want to wait for the next attempt. */
    public void retry() {
        if (open) {
            catchUp();
        } else {
            stop();
            start();
        }
    }

    public void send(@NonNull String typed) {
        String text = typed.trim();
        if (text.isEmpty() || !begin()) {
            return;
        }
        chats.send(customerId, text, idFor(text), new ResultCallback<ChatMessage>() {
            @Override
            public void onSuccess(ChatMessage message) {
                state.remove(PENDING_TEXT);
                state.remove(PENDING_ID);
                finish();
                sent.setValue(new Event<>(typed));
                known.put(message.id, message);
                if (loaded) {
                    publish();
                } else {
                    load();
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    /**
     * A message whose answer never came may have arrived. Sent again it keeps its id, even if the
     * app was closed in between, and the server recognises it.
     */
    private String idFor(String text) {
        String id = state.get(PENDING_ID);
        if (id == null || !text.equals(state.get(PENDING_TEXT))) {
            id = UUID.randomUUID().toString();
            state.set(PENDING_TEXT, text);
            state.set(PENDING_ID, id);
        }
        return id;
    }

    @Override
    public void onOpen() {
        open = true;
        streamedTo = 0;
        tell(null);
        if (loaded) {
            catchUp();
        } else {
            load();
        }
    }

    @Override
    public void onMessage(@NonNull ChatMessage message) {
        if (isStaff() && !message.customerId.equals(customerId)) {
            return;
        }
        streamedTo = Math.max(streamedTo, message.id);
        settle();
        if (known.put(message.id, message) == null && loaded) {
            publish();
        }
    }

    @Override
    public void onDown() {
        open = false;
        tell(R.string.chat_reconnecting);
    }

    @Override
    public void onRefused(@NonNull AppError error) {
        open = false;
        tell(R.string.chat_behind);
    }

    /** Asks for what was sent while the stream was closed. */
    private void catchUp() {
        if (catchingUp) {
            // The answer on its way may be older than the interruption.
            catchUpAgain = true;
            return;
        }
        catchingUp = true;
        behind = false;
        tell(null);
        chats.after(customerId, syncedTo, new ResultCallback<ChatMessages>() {
            @Override
            public void onSuccess(ChatMessages found) {
                catchingUp = false;
                syncedTo = Math.max(syncedTo, lastId(found.items));
                if (add(found.items)) {
                    publish();
                }
                if (catchUpAgain || found.hasMore) {
                    catchUpAgain = false;
                    catchUp();
                } else {
                    settle();
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                catchingUp = false;
                catchUpAgain = false;
                behind = true;
                if (open) {
                    tell(R.string.chat_behind);
                }
            }
        });
    }

    /** With nothing left to catch up on, all the open stream brought follows without a gap. */
    private void settle() {
        if (loaded && open && !catchingUp && !behind) {
            syncedTo = Math.max(syncedTo, streamedTo);
        }
    }

    /** Tells the server which of the customer's messages staff have on the screen. */
    private void markRead() {
        if (!isStaff() || stream == null || !loaded || markingRead) {
            return;
        }
        int latest = 0;
        for (ChatMessage message : known.descendingMap().values()) {
            if (!message.isFromStaff()) {
                latest = message.id;
                break;
            }
        }
        if (latest <= readUpTo) {
            return;
        }
        int upTo = latest;
        markingRead = true;
        chats.markRead(customerId, upTo, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void nothing) {
                markingRead = false;
                readUpTo = upTo;
                markRead();
            }

            @Override
            public void onError(@NonNull AppError error) {
                // Tried again with the next message, or the next time the chat is opened.
                markingRead = false;
            }
        });
    }

    private boolean add(List<ChatMessage> found) {
        int before = known.size();
        for (ChatMessage message : found) {
            known.put(message.id, message);
        }
        return known.size() > before;
    }

    private void publish() {
        messages.setValue(UiState.of(new ArrayList<>(known.values())));
        markRead();
    }

    private void tell(@Nullable @StringRes Integer text) {
        notice.setValue(text);
    }

    private static int lastId(List<ChatMessage> found) {
        return found.isEmpty() ? 0 : found.get(found.size() - 1).id;
    }
}
