package com.example.goodphone.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ActivityOrderDetailBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Everything about one order. */
@AndroidEntryPoint
public class OrderDetailActivity extends AppCompatActivity {
    private final OrderItemAdapter items = new OrderItemAdapter();
    private ActivityOrderDetailBinding binding;
    private OrderDetailViewModel viewModel;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityOrderDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(OrderDetailViewModel.class);
        binding.listProduct.setLayoutManager(new LinearLayoutManager(this));
        binding.listProduct.setAdapter(items);
        binding.btnExit.setOnClickListener(view -> finish());
        binding.btnCancelOrder.setOnClickListener(view -> Dialogs.cancelReason(this,
                R.string.order_cancel_detail, viewModel::cancelAsGuest));
        busyDialog = new BusyDialog(this, R.string.order_updating);
        viewModel.busy().observe(this, busyDialog::show);
        viewModel.order().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }

    /** Back from the delivery form, or from another app after a while. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void show(UiState<Order> loaded) {
        StateView state = binding.orderState;
        binding.orderContent.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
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
        binding.tvOrderCode.setText(order.code);
        binding.tvBookingDate.setText(date(order.createdAt));
        binding.tvConfirmationDate.setText(date(order.confirmedAt));
        binding.tvReceivedDate.setText(date(
                order.completedAt != null ? order.completedAt : order.deliveredAt));
        binding.tvNameUser.setText(order.recipientName);
        binding.tvPhoneNumberUser.setText(order.phone);
        binding.tvAddressUser.setText(order.shippingAddress == null
                ? "" : order.shippingAddress.singleLine());
        optional(binding.tvOrderNote, binding.tvOrderNote, order.note == null ? null
                : getString(R.string.order_note_line, order.note));
        binding.btnCancelOrder.setVisibility(
                order.allows(Order.ACTION_CANCEL_BY_LOOKUP) ? View.VISIBLE : View.GONE);
        binding.btnChangeDelivery.setVisibility(
                order.allows(Order.ACTION_CHANGE_DELIVERY) ? View.VISIBLE : View.GONE);
        binding.btnChangeDelivery.setOnClickListener(view ->
                Navigator.editDelivery(this, order.id, viewModel.isStaff()));
        binding.tvSumPrice.setText(Money.format(order.subtotal));
        optional(binding.rowDiscount, binding.tvDiscountLabel, order.discountCode == null ? null
                : getString(R.string.order_discount, order.discountCode));
        binding.tvDiscount.setText(Money.format(-order.discount));
        binding.tvPriceShipping.setText(Money.format(order.shippingFee));
        binding.tvSumMoney.setText(Money.format(order.total));
        optional(binding.relativeLayoutReason, binding.tvReason, order.cancelReason);
        OrderReturnSection.show(binding.orderReturn, order, viewModel);
        optional(binding.orderHistory, binding.tvHistory, OrderTexts.history(this, order));
        if (order.items != null) {
            items.submitList(order.items);
        }
    }

    private String date(String iso) {
        return iso == null ? getString(R.string.order_date_none) : Timestamps.format(iso);
    }

    private void optional(View box, TextView label, String value) {
        box.setVisibility(
                value == null || value.isEmpty() ? View.GONE : View.VISIBLE);
        label.setText(value);
    }
}
