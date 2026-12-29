package com.example.goodphone.ui.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class SignInViewModelsTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private LoginViewModel login;
    private RegisterViewModel register;

    @Before
    public void setUp() {
        AuthRepository auth = new AuthRepository(backend.api, backend.sessions);
        login = new LoginViewModel(auth);
        register = new RegisterViewModel(auth);
    }

    @Test
    public void malformedCredentialsNeverReachTheServer() {
        login.login("not an email", "password");
        assertEquals(R.string.invalid_email, (int) login.message().getValue().take());
        login.login("an@example.com", "short");
        assertEquals(R.string.invalid_password, (int) login.message().getValue().take());
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void loginTrimsTheEmailAndReportsTheAccount() throws Exception {
        backend.answer(200, ApiServerRule.sessionJson("a", "r"));
        login.login(" customer@example.com ", "password");
        assertEquals("customer@example.com", login.signedIn().getValue().take().email);
        assertTrue(backend.request().getBody().readUtf8().contains("\"customer@example.com\""));
        assertFalse(login.busy().getValue());
    }

    @Test
    public void refusedLoginShowsTheReasonAndCanBeRepeated() {
        backend.answerError(401, AppError.INVALID_CREDENTIALS);
        login.login("an@example.com", "password");
        assertNull(login.signedIn().getValue());
        assertEquals(R.string.error_invalid_credentials, (int) login.message().getValue().take());
        assertFalse(login.busy().getValue());
    }

    @Test
    public void registrationNamesTheFirstWrongField() {
        Requests.Register form = form();
        form.phone = "123";
        assertFalse(register.validate(form));
        assertEquals(R.string.invalid_phone, (int) register.message().getValue().take());
        form.firstName = "";
        assertFalse(register.validate(form));
        assertEquals(R.string.invalid_name, (int) register.message().getValue().take());
    }

    @Test
    public void takenEmailIsReported() {
        backend.answerError(409, AppError.EMAIL_TAKEN);
        register.register(form());
        assertNull(register.registered().getValue());
        assertEquals(R.string.error_email_taken, (int) register.message().getValue().take());
    }

    private static Requests.Register form() {
        Requests.Register form = new Requests.Register();
        form.email = "an@example.com";
        form.password = "password";
        form.firstName = "An";
        form.lastName = "Nguyen";
        form.phone = "0912345678";
        return form;
    }
}
