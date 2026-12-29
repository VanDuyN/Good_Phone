package com.example.goodphone.data.model;

/** Body of the route that makes a discount code. A field left null means no such limit. */
public class DiscountInput {
    public String code;
    public String kind;
    public Long value;
    public Long maxAmount;
    public Long minSubtotal;
    public String startsOn;
    public String endsOn;
    public Integer maxUses;
    public boolean oncePerCustomer;
}
