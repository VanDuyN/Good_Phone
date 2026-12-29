package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.databinding.ActivityStatsBinding;
import com.example.goodphone.databinding.ItemStatBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Revenue, orders and what is running low. A low product opens its edit screen. */
@AndroidEntryPoint
public class StatsActivity extends AppCompatActivity {
    private ActivityStatsBinding binding;
    private StatsViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStatsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(StatsViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.stats_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        viewModel.stats().observe(this, this::show);
    }

    /** Back from the edit screen, where the stock may have changed. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.load();
    }

    private void show(UiState<Stats> loaded) {
        binding.statsContent.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.statsState.showLoading();
        } else if (loaded.error != null) {
            binding.statsState.showError(loaded.error, viewModel::load);
        } else {
            binding.statsState.hide();
            fill(loaded.data);
        }
    }

    private void fill(Stats stats) {
        binding.tvToday.setText(Money.format(stats.revenueToday));
        binding.tvMonth.setText(Money.format(stats.revenueMonth));

        binding.weekRows.removeAllViews();
        for (Stats.Day day : stats.salesByDay) {
            addRow(binding.weekRows, Timestamps.shortDay(day.day),
                    getString(R.string.stats_day_orders, day.orders), Money.format(day.revenue));
        }

        binding.orderRows.removeAllViews();
        addStatus(stats, "pending", R.string.order_pending);
        addStatus(stats, "confirmed", R.string.order_confirmed);
        addStatus(stats, "shipping", R.string.order_shipping);
        addStatus(stats, "delivered", R.string.order_delivered);
        addStatus(stats, "completed", R.string.order_completed);
        addStatus(stats, "cancelled", R.string.stats_cancelled);

        if (stats.openReturns != null) {
            addReturns("requested", R.string.stats_returns_requested, stats.openReturns.requested);
            addReturns("accepted", R.string.stats_returns_accepted, stats.openReturns.accepted);
        }
        binding.tvLowStock.setText(getString(R.string.stats_low_stock, stats.lowStockTotal));
        binding.tvLowStockNone.setVisibility(stats.lowStock.isEmpty() ? View.VISIBLE : View.GONE);
        binding.lowStockRows.removeAllViews();
        for (ProductSummary product : stats.lowStock) {
            addRow(binding.lowStockRows, product.name, null,
                    getString(R.string.stats_stock_left, product.stock))
                    .setOnClickListener(view -> Navigator.editProduct(this, product.id));
        }
    }

    private void addStatus(Stats stats, String status, @StringRes int label) {
        Integer count = stats.ordersByStatus.get(status);
        addRow(binding.orderRows, getString(label), null, String.valueOf(count == null ? 0 : count));
    }

    private void addReturns(String status, @StringRes int label, int count) {
        View row = addRow(binding.orderRows, getString(label), null, String.valueOf(count));
        if (count > 0) {
            row.setOnClickListener(view -> Navigator.openReturns(this, status));
        }
    }

    private View addRow(@NonNull ViewGroup rows, String label, @Nullable String detail,
                        String value) {
        ItemStatBinding row = ItemStatBinding.inflate(getLayoutInflater(), rows, true);
        row.tvLabel.setText(label);
        row.tvDetail.setText(detail);
        row.tvValue.setText(value);
        return row.getRoot();
    }
}
