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
    public static final int MODEL_MAX = 100;
    public static final int VERSION_MAX = 60;
    public static final int SPEC_MAX = 300;

    public enum Problem { NONE, NAME, BRAND, MODEL, VERSION, PRICE, ORIGINAL_PRICE, STOCK }

    private final String name;
    private final String brand;
    private final Long price;
    private final String originalPrice;
    private final Long stock;
    private String model = "";
    private String version = "";

    public ProductForm(@NonNull String name, @NonNull String brand, @NonNull String price,
                       @NonNull String originalPrice, @NonNull String stock) {
        this.name = name.trim();
        this.brand = brand.trim();
        this.price = number(price);
        this.originalPrice = originalPrice.trim();
        this.stock = number(stock);
    }

    /** Makes the product one version of a phone. Both are given, or both are empty. */
    @NonNull
    public ProductForm versionOf(@NonNull String model, @NonNull String version) {
        this.model = model.trim();
        this.version = version.trim();
        return this;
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
        if (!Validators.hasLength(model, version.isEmpty() ? 0 : 1, MODEL_MAX)) {
            return Problem.MODEL;
        }
        if (!Validators.hasLength(version, model.isEmpty() ? 0 : 1, VERSION_MAX)) {
            return Problem.VERSION;
        }
        if (price == null || price < 1 || price > PRICE_MAX) {
            return Problem.PRICE;
        }
        if (!originalPrice.isEmpty() && !isBeforeSale(number(originalPrice))) {
            return Problem.ORIGINAL_PRICE;
        }
        return stock == null || stock < 0 || stock > STOCK_MAX ? Problem.STOCK : Problem.NONE;
    }

    private boolean isBeforeSale(Long before) {
        return before != null && before > price && before <= PRICE_MAX;
    }

    /** Only valid after {@link #check()} found no problem. */
    @NonNull
    public ProductInput toInput(@NonNull ProductSpecs specs) {
        ProductInput input = new ProductInput();
        input.name = name;
        input.brand = brand;
        input.model = model.isEmpty() ? null : model;
        input.versionName = version.isEmpty() ? null : version;
        input.price = price;
        input.originalPrice = number(originalPrice);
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
