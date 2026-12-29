package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** A customer as staff see them. */
public class Customer extends User {
    /** Every order, cancelled ones too. */
    public int orderCount;
    /** What completed orders add up to, in dong. */
    public long totalSpent;
    /** True after staff closed the account; the customer can then not sign in. */
    public boolean isBlocked;

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull Customer other) {
        return isBlocked == other.isBlocked
                && orderCount == other.orderCount
                && totalSpent == other.totalSpent
                && fullName().equals(other.fullName())
                && Objects.equals(email, other.email)
                && Objects.equals(phone, other.phone);
    }
}
