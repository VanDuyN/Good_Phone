package com.example.goodphone.ui.profile;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.ui.profile.AccountSecurityViewModel.Outcome;

import org.junit.Rule;
import org.junit.Test;

public class AccountSecurityViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void aWrongFormIsNotSent() {
        AccountSecurityViewModel account = open("customer");
        account.changePassword("short", "new-password", "new-password");
        assertEquals(R.string.password_wrong, message(account));
        account.changePassword("old-password", "short", "short");
        assertEquals(R.string.invalid_password, message(account));
        account.changePassword("old-password", "new-password", "new-passwords");
        assertEquals(R.string.password_mismatch, message(account));
        account.changePassword("old-password", "old-password", "old-password");
        assertEquals(R.string.password_same, message(account));
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void changingThePasswordSignsInAgain() {
        AccountSecurityViewModel account = open("customer");
        backend.answerNoContent();
        backend.answer(200, ApiServerRule.sessionJson("access-2", "refresh-2"));
        account.changePassword("old-password", "new-password", "new-password");
        assertEquals(Outcome.PASSWORD_CHANGED, account.outcome().getValue().take());
        assertEquals("access-2", backend.sessions.current().accessToken);
        assertFalse(account.busy().getValue());
    }

    @Test
    public void aChangedPasswordIsNeverReportedAsAFailure() {
        AccountSecurityViewModel account = open("customer");
        backend.answerNoContent();
        backend.answerError(500, "INTERNAL_ERROR");
        account.changePassword("old-password", "new-password", "new-password");
        assertEquals(Outcome.PASSWORD_CHANGED_SIGNED_OUT, account.outcome().getValue().take());
        assertNull(account.message().getValue());
        assertNull(backend.sessions.current());
    }

    @Test
    public void aWrongPasswordKeepsTheAccountAndTheSession() {
        AccountSecurityViewModel account = open("customer");
        backend.answerError(401, AppError.INVALID_CREDENTIALS);
        account.deleteAccount("wrong-password");
        assertEquals(R.string.password_wrong, message(account));
        assertNull(account.outcome().getValue());
        assertTrue(backend.sessions.isSignedIn());
    }

    @Test
    public void openOrdersStopTheDeletion() {
        AccountSecurityViewModel account = open("customer");
        backend.answerError(409, AppError.ORDERS_IN_PROGRESS);
        account.deleteAccount("password");
        assertEquals(R.string.error_orders_in_progress, message(account));
        assertTrue(backend.sessions.isSignedIn());
    }

    @Test
    public void deletingTheAccountSignsOut() throws Exception {
        AccountSecurityViewModel account = open("customer");
        backend.answerNoContent();
        account.deleteAccount("password");
        assertEquals("/api/v1/me/delete", backend.request().getPath());
        assertEquals(Outcome.ACCOUNT_DELETED, account.outcome().getValue().take());
        assertFalse(backend.sessions.isSignedIn());
    }

    @Test
    public void anAdminIsNotOfferedTheDeletion() {
        assertTrue(open("customer").canDelete());
        assertFalse(open("admin").canDelete());
    }

    private AccountSecurityViewModel open(String role) {
        backend.signIn(role);
        return new AccountSecurityViewModel(new AuthRepository(backend.api, backend.sessions),
                backend.sessions);
    }

    private static int message(AccountSecurityViewModel account) {
        return account.message().getValue().take();
    }
}
