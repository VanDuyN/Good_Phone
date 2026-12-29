package com.example.goodphone.data.result;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.Collections;
import java.util.List;

/** The one error type the rest of the app sees, whatever went wrong. */
public final class AppError {
    /** No answer from the server: offline, wrong address or timeout. Not a server code. */
    public static final String NETWORK = "NETWORK";
    /** The server answered with something the app cannot read. Not a server code. */
    public static final String UNEXPECTED = "UNEXPECTED";

    public static final String VALIDATION_ERROR = "VALIDATION_ERROR";
    public static final String INVALID_UPLOAD = "INVALID_UPLOAD";
    public static final String UNAUTHORIZED = "UNAUTHORIZED";
    public static final String TOKEN_EXPIRED = "TOKEN_EXPIRED";
    public static final String INVALID_CREDENTIALS = "INVALID_CREDENTIALS";
    public static final String ACCOUNT_BLOCKED = "ACCOUNT_BLOCKED";
    public static final String INVALID_REFRESH_TOKEN = "INVALID_REFRESH_TOKEN";
    public static final String FORBIDDEN = "FORBIDDEN";
    public static final String NOT_FOUND = "NOT_FOUND";
    public static final String EMAIL_TAKEN = "EMAIL_TAKEN";
    public static final String IN_STOCK = "IN_STOCK";
    public static final String INSUFFICIENT_STOCK = "INSUFFICIENT_STOCK";
    public static final String QUANTITY_LIMIT = "QUANTITY_LIMIT";
    public static final String PRODUCT_UNAVAILABLE = "PRODUCT_UNAVAILABLE";
    public static final String CART_ITEM_MISSING = "CART_ITEM_MISSING";
    public static final String TOTAL_CHANGED = "TOTAL_CHANGED";
    public static final String DISCOUNT_NOT_VALID = "DISCOUNT_NOT_VALID";
    public static final String DISCOUNT_BELOW_MINIMUM = "DISCOUNT_BELOW_MINIMUM";
    public static final String DISCOUNT_EXISTS = "DISCOUNT_EXISTS";
    public static final String STOCK_CHANGED = "STOCK_CHANGED";
    public static final String TOO_MANY_PHOTOS = "TOO_MANY_PHOTOS";
    public static final String NOT_PURCHASED = "NOT_PURCHASED";
    public static final String IDEMPOTENCY_KEY_REUSED = "IDEMPOTENCY_KEY_REUSED";
    public static final String TOO_MANY_REQUESTS = "TOO_MANY_REQUESTS";
    public static final String INVALID_STATUS_CHANGE = "INVALID_STATUS_CHANGE";
    public static final String MAIL_UNAVAILABLE = "MAIL_UNAVAILABLE";
    public static final String INVALID_RESET_CODE = "INVALID_RESET_CODE";
    public static final String INVALID_EMAIL_CODE = "INVALID_EMAIL_CODE";
    public static final String EXPORT_TOO_LARGE = "EXPORT_TOO_LARGE";
    public static final String RETURN_NOT_POSSIBLE = "RETURN_NOT_POSSIBLE";
    public static final String ORDERS_IN_PROGRESS = "ORDERS_IN_PROGRESS";
    public static final String FILE_TOO_LARGE = "FILE_TOO_LARGE";

    public final int status;
    @NonNull
    public final String code;
    @NonNull
    public final List<Detail> details;

    public AppError(int status, @NonNull String code, @Nullable List<Detail> details) {
        this.status = status;
        this.code = code;
        this.details = details == null ? Collections.emptyList() : details;
    }

    public static AppError network() {
        return new AppError(0, NETWORK, null);
    }

    public static AppError unexpected(int status) {
        return new AppError(status, UNEXPECTED, null);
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
        return "AppError{" + status + " " + code + "}";
    }

    public static final class Detail {
        public String field;
        public String message;
    }
}
