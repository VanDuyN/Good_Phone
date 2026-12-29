package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.product.ProductListViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class AdminProductsViewModel extends ProductListViewModel {
    @Inject
    public AdminProductsViewModel(@NonNull ProductRepository products) {
        super(products, new ProductQuery(null, null, ProductQuery.Sort.NEWEST));
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<ProductSummary>> callback) {
        products.listAll(query(), page, callback);
    }

    public void delete(@NonNull ProductSummary product) {
        if (!begin()) {
            return;
        }
        products.delete(product.id, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                show(R.string.product_deleted);
                refresh();
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
                if (error.is(AppError.NOT_FOUND)) {
                    refresh();
                }
            }
        });
    }
}
