package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.databinding.ActivityProductHistoryBinding;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** Who added or changed a product, when, and what it was before. */
@AndroidEntryPoint
public class ProductHistoryActivity extends AppCompatActivity {
    private ActivityProductHistoryBinding binding;
    private ProductHistoryViewModel viewModel;
    private ProductHistoryAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductHistoryBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ProductHistoryViewModel.class);
        adapter = new ProductHistoryAdapter();
        binding.titleBar.tvTitle.setText(R.string.product_history);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.historyList.setLayoutManager(new LinearLayoutManager(this));
        binding.historyList.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.historyList.setAdapter(adapter);
        binding.historyList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);

        viewModel.items().observe(this, this::show);
    }

    private void show(UiState<List<ProductEvent>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.historyState.showLoading();
        } else if (loaded.error != null) {
            binding.historyState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.historyState.showEmpty(R.string.history_none);
        } else {
            binding.historyState.hide();
        }
    }
}
