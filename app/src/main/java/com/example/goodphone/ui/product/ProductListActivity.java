package com.example.goodphone.ui.product;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.data.repo.ProductQuery.Sort;
import com.example.goodphone.databinding.ActivityProductListBinding;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.ProductFilterBar;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Collections;
import java.util.List;

/**
 * All products, one brand, or the result of a search. With {@link #ARG_COMPARE_WITH} a tap picks
 * the second phone of a comparison instead of opening it.
 */
@AndroidEntryPoint
public class ProductListActivity extends AppCompatActivity {
    /** The first phone of a comparison. */
    public static final String ARG_COMPARE_WITH = "compareWith";
    private static final int COLUMNS = 2;

    private ActivityProductListBinding binding;

    private final ProductAdapter adapter = new ProductAdapter(
            product -> choose(product.id));
    private ProductListViewModel viewModel;
    private ProductFilterBar filters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProductListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);
        binding.btnExitProduct.setOnClickListener(view -> finish());
        binding.tvCompareHint.setVisibility(
                getIntent().hasExtra(ARG_COMPARE_WITH) ? View.VISIBLE : View.GONE);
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

    private void choose(String productId) {
        String first = getIntent().getStringExtra(ARG_COMPARE_WITH);
        if (first == null) {
            Navigator.openProduct(this, productId);
        } else if (first.equals(productId)) {
            Toast.makeText(this, R.string.compare_same_phone, Toast.LENGTH_SHORT).show();
        } else {
            Navigator.compare(this, first, productId);
            finish();
        }
    }

    private void bindList() {
        binding.recycleViewProduct.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        binding.recycleViewProduct.setAdapter(adapter);
        binding.recycleViewProduct.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);
        Favourites.bind(this, Collections.singleton(adapter));
    }

    private void bindSearch() {
        SearchView search = binding.searchViewProduct;
        search.setQuery(viewModel.query().text, false);
        SearchInput.bind(search, viewModel::search);
    }

    private void bindFilters() {
        filters = ProductFilterBar.bind(this, binding.filters, viewModel,
                Sort.NEWEST, Sort.BEST_SELLING, Sort.TOP_RATED, Sort.PRICE_ASC, Sort.PRICE_DESC,
                Sort.NAME);
    }

    private void show(UiState<List<ProductSummary>> items) {
        boolean filled = items.data != null && !items.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (items.isLoading()) {
            binding.productListState.showLoading();
            // A new search or order starts at the top, not where the old list was scrolled to.
            adapter.submitList(null);
        } else if (items.error != null) {
            binding.productListState.showError(items.error, viewModel::reload);
        } else if (!filled) {
            showNothingFound();
        } else {
            binding.productListState.hide();
        }
        if (items.data != null) {
            adapter.submitList(items.data);
        }
    }

    private void showNothingFound() {
        ProductQuery unfiltered = viewModel.query().withoutFilters(
                getIntent().getStringExtra(ProductListViewModel.ARG_BRAND));
        if (viewModel.query().equals(unfiltered)) {
            binding.productListState.showEmpty(R.string.no_products);
        } else {
            binding.productListState.showEmpty(R.string.no_filtered_products,
                    R.string.filters_clear, () -> filters.apply(unfiltered));
        }
    }
}
