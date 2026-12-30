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
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.databinding.ActivityHomeBinding;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.Favourites;
import com.example.goodphone.ui.common.Motion;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.ProductAdapter;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Start screen of the shop: one horizontal section per brand. */
@AndroidEntryPoint
public class HomeActivity extends AppCompatActivity {
    private ActivityHomeBinding binding;
    private static final int ROWS = 2;

    private final Map<String, ProductAdapter> adapters = new HashMap<>();
    /** The heading and the list of each section, which come and go together. */
    private final Map<String, View[]> groups = new HashMap<>();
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
        groups.put(key, new View[]{(View) viewAll.getParent(), list});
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
        if (sections.data == null) {
            binding.homeContent.setVisibility(View.GONE);
        } else {
            // Fully there at once: the outlines fade away over it, without a blank moment.
            binding.homeContent.setVisibility(View.VISIBLE);
        }
        View outlines = binding.homeLoading.getRoot();
        if (sections.isLoading()) {
            Motion.settle(outlines);
            outlines.setVisibility(View.VISIBLE);
            binding.homeLoading.tvHomeLoading.setVisibility(View.VISIBLE);
        } else {
            // The first heading is in the same place: two texts would show through each other.
            binding.homeLoading.tvHomeLoading.setVisibility(View.INVISIBLE);
            Motion.dismiss(outlines);
        }
        if (sections.isLoading()) {
            binding.homeState.hide();
        } else if (sections.error != null) {
            binding.homeState.showError(sections.error, viewModel::load);
        } else {
            binding.homeState.hide();
            fill(sections.data);
        }
    }

    /** Lists keep their products until the new ones replace them; empty sections are left out. */
    private void fill(HomeSections loaded) {
        Map<String, List<ProductSummary>> items = new HashMap<>();
        for (HomeSections.Section section : loaded.sections) {
            items.put(section.key, section.items);
        }
        boolean anything = false;
        for (Map.Entry<String, ProductAdapter> entry : adapters.entrySet()) {
            List<ProductSummary> shown = items.get(entry.getKey());
            boolean filled = shown != null && !shown.isEmpty();
            anything |= filled;
            entry.getValue().submitList(shown);
            for (View view : groups.get(entry.getKey())) {
                view.setVisibility(filled ? View.VISIBLE : View.GONE);
            }
        }
        if (!anything) {
            binding.homeState.showEmpty(R.string.no_products);
        }
    }
}
