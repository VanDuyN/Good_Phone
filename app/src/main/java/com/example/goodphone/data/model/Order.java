package com.example.goodphone.data.model;

import java.util.List;

/**
 * An order. List routes leave out {@link #items}, {@link #shippingAddress} and {@link #note};
 * {@link #customer} and {@link #nextStatus} are only present on admin routes.
 */
public class Order {
    public static final String ACTION_CANCEL = "cancel";
    /** What a guest may do, who has the code and the phone number instead of an account. */
    public static final String ACTION_CANCEL_BY_LOOKUP = "cancel_by_lookup";
    public static final String ACTION_CONFIRM_RECEIVED = "confirm_received";
    public static final String ACTION_ADVANCE = "advance";
    public static final String ACTION_CHANGE_DELIVERY = "change_delivery";

    public String id;
    public String code;
    public boolean isGuest;
    public String status;
    public String cancelledBy;
    public String cancelReason;
    public String recipientName;
    public String phone;
    public Address shippingAddress;
    public String note;
    public List<OrderItem> items;
    public int itemCount;
    public long subtotal;
    /** The code that lowers the price, or null. */
    public String discountCode;
    public long discount;
    public long shippingFee;
    public long total;
    public Payment payment;
    public List<String> allowedActions;
    public String createdAt;
    public String confirmedAt;
    public String shippedAt;
    public String deliveredAt;
    public String completedAt;
    public String cancelledAt;

    public Customer customer;
    public String nextStatus;

    /** The server decides what may be done with an order; the app only shows it. */
    public boolean allows(String action) {
        return allowedActions != null && allowedActions.contains(action);
    }

    public static class Payment {
        public String method;
        public String status;
        public String reference;
    }

    public static class Customer {
        public String id;
        public String email;
        public String firstName;
        public String lastName;
    }
}
