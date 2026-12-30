package com.example.goodphone.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import java.util.List;

/** Three tabs of orders. The customer and the staff screen differ in what they add to it. */
public abstract class OrderListActivity extends AppCompatActivity
        implements OrderAdapter.Listener {
    protected OrderListViewModel viewModel;
    private OrderAdapter adapter;
    private OrderListViews views;
    private BusyDialog busy;

    @NonNull
    protected abstract OrderListViews inflateViews();

    @NonNull
    protected abstract Class<? extends OrderListViewModel> viewModelType();

    protected abstract boolean isStaff();

    @StringRes
    protected abstract int proceedDetail(@NonNull Order order);

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        views = inflateViews();
        setContentView(views.root);
        viewModel = new ViewModelProvider(this).get(viewModelType());
        busy = new BusyDialog(this, R.string.loading);
        adapter = new OrderAdapter(isStaff(), this);
        views.list.setLayoutManager(new LinearLayoutManager(this));
        views.list.setAdapter(adapter);
        views.list.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, views.refresh, viewModel);

        views.tabs.forEach((group, tab) ->
                tab.button.setOnClickListener(view -> open(group)));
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
        views.tabs.forEach((group, tab) -> {
            int color = ContextCompat.getColor(this,
                    group == viewModel.group() ? R.color.brand_action : R.color.black);
            tab.label.setTextColor(color);
            tab.line.setBackgroundColor(color);
        });
    }

    private void show(UiState<List<Order>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        views.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            views.state.showLoading();
        } else if (loaded.error != null) {
            views.state.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            views.state.showEmpty(viewModel.text().isEmpty()
                    ? R.string.orders_empty : R.string.orders_not_found);
        } else {
            views.state.hide();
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
                OrderTexts.nextStep(order), () -> viewModel.proceed(order));
    }

    @Override
    protected void onDestroy() {
        busy.dismiss();
        super.onDestroy();
    }
}
