package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.session.SessionManager;

import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.MockWebServer;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.junit.rules.TemporaryFolder;

import java.io.IOException;

/** The cache only saves traffic: nothing is shown without asking the server. */
public class ApiCacheTest {

    @Rule
    public final MockWebServer server = new MockWebServer();
    @Rule
    public final TemporaryFolder folder = new TemporaryFolder();

    private ApiService api;

    @Before
    public void connect() {
        api = ApiClient.create(server.url("/").toString(),
                new SessionManager(new MemorySessionStore()), folder.getRoot());
    }

    @Test
    public void anUnchangedAnswerIsNotSentAgain() throws Exception {
        server.enqueue(product("private, no-cache").setHeader("ETag", "\"v1\""));
        server.enqueue(new MockResponse().setResponseCode(304));

        assertEquals("Phone", name());
        assertEquals("Phone", name());

        assertNull(server.takeRequest().getHeader("If-None-Match"));
        assertEquals("\"v1\"", server.takeRequest().getHeader("If-None-Match"));
    }

    @Test
    public void anAnswerThatMustNotBeKeptIsAskedForInFull() throws Exception {
        server.enqueue(product("no-store").setHeader("ETag", "\"v1\""));
        server.enqueue(product("no-store"));

        name();
        name();

        server.takeRequest();
        assertNull(server.takeRequest().getHeader("If-None-Match"));
    }

    private String name() throws IOException {
        Product product = api.product("p1").execute().body();
        return product == null ? null : product.name;
    }

    private static MockResponse product(String cacheControl) {
        return new MockResponse().setHeader("Content-Type", "application/json")
                .setHeader("Cache-Control", cacheControl)
                .setBody("{\"id\":\"p1\",\"name\":\"Phone\"}");
    }
}
