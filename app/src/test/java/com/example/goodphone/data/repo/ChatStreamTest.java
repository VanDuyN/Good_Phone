package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.result.AppError;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.mockwebserver.SocketPolicy;

import org.junit.After;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.TimeUnit;

public class ChatStreamTest {
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    /** What the listener was told, as text. */
    private final BlockingQueue<String> news = new LinkedBlockingQueue<>();
    private final ChatStream.Listener listener = new ChatStream.Listener() {
        @Override
        public void onOpen() {
            news.add("open");
        }

        @Override
        public void onMessage(@NonNull ChatMessage message) {
            news.add(message.id + " " + message.text);
        }

        @Override
        public void onDown() {
            news.add("down");
        }

        @Override
        public void onRefused(@NonNull AppError error) {
            news.add("refused " + error.code);
        }
    };
    private ChatStream stream;

    @After
    public void close() {
        if (stream != null) {
            stream.close();
        }
    }

    @Test
    public void passesMessagesOnAndSkipsWhatItCannotRead() throws Exception {
        backend.signIn("customer");
        backend.server.enqueue(events(": connected\n\n" + event(3, "Chào bạn") + ": ping\n\n"
                + "event: other\ndata: {}\n\n" + "event: message\ndata: not json\n\n"
                + event(4, "Two\\nlines")));
        hang();
        listen(false);

        assertEquals("open", next());
        assertEquals("3 Chào bạn", next());
        assertEquals("4 Two\nlines", next());
        RecordedRequest request = backend.server.takeRequest(5, TimeUnit.SECONDS);
        assertEquals("/api/v1/me/chat/events", request.getPath());
        assertEquals("text/event-stream", request.getHeader("Accept"));
        assertEquals("Bearer access-1", request.getHeader("Authorization"));
    }

    @Test
    public void opensAgainAfterAnInterruption() throws Exception {
        backend.answerError(500, "INTERNAL");
        backend.server.enqueue(events(event(3, "Hi")));
        hang();
        listen(true);

        assertEquals("down", next());
        assertEquals("open", next());
        assertEquals("3 Hi", next());
        assertEquals("down", next());
        assertEquals("/api/v1/admin/chats/events",
                backend.server.takeRequest(5, TimeUnit.SECONDS).getPath());
    }

    @Test
    public void givesUpWhenTheServerRefuses() throws Exception {
        backend.answerError(403, "FORBIDDEN");
        listen(true);
        assertEquals("refused FORBIDDEN", next());
        assertNull(news.poll(1500, TimeUnit.MILLISECONDS));
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void saysNothingAfterItIsClosed() throws Exception {
        // As on the phone: what the stream has to say waits its turn on the main thread.
        List<Runnable> main = new ArrayList<>();
        BlockingQueue<String> queued = new LinkedBlockingQueue<>();
        backend.server.enqueue(events(event(3, "Hi")));
        stream = ChatStream.start(backend.api::myChatEvents, listener, command -> {
            synchronized (main) {
                main.add(command);
            }
            queued.add("news");
        });
        assertEquals("news", queued.poll(10, TimeUnit.SECONDS));
        stream.close();
        synchronized (main) {
            for (Runnable command : main) {
                command.run();
            }
        }
        assertTrue(news.isEmpty());
        Thread.sleep(1500);
        assertEquals("Not opened again", 1, backend.server.getRequestCount());
    }

    @Test
    public void waitsLongerAfterEachFailureUpToHalfAMinute() {
        assertEquals(1, ChatStream.waitSeconds(0));
        assertEquals(2, ChatStream.waitSeconds(1));
        assertEquals(16, ChatStream.waitSeconds(4));
        assertEquals(30, ChatStream.waitSeconds(5));
        assertEquals(30, ChatStream.waitSeconds(100));
    }

    private void listen(boolean asStaff) {
        ChatRepository chats = new ChatRepository(backend.api);
        chats.main = Runnable::run;
        stream = chats.listen(asStaff, listener);
    }

    private String next() throws InterruptedException {
        return news.poll(10, TimeUnit.SECONDS);
    }

    private void hang() {
        backend.server.enqueue(new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE));
    }

    private static MockResponse events(String body) {
        return new MockResponse().setHeader("Content-Type", "text/event-stream").setBody(body);
    }

    private static String event(int id, String text) {
        return "event: message\nid: " + id + "\ndata: {\"id\":" + id + ",\"customerId\":\"c1\","
                + "\"sender\":\"staff\",\"text\":\"" + text + "\"}\n\n";
    }
}
