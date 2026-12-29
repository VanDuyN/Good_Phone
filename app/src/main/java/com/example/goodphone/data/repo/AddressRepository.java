package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** Delivery address. The app's screens work with one address: the account's default. */
public class AddressRepository {
    private final ApiService api;

    @Inject
    public AddressRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Succeeds with null when the account has no address yet. */
    public void getDefault(@NonNull ResultCallback<Address> callback) {
        ApiCall.enqueue(api.addresses(), new ResultCallback<ItemList<Address>>() {
            @Override
            public void onSuccess(ItemList<Address> result) {
                callback.onSuccess(defaultOf(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
    }

    /** Edits the default address, or creates the first one when {@code id} is null. */
    public void saveDefault(@Nullable String id, @NonNull Address address,
                            @NonNull ResultCallback<Address> callback) {
        if (id == null) {
            ApiCall.enqueue(api.createAddress(address), callback);
        } else {
            ApiCall.enqueue(api.updateAddress(id, address), callback);
        }
    }

    @Nullable
    private static Address defaultOf(ItemList<Address> list) {
        if (list.items == null || list.items.isEmpty()) {
            return null;
        }
        for (Address address : list.items) {
            if (Boolean.TRUE.equals(address.isDefault)) {
                return address;
            }
        }
        return list.items.get(0);
    }
}
