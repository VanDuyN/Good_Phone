package com.example.goodphone.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import java.util.List;

/** Three tabs of orders. The customer and the staff screen differ in what they add to it. */
public abstract class OrderListActivity extends AppCompatActivity
        implements OrderAdapter.Listener {
    protected OrderListViewModel viewModel;
    private OrderAdapter adapter;
    private RecyclerView list;
    private StateView state;
    private BusyDialog busy;

    @LayoutRes
    protected abstract int screen();

    @NonNull
    protected abstract Class<? extends OrderListViewModel> viewModelType();

    protected abstract boolean isStaff();

    @StringRes
    protected abstract int proceedDetail(@NonNull Order order);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(screen());
        viewModel = new ViewModelProvider(this).get(viewModelType());
        state = findViewById(R.id.order_state);
        busy = new BusyDialog(this, R.string.loading);
        adapter = new OrderAdapter(isStaff() ? R.layout.item_admin_order : R.layout.item_order,
                isStaff(), this);
        list = findViewById(R.id.order_list);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);
        list.addOnScrollListener(new LoadMoreListener(viewModel));

        findViewById(R.id.btn_Waiting_for_delivery)
                .setOnClickListener(view -> open(OrderGroup.ACTIVE));
        findViewById(R.id.btn_delivered).setOnClickListener(view -> open(OrderGroup.COMPLETED));
        findViewById(R.id.btn_cancel).setOnClickListener(view -> open(OrderGroup.CANCELLED));
        markTabs();

        viewModel.items().observe(this, this::show);
        viewModel.busy().observe(this, busy::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void open(OrderGroup group) {
        viewModel.open(group);
        markTabs();
    }

    private void markTabs() {
        OrderGroup group = viewModel.group();
        mark(R.id.tv_Waiting_for_delivery, R.id.v_Waiting_for_delivery,
                group == OrderGroup.ACTIVE);
        mark(R.id.tv_delivered, R.id.v_delivered, group == OrderGroup.COMPLETED);
        mark(R.id.tv_cancel, R.id.v_cancel, group == OrderGroup.CANCELLED);
    }

    private void mark(@IdRes int label, @IdRes int line, boolean selected) {
        int color = ContextCompat.getColor(this, selected ? R.color.green_dark : R.color.black);
        ((TextView) findViewById(label)).setTextColor(color);
        findViewById(line).setBackgroundColor(color);
    }

    private void show(UiState<List<Order>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        list.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            state.showEmpty(viewModel.text().isEmpty()
                    ? R.string.orders_empty : R.string.orders_not_found);
        } else {
            state.hide();
        }
    }

    @Override
    public void onDetail(Order order) {
        Navigator.openOrder(this, order.id, isStaff());
    }

    @Override
    public void onCancel(Order order) {
        Dialogs.cancelReason(this, R.string.order_cancel_detail,
                reason -> viewModel.cancel(order, reason));
    }

    @Override
    public void onProceed(Order order) {
        Dialogs.confirm(this, R.string.order_proceed_title, proceedDetail(order),
                R.string.confirm, () -> viewModel.proceed(order));
    }

    @Override
    protected void onDestroy() {
        busy.dismiss();
        super.onDestroy();
    }
}
