package com.example.goodphone.domain;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** Shows the server's UTC times in the phone's time zone. Works on every supported API level. */
public final class Timestamps {
    private static final String WIRE = "yyyy-MM-dd'T'HH:mm:ss.SSS'Z'";
    private static final String DISPLAY = "dd/MM/yyyy HH:mm";

    private Timestamps() {
    }

    /** Returns an empty string for a time that is missing or unreadable. */
    @NonNull
    public static String format(@Nullable String iso, @NonNull TimeZone zone) {
        if (iso == null) {
            return "";
        }
        SimpleDateFormat wire = new SimpleDateFormat(WIRE, Locale.ROOT);
        wire.setTimeZone(TimeZone.getTimeZone("UTC"));
        wire.setLenient(false);
        try {
            Date date = wire.parse(iso);
            SimpleDateFormat display = new SimpleDateFormat(DISPLAY, Locale.ROOT);
            display.setTimeZone(zone);
            return date == null ? "" : display.format(date);
        } catch (ParseException e) {
            return "";
        }
    }

    /** Turns yyyy-MM-dd into dd/MM/yyyy; anything else comes back unchanged. */
    @NonNull
    public static String day(@NonNull String day) {
        String shortDay = shortDay(day);
        return shortDay.equals(day) ? day : shortDay + "/" + day.substring(0, 4);
    }

    /** Turns yyyy-MM-dd into dd/MM; anything else comes back unchanged. */
    @NonNull
    public static String shortDay(@NonNull String day) {
        return day.matches("\\d{4}-\\d{2}-\\d{2}")
                ? day.substring(8) + "/" + day.substring(5, 7) : day;
    }

    /** Turns yyyy-MM-dd into MM/yyyy; anything else comes back unchanged. */
    @NonNull
    public static String month(@NonNull String day) {
        String full = day(day);
        return full.equals(day) ? day : full.substring(3);
    }

    @NonNull
    public static String format(@Nullable String iso) {
        return format(iso, TimeZone.getDefault());
    }
}
