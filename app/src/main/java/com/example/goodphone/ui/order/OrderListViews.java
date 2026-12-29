package com.example.goodphone.ui.order;

import android.view.View;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.databinding.ActivityAdminOrdersBinding;
import com.example.goodphone.databinding.ActivityOrdersBinding;
import com.example.goodphone.ui.common.StateView;

import java.util.EnumMap;
import java.util.Map;

/** What the customer and the staff order screens have in common, whichever layout drew it. */
public final class OrderListViews {
    /** One tab: the area to tap, its label and the line under it. */
    static final class Tab {
        final View button;
        final TextView label;
        final View line;

        Tab(View button, TextView label, View line) {
            this.button = button;
            this.label = label;
            this.line = line;
        }
    }

    final View root;
    final SwipeRefreshLayout refresh;
    final RecyclerView list;
    final StateView state;
    final Map<OrderGroup, Tab> tabs = new EnumMap<>(OrderGroup.class);

    public OrderListViews(@NonNull ActivityOrdersBinding views) {
        root = views.getRoot();
        refresh = views.refresh;
        list = views.orderList;
        state = views.orderState;
        tabs.put(OrderGroup.ACTIVE, new Tab(views.btnWaitingForDelivery,
                views.tvWaitingForDelivery, views.vWaitingForDelivery));
        tabs.put(OrderGroup.COMPLETED,
                new Tab(views.btnDelivered, views.tvDelivered, views.vDelivered));
        tabs.put(OrderGroup.CANCELLED, new Tab(views.btnCancel, views.tvCancel, views.vCancel));
    }

    public OrderListViews(@NonNull ActivityAdminOrdersBinding views) {
        root = views.getRoot();
        refresh = views.refresh;
        list = views.orderList;
        state = views.orderState;
        tabs.put(OrderGroup.ACTIVE, new Tab(views.btnWaitingForDelivery,
                views.tvWaitingForDelivery, views.vWaitingForDelivery));
        tabs.put(OrderGroup.COMPLETED,
                new Tab(views.btnDelivered, views.tvDelivered, views.vDelivered));
        tabs.put(OrderGroup.CANCELLED, new Tab(views.btnCancel, views.tvCancel, views.vCancel));
    }
}
