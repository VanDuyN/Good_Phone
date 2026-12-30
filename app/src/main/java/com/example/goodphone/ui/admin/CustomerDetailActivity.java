package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.databinding.ActivityCustomerDetailBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** One customer: how to reach them, what they bought, and whether they may sign in. */
@AndroidEntryPoint
public class CustomerDetailActivity extends AppCompatActivity {
    private ActivityCustomerDetailBinding binding;
    private CustomerDetailViewModel viewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerDetailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CustomerDetailViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.customer_detail);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());

        viewModel.customer().observe(this, this::show);
        viewModel.busy().observe(this, busy -> binding.btnBlock.setEnabled(!busy));
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Back from the orders, one of which may have been completed there. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void show(UiState<Customer> loaded) {
        binding.customerContent.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.customerState.showLoading();
        } else if (loaded.error != null) {
            binding.customerState.showError(loaded.error, viewModel::load);
        } else {
            binding.customerState.hide();
            show(loaded.data);
        }
    }

    private void show(Customer customer) {
        binding.tvName.setText(customer.isBlocked
                ? getString(R.string.customer_blocked, customer.fullName()) : customer.fullName());
        binding.tvSince.setText(getString(
                R.string.customer_since, Timestamps.format(customer.createdAt)));
        binding.tvEmail.setText(customer.email);
        binding.tvPhone.setText(customer.phone);
        binding.tvOrders.setText(String.valueOf(customer.orderCount));
        binding.tvSpent.setText(Money.format(customer.totalSpent));
        binding.btnOrders.setOnClickListener(view ->
                Navigator.openCustomerOrders(this, customer.id, customer.fullName()));
        binding.btnChat.setOnClickListener(view ->
                Navigator.openCustomerChat(this, customer.id, customer.fullName()));
        binding.tvBlockExplained.setText(customer.isBlocked
                ? R.string.customer_unblock_detail : R.string.customer_block_detail);
        binding.btnBlock.setText(customer.isBlocked
                ? R.string.customer_unblock_account : R.string.customer_block_account);
        binding.btnBlock.setOnClickListener(view -> askToBlock(customer));
    }

    private void askToBlock(Customer customer) {
        if (customer.isBlocked) {
            viewModel.setBlocked(false);
        } else {
            Dialogs.confirm(this, R.string.customer_block_title, R.string.customer_block_detail,
                    R.string.customer_block, () -> viewModel.setBlocked(true));
        }
    }
}
