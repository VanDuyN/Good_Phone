package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The signed-in customer's own orders. */
@HiltViewModel
public class CustomerOrdersViewModel extends OrderListViewModel {
    private final OrderRepository orders;
    private final SessionManager sessions;

    @Inject
    public CustomerOrdersViewModel(@NonNull OrderRepository orders,
                                   @NonNull SessionManager sessions) {
        super(OrderGroup.ACTIVE);
        this.orders = orders;
        this.sessions = sessions;
    }

    /** Guests have no list; they look an order up by its code. */
    public boolean isSignedIn() {
        return sessions.isSignedIn();
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Order>> callback) {
        orders.list(group(), page, callback);
    }

    @Override
    protected void cancel(@NonNull String id, @NonNull String reason,
                          @NonNull ResultCallback<Order> callback) {
        orders.cancel(id, reason, callback);
    }

    @Override
    protected void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback) {
        orders.confirmReceived(order.id, callback);
    }
}
