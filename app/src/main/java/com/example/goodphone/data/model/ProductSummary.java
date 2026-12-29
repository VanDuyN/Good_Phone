package com.example.goodphone.data.model;

/** Product fields shown in lists, carts and quotes. */
public class ProductSummary {
    public String id;
    public String name;
    public String brand;
    public long price;
    public int stock;
    public int sold;
    public double rating;
    /** Path below the server root, or null when the product has no image. */
    public String imageUrl;

    public boolean isInStock() {
        return stock > 0;
    }
}
