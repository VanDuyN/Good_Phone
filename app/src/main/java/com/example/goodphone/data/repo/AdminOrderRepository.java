package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.ResultCallback;

import java.util.Map;

import javax.inject.Inject;

/** Orders of all customers and guests. The server refuses these routes to anyone but an admin. */
public class AdminOrderRepository {
    private final ApiService api;

    @Inject
    public AdminOrderRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Everybody's orders, or those of one customer. */
    public void list(@NonNull OrderGroup group, @Nullable String text,
                     @Nullable String customerId, int page,
                     @NonNull ResultCallback<Page<Order>> callback) {
        Map<String, String> parameters = OrderRepository.parameters(group, page);
        if (text != null && !text.trim().isEmpty()) {
            parameters.put("q", text.trim());
        }
        if (customerId != null) {
            parameters.put("customer", customerId);
        }
        ApiCall.enqueue(api.adminOrders(parameters), callback);
    }

    public void get(String id, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.adminOrder(id), callback);
    }

    /** Moves the order one step on from the status that was on the screen. */
    public void advance(@NonNull Order order, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.advanceOrder(order.id, new Requests.Advance(order.status)), callback);
    }

    public void cancel(String id, String reason, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.adminCancelOrder(id, new Requests.Reason(reason)), callback);
    }

    /** Possible until the parcel leaves the shop. */
    public void changeDelivery(String id, @NonNull Delivery delivery,
                               @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.adminChangeDelivery(id, delivery), callback);
    }
}
