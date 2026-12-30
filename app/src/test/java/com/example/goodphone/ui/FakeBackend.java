package com.example.goodphone.ui;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.session.SessionManager;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CopyOnWriteArrayList;

import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;
import okhttp3.mockwebserver.RecordedRequest;
import okhttp3.mockwebserver.SocketPolicy;
import org.junit.rules.ExternalResource;

/**
 * A backend for whole screens. It answers by route with what the real backend said for its demo
 * data (screens/answers.json), until a test says otherwise. Route keys look like
 * {@code GET products/&#42;/reviews}: no ids and no query. A key with an id in it goes first.
 */
public final class FakeBackend extends ExternalResource {
    private static final String ROOT = "/api/v1/";
    private static FakeBackend current;

    public final MemorySessionStore store = new MemorySessionStore();
    private final MockWebServer server = new MockWebServer();
    private final Map<String, String> answers = new HashMap<>();
    private final Map<String, String> errors = new HashMap<>();
    private final List<String> requests = new CopyOnWriteArrayList<>();
    private boolean down;

    public static FakeBackend current() {
        return current;
    }

    @Override
    protected void before() throws Throwable {
        try (Reader file = new InputStreamReader(
                FakeBackend.class.getResourceAsStream("/screens/answers.json"),
                StandardCharsets.UTF_8)) {
            JsonObject recorded = JsonParser.parseReader(file).getAsJsonObject();
            for (String route : recorded.keySet()) {
                answers.put(route, recorded.get(route).toString());
            }
        }
        server.setDispatcher(new Dispatcher() {
            @Override
            public MockResponse dispatch(RecordedRequest request) {
                return respond(request);
            }
        });
        server.start();
        current = this;
    }

    @Override
    protected void after() {
        current = null;
        try {
            server.shutdown();
        } catch (IOException ignored) {
            // Nothing left to stop.
        }
    }

    public ApiService api(SessionManager sessions) {
        return ApiServerRule.directApi(server.url("/").toString(), sessions);
    }

    /** Call before the screen opens. */
    public void signIn(String role) {
        Session session = ApiServerRule.session("access", "refresh");
        session.user.firstName = "An";
        session.user.lastName = "Nguyễn";
        session.user.phone = "0912345678";
        session.user.role = role;
        store.stored = session;
    }

    public void answer(String route, String json) {
        errors.remove(route);
        answers.put(route, json);
    }

    /** What the backend answers to a route now, to build another answer from. */
    public String answerTo(String route) {
        return answers.get(route);
    }

    public void refuse(String route, String code) {
        errors.put(route, code);
    }

    /** Every route fails from now on, or works again. */
    public void setDown(boolean down) {
        this.down = down;
    }

    /** Every list is empty from now on. */
    public void emptyLists() {
        for (Map.Entry<String, String> answer : answers.entrySet()) {
            JsonObject json = JsonParser.parseString(answer.getValue()).getAsJsonObject();
            for (String field : json.keySet()) {
                if (json.get(field).isJsonArray()) {
                    json.add(field, new com.google.gson.JsonArray());
                }
            }
            answer.setValue(json.toString());
        }
    }

    /** Routes asked for so far, each as {@code METHOD route body}. */
    public List<String> requests() {
        return requests;
    }

    private MockResponse respond(RecordedRequest request) {
        String path = request.getPath();
        if (!path.startsWith(ROOT)) {
            return new MockResponse().setResponseCode(404);
        }
        String exact = request.getMethod() + " " + path.substring(ROOT.length()).split("\\?")[0];
        String route = route(exact);
        if (route.endsWith("/events") && !down) {
            // An open stream on which nothing is said.
            return new MockResponse().setSocketPolicy(SocketPolicy.NO_RESPONSE);
        }
        requests.add((route + " " + request.getBody().readUtf8()).trim());
        if (down) {
            return error(500, "INTERNAL");
        }
        if (errors.containsKey(route)) {
            return error(409, errors.get(route));
        }
        if (answers.containsKey(exact)) {
            return json(answers.get(exact));
        }
        if (answers.containsKey(route)) {
            return json(answers.get(route));
        }
        if (request.getMethod().equals("GET")) {
            throw new AssertionError("No answer for " + route);
        }
        return new MockResponse().setResponseCode(204);
    }

    private static MockResponse json(String body) {
        return new MockResponse().setHeader("Content-Type", "application/json").setBody(body);
    }

    private static String route(String path) {
        return path.replaceAll("(?<=/)([0-9a-f]+-[0-9a-f-]+|[a-z]?[0-9]+)(?=/|$)", "*");
    }

    private static MockResponse error(int status, String code) {
        return new MockResponse().setResponseCode(status)
                .setHeader("Content-Type", "application/json")
                .setBody("{\"error\":{\"code\":\"" + code + "\",\"message\":\"x\",\"details\":[]}}");
    }
}
