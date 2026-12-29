package com.example.goodphone.data.session;

import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Session;

/** Where a sign-in survives a restart of the app. */
public interface SessionStore {
    @Nullable
    Session load();

    void save(Session session);

    void clear();
}
