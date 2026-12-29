package com.example.goodphone.ui.common;

import android.app.Activity;
import android.app.Application;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.R;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.auth.LoginActivity;

/**
 * Sends the user to the sign-in screen when the server ends the session, whichever screen is
 * open. In the background it waits until the app is opened again.
 */
public final class SessionExpiryHandler
        implements SessionManager.ExpiryListener, Application.ActivityLifecycleCallbacks {
    private final Handler main = new Handler(Looper.getMainLooper());
    private Activity visible;
    private boolean pending;

    private SessionExpiryHandler() {
    }

    public static void install(@NonNull Application app, @NonNull SessionManager sessions) {
        SessionExpiryHandler handler = new SessionExpiryHandler();
        app.registerActivityLifecycleCallbacks(handler);
        sessions.addExpiryListener(handler);
    }

    @Override
    public void onSessionExpired() {
        main.post(() -> {
            pending = true;
            openSignIn();
        });
    }

    private void openSignIn() {
        if (!pending || visible == null) {
            return;
        }
        pending = false;
        Toast.makeText(visible, R.string.error_session_expired, Toast.LENGTH_LONG).show();
        visible.startActivities(new Intent[]{
                new Intent(visible, HomeActivity.class)
                        .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK),
                new Intent(visible, LoginActivity.class)});
    }

    @Override
    public void onActivityResumed(@NonNull Activity activity) {
        visible = activity;
        openSignIn();
    }

    @Override
    public void onActivityPaused(@NonNull Activity activity) {
        if (visible == activity) {
            visible = null;
        }
    }

    @Override
    public void onActivityCreated(@NonNull Activity activity, @Nullable Bundle state) {
    }

    @Override
    public void onActivityStarted(@NonNull Activity activity) {
    }

    @Override
    public void onActivityStopped(@NonNull Activity activity) {
    }

    @Override
    public void onActivitySaveInstanceState(@NonNull Activity activity, @NonNull Bundle state) {
    }

    @Override
    public void onActivityDestroyed(@NonNull Activity activity) {
    }
}
