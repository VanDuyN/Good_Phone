package com.example.goodphone.domain;

import androidx.annotation.NonNull;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.TimeZone;

/** A stretch of days that a sales report covers. The server counts days in Vietnam. */
public enum SalesPeriod {
    THIS_MONTH,
    LAST_MONTH,
    LAST_90_DAYS,
    THIS_YEAR,
    LAST_YEAR;

    private static final TimeZone SHOP_ZONE = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    /** The first day, as yyyy-MM-dd. */
    @NonNull
    public String from(long now) {
        Calendar day = calendar(now);
        switch (this) {
            case THIS_MONTH:
                day.set(Calendar.DAY_OF_MONTH, 1);
                break;
            case LAST_MONTH:
                day.set(Calendar.DAY_OF_MONTH, 1);
                day.add(Calendar.MONTH, -1);
                break;
            case LAST_90_DAYS:
                day.add(Calendar.DAY_OF_MONTH, -89);
                break;
            case THIS_YEAR:
                day.set(Calendar.DAY_OF_YEAR, 1);
                break;
            case LAST_YEAR:
                day.set(Calendar.DAY_OF_YEAR, 1);
                day.add(Calendar.YEAR, -1);
                break;
        }
        return text(day);
    }

    /** The last day, as yyyy-MM-dd; today when the period is still running. */
    @NonNull
    public String to(long now) {
        Calendar day = calendar(now);
        if (this == LAST_MONTH) {
            day.set(Calendar.DAY_OF_MONTH, 1);
            day.add(Calendar.DAY_OF_MONTH, -1);
        } else if (this == LAST_YEAR) {
            day.set(Calendar.DAY_OF_YEAR, 1);
            day.add(Calendar.DAY_OF_MONTH, -1);
        }
        return text(day);
    }

    /** True when a line per day would be too many to read. */
    public boolean isLong() {
        return this == LAST_90_DAYS || this == THIS_YEAR || this == LAST_YEAR;
    }

    private static Calendar calendar(long now) {
        Calendar day = Calendar.getInstance(SHOP_ZONE, Locale.ROOT);
        day.setTimeInMillis(now);
        return day;
    }

    private static String text(Calendar day) {
        SimpleDateFormat format = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        format.setTimeZone(SHOP_ZONE);
        return format.format(new Date(day.getTimeInMillis()));
    }
}
