package com.example.goodphone.ui.common;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.session.SessionManager;

import org.junit.Test;

public class BottomBarViewModelTest {
    @Test
    public void onlyTabsThatNeedAnAccountAreClosedToGuests() {
        SessionManager sessions = new SessionManager(new MemorySessionStore());
        BottomBarViewModel bar = new BottomBarViewModel(sessions);
        assertTrue(bar.mayOpen(false));
        assertFalse(bar.mayOpen(true));

        sessions.start(ApiServerRule.session("access-1", "refresh-1"));
        assertTrue(bar.mayOpen(true));
    }
}
