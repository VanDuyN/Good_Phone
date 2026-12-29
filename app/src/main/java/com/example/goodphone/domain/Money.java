package com.example.goodphone.domain;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/** Vietnamese dong, for example {@code 8.990.000 ₫}. */
public final class Money {
    private Money() {
    }

    public static String format(long dong) {
        // Fixed symbols: the output of the platform's vi-VN locale differs between Android versions.
        DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ROOT);
        symbols.setGroupingSeparator('.');
        return new DecimalFormat("#,##0", symbols).format(dong) + "\u00a0₫";
    }
}
