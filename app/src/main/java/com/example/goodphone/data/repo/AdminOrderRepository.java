package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import okhttp3.ResponseBody;

import java.io.IOException;
import java.util.Map;

import javax.inject.Inject;

/** Orders of all customers and guests. The server refuses these routes to anyone but an admin. */
public class AdminOrderRepository {
    private final ApiService api;

    @Inject
    public AdminOrderRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void list(@NonNull OrderGroup group, @Nullable String text,
                     @NonNull OrderFilter filter, int page,
                     @NonNull ResultCallback<Page<Order>> callback) {
        Map<String, String> parameters = OrderRepository.parameters(group, page);
        if (text != null && !text.trim().isEmpty()) {
            parameters.put("q", text.trim());
        }
        filter.addTo(parameters, System.currentTimeMillis());
        ApiCall.enqueue(api.adminOrders(parameters), callback);
    }

    /** The orders placed from one day to another, as the bytes of a CSV file. */
    public void export(@NonNull String from, @NonNull String to,
                       @NonNull ResultCallback<byte[]> callback) {
        ApiCall.enqueue(api.exportOrders(from, to), new ResultCallback<ResponseBody>() {
            @Override
            public void onSuccess(ResponseBody result) {
                byte[] file;
                // Retrofit has read the whole answer by now, so this does not wait for the network.
                try (ResponseBody body = result) {
                    file = body.bytes();
                } catch (IOException e) {
                    callback.onError(AppError.network());
                    return;
                }
                callback.onSuccess(file);
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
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

    public void acceptReturn(String id, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.acceptReturn(id), callback);
    }

    public void rejectReturn(String id, String reason, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.rejectReturn(id, new Requests.Reason(reason)), callback);
    }

    /** Notes that the phones are back and the money was paid back; the server moves no money. */
    public void refundReturn(String id, boolean restock, @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.refundReturn(id, new Requests.Refund(restock)), callback);
    }

    /** Possible until the parcel leaves the shop. */
    public void changeDelivery(String id, @NonNull Delivery delivery,
                               @NonNull ResultCallback<Order> callback) {
        ApiCall.enqueue(api.adminChangeDelivery(id, delivery), callback);
    }
}
