package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

/** Remembers how a call ended. */
public class RecordingCallback<T> implements ApiCallback<T> {
    public T result;
    public ApiError error;
    public int calls;

    @Override
    public void onSuccess(T value) {
        result = value;
        calls++;
    }

    @Override
    public void onError(@NonNull ApiError value) {
        error = value;
        calls++;
    }
}
