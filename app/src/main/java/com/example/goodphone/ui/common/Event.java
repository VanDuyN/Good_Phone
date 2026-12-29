package com.example.goodphone.ui.common;

import androidx.annotation.Nullable;

/** A value that must be handled once, such as a message, even if the screen is rebuilt. */
public final class Event<T> {
    private final T content;
    private boolean handled;

    public Event(T content) {
        this.content = content;
    }

    /** The content the first time, null afterwards. */
    @Nullable
    public T take() {
        if (handled) {
            return null;
        }
        handled = true;
        return content;
    }
}
