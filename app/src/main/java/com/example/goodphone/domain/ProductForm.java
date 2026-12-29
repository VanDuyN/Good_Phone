package com.example.goodphone.domain;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSpecs;

/** Checks what staff typed about a product before it is sent. */
public final class ProductForm {
    public static final int NAME_MAX = 150;
    public static final int BRAND_MAX = 50;
    public static final long PRICE_MAX = 1_000_000_000L;
    public static final int STOCK_MAX = 100_000;
    public static final int SPEC_MAX = 300;

    public enum Problem { NONE, NAME, BRAND, PRICE, STOCK }

    private final String name;
    private final String brand;
    private final Long price;
    private final Long stock;

    public ProductForm(@NonNull String name, @NonNull String brand, @NonNull String price,
                       @NonNull String stock) {
        this.name = name.trim();
        this.brand = brand.trim();
        this.price = number(price);
        this.stock = number(stock);
    }

    /** The first field to correct, from the top of the screen down. */
    @NonNull
    public Problem check() {
        if (!Validators.hasLength(name, 1, NAME_MAX)) {
            return Problem.NAME;
        }
        if (!Validators.hasLength(brand, 1, BRAND_MAX)) {
            return Problem.BRAND;
        }
        if (price == null || price < 1 || price > PRICE_MAX) {
            return Problem.PRICE;
        }
        return stock == null || stock < 0 || stock > STOCK_MAX ? Problem.STOCK : Problem.NONE;
    }

    /** Only valid after {@link #check()} found no problem. */
    @NonNull
    public ProductInput toInput(@NonNull ProductSpecs specs) {
        ProductInput input = new ProductInput();
        input.name = name;
        input.brand = brand;
        input.price = price;
        input.stock = stock.intValue();
        input.specs = specs;
        return input;
    }

    private static Long number(String text) {
        try {
            return Long.valueOf(text.trim());
        } catch (NumberFormatException e) {
            return null;
        }
    }
}
