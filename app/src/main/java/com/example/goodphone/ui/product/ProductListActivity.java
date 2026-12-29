package com.example.goodphone.ui.product;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** All products, one brand, or the result of a search. */
@AndroidEntryPoint
public class ProductListActivity extends AppCompatActivity {
    private static final int COLUMNS = 2;

    private final ProductAdapter adapter = new ProductAdapter();
    private ProductListViewModel viewModel;
    private RecyclerView list;
    private StateView state;

    public static Intent forBrand(@NonNull Context context, @NonNull String brand) {
        return new Intent(context, ProductListActivity.class).putExtra(ProductListViewModel.ARG_BRAND, brand);
    }

    public static Intent forSearch(@NonNull Context context, @NonNull String text) {
        return new Intent(context, ProductListActivity.class).putExtra(ProductListViewModel.ARG_SEARCH, text);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.product);
        viewModel = new ViewModelProvider(this).get(ProductListViewModel.class);
        state = findViewById(R.id.product_list_state);
        findViewById(R.id.btnExitProduct).setOnClickListener(view -> finish());
        bindList();
        bindSearch();
        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void bindList() {
        list = findViewById(R.id.recycleView_product);
        list.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        list.setAdapter(adapter);
        list.addOnScrollListener(new LoadMoreListener(viewModel));
    }

    private void bindSearch() {
        SearchView search = findViewById(R.id.search_view_product);
        search.setQuery(viewModel.query().text, false);
        SearchInput.bind(search, viewModel::search);
    }

    private void show(UiState<List<ProductSummary>> items) {
        boolean filled = items.data != null && !items.data.isEmpty();
        list.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (items.isLoading()) {
            state.showLoading();
        } else if (items.error != null) {
            state.showError(items.error, viewModel::reload);
        } else if (!filled) {
            state.showEmpty(R.string.no_products);
        } else {
            state.hide();
        }
        if (items.data != null) {
            adapter.submitList(items.data);
        }
    }
}
