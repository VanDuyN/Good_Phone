package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.UiState;

public class OrderDetailViewModel extends ViewModel {
    /** Where the order comes from: the customer's list, the staff list or a guest lookup. */
    public interface Loader {
        void load(@NonNull ResultCallback<Order> callback);
    }

    private final Loader loader;
    private final MutableLiveData<UiState<Order>> order = new MutableLiveData<>();

    public OrderDetailViewModel(@NonNull Loader loader) {
        this.loader = loader;
        load();
    }

    public LiveData<UiState<Order>> order() {
        return order;
    }

    public void load() {
        order.setValue(UiState.loading());
        loader.load(new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                order.setValue(UiState.failed(error));
            }
        });
    }
}
