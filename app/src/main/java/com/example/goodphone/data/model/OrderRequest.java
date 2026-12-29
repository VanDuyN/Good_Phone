package com.example.goodphone.data.model;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Body of {@code POST /orders} and, with only the first three fields set, of
 * {@code POST /orders/quote}. Exactly one of {@link #items} and {@link #cartProductIds} is set.
 */
public class OrderRequest {
    public List<Item> items;
    public List<String> cartProductIds;
    public String discountCode;
    public String recipientName;
    public String phone;
    public Address shippingAddress;
    public String note;
    public String paymentMethod;
    public Boolean saveAddress;
    /** Total the customer saw. The server refuses the order when it computes another one. */
    public Long expectedTotal;

    public static OrderRequest buyNow(String productId, int quantity) {
        OrderRequest request = new OrderRequest();
        request.items = Collections.singletonList(new Item(productId, quantity));
        return request;
    }

    public static OrderRequest fromCart(List<String> productIds) {
        OrderRequest request = new OrderRequest();
        request.cartProductIds = new ArrayList<>(productIds);
        return request;
    }

    /** Same selection of products and the discount code, without the customer's details. */
    public OrderRequest selectionOnly() {
        OrderRequest request = new OrderRequest();
        request.items = items;
        request.cartProductIds = cartProductIds;
        request.discountCode = discountCode;
        return request;
    }

    public static class Item {
        public final String productId;
        public final int quantity;

        public Item(String productId, int quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }
}
