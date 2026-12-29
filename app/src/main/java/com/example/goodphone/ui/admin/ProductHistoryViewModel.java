package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class ProductHistoryViewModel extends PagedViewModel<ProductEvent> {
    public static final String ARG_ID = "product_id";

    private final ProductRepository products;
    private final String productId;

    @Inject
    public ProductHistoryViewModel(@NonNull ProductRepository products,
                                   @NonNull SavedStateHandle args) {
        this.products = products;
        productId = args.get(ARG_ID);
        reload();
    }

    /** An event has no id; the moment it happened tells it apart. */
    @NonNull
    @Override
    protected String keyOf(@NonNull ProductEvent event) {
        return event.at + event.action;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<ProductEvent>> callback) {
        products.history(productId, page, callback);
    }
}
