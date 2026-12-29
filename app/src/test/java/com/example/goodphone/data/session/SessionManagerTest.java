package com.example.goodphone.data.session;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.User;

import org.junit.Test;

public class SessionManagerTest {
    private final MemorySessionStore store = new MemorySessionStore();

    @Test
    public void restoresAStoredSession() {
        store.stored = ApiServerRule.session("a", "r");
        SessionManager sessions = new SessionManager(store);
        assertTrue(sessions.isSignedIn());
        assertFalse(sessions.isAdmin());
    }

    @Test
    public void ignoresAnIncompleteStoredSession() {
        store.stored = new Session();
        assertFalse(new SessionManager(store).isSignedIn());
    }

    @Test
    public void lateExpiryOfAnOldTokenDoesNotEndANewSession() {
        SessionManager sessions = new SessionManager(store);
        sessions.start(ApiServerRule.session("new", "r2"));
        sessions.expire("old");
        assertTrue(sessions.isSignedIn());
    }

    @Test
    public void refreshThatFinishesAfterSignOutDoesNotSignInAgain() {
        SessionManager sessions = new SessionManager(store);
        sessions.start(ApiServerRule.session("a", "r"));
        sessions.end();
        assertFalse(sessions.replace("a", ApiServerRule.session("b", "r2")));
        assertNull(store.stored);
    }

    @Test
    public void updatingTheUserKeepsTheTokens() {
        SessionManager sessions = new SessionManager(store);
        sessions.start(ApiServerRule.session("a", "r"));
        User user = new User();
        user.id = store.stored.user.id;
        user.role = User.ROLE_ADMIN;
        sessions.updateUser(user);
        assertTrue(sessions.isAdmin());
        assertEquals("a", store.stored.accessToken);
        assertEquals("r", store.stored.refreshToken);
    }

    @Test
    public void aLateAnswerAboutAnotherAccountIsIgnored() {
        SessionManager sessions = new SessionManager(store);
        sessions.start(ApiServerRule.session("a", "r"));
        User other = new User();
        other.id = "someone-else";
        other.role = User.ROLE_ADMIN;
        sessions.updateUser(other);
        assertFalse(sessions.isAdmin());
    }
}
