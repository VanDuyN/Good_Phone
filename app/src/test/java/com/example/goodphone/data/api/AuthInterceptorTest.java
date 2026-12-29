package com.example.goodphone.data.api;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.result.AppError;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import okhttp3.mockwebserver.Dispatcher;
import okhttp3.mockwebserver.MockResponse;
import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Rule;
import org.junit.Test;
import retrofit2.Response;

public class AuthInterceptorTest {
    private static final String CART = "{\"items\":[],\"totalQuantity\":0,\"subtotal\":0}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final AtomicInteger expiries = new AtomicInteger();

    private void countExpiries() {
        backend.sessions.addExpiryListener(expiries::incrementAndGet);
    }

    @Test
    public void guestRequestsCarryNoToken() throws Exception {
        backend.answer(200, "{\"sections\":[]}");
        backend.api.home(10).execute();
        assertNull(backend.request().getHeader("Authorization"));
    }

    @Test
    public void signedInRequestsCarryTheToken() throws Exception {
        backend.signIn("customer");
        backend.answer(200, CART);
        backend.api.cart().execute();
        assertEquals("Bearer access-1", backend.request().getHeader("Authorization"));
    }

    @Test
    public void expiredTokenIsRenewedOnceAndTheRequestRepeated() throws Exception {
        countExpiries();
        backend.signIn("customer");
        backend.answerError(401, "TOKEN_EXPIRED");
        backend.answer(200, ApiServerRule.sessionJson("access-2", "refresh-2"));
        backend.answer(200, CART);

        Response<Cart> response = backend.api.cart().execute();

        assertTrue(response.isSuccessful());
        assertEquals("Bearer access-1", backend.request().getHeader("Authorization"));
        RecordedRequest refresh = backend.request();
        assertEquals("/api/v1/auth/refresh", refresh.getPath());
        assertEquals("{\"refreshToken\":\"refresh-1\"}", refresh.getBody().readUtf8());
        assertEquals("Bearer access-2", backend.request().getHeader("Authorization"));
        assertEquals("refresh-2", backend.store.stored.refreshToken);
        assertEquals(0, expiries.get());
    }

    @Test
    public void aRequestIsNotRepeatedForAnotherAccount() throws Exception {
        backend.signIn("customer");
        backend.server.enqueue(new MockResponse().setResponseCode(401)
                .setHeadersDelay(500, TimeUnit.MILLISECONDS)
                .setBody("{\"error\":{\"code\":\"TOKEN_EXPIRED\",\"message\":\"x\"}}"));
        Thread switching = new Thread(() -> {
            try {
                backend.server.takeRequest(30, TimeUnit.SECONDS);
            } catch (InterruptedException e) {
                throw new AssertionError(e);
            }
            Session other = ApiServerRule.session("access-9", "refresh-9");
            other.user.id = "someone-else";
            backend.sessions.start(other);
        });
        switching.start();

        assertEquals(401, backend.api.cart().execute().code());

        switching.join();
        assertEquals(1, backend.server.getRequestCount());
        assertEquals("access-9", backend.sessions.current().accessToken);
    }

    @Test
    public void refusedRefreshEndsTheSession() throws Exception {
        countExpiries();
        backend.signIn("customer");
        backend.answerError(401, "TOKEN_EXPIRED");
        backend.answerError(401, "INVALID_REFRESH_TOKEN");

        Response<Cart> response = backend.api.cart().execute();

        assertEquals(401, response.code());
        assertNull(backend.sessions.current());
        assertNull(backend.store.stored);
        assertEquals(1, expiries.get());
    }

    @Test
    public void serverFaultDuringRefreshKeepsTheSession() {
        backend.signIn("customer");
        backend.answerError(401, "TOKEN_EXPIRED");
        backend.answerError(500, "INTERNAL_ERROR");

        RecordingCallback<Cart> callback = new RecordingCallback<>();
        ApiCall.enqueue(backend.api.cart(), callback);

        assertEquals(AppError.NETWORK, callback.error.code);
        assertNotNull(backend.sessions.current());
    }

    @Test
    public void revokedTokenEndsTheSessionWithoutARefresh() throws Exception {
        countExpiries();
        backend.signIn("customer");
        backend.answerError(401, "UNAUTHORIZED");

        backend.api.cart().execute();

        assertNull(backend.sessions.current());
        assertEquals(1, expiries.get());
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void wrongCurrentPasswordDoesNotEndTheSession() throws Exception {
        backend.signIn("customer");
        backend.answerError(401, "INVALID_CREDENTIALS");

        Response<Void> response = backend.api
                .changePassword(new Requests.ChangePassword("wrong-one", "new-password")).execute();

        assertEquals(401, response.code());
        assertNotNull(backend.sessions.current());
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void loginNeverSendsAnOldToken() throws Exception {
        backend.signIn("customer");
        backend.answerError(401, "INVALID_CREDENTIALS");
        backend.api.login(new Requests.Login("a@example.com", "password")).execute();
        assertNull(backend.request().getHeader("Authorization"));
        assertNotNull(backend.sessions.current());
    }

    /** Several screens can hit the expiry together; the refresh token must be spent only once. */
    @Test
    public void requestsExpiringTogetherShareOneRefresh() throws Exception {
        backend.signIn("customer");
        AtomicInteger refreshes = new AtomicInteger();
        backend.server.setDispatcher(new Dispatcher() {
            @NonNull
            @Override
            public MockResponse dispatch(@NonNull RecordedRequest request) {
                if ("/api/v1/auth/refresh".equals(request.getPath())) {
                    refreshes.incrementAndGet();
                    return new MockResponse()
                            .setBody(ApiServerRule.sessionJson("access-2", "refresh-2"));
                }
                if ("Bearer access-2".equals(request.getHeader("Authorization"))) {
                    return new MockResponse().setBody("{\"id\":\"u1\"}");
                }
                return new MockResponse().setResponseCode(401)
                        .setBody("{\"error\":{\"code\":\"TOKEN_EXPIRED\"}}");
            }
        });

        ExecutorService pool = Executors.newFixedThreadPool(6);
        try {
            Future<?>[] futures = new Future<?>[6];
            for (int i = 0; i < futures.length; i++) {
                futures[i] = pool.submit(() -> {
                    Response<User> response = backend.api.me().execute();
                    assertTrue(response.isSuccessful());
                    return null;
                });
            }
            for (Future<?> future : futures) {
                future.get();
            }
        } finally {
            pool.shutdownNow();
        }
        assertEquals(1, refreshes.get());
    }
}
