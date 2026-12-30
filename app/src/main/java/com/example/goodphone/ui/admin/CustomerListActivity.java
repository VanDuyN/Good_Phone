package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.DividerItemDecoration;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.databinding.ActivityCustomerListBinding;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.LoadMoreListener;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.PullToRefresh;
import com.example.goodphone.ui.common.SearchInput;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

import java.util.List;

/** Who shops here. A tap opens one customer; the button closes the account. */
@AndroidEntryPoint
public class CustomerListActivity extends AppCompatActivity {
    private ActivityCustomerListBinding binding;
    private CustomerListViewModel viewModel;
    private CustomerAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCustomerListBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CustomerListViewModel.class);
        adapter = new CustomerAdapter(new CustomerAdapter.Listener() {
            @Override
            public void onOpen(@NonNull Customer customer) {
                Navigator.openCustomer(CustomerListActivity.this, customer.id);
            }

            @Override
            public void onToggleBlocked(@NonNull Customer customer) {
                askToBlock(customer);
            }
        });
        binding.titleBar.tvTitle.setText(R.string.admin_customers);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.customerList.setLayoutManager(new LinearLayoutManager(this));
        binding.customerList.addItemDecoration(
                new DividerItemDecoration(this, DividerItemDecoration.VERTICAL));
        binding.customerList.setAdapter(adapter);
        binding.customerList.addOnScrollListener(new LoadMoreListener(viewModel));
        PullToRefresh.bind(this, binding.refresh, viewModel);
        SearchInput.bind(binding.customerSearch, viewModel::search);
        binding.cbTopSpending.setOnCheckedChangeListener(
                (box, checked) -> viewModel.putTopSpendingFirst(checked));
        binding.cbBlocked.setOnCheckedChangeListener(
                (box, checked) -> viewModel.showBlockedOnly(checked));

        viewModel.items().observe(this, this::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
    }

    /** Back from a customer, whose account may have been closed there. */
    @Override
    protected void onRestart() {
        super.onRestart();
        viewModel.refresh();
    }

    private void askToBlock(Customer customer) {
        if (customer.isBlocked) {
            viewModel.setBlocked(customer, false);
        } else {
            Dialogs.confirm(this, R.string.customer_block_title, R.string.customer_block_detail,
                    R.string.customer_block, () -> viewModel.setBlocked(customer, true));
        }
    }

    private void show(UiState<List<Customer>> loaded) {
        boolean filled = loaded.data != null && !loaded.data.isEmpty();
        binding.refresh.setVisibility(filled ? View.VISIBLE : View.GONE);
        adapter.submitList(filled ? loaded.data : null);
        if (loaded.isLoading()) {
            binding.customerState.showLoading();
        } else if (loaded.error != null) {
            binding.customerState.showError(loaded.error, viewModel::reload);
        } else if (!filled) {
            binding.customerState.showEmpty(viewModel.isNarrowed()
                    ? R.string.customers_not_found : R.string.customers_empty);
        } else {
            binding.customerState.hide();
        }
    }
}
