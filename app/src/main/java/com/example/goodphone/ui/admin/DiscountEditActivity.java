package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityDiscountEditBinding;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.ui.common.BusyDialog;

import dagger.hilt.android.AndroidEntryPoint;

/** The form for a new discount code, or for the limits of one that exists. */
@AndroidEntryPoint
public class DiscountEditActivity extends AppCompatActivity {
    private ActivityDiscountEditBinding binding;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDiscountEditBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.discount_saving);
        DiscountEditViewModel viewModel =
                new ViewModelProvider(this).get(DiscountEditViewModel.class);
        DiscountForm existing = viewModel.existing();
        binding.titleBar.tvTitle.setText(
                existing == null ? R.string.discount_add : R.string.discount_edit);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.rbPercent.setOnCheckedChangeListener((button, checked) ->
                binding.groupMaxAmount.setVisibility(checked ? View.VISIBLE : View.GONE));
        binding.btnSaveDiscount.setOnClickListener(view -> viewModel.save(form()));

        if (existing != null) {
            lockWhatWasAnnounced();
            if (savedInstanceState == null) {
                fill(existing);
            }
        }
        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.saved().observe(this, event -> {
            if (event.take() != null) {
                Toast.makeText(this, R.string.discount_saved, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
    }

    private void lockWhatWasAnnounced() {
        binding.edtCode.setEnabled(false);
        binding.rbPercent.setEnabled(false);
        binding.rbAmount.setEnabled(false);
        binding.edtValue.setEnabled(false);
    }

    private void fill(DiscountForm form) {
        binding.edtCode.setText(form.code);
        binding.rbPercent.setChecked(form.percent);
        binding.rbAmount.setChecked(!form.percent);
        binding.edtValue.setText(form.value);
        binding.edtMaxAmount.setText(form.maxAmount);
        binding.edtMinSubtotal.setText(form.minSubtotal);
        binding.edtStartsOn.setText(form.startsOn);
        binding.edtEndsOn.setText(form.endsOn);
        binding.edtMaxUses.setText(form.maxUses);
        binding.cbOnce.setChecked(form.oncePerCustomer);
    }

    private DiscountForm form() {
        DiscountForm form = new DiscountForm();
        form.code = textOf(binding.edtCode);
        form.percent = binding.rbPercent.isChecked();
        form.value = textOf(binding.edtValue);
        form.maxAmount = textOf(binding.edtMaxAmount);
        form.minSubtotal = textOf(binding.edtMinSubtotal);
        form.startsOn = textOf(binding.edtStartsOn);
        form.endsOn = textOf(binding.edtEndsOn);
        form.maxUses = textOf(binding.edtMaxUses);
        form.oncePerCustomer = binding.cbOnce.isChecked();
        return form;
    }

    private static String textOf(EditText field) {
        return field.getText().toString();
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
