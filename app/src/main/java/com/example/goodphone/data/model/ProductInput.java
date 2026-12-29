package com.example.goodphone.data.model;

/** Body of the admin create and edit routes. A field left null is not sent. */
public class ProductInput {
    public String name;
    public String brand;
    public Long price;
    public Integer stock;
    /** On an edit: the stock the screen loaded, so that sales made since are not undone. */
    public Integer expectedStock;
    public ProductSpecs specs;
}
