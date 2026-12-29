package com.example.goodphone.data.model;

import androidx.annotation.NonNull;

import java.util.Objects;

/** Product fields shown in lists, carts and quotes. */
public class ProductSummary {
    public String id;
    public String name;
    public String brand;
    public long price;
    /** The price before a sale, or null when there is no sale. */
    public Long originalPrice;
    public int stock;
    public int sold;
    public double rating;
    /** How many reviews the rating comes from. */
    public int ratingCount;
    /** Path below the server root, or null when the product has no image. */
    public String imageUrl;

    /** True while the shop keeps it from customers. Only the staff routes send it. */
    public boolean isHidden;

    public boolean isInStock() {
        return stock > 0;
    }

    /** True when a list showing the other one would look the same. */
    public boolean hasSameContent(@NonNull ProductSummary other) {
        return isHidden == other.isHidden && price == other.price && stock == other.stock && sold == other.sold
                && rating == other.rating
                && Objects.equals(originalPrice, other.originalPrice)
                && Objects.equals(name, other.name)
                && Objects.equals(imageUrl, other.imageUrl);
    }
}
