package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** A discount code as staff see it. */
public class Discount {
    public static final String PERCENT = "percent";
    public static final String AMOUNT = "amount";

    public String code;
    /** {@link #PERCENT} or {@link #AMOUNT}. */
    public String kind;
    /** A percentage, or dong. */
    public long value;
    /** The most a percentage takes off, or null. */
    public Long maxAmount;
    public long minSubtotal;
    /** First and last day in Vietnam as yyyy-MM-dd, or null. */
    public String startsOn;
    public String endsOn;
    /** Null for a code without a limit. */
    public Integer maxUses;
    /** Each account may use it for one order; guests cannot use it. */
    public boolean oncePerCustomer;
    public int timesUsed;
    public boolean isActive;

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull Discount other) {
        return isActive == other.isActive
                && timesUsed == other.timesUsed
                && oncePerCustomer == other.oncePerCustomer
                && value == other.value
                && minSubtotal == other.minSubtotal
                && Objects.equals(kind, other.kind)
                && Objects.equals(maxAmount, other.maxAmount)
                && Objects.equals(startsOn, other.startsOn)
                && Objects.equals(endsOn, other.endsOn)
                && Objects.equals(maxUses, other.maxUses);
    }
}
