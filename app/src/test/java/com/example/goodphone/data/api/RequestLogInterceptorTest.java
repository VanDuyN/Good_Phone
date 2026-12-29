package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.diagnostics.AppLog;

import org.junit.After;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

public class RequestLogInterceptorTest {
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final List<String> lines = new ArrayList<>();
    private final OkHttpClient client = new OkHttpClient.Builder()
            .addInterceptor(new RequestLogInterceptor())
            .build();

    @Before
    public void collect() {
        AppLog.setSink((priority, tag, message, error) -> lines.add(message));
    }

    @After
    public void reset() {
        AppLog.setSink(null);
    }

    @Test
    public void leavesOutTheTokenAndTheSearch() throws Exception {
        backend.answer(200, "{}");
        call("orders?q=0912345678").close();

        assertEquals(1, lines.size());
        String line = lines.get(0);
        assertTrue(line, line.startsWith("GET /orders 200 "));
        assertFalse(line, line.contains("0912345678"));
        assertFalse(line, line.contains("secret"));
    }

    @Test
    public void notesARequestThatDidNotArrive() throws Exception {
        Request request = request("orders");
        backend.server.shutdown();
        try {
            client.newCall(request).execute().close();
        } catch (IOException expected) {
            assertEquals(1, lines.size());
            return;
        }
        throw new AssertionError("The server was still running");
    }

    private Response call(String path) throws IOException {
        return client.newCall(request(path)).execute();
    }

    private Request request(String path) {
        return new Request.Builder().url(backend.server.url("/" + path))
                .header("Authorization", "Bearer secret")
                .build();
    }
}
