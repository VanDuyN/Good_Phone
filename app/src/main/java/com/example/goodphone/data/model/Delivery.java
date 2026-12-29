package com.example.goodphone.data.model;

/** Where an order goes: what may still be corrected after it was placed. */
public class Delivery {
    public String recipientName;
    public String phone;
    public Address shippingAddress;
    /** Empty clears the note. */
    public String note;
}
