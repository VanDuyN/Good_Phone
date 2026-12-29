package com.example.goodphone.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The stored session decides where to start, so the app also starts without a connection. */
@HiltViewModel
public class SplashViewModel extends ViewModel {
    private final SessionManager sessions;

    @Inject
    public SplashViewModel(@NonNull AuthRepository auth, @NonNull SessionManager sessions) {
        this.sessions = sessions;
        if (sessions.isSignedIn()) {
            refreshAccount(auth);
        }
    }

    /** Null for a guest. */
    @Nullable
    public User user() {
        return sessions.user();
    }

    private static void refreshAccount(AuthRepository auth) {
        auth.refreshProfile(new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
            }

            @Override
            public void onError(@NonNull AppError error) {
                // An ended session is handled for the whole app by SessionExpiryHandler.
            }
        });
    }
}
