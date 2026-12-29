package com.example.goodphone.ui.admin;

import android.os.Bundle;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ActivityAdminOrdersBinding;
import com.example.goodphone.domain.OrderStatus;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.order.OrderListActivity;
import com.example.goodphone.ui.order.OrderListViews;

import dagger.hilt.android.AndroidEntryPoint;

/** Every customer's orders, with the buttons that move them on. */
@AndroidEntryPoint
public class AdminOrdersActivity extends OrderListActivity {
    private ActivityAdminOrdersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding.icBack.setOnClickListener(view -> finish());
        AdminOrdersViewModel orders = (AdminOrdersViewModel) viewModel;
        OrderFilterBar.bind(binding.orderFilters, orders);
        String customer = orders.customerName();
        if (customer != null) {
            binding.tvOrdersTitle.setText(getString(R.string.customer_orders_title, customer));
        }
        if (orders.filter().returnStatus != null) {
            binding.tvOrdersTitle.setText(R.string.return_title);
        }
        SearchInput.bind(binding.searchViewOrder, viewModel::search);
    }

    @Override
    protected void onStart() {
        super.onStart();
        viewModel.refresh();
    }

    @NonNull
    @Override
    protected OrderListViews inflateViews() {
        binding = ActivityAdminOrdersBinding.inflate(getLayoutInflater());
        return new OrderListViews(binding);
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
    protected Class<AdminOrdersViewModel> viewModelType() {
        return AdminOrdersViewModel.class;
    }
}
