package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiCallback;
import com.example.goodphone.data.api.ApiError;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.ui.product.ProductListViewModel;

public class AdminProductsViewModel extends ProductListViewModel {
    public AdminProductsViewModel(@NonNull ProductRepository products) {
        super(products, new ProductQuery(null, null, ProductQuery.Sort.NEWEST));
    }

    public void delete(@NonNull ProductSummary product) {
        if (!begin()) {
            return;
        }
        products.delete(product.id, new ApiCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                show(R.string.product_deleted);
                refresh();
            }

            @Override
            public void onError(@NonNull ApiError error) {
                fail(error);
                if (error.is(ApiError.NOT_FOUND)) {
                    refresh();
                }
            }
        });
    }
}
