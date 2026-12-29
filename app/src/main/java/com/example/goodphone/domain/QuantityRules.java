package com.example.goodphone.domain;

import androidx.annotation.Nullable;

/** How many of one product may be bought. The server enforces the same limits. */
public final class QuantityRules {
    public static final int MAX_SIGNED_IN = 10;
    public static final int MAX_GUEST = 5;

    private QuantityRules() {
    }

    public static int max(boolean signedIn, int stock) {
        return Math.max(0, Math.min(signedIn ? MAX_SIGNED_IN : MAX_GUEST, stock));
    }

    /** Reads a typed quantity; anything that is not a whole number counts as 0. */
    public static int parse(@Nullable CharSequence text) {
        if (text == null) {
            return 0;
        }
        try {
            return Math.max(0, Integer.parseInt(text.toString().trim()));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
