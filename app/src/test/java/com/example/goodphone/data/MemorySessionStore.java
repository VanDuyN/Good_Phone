package com.example.goodphone.data;

import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.session.SessionStore;

/** Session store without Android. */
public class MemorySessionStore implements SessionStore {
    public Session stored;

    @Override
    public Session load() {
        return stored;
    }

    @Override
    public void save(Session session) {
        stored = session;
    }

    @Override
    public void clear() {
        stored = null;
    }
}
