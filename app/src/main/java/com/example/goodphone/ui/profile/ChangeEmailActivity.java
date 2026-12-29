package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityChangeEmailBinding;
import com.example.goodphone.ui.common.BusyDialog;

import dagger.hilt.android.AndroidEntryPoint;

/** Asks for the new address, then for the code mailed to it. */
@AndroidEntryPoint
public class ChangeEmailActivity extends AppCompatActivity {
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityChangeEmailBinding binding =
                ActivityChangeEmailBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.reset_working);
        ChangeEmailViewModel viewModel =
                new ViewModelProvider(this).get(ChangeEmailViewModel.class);

        binding.titleBar.tvTitle.setText(R.string.email_change);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnSendCode.setOnClickListener(view -> viewModel.sendCode(
                binding.edtEmail.getText().toString(),
                binding.edtPassword.getText().toString()));
        binding.btnOtherEmail.setOnClickListener(view -> viewModel.startAgain());
        binding.btnConfirm.setOnClickListener(view ->
                viewModel.confirm(binding.edtCode.getText().toString()));

        viewModel.sentTo().observe(this, email -> {
            binding.emailStep.setVisibility(email == null ? View.VISIBLE : View.GONE);
            binding.codeStep.setVisibility(email == null ? View.GONE : View.VISIBLE);
            if (email != null) {
                binding.tvCodeSent.setText(getString(R.string.email_code_sent, email));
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
                // The account security screen is the one underneath.
                Toast.makeText(this, R.string.email_changed, Toast.LENGTH_LONG).show();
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
