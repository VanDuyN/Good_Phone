package com.example.goodphone.domain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.DiscountInput;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

/** Checks what staff typed about a new discount code before it is sent. */
public final class DiscountForm {
    public static final long AMOUNT_MAX = 1_000_000_000L;
    public static final long USES_MAX = 1_000_000L;

    public enum Problem { NONE, CODE, VALUE, MAX_AMOUNT, MIN_SUBTOTAL, START, END, USES }

    public String code = "";
    public boolean percent;
    public String value = "";
    /** Only counts for a percentage. */
    public String maxAmount = "";
    public String minSubtotal = "";
    /** Days as dd/MM/yyyy. */
    public String startsOn = "";
    public String endsOn = "";
    public String maxUses = "";

    /** The first field to correct, from the top of the screen down. */
    @NonNull
    public Problem check() {
        if (!code.trim().matches("[A-Za-z0-9-]{3,20}")) {
            return Problem.CODE;
        }
        if (isEmpty(value) || !isInside(value, 1, percent ? 100 : AMOUNT_MAX)) {
            return Problem.VALUE;
        }
        if (percent && !isInside(maxAmount, 1, AMOUNT_MAX)) {
            return Problem.MAX_AMOUNT;
        }
        if (!isInside(minSubtotal, 0, AMOUNT_MAX)) {
            return Problem.MIN_SUBTOTAL;
        }
        if (!isEmpty(startsOn) && day(startsOn) == null) {
            return Problem.START;
        }
        if (!isEmpty(endsOn) && !isLastDay()) {
            return Problem.END;
        }
        return isInside(maxUses, 1, USES_MAX) ? Problem.NONE : Problem.USES;
    }

    private boolean isLastDay() {
        String last = day(endsOn);
        String first = day(startsOn);
        return last != null && (first == null || last.compareTo(first) >= 0);
    }

    /** Only valid after {@link #check()} found no problem. */
    @NonNull
    public DiscountInput toInput() {
        DiscountInput input = new DiscountInput();
        input.code = code.trim();
        input.kind = percent ? Discount.PERCENT : Discount.AMOUNT;
        input.value = number(value);
        input.maxAmount = percent ? number(maxAmount) : null;
        input.minSubtotal = number(minSubtotal);
        input.startsOn = day(startsOn);
        input.endsOn = day(endsOn);
        Long uses = number(maxUses);
        input.maxUses = uses == null ? null : uses.intValue();
        return input;
    }

    private static boolean isEmpty(String text) {
        return text.trim().isEmpty();
    }

    /** An empty field sets no limit, so it is fine. */
    private static boolean isInside(String text, long least, long most) {
        Long number = number(text);
        return number == null ? isEmpty(text) : number >= least && number <= most;
    }

    private static Long number(String text) {
        try {
            return Long.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }

    /** Turns dd/MM/yyyy into the server's yyyy-MM-dd; null when there is no such day. */
    @Nullable
    private static String day(String text) {
        if (!text.trim().matches("\\d{1,2}/\\d{1,2}/\\d{4}")) {
            return null;
        }
        SimpleDateFormat typed = new SimpleDateFormat("dd/MM/yyyy", Locale.ROOT);
        typed.setLenient(false);
        try {
            Date date = typed.parse(text.trim());
            return date == null ? null
                    : new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT).format(date);
        } catch (ParseException e) {
            return null;
        }
    }
}
