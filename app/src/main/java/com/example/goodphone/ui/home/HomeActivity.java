package com.example.goodphone.ui.home;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.annotation.IdRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.SearchView;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.repo.ProductQuery;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;
import com.example.goodphone.ui.product.ProductAdapter;
import com.example.goodphone.ui.product.ProductListActivity;

import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/** Start screen of the shop: one horizontal section per brand. */
public class HomeActivity extends AppCompatActivity {
    private static final int ROWS = 2;

    private final Map<String, ProductAdapter> adapters = new HashMap<>();
    private HomeViewModel viewModel;
    private StateView state;
    private View content;
    private boolean started;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.customer_home);
        state = findViewById(R.id.home_state);
        content = findViewById(R.id.home_content);
        viewModel = ViewModels.get(this, HomeViewModel.class,
                () -> new HomeViewModel(AppContainer.of(this).products));

        // The keys are the ones the server uses for sections and brand filters.
        bindSection(ProductQuery.ALL, R.id.recycleView_home_All, R.id.btnViewAllProduct);
        bindSection("iPhone", R.id.recycleView_home_Iphone, R.id.btnViewAllIPhone);
        bindSection("Xiaomi", R.id.recycleView_home_Xiaomi, R.id.btnViewAllXiaomi);
        bindSection("Samsung", R.id.recycleView_home_Samsung, R.id.btnViewAllSamSung);
        bindSection("OPPO", R.id.recycleView_home_OPPO, R.id.btnViewAllOPPO);
        bindSection("other", R.id.recycleView_home_other, R.id.btnViewAllOther);

        findViewById(R.id.btn_Login).setOnClickListener(view ->
                startActivity(new Intent(this, LoginActivity.class)));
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
        findViewById(R.id.btn_Login).setVisibility(
                AppContainer.of(this).sessions.isSignedIn() ? View.GONE : View.VISIBLE);
        if (started) {
            viewModel.load();
        }
        started = true;
    }

    private void bindSection(String key, @IdRes int list, @IdRes int viewAll) {
        ProductAdapter adapter = new ProductAdapter();
        adapters.put(key, adapter);
        RecyclerView recycler = findViewById(list);
        recycler.setLayoutManager(
                new GridLayoutManager(this, ROWS, GridLayoutManager.HORIZONTAL, false));
        recycler.setAdapter(adapter);
        findViewById(viewAll).setOnClickListener(view ->
                startActivity(ProductListActivity.forBrand(this, key)));
    }

    private void bindSearch() {
        SearchView search = findViewById(R.id.search_view_home);
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                startActivity(ProductListActivity.forSearch(HomeActivity.this, text));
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
        content.setVisibility(sections.data == null ? View.GONE : View.VISIBLE);
        if (sections.isLoading()) {
            state.showLoading();
        } else if (sections.error != null) {
            state.showError(sections.error, viewModel::load);
        } else {
            state.hide();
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
