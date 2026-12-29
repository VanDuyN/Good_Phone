package com.example.goodphone.data.api;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.result.AppError;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.util.List;

/** Turns the backend's error body into an {@link AppError}. */
final class ApiErrorParser {
    private static final Gson GSON = new Gson();

    private ApiErrorParser() {
    }

    @NonNull
    /** Reads the contract's error body; anything else becomes {@link AppError#UNEXPECTED}. */
    static AppError parse(int status, @Nullable String body) {
        if (body == null || body.isEmpty()) {
            return AppError.unexpected(status);
        }
        try {
            Envelope envelope = GSON.fromJson(body, Envelope.class);
            if (envelope != null && envelope.error != null && envelope.error.code != null) {
                return new AppError(status, envelope.error.code, envelope.error.details);
            }
        } catch (JsonParseException ignored) {
            // For example an HTML page from a proxy.
        }
        return AppError.unexpected(status);
    }

    private static final class Envelope {
        Body error;
    }

    private static final class Body {
        String code;
        List<AppError.Detail> details;
    }
}
