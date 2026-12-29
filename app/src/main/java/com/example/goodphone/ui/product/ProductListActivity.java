package com.example.goodphone.ui.product;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery.Sort;
import com.example.goodphone.databinding.ActivityProductListBinding;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.ProductFilterBar;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Collections;
import java.util.List;

/** All products, one brand, or the result of a search. */
@AndroidEntryPoint
public class ProductListActivity extends AppCompatActivity {
    private ActivityProductListBinding binding;
    private static final int COLUMNS = 2;

    private final ProductAdapter adapter = new ProductAdapter(
            product -> Navigator.openProduct(this, product.id));
    private ProductListViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);
        binding.btnExitProduct.setOnClickListener(view -> finish());
        bindList();
        bindSearch();
        bindFilters();
        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindList() {
        binding.recycleViewProduct.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        binding.recycleViewProduct.setAdapter(adapter);
        binding.recycleViewProduct.addOnScrollListener(new LoadMoreListener(viewModel));
        Favourites.bind(this, Collections.singleton(adapter));
    }

    private void bindSearch() {
        SearchView search = binding.searchViewProduct;
        search.setQuery(viewModel.query().text, false);
        SearchInput.bind(search, viewModel::search);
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
        }, Sort.NEWEST, Sort.BEST_SELLING, Sort.PRICE_ASC, Sort.PRICE_DESC, Sort.NAME);
    }

    private void show(UiState<List<ProductSummary>> items) {
        boolean filled = items.data != null && !items.data.isEmpty();
        binding.recycleViewProduct.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (items.isLoading()) {
            binding.productListState.showLoading();
            // A new search or order starts at the top, not where the old list was scrolled to.
            adapter.submitList(null);
        } else if (items.error != null) {
            binding.productListState.showError(items.error, viewModel::reload);
        } else if (!filled) {
            binding.productListState.showEmpty(R.string.no_products);
        } else {
            binding.productListState.hide();
        }
        if (items.data != null) {
            adapter.submitList(items.data);
        }
    }
}
