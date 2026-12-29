package com.example.goodphone.data.model;

/** Body of the admin create and edit routes. A field left null is not sent. */
public class ProductInput {
    public String name;
    public String brand;
    public Long price;
    public Integer stock;
    public ProductSpecs specs;
}
