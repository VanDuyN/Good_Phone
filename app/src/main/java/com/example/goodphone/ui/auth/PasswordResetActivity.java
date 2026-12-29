package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityPasswordResetBinding;
import com.example.goodphone.ui.common.BusyDialog;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class PasswordResetActivity extends AppCompatActivity {
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityPasswordResetBinding binding =
                ActivityPasswordResetBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.reset_working);
        PasswordResetViewModel viewModel =
                new ViewModelProvider(this).get(PasswordResetViewModel.class);

        binding.titleBar.tvTitle.setText(R.string.reset_title);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnSendCode.setOnClickListener(view ->
                viewModel.sendCode(binding.edtEmail.getText().toString()));
        binding.btnOtherEmail.setOnClickListener(view -> viewModel.startAgain());
        binding.btnReset.setOnClickListener(view -> viewModel.reset(
                binding.edtCode.getText().toString(),
                binding.edtNewPassword.getText().toString(),
                binding.edtRepeatPassword.getText().toString()));

        viewModel.sentTo().observe(this, email -> {
            binding.emailStep.setVisibility(email == null ? View.VISIBLE : View.GONE);
            binding.codeStep.setVisibility(email == null ? View.GONE : View.VISIBLE);
            if (email != null) {
                binding.tvCodeSent.setText(getString(R.string.reset_code_sent, email));
            }
        });
        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.done().observe(this, event -> {
            if (event.take() != null) {
                // The login screen is the one underneath.
                Toast.makeText(this, R.string.reset_done, Toast.LENGTH_LONG).show();
                finish();
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
