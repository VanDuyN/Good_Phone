package com.example.goodphone.ui.product;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Products filtered by brand and text. Also used by the admin product screen. */
@HiltViewModel
public class ProductListViewModel extends PagedViewModel<ProductSummary> {
    public static final String ARG_BRAND = "brand";
    public static final String ARG_SEARCH = "search";

    protected final ProductRepository products;
    private ProductQuery query;

    @Inject
    public ProductListViewModel(@NonNull ProductRepository products,
                                @NonNull SavedStateHandle args) {
        this(products, new ProductQuery(args.get(ARG_SEARCH), args.get(ARG_BRAND),
                ProductQuery.Sort.NEWEST));
    }

    protected ProductListViewModel(@NonNull ProductRepository products, @NonNull ProductQuery query) {
        this.products = products;
        this.query = query;
        reload();
    }

    public ProductQuery query() {
        return query;
    }

    public void search(@Nullable String text) {
        apply(query.withText(text));
    }

    public void sort(@NonNull ProductQuery.Sort sort) {
        apply(query.withSort(sort));
    }

    public void showInStockOnly(boolean only) {
        apply(query.withInStockOnly(only));
    }

    private void apply(ProductQuery changed) {
        if (!changed.equals(query)) {
            query = changed;
            reload();
        }
    }

    @NonNull
    @Override
    protected String keyOf(@NonNull ProductSummary product) {
        return product.id;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<ProductSummary>> callback) {
        products.list(query, page, callback);
    }
}
