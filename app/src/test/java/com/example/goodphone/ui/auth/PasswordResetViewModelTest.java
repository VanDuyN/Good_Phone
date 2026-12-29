package com.example.goodphone.ui.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;

import org.junit.Rule;
import org.junit.Test;

public class PasswordResetViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final SavedStateHandle state = new SavedStateHandle();

    @Test
    public void theCodeStepOpensOnceTheMailIsOnItsWay() throws Exception {
        PasswordResetViewModel reset = open();
        assertNull(reset.sentTo().getValue());
        backend.answerNoContent();
        reset.sendCode(" a@example.com ");
        assertEquals("{\"email\":\"a@example.com\"}", backend.request().getBody().readUtf8());
        assertEquals("a@example.com", reset.sentTo().getValue());
        // The app was killed while the user read the mail.
        assertEquals("a@example.com", open().sentTo().getValue());
        reset.startAgain();
        assertNull(reset.sentTo().getValue());
    }

    @Test
    public void aServerWithoutMailKeepsTheFirstStep() {
        PasswordResetViewModel reset = open();
        backend.answerError(503, AppError.MAIL_UNAVAILABLE);
        reset.sendCode("a@example.com");
        assertEquals(R.string.error_mail_unavailable, message(reset));
        assertNull(reset.sentTo().getValue());
    }

    @Test
    public void aWrongFormIsNotSent() {
        PasswordResetViewModel reset = open();
        reset.sendCode("nobody");
        assertEquals(R.string.invalid_email, message(reset));
        state.set("sentTo", "a@example.com");
        reset.reset("1234", "new-password", "new-password");
        assertEquals(R.string.reset_code_format, message(reset));
        reset.reset("12345678", "short", "short");
        assertEquals(R.string.invalid_password, message(reset));
        reset.reset("12345678", "new-password", "other-password");
        assertEquals(R.string.password_mismatch, message(reset));
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void aWrongCodeCanBeCorrected() throws Exception {
        PasswordResetViewModel reset = open();
        state.set("sentTo", "a@example.com");
        backend.answerError(400, AppError.INVALID_RESET_CODE);
        reset.reset("12345678", "new-password", "new-password");
        assertEquals(R.string.error_invalid_reset_code, message(reset));
        assertNull(reset.done().getValue());
        backend.request();

        backend.answerNoContent();
        reset.reset("87654321", "new-password", "new-password");
        assertEquals("{\"email\":\"a@example.com\",\"code\":\"87654321\","
                + "\"newPassword\":\"new-password\"}", backend.request().getBody().readUtf8());
        assertNotNull(reset.done().getValue().take());
    }

    private PasswordResetViewModel open() {
        return new PasswordResetViewModel(
                new AuthRepository(backend.api, backend.sessions), state);
    }

    private static int message(PasswordResetViewModel reset) {
        return reset.message().getValue().take();
    }
}
