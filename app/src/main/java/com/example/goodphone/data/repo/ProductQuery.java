package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Filters of the product list. */
public final class ProductQuery {
    /** Section key of the home screen that means "no brand filter". */
    public static final String ALL = "all";
    /** Every brand that has no section of its own on the home screen. */
    public static final String OTHER_BRANDS = "other";

    public enum Sort {
        NEWEST("newest"),
        BEST_SELLING("best_selling"),
        PRICE_ASC("price_asc"),
        PRICE_DESC("price_desc"),
        TOP_RATED("top_rated"),
        NAME("name"),
        /** The emptiest shelf first; for the shop's own staff. */
        STOCK_ASC("stock_asc");

        final String value;

        Sort(String value) {
            this.value = value;
        }
    }

    /** Price bands a customer can pick from, in dong and with both ends included. */
    public enum Price {
        ANY(0, 0),
        UNDER_5_MILLION(0, 4_999_999),
        FROM_5_TO_10_MILLION(5_000_000, 9_999_999),
        FROM_10_TO_20_MILLION(10_000_000, 19_999_999),
        FROM_20_MILLION(20_000_000, 0);

        /** 0 leaves that end open. */
        final long min;
        final long max;

        Price(long min, long max) {
            this.min = min;
            this.max = max;
        }
    }

    private static final int PAGE_SIZE = 20;

    public final String text;
    public final String brand;
    public final Sort sort;
    public final Price price;
    public final boolean inStockOnly;
    public final boolean onSaleOnly;
    /** Only staff can ask for these; see {@link ProductRepository#listAll}. */
    public final boolean hiddenOnly;

    public ProductQuery(@Nullable String text, @Nullable String brand, @NonNull Sort sort) {
        this(text, brand, sort, Price.ANY, false, false, false);
    }

    private ProductQuery(String text, String brand, Sort sort, Price price, boolean inStockOnly,
                         boolean onSaleOnly, boolean hiddenOnly) {
        this.text = text == null ? "" : text.trim();
        this.brand = brand == null || ALL.equals(brand) ? "" : brand;
        this.sort = sort;
        this.price = price;
        this.inStockOnly = inStockOnly;
        this.onSaleOnly = onSaleOnly;
        this.hiddenOnly = hiddenOnly;
    }

    public ProductQuery withText(@Nullable String newText) {
        return new ProductQuery(newText, brand, sort, price, inStockOnly, onSaleOnly, hiddenOnly);
    }

    /** An empty brand stands for all of them. */
    public ProductQuery withBrand(@Nullable String newBrand) {
        return new ProductQuery(text, newBrand, sort, price, inStockOnly, onSaleOnly, hiddenOnly);
    }

    public ProductQuery withSort(@NonNull Sort newSort) {
        return new ProductQuery(text, brand, newSort, price, inStockOnly, onSaleOnly, hiddenOnly);
    }

    public ProductQuery withPrice(@NonNull Price newPrice) {
        return new ProductQuery(text, brand, sort, newPrice, inStockOnly, onSaleOnly, hiddenOnly);
    }

    public ProductQuery withInStockOnly(boolean only) {
        return new ProductQuery(text, brand, sort, price, only, onSaleOnly, hiddenOnly);
    }

    public ProductQuery withOnSaleOnly(boolean only) {
        return new ProductQuery(text, brand, sort, price, inStockOnly, only, hiddenOnly);
    }

    public ProductQuery withHiddenOnly(boolean only) {
        return new ProductQuery(text, brand, sort, price, inStockOnly, onSaleOnly, only);
    }

    /** Keeps the text and the order, and goes back to the brand the list was opened with. */
    @NonNull
    public ProductQuery withoutFilters(@Nullable String openedWith) {
        return withBrand(openedWith).withPrice(Price.ANY).withInStockOnly(false)
                .withOnSaleOnly(false).withHiddenOnly(false);
    }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof ProductQuery)) {
            return false;
        }
        ProductQuery that = (ProductQuery) other;
        return text.equals(that.text) && brand.equals(that.brand) && sort == that.sort
                && price == that.price && inStockOnly == that.inStockOnly
                && onSaleOnly == that.onSaleOnly && hiddenOnly == that.hiddenOnly;
    }

    @Override
    public int hashCode() {
        return Objects.hash(text, brand, sort, price, inStockOnly, onSaleOnly, hiddenOnly);
    }

    Map<String, String> toParameters(int page) {
        Map<String, String> parameters = new HashMap<>();
        if (!text.isEmpty()) {
            parameters.put("q", text);
        }
        if (!brand.isEmpty()) {
            parameters.put("brand", brand);
        }
        if (inStockOnly) {
            parameters.put("inStock", "true");
        }
        if (onSaleOnly) {
            parameters.put("onSale", "true");
        }
        if (hiddenOnly) {
            parameters.put("isHidden", "true");
        }
        if (price.min > 0) {
            parameters.put("minPrice", String.valueOf(price.min));
        }
        if (price.max > 0) {
            parameters.put("maxPrice", String.valueOf(price.max));
        }
        parameters.put("sort", sort.value);
        parameters.put("page", String.valueOf(page));
        parameters.put("limit", String.valueOf(PAGE_SIZE));
        return parameters;
    }
}
