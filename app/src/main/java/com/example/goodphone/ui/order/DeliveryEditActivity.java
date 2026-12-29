package com.example.goodphone.ui.order;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.ActivityDeliveryEditBinding;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** The form that corrects where an order goes. */
@AndroidEntryPoint
public class DeliveryEditActivity extends AppCompatActivity {
    private ActivityDeliveryEditBinding binding;
    private DeliveryEditViewModel viewModel;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeliveryEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.delivery_saving);
        viewModel = new ViewModelProvider(this).get(DeliveryEditViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.delivery_edit);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnSaveDelivery.setOnClickListener(view -> viewModel.save(form()));
        // After a rotation this runs in onStart; Android puts back what was typed after that.
        viewModel.order().observe(this, this::show);
        viewModel.problem().observe(this, this::reject);
        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.saved().observe(this, event -> {
            if (event.take() != null) {
                Toast.makeText(this, R.string.delivery_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void show(UiState<Order> loaded) {
        binding.deliveryForm.setVisibility(loaded.data == null ? View.GONE : View.VISIBLE);
        if (loaded.isLoading()) {
            binding.deliveryState.showLoading();
        } else if (loaded.error != null) {
            binding.deliveryState.showError(loaded.error, viewModel::load);
        } else {
            binding.deliveryState.hide();
            fill(loaded.data);
        }
    }

    private void fill(Order order) {
        binding.edtRecipient.setText(order.recipientName);
        binding.edtPhone.setText(order.phone);
        binding.edtNote.setText(order.note);
        if (order.shippingAddress != null) {
            binding.edtDistrict.setText(order.shippingAddress.district);
            binding.edtWard.setText(order.shippingAddress.ward);
            binding.edtStreet.setText(order.shippingAddress.street);
        }
    }

    private CheckoutForm form() {
        return new CheckoutForm(typed(binding.edtRecipient), typed(binding.edtPhone),
                typed(binding.edtDistrict), typed(binding.edtWard), typed(binding.edtStreet),
                typed(binding.edtNote));
    }

    private void reject(CheckoutForm.Problem problem) {
        switch (problem) {
            case NAME:
                reject(binding.edtRecipient, R.string.checkout_name_invalid);
                break;
            case PHONE:
                reject(binding.edtPhone, R.string.invalid_phone);
                break;
            case DISTRICT:
                reject(binding.edtDistrict, R.string.address_part_invalid);
                break;
            case WARD:
                reject(binding.edtWard, R.string.address_part_invalid);
                break;
            case STREET:
                reject(binding.edtStreet, R.string.address_part_invalid);
                break;
            case NOTE:
                reject(binding.edtNote, R.string.checkout_note_invalid);
                break;
            default:
        }
    }

    private void reject(EditText field, @StringRes int message) {
        field.setError(getString(message));
        field.requestFocus();
    }

    private static String typed(EditText field) {
        return field.getText().toString();
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
