package com.example.goodphone.domain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

/** Steps an order goes through. The server decides which moves are allowed. */
public enum OrderStatus {
    PENDING("pending"),
    CONFIRMED("confirmed"),
    SHIPPING("shipping"),
    DELIVERED("delivered"),
    COMPLETED("completed"),
    CANCELLED("cancelled"),
    /** A status this version of the app does not know. */
    UNKNOWN("");

    private final String value;

    OrderStatus(String value) {
        this.value = value;
    }

    @NonNull
    public static OrderStatus of(@Nullable String value) {
        for (OrderStatus status : values()) {
            if (status != UNKNOWN && status.value.equals(value)) {
                return status;
            }
        }
        return UNKNOWN;
    }
}
