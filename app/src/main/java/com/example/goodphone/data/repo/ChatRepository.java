package com.example.goodphone.data.repo;

import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Chat;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.ChatMessages;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.ResultCallback;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.Executor;

import javax.inject.Inject;

/**
 * Support chat. Each customer has one chat with the shop. Staff name the customer; a customer
 * passes null and gets their own, and the server gives them no way to ask for another.
 */
public class ChatRepository {
    private static final int PAGE_SIZE = 20;

    private final ApiService api;
    /** Where the listeners of {@link #listen} are called. */
    @VisibleForTesting
    Executor main = command -> new Handler(Looper.getMainLooper()).post(command);

    @Inject
    public ChatRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** The latest messages. */
    public void latest(@Nullable String customerId,
                       @NonNull ResultCallback<ChatMessages> callback) {
        messages(customerId, new HashMap<>(), callback);
    }

    /** The messages just before one that is known. */
    public void before(@Nullable String customerId, int messageId,
                       @NonNull ResultCallback<ChatMessages> callback) {
        Map<String, String> query = new HashMap<>();
        query.put("before", String.valueOf(messageId));
        messages(customerId, query, callback);
    }

    /** The messages that follow one that is known; 0 starts at the first. */
    public void after(@Nullable String customerId, int messageId,
                      @NonNull ResultCallback<ChatMessages> callback) {
        Map<String, String> query = new HashMap<>();
        query.put("after", String.valueOf(messageId));
        messages(customerId, query, callback);
    }

    private void messages(@Nullable String customerId, Map<String, String> query,
                          ResultCallback<ChatMessages> callback) {
        ApiCall.enqueue(customerId == null
                ? api.myChatMessages(query) : api.chatMessages(customerId, query), callback);
    }

    /**
     * @param clientId names the message. After an answer that never came, send the same text with
     *                 the same id: the server then keeps one message, not two
     */
    public void send(@Nullable String customerId, @NonNull String text, @NonNull String clientId,
                     @NonNull ResultCallback<ChatMessage> callback) {
        Requests.ChatText body = new Requests.ChatText(text, clientId);
        ApiCall.enqueue(customerId == null
                ? api.sendMyChatMessage(body) : api.sendChatMessage(customerId, body), callback);
    }

    /** For staff: every chat, the one with the newest message first. */
    public void chats(boolean unreadOnly, int page, @NonNull ResultCallback<Page<Chat>> callback) {
        Map<String, String> query = new HashMap<>();
        query.put("page", String.valueOf(page));
        query.put("limit", String.valueOf(PAGE_SIZE));
        if (unreadOnly) {
            query.put("unread", "true");
        }
        ApiCall.enqueue(api.chats(query), callback);
    }

    /** For staff: the customer's messages up to this one have been seen. */
    public void markRead(@NonNull String customerId, int upTo,
                         @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.markChatRead(customerId, new Requests.ReadUpTo(upTo)), callback);
    }

    /** New messages as they are sent: of every chat for staff, otherwise of one's own. */
    @NonNull
    public ChatStream listen(boolean asStaff, @NonNull ChatStream.Listener listener) {
        return ChatStream.start(asStaff ? api::chatEvents : api::myChatEvents, listener, main);
    }
}
