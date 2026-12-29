package com.example.goodphone.ui.admin;

import android.os.Bundle;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.OrderStatus;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.order.OrderListActivity;
import com.example.goodphone.ui.order.OrderSource;

/** Every customer's orders, with the buttons that move them on. */
public class AdminOrdersActivity extends OrderListActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        findViewById(R.id.ic_back).setOnClickListener(view -> finish());
        SearchInput.bind(findViewById(R.id.search_view_order), viewModel::search);
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.refresh();
    }

    @Override
    protected int screen() {
        return R.layout.activity_admin_order;
    }

    @Override
    protected boolean isStaff() {
        return true;
    }

    @Override
    protected int proceedDetail(@NonNull Order order) {
        switch (OrderStatus.of(order.status)) {
            case CONFIRMED:
                return R.string.order_ship_detail;
            case SHIPPING:
                return R.string.order_deliver_detail;
            default:
                return R.string.order_confirm_detail;
        }
    }

    @NonNull
    @Override
    protected OrderSource source() {
        AdminOrderRepository orders = AppContainer.of(this).adminOrders;
        return new OrderSource() {
            @Override
            public void list(@NonNull OrderGroup group, @Nullable String text, int page,
                             @NonNull ResultCallback<Page<Order>> callback) {
                orders.list(group, text, page, callback);
            }

            @Override
            public void cancel(@NonNull Order order, @NonNull String reason,
                               @NonNull ResultCallback<Order> callback) {
                orders.cancel(order.id, reason, callback);
            }

            @Override
            public void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback) {
                orders.advance(order, callback);
            }
        };
    }
}
