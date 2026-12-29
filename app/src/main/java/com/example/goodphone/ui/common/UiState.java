package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.result.AppError;

/** What a screen shows: a first load, content, or an error with nothing to show. */
public final class UiState<T> {
    @Nullable
    public final T data;
    @Nullable
    public final AppError error;

    private UiState(@Nullable T data, @Nullable AppError error) {
        this.data = data;
        this.error = error;
    }

    public static <T> UiState<T> loading() {
        return new UiState<>(null, null);
    }

    public static <T> UiState<T> of(@NonNull T data) {
        return new UiState<>(data, null);
    }

    public static <T> UiState<T> failed(@NonNull AppError error) {
        return new UiState<>(null, error);
    }

    public boolean isLoading() {
        return data == null && error == null;
    }
}
