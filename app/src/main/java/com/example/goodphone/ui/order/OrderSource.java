package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.ResultCallback;

/** What the order screens need, so that customers and staff can share them. */
public interface OrderSource {
    void list(@NonNull OrderGroup group, @Nullable String text, int page,
              @NonNull ResultCallback<Page<Order>> callback);

    void cancel(@NonNull Order order, @NonNull String reason, @NonNull ResultCallback<Order> callback);

    /** Moves the order to its next status. */
    void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback);

    /** The signed-in customer's own orders. */
    static OrderSource ofCustomer(@NonNull OrderRepository orders) {
        return new OrderSource() {
            @Override
            public void list(@NonNull OrderGroup group, @Nullable String text, int page,
                             @NonNull ResultCallback<Page<Order>> callback) {
                orders.list(group, page, callback);
            }

            @Override
            public void cancel(@NonNull Order order, @NonNull String reason,
                               @NonNull ResultCallback<Order> callback) {
                orders.cancel(order.id, reason, callback);
            }

            @Override
            public void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback) {
                orders.confirmReceived(order.id, callback);
            }
        };
    }
}
