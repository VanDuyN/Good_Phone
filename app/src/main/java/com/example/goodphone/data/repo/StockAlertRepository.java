package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.ProductIds;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** Sold-out products a customer wants to hear about. The server sends the mail. */
public class StockAlertRepository {
    private final ApiService api;

    @Inject
    public StockAlertRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void isWaiting(@NonNull String productId, @NonNull ResultCallback<Boolean> callback) {
        ApiCall.enqueue(api.stockAlerts(), new ResultCallback<ProductIds>() {
            @Override
            public void onSuccess(ProductIds result) {
                callback.onSuccess(result.productIds.contains(productId));
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
    }

    public void set(@NonNull String productId, boolean waiting,
                    @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(waiting
                ? api.addStockAlert(productId) : api.removeStockAlert(productId), callback);
    }
}
