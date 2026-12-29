package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.databinding.ActivityDiscountListBinding;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** The discount codes: what each one does, how often it was used, and whether it works. */
@AndroidEntryPoint
public class DiscountListActivity extends AppCompatActivity {
    private ActivityDiscountListBinding binding;
    private DiscountListViewModel viewModel;
    private DiscountAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDiscountListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(DiscountListViewModel.class);
        adapter = new DiscountAdapter(new DiscountAdapter.Listener() {
            @Override
            public void onOpen(@NonNull Discount discount) {
                Navigator.editDiscount(DiscountListActivity.this, discount);
            }

            @Override
            public void onToggle(@NonNull Discount discount) {
                viewModel.toggle(discount);
            }
        });
        binding.titleBar.tvTitle.setText(R.string.admin_discounts);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnAddDiscount.setOnClickListener(view -> Navigator.addDiscount(this));
        binding.discountList.setLayoutManager(new LinearLayoutManager(this));
        binding.discountList.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.discountList.setAdapter(adapter);
        binding.discountList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);

        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** A code may have been made or changed on the next screen. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void show(UiState<List<Discount>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.discountState.showLoading();
        } else if (loaded.error != null) {
            binding.discountState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.discountState.showEmpty(R.string.discounts_empty);
        } else {
            binding.discountState.hide();
        }
    }
}
