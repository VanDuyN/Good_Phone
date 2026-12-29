package com.example.goodphone.data.model;

import java.util.List;

/** Amounts for the payment screen. Always computed by the server. */
public class Quote {
    public List<CartLine> items;
    public long subtotal;
    public long shippingFee;
    public long total;

    public boolean isOrderable() {
        if (items == null || items.isEmpty()) {
            return false;
        }
        for (CartLine line : items) {
            if (!line.available) {
                return false;
            }
        }
        return true;
    }
}
