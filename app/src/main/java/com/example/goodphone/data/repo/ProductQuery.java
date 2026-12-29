package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;

/** Filters of the product list. */
public final class ProductQuery {
    /** Section key of the home screen that means "no brand filter". */
    public static final String ALL = "all";

    public enum Sort {
        NEWEST("newest"),
        BEST_SELLING("best_selling"),
        PRICE_ASC("price_asc"),
        PRICE_DESC("price_desc"),
        NAME("name");

        final String value;

        Sort(String value) {
            this.value = value;
        }
    }

    private static final int PAGE_SIZE = 20;

    public final String text;
    public final String brand;
    public final Sort sort;

    public ProductQuery(@Nullable String text, @Nullable String brand, @NonNull Sort sort) {
        this.text = text == null ? "" : text.trim();
        this.brand = brand == null || ALL.equals(brand) ? "" : brand;
        this.sort = sort;
    }

    public ProductQuery withText(@Nullable String newText) {
        return new ProductQuery(newText, brand, sort);
    }

    public ProductQuery withSort(@NonNull Sort newSort) {
        return new ProductQuery(text, brand, newSort);
    }

    Map<String, String> toParameters(int page) {
        Map<String, String> parameters = new HashMap<>();
        if (!text.isEmpty()) {
            parameters.put("q", text);
        }
        if (!brand.isEmpty()) {
            parameters.put("brand", brand);
        }
        parameters.put("sort", sort.value);
        parameters.put("page", String.valueOf(page));
        parameters.put("limit", String.valueOf(PAGE_SIZE));
        return parameters;
    }
}
