package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.session.SessionManager;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class BottomBarViewModel extends ViewModel {
    private final SessionManager sessions;

    @Inject
    public BottomBarViewModel(@NonNull SessionManager sessions) {
        this.sessions = sessions;
    }

    /** Guests are asked to sign in before a tab that needs an account. */
    public boolean mayOpen(boolean needsAccount) {
        return !needsAccount || sessions.isSignedIn();
    }
}
