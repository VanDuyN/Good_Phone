package com.example.goodphone.data.model;

/** The signed-in customer's side of a product's reviews. */
public class MyReview {
    /** True once an order with the product was completed. */
    public boolean canReview;
    /** Null when the customer has not written one. */
    public Review review;
}
