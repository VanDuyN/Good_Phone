package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiCallback;
import com.example.goodphone.data.api.ApiError;
import com.example.goodphone.data.model.User;

public class SplashActivity extends AppCompatActivity {
    /** The logo animation takes one second. */
    private static final long SHOWN_FOR_MS = 1500;

    private final Handler handler = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        getWindow().setFlags(WindowManager.LayoutParams.FLAG_FULLSCREEN,
                WindowManager.LayoutParams.FLAG_FULLSCREEN);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.motion_layout);

        AppContainer app = AppContainer.of(this);
        if (savedInstanceState == null && app.sessions.isSignedIn()) {
            refreshAccount(app);
        }
        // The stored session decides, so the app also starts without a connection.
        handler.postDelayed(() -> StartScreen.open(this, app.sessions.user()), SHOWN_FOR_MS);
    }

    @Override
    protected void onDestroy() {
        handler.removeCallbacksAndMessages(null);
        super.onDestroy();
    }

    private static void refreshAccount(AppContainer app) {
        app.auth.refreshProfile(new ApiCallback<User>() {
            @Override
            public void onSuccess(User user) {
            }

            @Override
            public void onError(@NonNull ApiError error) {
                // An ended session is handled for the whole app by SessionExpiryHandler.
            }
        });
    }
}
