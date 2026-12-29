package com.example.goodphone.data.model;

import java.util.List;
import java.util.Map;

/** Sales figures for staff. Amounts are in dong and count completed orders only. */
public class Stats {
    /** Number of orders under each status name. */
    public Map<String, Integer> ordersByStatus;
    public long revenueToday;
    public long revenueMonth;
    /** Seven days, oldest first, today last. */
    public List<Day> salesByDay;
    /** The products with the fewest left; {@link #lowStockTotal} counts them all. */
    public List<ProductSummary> lowStock;
    public int lowStockTotal;
    public Returns openReturns;

    /** Returns that wait for the shop. */
    public static class Returns {
        /** For an answer. */
        public int requested;
        /** For the phones and the refund. */
        public int accepted;
    }

    public static class Day {
        /** yyyy-MM-dd, a day in Vietnam. */
        public String day;
        public int orders;
        public long revenue;
    }
}
