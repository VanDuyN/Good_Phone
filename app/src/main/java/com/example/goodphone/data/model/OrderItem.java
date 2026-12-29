package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** Copy of a product as it was when the order was placed. */
public class OrderItem {
    public String productId;
    public String name;
    public String imageUrl;
    public long unitPrice;
    public int quantity;
    public long lineTotal;

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull OrderItem other) {
        return quantity == other.quantity && unitPrice == other.unitPrice
                && Objects.equals(name, other.name)
                && Objects.equals(imageUrl, other.imageUrl);
    }
}
