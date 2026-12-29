package com.example.goodphone.data.repo;

/** The three tabs of the order screens. */
public enum OrderGroup {
    ACTIVE("active"),
    COMPLETED("completed"),
    CANCELLED("cancelled");

    final String value;

    OrderGroup(String value) {
        this.value = value;
    }
}
