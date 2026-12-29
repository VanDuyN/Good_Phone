package com.example.goodphone.domain;

import androidx.annotation.Nullable;

import java.util.regex.Pattern;

/**
 * Checks made before a form is sent, so the user gets an answer at the field and without a
 * request. The server applies the same rules and has the last word.
 */
public final class Validators {
    public static final int PASSWORD_MIN = 8;
    public static final int PASSWORD_MAX = 50;
    public static final int NAME_MAX = 30;
    public static final int RECIPIENT_MAX = 100;
    public static final int ADDRESS_MAX = 100;
    public static final int REASON_MIN = 10;
    public static final int REASON_MAX = 500;

    private static final Pattern EMAIL = Pattern.compile(
            "^(?=.{1,64}@)[A-Za-z0-9_+-]+(\\.[A-Za-z0-9_+-]+)*"
                    + "@[A-Za-z0-9][A-Za-z0-9-]*(\\.[A-Za-z0-9-]+)*(\\.[A-Za-z]{2,})$");
    private static final Pattern PHONE = Pattern.compile(
            "^(\\+?84|0)(1[2689]|3[2-9]|5[25689]|7[06789]|8[0-9]|9[0-9])(\\d{7})$");

    private Validators() {
    }

    public static boolean isEmail(@Nullable String text) {
        return text != null && EMAIL.matcher(text.trim()).matches();
    }

    /** A Vietnamese mobile number: 0, 84 or +84 and nine digits. */
    public static boolean isPhone(@Nullable String text) {
        return text != null && PHONE.matcher(text.trim()).matches();
    }

    /** The code from a password reset mail. */
    public static boolean isResetCode(String code) {
        return code != null && code.trim().matches("[0-9]{8}");
    }

    public static boolean isPassword(@Nullable String text) {
        return text != null && text.length() >= PASSWORD_MIN && text.length() <= PASSWORD_MAX;
    }

    public static boolean isName(@Nullable String text) {
        return hasLength(text, 1, NAME_MAX);
    }

    public static boolean isRecipient(@Nullable String text) {
        return hasLength(text, 1, RECIPIENT_MAX);
    }

    public static boolean isAddressPart(@Nullable String text) {
        return hasLength(text, 1, ADDRESS_MAX);
    }

    public static boolean isCancelReason(@Nullable String text) {
        return hasLength(text, REASON_MIN, REASON_MAX);
    }

    /** Length after trimming. */
    public static boolean hasLength(@Nullable String text, int min, int max) {
        int length = text == null ? 0 : text.trim().length();
        return length >= min && length <= max;
    }
}
