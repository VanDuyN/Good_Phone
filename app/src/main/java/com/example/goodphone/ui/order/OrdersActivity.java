package com.example.goodphone.ui.order;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ActivityOrdersBinding;
import com.example.goodphone.databinding.DialogOrderLookupBinding;
import com.example.goodphone.domain.Validators;
import com.example.goodphone.ui.common.BottomBarFragment;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

/** The customer's orders. Guests look an order up by its code and phone number instead. */
@AndroidEntryPoint
public class OrdersActivity extends OrderListActivity {
    private ActivityOrdersBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding.btnOrderLookup.setOnClickListener(view -> lookUp());
        if (savedInstanceState == null) {
            getSupportFragmentManager().beginTransaction()
                    .replace(R.id.navigation_bar, new BottomBarFragment()).commit();
        }
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (((CustomerOrdersViewModel) viewModel).isSignedIn()) {
            viewModel.refresh();
        } else {
            binding.orderState.showEmpty(
                    R.string.orders_guest, R.string.order_lookup_title, this::lookUp);
            binding.linearLayout.setVisibility(View.GONE);
        }
    }

    private void lookUp() {
        Dialog dialog = Dialogs.create(this);
        DialogOrderLookupBinding views =
                Dialogs.setContent(dialog, DialogOrderLookupBinding::inflate);
        EditText code = views.edtLookupCode;
        EditText phone = views.edtLookupPhone;
        views.btnLookupClose.setOnClickListener(view -> dialog.dismiss());
        views.btnLookup.setOnClickListener(view -> {
            String typedCode = code.getText().toString().trim();
            String typedPhone = phone.getText().toString().trim();
            if (typedCode.isEmpty()) {
                code.setError(getString(R.string.order_lookup_code_missing));
            } else if (!Validators.isPhone(typedPhone)) {
                phone.setError(getString(R.string.invalid_phone));
            } else {
                dialog.dismiss();
                Navigator.lookUpOrder(this, typedCode, typedPhone);
            }
        });
        dialog.show();
    }

    @NonNull
    @Override
    protected OrderListViews inflateViews() {
        binding = ActivityOrdersBinding.inflate(getLayoutInflater());
        return new OrderListViews(binding);
    }

    @NonNull
    @Override
    protected Class<CustomerOrdersViewModel> viewModelType() {
        return CustomerOrdersViewModel.class;
    }

    @Override
    protected boolean isStaff() {
        return false;
    }

    @Override
    protected int proceedDetail(@NonNull Order order) {
        return R.string.order_received_detail;
    }
}
