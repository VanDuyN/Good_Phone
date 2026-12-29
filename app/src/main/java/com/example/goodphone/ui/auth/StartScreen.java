package com.example.goodphone.ui.auth;

import android.app.Activity;
import android.content.Intent;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.ui.home.HomeActivity;
import com.example.goodphone.ui.admin.AdminHomeActivity;
import com.example.goodphone.data.model.User;

/** Opens the first screen for whoever is signed in, and closes everything behind it. */
public final class StartScreen {
    private StartScreen() {
    }

    public static void open(@NonNull Activity from, @Nullable User user) {
        Class<?> screen = user != null && user.isAdmin() ? AdminHomeActivity.class : HomeActivity.class;
        from.startActivity(new Intent(from, screen)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
