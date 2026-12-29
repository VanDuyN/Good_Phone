package com.example.goodphone.ui.order;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;

/** Everything about one order, read only. */
public class OrderDetailActivity extends AppCompatActivity {
    private static final String EXTRA_ID = "id";
    private static final String EXTRA_STAFF = "staff";
    private static final String EXTRA_CODE = "code";
    private static final String EXTRA_PHONE = "phone";

    private OrderDetailViewModel viewModel;

    public static Intent of(@NonNull Context context, @NonNull String id, boolean staff) {
        return new Intent(context, OrderDetailActivity.class)
                .putExtra(EXTRA_ID, id).putExtra(EXTRA_STAFF, staff);
    }

    public static Intent lookup(@NonNull Context context, @NonNull String code,
                                @NonNull String phone) {
        return new Intent(context, OrderDetailActivity.class)
                .putExtra(EXTRA_CODE, code).putExtra(EXTRA_PHONE, phone);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_order_detail);
        viewModel = ViewModels.get(this, OrderDetailViewModel.class,
                () -> new OrderDetailViewModel(loader()));
        RecyclerView list = findViewById(R.id.list_product);
        list.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.btnExit).setOnClickListener(view -> finish());
        viewModel.order().observe(this, this::show);
    }

    private OrderDetailViewModel.Loader loader() {
        AppContainer app = AppContainer.of(this);
        String id = getIntent().getStringExtra(EXTRA_ID);
        if (id == null) {
            return callback -> app.orders.lookup(getIntent().getStringExtra(EXTRA_CODE),
                    getIntent().getStringExtra(EXTRA_PHONE), callback);
        }
        return getIntent().getBooleanExtra(EXTRA_STAFF, false)
                ? callback -> app.adminOrders.get(id, callback)
                : callback -> app.orders.get(id, callback);
    }

    private void show(UiState<Order> loaded) {
        StateView state = findViewById(R.id.order_state);
        findViewById(R.id.order_content)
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
        ((TextView) findViewById(R.id.tvStatus)).setText(OrderTexts.status(order));
        text(R.id.tvOrderCode, order.code);
        text(R.id.tvBookingDate, date(order.createdAt));
        text(R.id.tvConfirmationDate, date(order.confirmedAt));
        text(R.id.tvReceivedDate, date(
                order.completedAt != null ? order.completedAt : order.deliveredAt));
        text(R.id.tvNameUser, order.recipientName);
        text(R.id.tvPhoneNumberUser, order.phone);
        text(R.id.tvAddressUser, order.shippingAddress == null
                ? "" : order.shippingAddress.singleLine());
        optional(R.id.tvOrderNote, R.id.tvOrderNote, order.note == null ? null
                : getString(R.string.order_note_line, order.note));
        text(R.id.tvSumPrice, Money.format(order.subtotal));
        text(R.id.tvPriceShipping, Money.format(order.shippingFee));
        text(R.id.tvSumMoney, Money.format(order.total));
        optional(R.id.relativeLayout_Reason, R.id.tv_Reason, order.cancelReason);
        if (order.items != null) {
            ((RecyclerView) findViewById(R.id.list_product))
                    .setAdapter(new OrderItemAdapter(order.items));
        }
    }

    private String date(String iso) {
        return iso == null ? getString(R.string.order_date_none) : Timestamps.format(iso);
    }

    private void text(@IdRes int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }

    private void optional(@IdRes int box, @IdRes int id, String value) {
        findViewById(box).setVisibility(
                value == null || value.isEmpty() ? View.GONE : View.VISIBLE);
        text(id, value);
    }
}
