package com.example.goodphone.ui.favourite;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.databinding.ActivityFavouriteListBinding;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Collections;
import java.util.List;

/**
 * Favourite products. A card whose heart is emptied stays until the screen is opened again, so a
 * tap by mistake can be taken back.
 */
@AndroidEntryPoint
public class FavouriteListActivity extends AppCompatActivity {
    private static final int COLUMNS = 2;

    private final ProductAdapter adapter = new ProductAdapter(
            product -> Navigator.openProduct(this, product.id));
    private ActivityFavouriteListBinding binding;
    private FavouriteListViewModel viewModel;
    private boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityFavouriteListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(FavouriteListViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.favourites_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.favouriteList.setLayoutManager(new GridLayoutManager(this, COLUMNS));
        binding.favouriteList.setAdapter(adapter);
        binding.favouriteList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);
        Favourites.bind(this, Collections.singleton(adapter));
        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (started) {
            viewModel.refresh();
        }
        started = true;
    }

    private void show(UiState<List<ProductSummary>> items) {
        boolean filled = items.data != null && !items.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (items.isLoading()) {
            binding.favouriteState.showLoading();
        } else if (items.error != null) {
            binding.favouriteState.showError(items.error, viewModel::reload);
        } else if (!filled) {
            binding.favouriteState.showEmpty(R.string.favourites_empty);
        } else {
            binding.favouriteState.hide();
        }
        if (items.data != null) {
            adapter.submitList(items.data);
        }
    }
}
