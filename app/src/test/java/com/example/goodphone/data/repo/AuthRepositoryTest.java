package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.result.AppError;

import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class AuthRepositoryTest {
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final RecordingCallback<User> callback = new RecordingCallback<>();
    private AuthRepository auth;

    @Before
    public void setUp() {
        auth = new AuthRepository(backend.api, backend.sessions);
    }

    @Test
    public void registerSendsTheFormAndSignsIn() throws Exception {
        backend.answer(201, ApiServerRule.sessionJson("a", "r"));
        Requests.Register form = new Requests.Register();
        form.email = "customer@example.com";
        form.password = "password";
        form.firstName = "An";
        form.lastName = "Nguyen";
        form.phone = "0912345678";

        auth.register(form, callback);

        RecordedRequest request = backend.request();
        assertEquals("POST /api/v1/auth/register HTTP/1.1", request.getRequestLine());
        assertEquals("{\"email\":\"customer@example.com\",\"password\":\"password\","
                + "\"firstName\":\"An\",\"lastName\":\"Nguyen\",\"phone\":\"0912345678\"}",
                request.getBody().readUtf8());
        assertEquals("Nguyen An", callback.result.fullName());
        assertTrue(backend.sessions.isSignedIn());
    }

    @Test
    public void failedLoginLeavesTheUserSignedOut() {
        backend.answerError(401, AppError.INVALID_CREDENTIALS);
        auth.login("a@example.com", "password", callback);
        assertTrue(callback.error.is(AppError.INVALID_CREDENTIALS));
        assertFalse(backend.sessions.isSignedIn());
    }

    @Test
    public void logoutWorksOffline() throws Exception {
        backend.signIn("customer");
        backend.server.shutdown();
        auth.logout();
        assertFalse(backend.sessions.isSignedIn());
        assertNull(backend.store.stored);
    }

    @Test
    public void logoutRevokesTheRefreshToken() throws Exception {
        backend.signIn("customer");
        backend.answerNoContent();
        auth.logout();
        RecordedRequest request = backend.request();
        assertEquals("/api/v1/auth/logout", request.getPath());
        assertEquals("{\"refreshToken\":\"refresh-1\"}", request.getBody().readUtf8());
    }

    @Test
    public void profileUpdateIsStored() throws Exception {
        backend.signIn("customer");
        backend.answer(200, "{\"id\":\"u1\",\"email\":\"customer@example.com\",\"firstName\":\"Binh\","
                + "\"lastName\":\"Tran\",\"phone\":\"0987654321\",\"role\":\"customer\"}");
        Requests.UpdateProfile changes = new Requests.UpdateProfile();
        changes.firstName = "Binh";

        auth.updateProfile(changes, callback);

        RecordedRequest request = backend.request();
        assertEquals("PATCH", request.getMethod());
        assertEquals("{\"firstName\":\"Binh\"}", request.getBody().readUtf8());
        assertEquals("Binh", backend.sessions.user().firstName);
        assertEquals("access-1", backend.sessions.current().accessToken);
    }

    @Test
    @SuppressWarnings("unchecked")
    public void aProfileReadBeforeAChangeDoesNotUndoIt() {
        backend.signIn("customer");
        ApiService api = mock(ApiService.class);
        Call<User> read = mock(Call.class);
        when(api.me()).thenReturn(read);
        User changed = new User();
        changed.id = backend.sessions.user().id;
        changed.firstName = "Binh";
        User old = new User();
        old.id = changed.id;
        old.firstName = "An";

        new AuthRepository(api, backend.sessions).refreshProfile(callback);
        backend.sessions.updateUser(changed);
        ArgumentCaptor<Callback<User>> answer = ArgumentCaptor.forClass(Callback.class);
        verify(read).enqueue(answer.capture());
        answer.getValue().onResponse(read, Response.success(old));

        assertEquals("Binh", backend.sessions.user().firstName);
        assertEquals("Binh", callback.result.firstName);
    }

    @Test
    public void passwordChangeSignsInAgain() throws Exception {
        backend.signIn("customer");
        backend.answerNoContent();
        backend.answer(200, ApiServerRule.sessionJson("access-9", "refresh-9"));

        auth.changePassword("old-password", "new-password", callback);

        assertEquals("/api/v1/me/password", backend.request().getPath());
        assertEquals("{\"email\":\"customer@example.com\",\"password\":\"new-password\"}",
                backend.request().getBody().readUtf8());
        assertEquals("access-9", backend.sessions.current().accessToken);
    }
}
