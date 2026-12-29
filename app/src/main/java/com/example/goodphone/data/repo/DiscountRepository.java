package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.DiscountInput;
import com.example.goodphone.data.model.DiscountLimits;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** The discount codes. The server refuses these routes to anyone but an admin. */
public class DiscountRepository {
    private static final int PAGE_SIZE = 20;

    private final ApiService api;

    @Inject
    public DiscountRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Newest first. */
    public void list(int page, @NonNull ResultCallback<Page<Discount>> callback) {
        ApiCall.enqueue(api.discounts(page, PAGE_SIZE), callback);
    }

    public void create(@NonNull DiscountInput input, @NonNull ResultCallback<Discount> callback) {
        ApiCall.enqueue(api.createDiscount(input), callback);
    }

    public void change(@NonNull String code, @NonNull DiscountLimits limits,
                       @NonNull ResultCallback<Discount> callback) {
        ApiCall.enqueue(api.changeDiscount(code, limits), callback);
    }

    public void setActive(@NonNull String code, boolean active,
                          @NonNull ResultCallback<Discount> callback) {
        ApiCall.enqueue(api.switchDiscount(code, new Requests.Active(active)), callback);
    }
}
