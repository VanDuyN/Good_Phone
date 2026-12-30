package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.result.ResultCallback;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;

/** The customer accounts. The server refuses these routes to anyone but an admin. */
public class CustomerRepository {
    private static final int PAGE_SIZE = 20;

    private final ApiService api;

    @Inject
    public CustomerRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Newest first, unless those who spent the most should lead. */
    public void list(@NonNull String text, boolean topSpendingFirst,
                     boolean blockedOnly, int page,
                     @NonNull ResultCallback<Page<Customer>> callback) {
        Map<String, String> parameters = new HashMap<>();
        parameters.put("sort", topSpendingFirst ? "top_spending" : "newest");
        parameters.put("page", String.valueOf(page));
        parameters.put("limit", String.valueOf(PAGE_SIZE));
        if (blockedOnly) {
            parameters.put("isBlocked", "true");
        }
        if (!text.isEmpty()) {
            parameters.put("q", text);
        }
        ApiCall.enqueue(api.customers(parameters), callback);
    }

    public void get(@NonNull String id, @NonNull ResultCallback<Customer> callback) {
        ApiCall.enqueue(api.customer(id), callback);
    }

    /** Closes the account and signs it out everywhere, or opens it again. */
    public void setBlocked(@NonNull String id, boolean blocked,
                           @NonNull ResultCallback<Customer> callback) {
        ApiCall.enqueue(blocked ? api.blockCustomer(id) : api.unblockCustomer(id), callback);
    }
}
