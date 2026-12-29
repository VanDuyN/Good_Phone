package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderFilter;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.order.OrderListViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Every customer's orders, or those of one, with a search. */
@HiltViewModel
public class AdminOrdersViewModel extends OrderListViewModel {
    public static final String ARG_CUSTOMER = "customer_id";
    public static final String ARG_CUSTOMER_NAME = "customer_name";
    public static final String ARG_RETURN = "return_status";

    private final AdminOrderRepository orders;
    private final SavedStateHandle args;
    private OrderFilter filter;

    @Inject
    public AdminOrdersViewModel(@NonNull AdminOrderRepository orders,
                                @NonNull SavedStateHandle args) {
        // Only orders that arrived can be sent back.
        super(args.contains(ARG_RETURN) ? OrderGroup.COMPLETED : OrderGroup.ACTIVE);
        this.orders = orders;
        this.args = args;
        this.filter = new OrderFilter(args.get(ARG_CUSTOMER))
                .withReturn(args.get(ARG_RETURN));
    }

    /** Null when the screen shows everybody's orders. */
    @Nullable
    public String customerName() {
        return args.get(ARG_CUSTOMER_NAME);
    }

    public OrderFilter filter() {
        return filter;
    }

    public void filter(@NonNull OrderFilter wanted) {
        filter = wanted;
        reload();
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Order>> callback) {
        orders.list(group(), text(), filter, page, callback);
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
