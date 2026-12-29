package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.order.OrderListViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Every customer's orders, with a search. */
@HiltViewModel
public class AdminOrdersViewModel extends OrderListViewModel {
    private final AdminOrderRepository orders;

    @Inject
    public AdminOrdersViewModel(@NonNull AdminOrderRepository orders) {
        this.orders = orders;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Order>> callback) {
        orders.list(group(), text(), page, callback);
    }

    @Override
    protected void cancel(@NonNull String id, @NonNull String reason,
                          @NonNull ResultCallback<Order> callback) {
        orders.cancel(id, reason, callback);
    }

    @Override
    protected void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback) {
        orders.advance(order, callback);
    }
}
