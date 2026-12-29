package com.example.goodphone.ui.profile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ChangeEmailViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final SavedStateHandle state = new SavedStateHandle();

    @Before
    public void signIn() {
        backend.signIn("customer");
    }

    @Test
    public void theCodeStepSurvivesAKilledApp() throws Exception {
        backend.answerNoContent();
        open().sendCode(" new@example.com ", "password-1");
        assertEquals("{\"email\":\"new@example.com\",\"password\":\"password-1\"}",
                backend.request().getBody().readUtf8());
        assertEquals("new@example.com", open().sentTo().getValue());
    }

    @Test
    public void aWrongPasswordKeepsTheFirstStep() {
        ChangeEmailViewModel change = open();
        backend.answerError(401, AppError.INVALID_CREDENTIALS);
        change.sendCode("new@example.com", "password-1");
        assertEquals(R.string.password_wrong, message(change));
        assertNull(change.sentTo().getValue());
        assertTrue(backend.sessions.isSignedIn());
    }

    @Test
    public void aWrongFormIsNotSent() {
        ChangeEmailViewModel change = open();
        change.sendCode("nobody", "password-1");
        assertEquals(R.string.invalid_email, message(change));
        change.sendCode("new@example.com", "short");
        assertEquals(R.string.password_wrong, message(change));
        change.confirm("1234");
        assertEquals(R.string.reset_code_format, message(change));
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void theRightCodeChangesTheStoredAccount() {
        ChangeEmailViewModel change = open();
        backend.answerError(400, AppError.INVALID_EMAIL_CODE);
        change.confirm("00000000");
        assertEquals(R.string.error_invalid_reset_code, message(change));
        assertNull(change.done().getValue());
        backend.answer(200, "{\"id\":\"u1\",\"email\":\"new@example.com\",\"role\":\"customer\"}");
        change.confirm(" 12345678 ");
        assertTrue(change.done().getValue().take());
        assertEquals("new@example.com", backend.sessions.user().email);
    }

    private ChangeEmailViewModel open() {
        return new ChangeEmailViewModel(
                new AuthRepository(backend.api, backend.sessions), state);
    }

    private static int message(ChangeEmailViewModel change) {
        return change.message().getValue().take();
    }
}
