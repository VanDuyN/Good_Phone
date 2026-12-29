package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityDiscountCreateBinding;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.ui.common.BusyDialog;

import dagger.hilt.android.AndroidEntryPoint;

/** The form for a new discount code. */
@AndroidEntryPoint
public class DiscountCreateActivity extends AppCompatActivity {
    private ActivityDiscountCreateBinding binding;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDiscountCreateBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.discount_saving);
        DiscountCreateViewModel viewModel =
                new ViewModelProvider(this).get(DiscountCreateViewModel.class);
        binding.titleBar.tvTitle.setText(R.string.discount_add);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.rbPercent.setOnCheckedChangeListener((button, checked) ->
                binding.groupMaxAmount.setVisibility(checked ? View.VISIBLE : View.GONE));
        binding.btnSaveDiscount.setOnClickListener(view -> viewModel.create(form()));

        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.created().observe(this, event -> {
            if (event.take() != null) {
                Toast.makeText(this, R.string.discount_created, Toast.LENGTH_SHORT).show();
                finish();
            }
        });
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
