package com.example.goodphone.ui.admin;

import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.databinding.ActivitySalesBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.SalesPeriod;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Choices;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Arrays;
import java.util.List;

/** What was sold in a month, a quarter or a year, and which phones sold best. */
@AndroidEntryPoint
public class SalesActivity extends AppCompatActivity {
    private ActivitySalesBinding binding;
    private SalesViewModel viewModel;
    private BusyDialog busy;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySalesBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(SalesViewModel.class);

        binding.titleBar.tvTitle.setText(R.string.sales_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnPeriod.setOnClickListener(view -> Choices.ask(this, R.string.sales_period,
                Arrays.asList(SalesPeriod.values()), viewModel.period(), SalesActivity::label,
                viewModel::choose));
        ActivityResultLauncher<String> place = registerForActivityResult(
                new ActivityResultContracts.CreateDocument("text/csv"), this::save);
        busy = new BusyDialog(this, R.string.export_loading);
        binding.btnExport.setOnClickListener(view -> viewModel.export());
        viewModel.report().observe(this, this::show);
        viewModel.busy().observe(this, busy::show);
        viewModel.fileReady().observe(this, event -> {
            String name = event.take();
            if (name != null) {
                place.launch(name);
            }
        });
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void save(@Nullable Uri place) {
        byte[] file = viewModel.takeFile();
        if (place == null) {
            return;
        }
        if (file == null) {
            viewModel.saved(false);
        } else {
            SavedFile.write(this, place, file, viewModel::saved);
        }
    }

    @Override
    protected void onDestroy() {
        busy.dismiss();
        super.onDestroy();
    }

    private void show(UiState<SalesReport> loaded) {
        binding.btnPeriod.setText(label(viewModel.period()));
        binding.salesContent.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.salesState.showLoading();
        } else if (loaded.error != null) {
            binding.salesState.showError(loaded.error, viewModel::load);
        } else {
            binding.salesState.hide();
            fill(loaded.data);
        }
    }

    private void fill(SalesReport report) {
        boolean byMonth = viewModel.period().isLong();
        binding.salesContent.scrollTo(0, 0);
        binding.tvRange.setText(getString(R.string.sales_range,
                Timestamps.day(report.from), Timestamps.day(report.to)));
        binding.tvRevenue.setText(Money.format(report.revenue));
        binding.tvOrders.setText(getString(R.string.sales_orders, report.orders));

        binding.tvProducts.setVisibility(report.topProducts.isEmpty() ? View.GONE : View.VISIBLE);
        binding.productRows.removeAllViews();
        for (SalesReport.Product product : report.topProducts) {
            StatRows.add(binding.productRows, product.name,
                    getString(R.string.sales_quantity, product.quantity),
                    Money.format(product.amount));
        }

        binding.tvDays.setText(byMonth ? R.string.sales_by_month : R.string.sales_by_day);
        binding.dayRows.removeAllViews();
        List<Stats.Day> lines = byMonth ? SalesViewModel.byMonth(report.days) : report.days;
        for (Stats.Day line : lines) {
            StatRows.add(binding.dayRows,
                    byMonth ? Timestamps.month(line.day) : Timestamps.shortDay(line.day),
                    getString(R.string.stats_day_orders, line.orders), Money.format(line.revenue));
        }
    }

    @StringRes
    private static int label(SalesPeriod period) {
        switch (period) {
            case THIS_MONTH:
                return R.string.sales_this_month;
            case LAST_MONTH:
                return R.string.sales_last_month;
            case LAST_90_DAYS:
                return R.string.sales_last_90_days;
            case THIS_YEAR:
                return R.string.sales_this_year;
            default:
                return R.string.sales_last_year;
        }
    }
}
