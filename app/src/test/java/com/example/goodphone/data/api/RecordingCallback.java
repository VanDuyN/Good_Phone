package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

/** Remembers how a call ended. */
public class RecordingCallback<T> implements ResultCallback<T> {
    public T result;
    public AppError error;
    public int calls;

    @Override
    public void onSuccess(T value) {
        result = value;
        calls++;
    }

    @Override
    public void onError(@NonNull AppError value) {
        error = value;
        calls++;
    }
}
