package com.example.goodphone.ui.cart;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.databinding.ActivityCartBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class CartActivity extends AppCompatActivity implements CartAdapter.Listener {
    private ActivityCartBinding binding;
    private CartViewModel viewModel;
    private CartAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CartViewModel.class);
        adapter = new CartAdapter(this);
        binding.rcvCart.setLayoutManager(new LinearLayoutManager(this));
        binding.rcvCart.setAdapter(adapter);

        binding.checkboxSelectAll.setOnClickListener(view ->
                viewModel.tickAll(binding.checkboxSelectAll.isChecked()));
        binding.btnClearCart.setOnClickListener(view -> Dialogs.confirm(this,
                R.string.cart_clear, R.string.cart_clear_detail, R.string.cart_clear,
                viewModel::clear));
        binding.btnOderCart.setOnClickListener(view -> checkOut());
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
        binding.rcvCart.setVisibility(filled ? View.VISIBLE : View.GONE);
        if (loaded.isLoading()) {
            binding.cartState.showLoading();
        } else if (loaded.error != null) {
            binding.cartState.showError(loaded.error, viewModel::load);
        } else if (!filled) {
            binding.cartState.showEmpty(
                    R.string.cart_empty, R.string.cart_empty_action, this::goShopping);
        } else {
            binding.cartState.hide();
        }
        if (cart != null) {
            adapter.show(cart.items, viewModel.selection());
        }
        binding.btnClearCart.setVisibility(filled ? View.VISIBLE : View.GONE);
        binding.checkboxSelectAll.setEnabled(filled);
        binding.checkboxSelectAll.setChecked(filled && viewModel.selection().isAll(cart));
        boolean ticked = filled && !viewModel.selection().isEmpty();
        binding.btnOderCart.setEnabled(ticked);
        binding.tvCartReason.setVisibility(filled && !ticked ? View.VISIBLE : View.GONE);
        binding.priceTemp.setText(
                Money.format(cart == null ? 0 : viewModel.selection().total(cart)));
    }

    private void goShopping() {
        Navigator.backToHome(this);
        finish();
    }

    private void checkOut() {
        Navigator.checkOutCart(this, viewModel.selection().productIds());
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
