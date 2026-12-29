package com.example.goodphone.ui.auth;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.session.SessionManager;

import org.junit.Test;

public class SplashViewModelTest {
    private final AuthRepository auth = mock(AuthRepository.class);
    private final SessionManager sessions = new SessionManager(new MemorySessionStore());

    @Test
    public void aGuestStartsWithoutARequest() {
        assertNull(new SplashViewModel(auth, sessions).user());
        verifyNoInteractions(auth);
    }

    /** The profile answer is still pending here, and the account is known already. */
    @Test
    public void aStoredSessionDoesNotWaitForTheServer() {
        sessions.start(ApiServerRule.session("access-1", "refresh-1"));

        assertEquals("customer", new SplashViewModel(auth, sessions).user().role);
        verify(auth).refreshProfile(any());
    }
}
