package com.example.goodphone.ui.cart;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.AppContainer;
import com.example.goodphone.Payment;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;
import com.example.goodphone.ui.home.HomeActivity;

import java.util.ArrayList;

public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {
    private CartViewModel viewModel;
    private CartAdapter adapter;
    private RecyclerView list;
    private StateView state;
    private CheckBox selectAll;
    private Button order;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_cart);
        viewModel = ViewModels.get(this, CartViewModel.class,
                () -> new CartViewModel(AppContainer.of(this).cart));
        state = findViewById(R.id.cart_state);
        selectAll = findViewById(R.id.checkbox_Select_All);
        order = findViewById(R.id.btn_Oder_Cart);
        adapter = new CartAdapter(viewModel.selection(), this);
        list = findViewById(R.id.rcv_Cart);
        list.setLayoutManager(new LinearLayoutManager(this));
        list.setAdapter(adapter);

        selectAll.setOnClickListener(view -> viewModel.tickAll(selectAll.isChecked()));
        order.setOnClickListener(view -> checkOut());
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.navigation_bar, new BottomBarFragment()).commit();
        }
        viewModel.cart().observe(this, this::show);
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
        viewModel.load();
    }

    private void show(UiState<Cart> loaded) {
        Cart cart = loaded.data;
        boolean filled = cart != null && !cart.items.isEmpty();
        list.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::load);
        } else if (!filled) {
            state.showEmpty(R.string.cart_empty, R.string.cart_empty_action, this::goShopping);
        } else {
            state.hide();
        }
        if (cart != null) {
            adapter.show(cart.items);
        }
        selectAll.setEnabled(filled);
        selectAll.setChecked(filled && viewModel.selection().isAll(cart));
        ((TextView) findViewById(R.id.priceTemp)).setText(
                Money.format(cart == null ? 0 : viewModel.selection().total(cart)));
    }

    private void goShopping() {
        startActivity(new Intent(this, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        finish();
    }

    private void checkOut() {
        if (viewModel.selection().isEmpty()) {
            Toast.makeText(this, R.string.cart_nothing_selected, Toast.LENGTH_SHORT).show();
            return;
        }
        startActivity(new Intent(this, Payment.class).putStringArrayListExtra("listId",
                new ArrayList<>(viewModel.selection().productIds())));
    }

    @Override
    public void onTick(CartLine line, boolean ticked) {
        viewModel.tick(line, ticked);
    }

    @Override
    public void onIncrease(CartLine line) {
        viewModel.increase(line);
    }

    @Override
    public void onDecrease(CartLine line) {
        if (line.quantity == 1) {
            onRemove(line);
        } else {
            viewModel.decrease(line);
        }
    }

    @Override
    public void onRemove(CartLine line) {
        Dialogs.confirm(this, R.string.cart_remove_title,
                getString(R.string.cart_remove_detail, line.product.name), R.string.confirm,
                () -> viewModel.remove(line));
    }
}
