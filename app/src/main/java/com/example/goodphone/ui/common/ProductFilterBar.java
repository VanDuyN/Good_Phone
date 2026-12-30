package com.example.goodphone.ui.common;

import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.LiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Brand;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductQuery.Price;
import com.example.goodphone.data.repo.ProductQuery.Sort;
import com.example.goodphone.databinding.ViewProductFiltersBinding;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/** The rows above a product list: how it is sorted, and which products show. */
public final class ProductFilterBar {
    /** Holds what the list shows. The bar reads it each time, as a search changes it too. */
    public interface Filtered {
        @NonNull
        ProductQuery query();

        void filter(@NonNull ProductQuery query);

        /** Loads the brands to choose from; they arrive in {@link #brands}. */
        void askBrands();

        @NonNull
        LiveData<Event<List<Brand>>> brands();
    }

    private final ViewProductFiltersBinding views;
    private final Filtered list;

    private ProductFilterBar(ViewProductFiltersBinding views, Filtered list) {
        this.views = views;
        this.list = list;
    }

    @NonNull
    public static ProductFilterBar bind(@NonNull LifecycleOwner owner, @NonNull ViewProductFiltersBinding views,
                            @NonNull Filtered list, @NonNull Sort... sorts) {
        ProductFilterBar bar = new ProductFilterBar(views, list);
        bar.showChosen();
        views.btnSort.setOnClickListener(view -> bar.choose(R.string.sort_title,
                Arrays.asList(sorts), list.query().sort, ProductFilterBar::label,
                sort -> list.query().withSort(sort)));
        views.btnPrice.setOnClickListener(view -> bar.choose(R.string.price_filter_title,
                Arrays.asList(Price.values()), list.query().price, ProductFilterBar::label,
                price -> list.query().withPrice(price)));
        views.btnBrand.setOnClickListener(view -> list.askBrands());
        list.brands().observe(owner, event -> {
            List<Brand> brands = event.take();
            if (brands != null) {
                bar.chooseBrand(brands);
            }
        });
        // Not saved with the views: the query in the ViewModel is what the list shows.
        views.cbInStock.setSaveEnabled(false);
        views.cbOnSale.setSaveEnabled(false);
        views.cbInStock.setChecked(list.query().inStockOnly);
        views.cbOnSale.setChecked(list.query().onSaleOnly);
        views.cbInStock.setOnCheckedChangeListener(
                (button, checked) -> list.filter(list.query().withInStockOnly(checked)));
        views.cbOnSale.setOnCheckedChangeListener(
                (button, checked) -> list.filter(list.query().withOnSaleOnly(checked)));
        return bar;
    }

    /** Shows another query. The list loads once: the boxes then ask for what it already has. */
    public void apply(@NonNull ProductQuery query) {
        list.filter(query);
        views.cbInStock.setChecked(query.inStockOnly);
        views.cbOnSale.setChecked(query.onSaleOnly);
        showChosen();
    }

    /** Adds the row for staff, who also see products that are not on sale for now. */
    public static void bindHidden(@NonNull ViewProductFiltersBinding views,
                                  @NonNull Filtered list) {
        views.cbHidden.setVisibility(View.VISIBLE);
        views.cbHidden.setSaveEnabled(false);
        views.cbHidden.setChecked(list.query().hiddenOnly);
        views.cbHidden.setOnCheckedChangeListener(
                (button, checked) -> list.filter(list.query().withHiddenOnly(checked)));
    }

    private <T> void choose(@StringRes int title, List<T> choices, T chosen,
                            Function<T, Integer> label, Function<T, ProductQuery> pick) {
        Choices.ask(views.getRoot().getContext(), title, choices, chosen, label, choice -> {
            list.filter(pick.apply(choice));
            showChosen();
        });
    }

    private void chooseBrand(List<Brand> brands) {
        Context context = views.getRoot().getContext();
        List<String> names = new ArrayList<>();
        names.add("");
        for (Brand brand : brands) {
            names.add(brand.name);
        }
        Choices.askNamed(context, R.string.brand_filter_title, names, list.query().brand,
                name -> brandLabel(context, name), name -> {
                    list.filter(list.query().withBrand(name));
                    showChosen();
                });
    }

    private void showChosen() {
        Context context = views.getRoot().getContext();
        views.btnBrand.setText(context.getString(R.string.brand_filter,
                brandLabel(context, list.query().brand)));
        views.btnSort.setText(context.getString(R.string.sort_by,
                context.getString(label(list.query().sort))));
        views.btnPrice.setText(context.getString(R.string.price_filter,
                context.getString(label(list.query().price))));
    }

    private static String brandLabel(Context context, String brand) {
        if (brand.isEmpty()) {
            return context.getString(R.string.brand_any);
        }
        return ProductQuery.OTHER_BRANDS.equals(brand)
                ? context.getString(R.string.home_other) : brand;
    }

    @StringRes
    private static int label(Sort sort) {
        switch (sort) {
            case BEST_SELLING:
                return R.string.sort_best_selling;
            case PRICE_ASC:
                return R.string.sort_price_asc;
            case PRICE_DESC:
                return R.string.sort_price_desc;
            case TOP_RATED:
                return R.string.sort_top_rated;
            case NAME:
                return R.string.sort_name;
            case STOCK_ASC:
                return R.string.sort_stock_asc;
            default:
                return R.string.sort_newest;
        }
    }

    @StringRes
    private static int label(Price price) {
        switch (price) {
            case UNDER_5_MILLION:
                return R.string.price_under_5;
            case FROM_5_TO_10_MILLION:
                return R.string.price_5_to_10;
            case FROM_10_TO_20_MILLION:
                return R.string.price_10_to_20;
            case FROM_20_MILLION:
                return R.string.price_from_20;
            default:
                return R.string.price_any;
        }
    }
}
