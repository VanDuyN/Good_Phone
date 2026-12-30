package com.example.goodphone.ui.chat;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Chat;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.ChatRepository;
import com.example.goodphone.data.repo.ChatStream;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Every chat, for staff. The list is asked for again whenever a message is sent in any of them. */
@HiltViewModel
public class ChatListViewModel extends PagedViewModel<Chat> implements ChatStream.Listener {
    private final ChatRepository chats;
    private boolean unreadOnly;
    @Nullable
    private ChatStream stream;
    private int fetching;
    private boolean outdated;

    @Inject
    public ChatListViewModel(@NonNull ChatRepository chats) {
        this.chats = chats;
        reload();
    }

    public boolean isUnreadOnly() {
        return unreadOnly;
    }

    public void showUnreadOnly(boolean wanted) {
        if (wanted != unreadOnly) {
            unreadOnly = wanted;
            reload();
        }
    }

    /** The screen is visible. */
    public void start() {
        if (stream == null) {
            stream = chats.listen(true, this);
        }
    }

    /** The screen is hidden. */
    public void stop() {
        if (stream != null) {
            stream.close();
            stream = null;
        }
    }

    @Override
    protected void onCleared() {
        stop();
    }

    @Override
    public void onOpen() {
        update();
    }

    @Override
    public void onMessage(@NonNull ChatMessage message) {
        update();
    }

    @Override
    public void onDown() {
        // The list stays as it is and can be pulled down; onOpen follows.
    }

    @Override
    public void onRefused(@NonNull AppError error) {
        // The list itself is refused for the same reason and shows it.
    }

    /** Many messages at once must not become as many requests. */
    private void update() {
        if (fetching > 0) {
            outdated = true;
        } else {
            refresh();
        }
    }

    @NonNull
    @Override
    protected String keyOf(@NonNull Chat chat) {
        return chat.customer.id;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Chat>> callback) {
        fetching++;
        chats.chats(unreadOnly, page, new ResultCallback<Page<Chat>>() {
            @Override
            public void onSuccess(Page<Chat> found) {
                callback.onSuccess(found);
                fetched();
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
                fetched();
            }
        });
    }

    private void fetched() {
        fetching--;
        if (fetching == 0 && outdated) {
            outdated = false;
            refresh();
        }
    }
}
