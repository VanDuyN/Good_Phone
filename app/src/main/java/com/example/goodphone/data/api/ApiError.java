package com.example.goodphone.data.api;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.util.Collections;
import java.util.List;

/** The one error type the rest of the app sees, whatever went wrong. */
public final class ApiError {
    /** No answer from the server: offline, wrong address or timeout. Not a server code. */
    public static final String NETWORK = "NETWORK";
    /** The server answered with something the app cannot read. Not a server code. */
    public static final String UNEXPECTED = "UNEXPECTED";

    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String INVALID_UPLOAD = "INVALID_UPLOAD";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String TOKEN_EXPIRED = "TOKEN_EXPIRED";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String EMAIL_TAKEN = "EMAIL_TAKEN";
    public static final String INSUFFICIENT_STOCK = "INSUFFICIENT_STOCK";
    public static final String QUANTITY_LIMIT = "QUANTITY_LIMIT";
    public static final String PRODUCT_UNAVAILABLE = "PRODUCT_UNAVAILABLE";
    public static final String CART_ITEM_MISSING = "CART_ITEM_MISSING";
    public static final String TOTAL_CHANGED = "TOTAL_CHANGED";
    public static final String STOCK_CHANGED = "STOCK_CHANGED";
    public static final String NOT_PURCHASED = "NOT_PURCHASED";
    public static final String IDEMPOTENCY_KEY_REUSED = "IDEMPOTENCY_KEY_REUSED";
    public static final String TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS";
    public static final String INVALID_STATUS_CHANGE = "INVALID_STATUS_CHANGE";
    public static final String FILE_TOO_LARGE = "FILE_TOO_LARGE";

    private static final Gson GSON = new Gson();

    public final int status;
    @NonNull
    public final String code;
    @NonNull
    public final List<Detail> details;

    public ApiError(int status, @NonNull String code, @Nullable List<Detail> details) {
        this.status = status;
        this.code = code;
        this.details = details == null ? Collections.emptyList() : details;
    }

    public static ApiError network() {
        return new ApiError(0, NETWORK, null);
    }

    public static ApiError unexpected(int status) {
        return new ApiError(status, UNEXPECTED, null);
    }

    /** Reads the contract's error body; anything else becomes {@link #UNEXPECTED}. */
    public static ApiError parse(int status, @Nullable String body) {
        if (body == null || body.isEmpty()) {
            return unexpected(status);
        }
        try {
            Envelope envelope = GSON.fromJson(body, Envelope.class);
            if (envelope != null && envelope.error != null && envelope.error.code != null) {
                return new ApiError(status, envelope.error.code, envelope.error.details);
            }
        } catch (JsonParseException ignored) {
            // For example an HTML page from a proxy.
        }
        return unexpected(status);
    }

    public boolean is(String otherCode) {
        return code.equals(otherCode);
    }

    /** What the server says about one field, or null. */
    @Nullable
    public String detail(@NonNull String field) {
        for (Detail detail : details) {
            if (field.equals(detail.field)) {
                return detail.message;
            }
        }
        return null;
    }

    /** True when the server named this field in a validation error. */
    public boolean concerns(String field) {
        for (Detail detail : details) {
            if (field.equals(detail.field)) {
                return true;
            }
        }
        return false;
    }

    /** True when the user has to sign in (again). */
    public boolean isSignInRequired() {
        return is(UNAUTHORIZED) || is(TOKEN_EXPIRED) || is(INVALID_REFRESH_TOKEN);
    }

    @NonNull
    @Override
    public String toString() {
        return "ApiError{" + status + " " + code + "}";
    }

    public static final class Detail {
        public String field;
        public String message;
    }

    private static final class Envelope {
        Body error;
    }

    private static final class Body {
        String code;
        List<Detail> details;
    }
}
