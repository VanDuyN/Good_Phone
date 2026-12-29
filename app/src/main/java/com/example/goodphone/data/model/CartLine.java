package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

/** One product in the cart or in a quote. */
public class CartLine {
    public ProductSummary product;
    public int quantity;
    public long lineTotal;
    /** False when the stock no longer covers the quantity. */
    public boolean available;

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull CartLine other) {
        return quantity == other.quantity && lineTotal == other.lineTotal
                && available == other.available
                && product.hasSameContent(other.product);
    }
}
