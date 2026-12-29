package com.example.goodphone.data.model;

/** One product in the cart or in a quote. */
public class CartLine {
    public ProductSummary product;
    public int quantity;
    public long lineTotal;
    /** False when the stock no longer covers the quantity. */
    public boolean available;
}
