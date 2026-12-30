package com.example.goodphone.data.model;

/** One message between a customer and the shop. Ids only grow, so they also give the order. */
public class ChatMessage {
    public static final String SENDER_STAFF = "staff";

    public int id;
    /** Whose chat it belongs to, whoever wrote it. */
    public String customerId;
    public String sender;
    public String text;
    public String createdAt;

    public boolean isFromStaff() {
        return SENDER_STAFF.equals(sender);
    }
}
