package com.example.goodphone.data.model;

/** One customer's chat as staff see it in the list. */
public class Chat {
    public User customer;
    public ChatMessage lastMessage;
    /** Messages of the customer that no one on the staff has seen. */
    public int unreadCount;

    /** Messages never change, so the last one stands for all of them. */
    public boolean hasSameContent(Chat other) {
        return lastMessage.id == other.lastMessage.id && unreadCount == other.unreadCount
                && customer.fullName().equals(other.customer.fullName());
    }
}
