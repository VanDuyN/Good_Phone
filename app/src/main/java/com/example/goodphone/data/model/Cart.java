package com.example.goodphone.data.model;

import java.util.List;

/** The signed-in customer's cart, priced by the server. */
public class Cart {
    public List<CartLine> items;
    public int totalQuantity;
    public long subtotal;
}
