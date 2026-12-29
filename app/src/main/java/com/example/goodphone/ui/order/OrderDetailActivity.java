package com.example.goodphone.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ActivityOrderDetailBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Everything about one order, read only. */
@AndroidEntryPoint
public class OrderDetailActivity extends AppCompatActivity {
    private ActivityOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(OrderDetailViewModel.class);
        RecyclerView list = binding.listProduct;
        list.setLayoutManager(new LinearLayoutManager(this));
        binding.btnExit.setOnClickListener(view -> finish());
        viewModel.order().observe(this, this::show);
    }

    private void show(UiState<Order> loaded) {
        StateView state = binding.orderState;
        binding.orderContent
                .setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else {
            state.hide();
            show(loaded.data);
        }
    }

    private void show(Order order) {
        binding.tvStatus.setText(OrderTexts.status(order));
        text(binding.tvOrderCode, order.code);
        text(binding.tvBookingDate, date(order.createdAt));
        text(binding.tvConfirmationDate, date(order.confirmedAt));
        text(binding.tvReceivedDate, date(
                order.completedAt != null ? order.completedAt : order.deliveredAt));
        text(binding.tvNameUser, order.recipientName);
        text(binding.tvPhoneNumberUser, order.phone);
        text(binding.tvAddressUser, order.shippingAddress == null
                ? "" : order.shippingAddress.singleLine());
        optional(binding.tvOrderNote, binding.tvOrderNote, order.note == null ? null
                : getString(R.string.order_note_line, order.note));
        text(binding.tvSumPrice, Money.format(order.subtotal));
        text(binding.tvPriceShipping, Money.format(order.shippingFee));
        text(binding.tvSumMoney, Money.format(order.total));
        optional(binding.relativeLayoutReason, binding.tvReason, order.cancelReason);
        if (order.items != null) {
            binding.listProduct
                    .setAdapter(new OrderItemAdapter(order.items));
        }
    }

    private String date(String iso) {
        return iso == null ? getString(R.string.order_date_none) : Timestamps.format(iso);
    }

    private void text(TextView view, String value) {
        view.setText(value);
    }

    private void optional(View box, TextView label, String value) {
        box.setVisibility(
                value == null || value.isEmpty() ? View.GONE : View.VISIBLE);
        text(label, value);
    }
}
