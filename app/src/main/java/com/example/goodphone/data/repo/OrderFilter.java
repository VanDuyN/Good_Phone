package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.concurrent.TimeUnit;

/** Which orders a staff list holds, and in what order. The tab and the search come on top. */
public final class OrderFilter {
    public enum Sort {
        NEWEST("newest"),
        OLDEST("oldest"),
        HIGHEST_TOTAL("highest_total");

        final String value;

        Sort(String value) {
            this.value = value;
        }
    }

    public enum Buyer {
        ANYONE(null),
        WITH_ACCOUNT("registered"),
        GUEST("guest");

        final String value;

        Buyer(String value) {
            this.value = value;
        }
    }

    /** Days up to and including today. */
    public enum Period {
        ALL(0),
        TODAY(1),
        LAST_7_DAYS(7),
        LAST_30_DAYS(30);

        final int days;

        Period(int days) {
            this.days = days;
        }
    }

    /** The server counts days there, wherever the phone is. */
    private static final TimeZone SHOP_ZONE = TimeZone.getTimeZone("Asia/Ho_Chi_Minh");

    public final Sort sort;
    public final Period period;
    public final Buyer buyer;
    /** Set when the list is about one customer; the buyer then does not matter. */
    @Nullable
    public final String customerId;

    /** Set when the list holds only orders whose return is there; see {@link Order.Return}. */
    @Nullable
    public final String returnStatus;

    public OrderFilter(@Nullable String customerId) {
        this(Sort.NEWEST, Period.ALL, Buyer.ANYONE, customerId, null);
    }

    private OrderFilter(Sort sort, Period period, Buyer buyer, @Nullable String customerId,
                        @Nullable String returnStatus) {
        this.sort = sort;
        this.period = period;
        this.buyer = buyer;
        this.customerId = customerId;
        this.returnStatus = returnStatus;
    }

    public OrderFilter withSort(@NonNull Sort newSort) {
        return new OrderFilter(newSort, period, buyer, customerId, returnStatus);
    }

    public OrderFilter withPeriod(@NonNull Period newPeriod) {
        return new OrderFilter(sort, newPeriod, buyer, customerId, returnStatus);
    }

    public OrderFilter withBuyer(@NonNull Buyer newBuyer) {
        return new OrderFilter(sort, period, newBuyer, customerId, returnStatus);
    }

    public OrderFilter withReturn(@Nullable String status) {
        return new OrderFilter(sort, period, buyer, customerId, status);
    }

    void addTo(@NonNull Map<String, String> parameters, long now) {
        parameters.put("sort", sort.value);
        String customer = customerId == null ? buyer.value : customerId;
        if (customer != null) {
            parameters.put("customer", customer);
        }
        if (returnStatus != null) {
            parameters.put("returnStatus", returnStatus);
        }
        if (period != Period.ALL) {
            parameters.put("from", firstDay(now));
        }
    }

    private String firstDay(long now) {
        SimpleDateFormat day = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
        day.setTimeZone(SHOP_ZONE);
        return day.format(new Date(now - TimeUnit.DAYS.toMillis(period.days - 1L)));
    }
}
