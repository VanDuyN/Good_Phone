package com.example.goodphone.data.session;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.User;

import java.util.Objects;
import java.util.concurrent.CopyOnWriteArrayList;

import javax.inject.Inject;
import javax.inject.Singleton;

/**
 * Who is signed in. Safe to use from any thread.
 *
 * <p>The role held here only decides which screens to offer. The server checks it again on every
 * request.
 */
@Singleton
public final class SessionManager {

    /** Told when a sign-in ends without the user asking for it. May run on any thread. */
    public interface ExpiryListener {
        void onSessionExpired();
    }

    private final SessionStore store;
    private final CopyOnWriteArrayList<ExpiryListener> listeners = new CopyOnWriteArrayList<>();
    private Session session;
    private boolean loaded;

    @Inject
    public SessionManager(@NonNull SessionStore store) {
        this.store = store;
    }

    @Nullable
    public synchronized Session current() {
        if (!loaded) {
            Session stored = store.load();
            session = stored != null && stored.isUsable() ? stored : null;
            loaded = true;
        }
        return session;
    }

    @Nullable
    public User user() {
        Session current = current();
        return current == null ? null : current.user;
    }

    public boolean isSignedIn() {
        return current() != null;
    }

    public boolean isAdmin() {
        User user = user();
        return user != null && user.isAdmin();
    }

    public synchronized void start(@NonNull Session newSession) {
        session = newSession;
        loaded = true;
        store.save(newSession);
    }

    /** Swaps the tokens, unless the session that owned {@code oldAccessToken} is already gone. */
    public synchronized boolean replace(String oldAccessToken, @NonNull Session renewed) {
        Session current = current();
        if (current == null || !current.accessToken.equals(oldAccessToken)) {
            return false;
        }
        start(renewed);
        return true;
    }

    /** Ignores a user other than the one signed in: the answer to an earlier sign-in came late. */
    public synchronized void updateUser(@NonNull User user) {
        Session current = current();
        if (current == null || !Objects.equals(current.user.id, user.id)) {
            return;
        }
        Session updated = new Session();
        updated.user = user;
        updated.accessToken = current.accessToken;
        updated.refreshToken = current.refreshToken;
        updated.expiresIn = current.expiresIn;
        start(updated);
    }

    /** Ends the session because the user asked for it. */
    public synchronized void end() {
        session = null;
        loaded = true;
        store.clear();
    }

    /** Ends the session because the server no longer accepts {@code accessToken}. */
    public void expire(String accessToken) {
        synchronized (this) {
            Session current = current();
            if (current == null || !current.accessToken.equals(accessToken)) {
                return;
            }
            end();
        }
        for (ExpiryListener listener : listeners) {
            listener.onSessionExpired();
        }
    }

    public void addExpiryListener(@NonNull ExpiryListener listener) {
        listeners.add(listener);
    }

    public void removeExpiryListener(@NonNull ExpiryListener listener) {
        listeners.remove(listener);
    }
}
