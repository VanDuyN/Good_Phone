package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.ProductIds;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;

/** The products a customer marked with a heart. Kept on the server, so they follow the account. */
public class FavouriteRepository {
    private static final int PAGE_SIZE = 20;

    private final ApiService api;

    @Inject
    public FavouriteRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Last added first. */
    public void list(int page, @NonNull ResultCallback<Page<ProductSummary>> callback) {
        ApiCall.enqueue(api.favourites(page, PAGE_SIZE), callback);
    }

    public void ids(@NonNull ResultCallback<Set<String>> callback) {
        ApiCall.enqueue(api.favouriteIds(), new ResultCallback<ProductIds>() {
            @Override
            public void onSuccess(ProductIds result) {
                callback.onSuccess(new HashSet<>(result.productIds));
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
    }

    public void set(String productId, boolean favourite, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(favourite
                ? api.addFavourite(productId) : api.removeFavourite(productId), callback);
    }
}
