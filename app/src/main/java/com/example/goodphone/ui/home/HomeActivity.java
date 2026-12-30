package com.example.goodphone.ui.home;

import android.os.Bundle;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.databinding.ActivityHomeBinding;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Start screen of the shop: one horizontal section per brand. */
@AndroidEntryPoint
public class HomeActivity extends AppCompatActivity {
    private ActivityHomeBinding binding;
    private static final int ROWS = 2;

    private final Map<String, ProductAdapter> adapters = new HashMap<>();
    private HomeViewModel viewModel;
    private boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(HomeViewModel.class);

        // The keys are the ones the server uses for sections and brand filters.
        bindSection(ProductQuery.ALL, binding.recycleViewHomeAll, binding.btnViewAllProduct);
        bindSection("iPhone", binding.recycleViewHomeIphone, binding.btnViewAllIPhone);
        bindSection("Xiaomi", binding.recycleViewHomeXiaomi, binding.btnViewAllXiaomi);
        bindSection("Samsung", binding.recycleViewHomeSamsung, binding.btnViewAllSamSung);
        bindSection("OPPO", binding.recycleViewHomeOPPO, binding.btnViewAllOPPO);
        bindSection(ProductQuery.OTHER_BRANDS, binding.recycleViewHomeOther, binding.btnViewAllOther);
        Favourites.bind(this, adapters.values());

        binding.btnLogin.setOnClickListener(view ->
                Navigator.openLogin(this));
        bindSearch();
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.nevigation_bar, new BottomBarFragment()).commit();
        }
        viewModel.sections().observe(this, this::show);
    }

    @Override
    protected void onStart() {
        super.onStart();
        binding.btnLogin.setVisibility(
                viewModel.isSignedIn() ? View.GONE : View.VISIBLE);
        if (started) {
            viewModel.load();
        }
        started = true;
    }

    private void bindSection(String key, RecyclerView list, View viewAll) {
        ProductAdapter adapter = new ProductAdapter(product -> Navigator.openProduct(this, product.id));
        adapters.put(key, adapter);
        list.setLayoutManager(
                new GridLayoutManager(this, ROWS, GridLayoutManager.HORIZONTAL, false));
        list.setAdapter(adapter);
        viewAll.setOnClickListener(view ->
                Navigator.openBrand(this, key));
    }

    private void bindSearch() {
        SearchView search = binding.searchViewHome;
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                Navigator.openSearch(HomeActivity.this, text);
                search.setQuery("", false);
                search.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                return false;
            }
        });
    }

    private void show(UiState<HomeSections> sections) {
        binding.homeContent.setVisibility(sections.data == null ? View.GONE : View.VISIBLE);
        if (sections.isLoading()) {
            binding.homeState.showLoading();
        } else if (sections.error != null) {
            binding.homeState.showError(sections.error, viewModel::load);
        } else {
            binding.homeState.hide();
            for (ProductAdapter adapter : adapters.values()) {
                adapter.submitList(Collections.emptyList());
            }
            for (HomeSections.Section section : sections.data.sections) {
                ProductAdapter adapter = adapters.get(section.key);
                if (adapter != null) {
                    adapter.submitList(section.items);
                }
            }
        }
    }
}
