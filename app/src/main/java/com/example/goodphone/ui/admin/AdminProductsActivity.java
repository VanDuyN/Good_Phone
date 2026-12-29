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
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery.Sort;
import com.example.goodphone.databinding.ActivityAdminProductsBinding;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductFilterBar;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

@AndroidEntryPoint
public class AdminProductsActivity extends AppCompatActivity
        implements AdminProductAdapter.Listener {
    private ActivityAdminProductsBinding binding;

    private AdminProductsViewModel viewModel;
    private AdminProductAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminProductsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(AdminProductsViewModel.class);
        adapter = new AdminProductAdapter(this);
        binding.rcvSanpham.setLayoutManager(new LinearLayoutManager(this));
        binding.rcvSanpham.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.rcvSanpham.setAdapter(adapter);
        binding.rcvSanpham.addOnScrollListener(new LoadMoreListener(viewModel));

        binding.btnExitQLSP.setOnClickListener(view -> finish());
        binding.btnRefresh.setOnClickListener(view -> viewModel.reload());
        binding.btnAddProduct.setOnClickListener(
                view -> Navigator.addProduct(this));
        SearchInput.bind(binding.searchViewAdmin, viewModel::search);
        bindFilters();
        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindFilters() {
        ProductFilterBar.bind(binding.filters, viewModel.query(), new ProductFilterBar.Listener() {
            @Override
            public void onSort(@NonNull Sort sort) {
                viewModel.sort(sort);
            }

            @Override
            public void onInStockOnly(boolean only) {
                viewModel.showInStockOnly(only);
            }
        }, Sort.NEWEST, Sort.STOCK_ASC, Sort.BEST_SELLING, Sort.NAME);
    }

    /** Back from the edit screen, where a product may have changed. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void show(UiState<List<ProductSummary>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.rcvSanpham.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.adminProductsState.showLoading();
        } else if (loaded.error != null) {
            binding.adminProductsState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.adminProductsState.showEmpty(R.string.no_products);
        } else {
            binding.adminProductsState.hide();
        }
    }

    @Override
    public void onEdit(ProductSummary product) {
        Navigator.editProduct(this, product.id);
    }

    @Override
    public void onDelete(ProductSummary product) {
        Dialogs.confirm(this, R.string.product_delete_title,
                getString(R.string.product_delete_detail, product.name), R.string.confirm,
                () -> viewModel.delete(product));
    }
}
