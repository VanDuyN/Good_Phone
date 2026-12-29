package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;

import java.util.List;

public class AdminProductsActivity extends AppCompatActivity
        implements AdminProductAdapter.Listener {

    private AdminProductsViewModel viewModel;
    private AdminProductAdapter adapter;
    private RecyclerView list;
    private StateView state;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_qlsanpham);
        viewModel = ViewModels.get(this, AdminProductsViewModel.class,
                () -> new AdminProductsViewModel(AppContainer.of(this).products));
        state = findViewById(R.id.admin_products_state);
        adapter = new AdminProductAdapter(this);
        list = findViewById(R.id.rcv_sanpham);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.addItemDecoration(new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        list.setAdapter(adapter);
        list.addOnScrollListener(new LoadMoreListener(viewModel));

        findViewById(R.id.btn_Exit_QLSP).setOnClickListener(view -> finish());
        findViewById(R.id.btnRefresh).setOnClickListener(view -> viewModel.reload());
        findViewById(R.id.btn_Add_Product).setOnClickListener(
                view -> startActivity(ProductEditActivity.create(this)));
        SearchInput.bind(findViewById(R.id.search_view_admin), viewModel::search);
        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Back from the edit screen, where a product may have changed. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void show(UiState<List<ProductSummary>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        list.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            state.showEmpty(R.string.no_products);
        } else {
            state.hide();
        }
    }

    @Override
    public void onEdit(ProductSummary product) {
        startActivity(ProductEditActivity.edit(this, product.id));
    }

    @Override
    public void onDelete(ProductSummary product) {
        Dialogs.confirm(this, R.string.product_delete_title,
                getString(R.string.product_delete_detail, product.name), R.string.confirm,
                () -> viewModel.delete(product));
    }
}
