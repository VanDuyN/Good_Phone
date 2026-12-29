package com.example.goodphone.data.api;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.session.SessionManager;

import org.junit.rules.ExternalResource;

import java.util.Collections;
import java.util.List;
import java.util.concurrent.AbstractExecutorService;
import java.util.concurrent.TimeUnit;

import okhttp3.Dispatcher;
import okhttp3.OkHttpClient;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;

/** A fake backend, and the app's real client talking to it. Calls finish before they return. */
public class ApiServerRule extends ExternalResource {
    public final MemorySessionStore store = new MemorySessionStore();
    public final SessionManager sessions = new SessionManager(store);
    public MockWebServer server;
    public ApiService api;

    @Override
    protected void before() throws Throwable {
        server = new MockWebServer();
        server.start();
        api = directApi(server.url("/").toString(), sessions);
    }

    /** A client whose calls finish before they return. */
    public static ApiService directApi(String url, SessionManager sessions) {
        return ApiClient.create(url, sessions, new OkHttpClient.Builder()
                .dispatcher(new Dispatcher(new DirectExecutor()))
                // Long, so a busy build machine does not fail a test.
                .connectTimeout(60, TimeUnit.SECONDS)
                .readTimeout(60, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .build());
    }

    @Override
    protected void after() {
        try {
            server.shutdown();
        } catch (java.io.IOException ignored) {
            // The test already stopped it.
        }
    }

    public void answer(int status, String json) {
        server.enqueue(new MockResponse()
                .setResponseCode(status)
                .setHeader("Content-Type", "application/json")
                .setBody(json));
    }

    public void answerNoContent() {
        server.enqueue(new MockResponse().setResponseCode(204));
    }

    public void answerError(int status, String code) {
        answer(status, "{\"error\":{\"code\":\"" + code + "\",\"message\":\"x\",\"details\":[]}}");
    }

    /** The next request the server received, or null when there is none. */
    public RecordedRequest request() throws InterruptedException {
        return server.takeRequest(0, TimeUnit.SECONDS);
    }

    public Session signIn(String role) {
        Session session = session("access-1", "refresh-1");
        session.user.role = role;
        sessions.start(session);
        return session;
    }

    public static Session session(String accessToken, String refreshToken) {
        Session session = new Session();
        session.user = new User();
        session.user.id = "u1";
        session.user.email = "customer@example.com";
        session.user.role = "customer";
        session.accessToken = accessToken;
        session.refreshToken = refreshToken;
        session.expiresIn = 3600;
        return session;
    }

    public static String sessionJson(String accessToken, String refreshToken) {
        return "{\"user\":{\"id\":\"u1\",\"email\":\"customer@example.com\",\"firstName\":\"An\","
                + "\"lastName\":\"Nguyen\",\"phone\":\"0912345678\",\"role\":\"customer\","
                + "\"createdAt\":\"2026-12-29T16:45:00.000Z\"},\"accessToken\":\"" + accessToken
                + "\",\"refreshToken\":\"" + refreshToken + "\",\"expiresIn\":3600}";
    }

    /** Runs each task on the calling thread. */
    private static final class DirectExecutor extends AbstractExecutorService {
        @Override
        public void execute(Runnable command) {
            command.run();
        }

        @Override
        public void shutdown() {
        }

        @Override
        public List<Runnable> shutdownNow() {
            return Collections.emptyList();
        }

        @Override
        public boolean isShutdown() {
            return false;
        }

        @Override
        public boolean isTerminated() {
            return false;
        }

        @Override
        public boolean awaitTermination(long timeout, TimeUnit unit) {
            return true;
        }
    }
}
