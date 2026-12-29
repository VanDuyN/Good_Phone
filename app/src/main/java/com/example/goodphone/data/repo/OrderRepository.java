package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.ResultCallback;

import java.util.HashMap;
import java.util.Map;

import javax.inject.Inject;

/** Checkout and the customer's own orders. Prices, stock and totals come from the server. */
public class OrderRepository {
    static final int PAGE_SIZE = 20;

    private final ApiService api;

    @Inject
    public OrderRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void quote(@NonNull OrderRequest request, @NonNull ResultCallback<Quote> callback) {
        ApiCall.enqueue(api.quote(request.selectionOnly()), callback);
    }

    /** Repeating a request with the same key must not order twice, so retries reuse it. */
    public void place(@NonNull OrderRequest request, @NonNull String key,
                      @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.placeOrder(key, request), callback);
    }

    /** How a guest finds an order again. */
    public void lookup(String code, String phone, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.lookupOrder(new Requests.Lookup(code, phone)), callback);
    }

    /** For orders without an account; the owner of an account signs in and uses {@link #cancel}. */
    public void cancelAsGuest(String code, String phone, String reason,
                              @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.cancelByLookup(new Requests.LookupCancel(code, phone, reason)),
                callback);
    }

    public void list(@NonNull OrderGroup group, int page,
                     @NonNull ResultCallback<Page<Order>> callback) {
        ApiCall.enqueue(api.orders(parameters(group, page)), callback);
    }

    public void get(String id, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.order(id), callback);
    }

    public void cancel(String id, String reason, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.cancelOrder(id, new Requests.Reason(reason)), callback);
    }

    /** Possible until the shop confirms the order. */
    public void changeDelivery(String id, @NonNull Delivery delivery,
                               @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.changeDelivery(id, delivery), callback);
    }

    /** Asks to send the whole order back. The shop answers later. */
    public void requestReturn(String id, String reason, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.requestReturn(id, new Requests.Reason(reason)), callback);
    }

    public void confirmReceived(String id, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.confirmReceived(id), callback);
    }

    static Map<String, String> parameters(OrderGroup group, int page) {
        Map<String, String> parameters = new HashMap<>();
        parameters.put("group", group.value);
        parameters.put("page", String.valueOf(page));
        parameters.put("limit", String.valueOf(PAGE_SIZE));
        return parameters;
    }
}
