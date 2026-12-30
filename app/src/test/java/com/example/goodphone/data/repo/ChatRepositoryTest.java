package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Chat;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.model.ChatMessages;
import com.example.goodphone.data.model.Page;

import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ChatRepositoryTest {
    private static final String MESSAGE = "{\"id\":7,\"customerId\":\"c1\",\"sender\":\"staff\","
            + "\"text\":\"Hi\",\"createdAt\":\"2026-12-30T03:00:00.000Z\"}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private ChatRepository chats;

    @Before
    public void setUp() {
        chats = new ChatRepository(backend.api);
    }

    @Test
    public void customersAskForTheirOwnChatAndStaffForACustomers() throws Exception {
        RecordingCallback<ChatMessages> found = new RecordingCallback<>();
        backend.answer(200, "{\"items\":[" + MESSAGE + "],\"hasMore\":true}");
        chats.latest(null, found);
        assertEquals("/api/v1/me/chat/messages", backend.request().getPath());
        assertTrue(found.result.hasMore);
        assertTrue(found.result.items.get(0).isFromStaff());

        backend.answer(200, "{\"items\":[],\"hasMore\":false}");
        chats.before("c1", 7, found);
        assertEquals("/api/v1/admin/chats/c1/messages?before=7", backend.request().getPath());
        assertFalse(found.result.hasMore);

        backend.answer(200, "{\"items\":[],\"hasMore\":false}");
        chats.after(null, 7, found);
        assertEquals("/api/v1/me/chat/messages?after=7", backend.request().getPath());
    }

    @Test
    public void sendsTheTextWithItsId() throws Exception {
        RecordingCallback<ChatMessage> sent = new RecordingCallback<>();
        backend.answer(201, MESSAGE);
        chats.send(null, "Hi", "id-000001", sent);
        RecordedRequest request = backend.request();
        assertEquals("POST /api/v1/me/chat/messages HTTP/1.1", request.getRequestLine());
        assertEquals("{\"text\":\"Hi\",\"clientId\":\"id-000001\"}", request.getBody().readUtf8());
        assertEquals(7, sent.result.id);

        backend.answer(201, MESSAGE);
        chats.send("c1", "Hi", "id-000002", sent);
        assertEquals("/api/v1/admin/chats/c1/messages", backend.request().getPath());
    }

    @Test
    public void listsChatsAndMarksThemRead() throws Exception {
        RecordingCallback<Page<Chat>> found = new RecordingCallback<>();
        backend.answer(200, "{\"items\":[{\"customer\":{\"id\":\"c1\",\"firstName\":\"An\","
                + "\"lastName\":\"Nguyen\",\"email\":\"a@example.com\"},\"lastMessage\":" + MESSAGE
                + ",\"unreadCount\":3}],\"pagination\":{\"page\":2,\"limit\":20,\"total\":21,"
                + "\"totalPages\":2}}");
        chats.chats(true, 2, found);
        RecordedRequest request = backend.request();
        assertEquals("true", request.getRequestUrl().queryParameter("unread"));
        assertEquals("2", request.getRequestUrl().queryParameter("page"));
        assertEquals("Nguyen An", found.result.items.get(0).customer.fullName());
        assertEquals(3, found.result.items.get(0).unreadCount);

        RecordingCallback<Void> marked = new RecordingCallback<>();
        backend.answerNoContent();
        chats.markRead("c1", 7, marked);
        assertEquals("{\"upTo\":7}", backend.request().getBody().readUtf8());
        assertEquals(1, marked.calls);
        assertNull(marked.error);
    }
}
