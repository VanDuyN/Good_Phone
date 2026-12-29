package com.example.goodphone.data.model;

import java.util.List;

/** What was sold between two days. Orders whose money was given back do not count. */
public class SalesReport {
    public String from;
    public String to;
    public int orders;
    public long revenue;
    /** Oldest first, with the days that sold nothing. */
    public List<Stats.Day> days;
    /** Best first. */
    public List<Product> topProducts;

    public static class Product {
        public String productId;
        /** The name of today, not the one at the time of the sale. */
        public String name;
        public int quantity;
        /** Before discount codes and without shipping, so it does not add up to the revenue. */
        public long amount;
    }
}
