package com.example.goodphone.ui.profile;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityAccountSecurityBinding;
import com.example.goodphone.databinding.DialogPasswordBinding;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.profile.AccountSecurityViewModel.Outcome;

import dagger.hilt.android.AndroidEntryPoint;

/** Changes the password, leads to the change of email, and deletes the account. */
@AndroidEntryPoint
public class AccountSecurityActivity extends AppCompatActivity {
    private AccountSecurityViewModel viewModel;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivityAccountSecurityBinding binding =
                ActivityAccountSecurityBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.password_changing);
        viewModel = new ViewModelProvider(this).get(AccountSecurityViewModel.class);

        binding.titleBar.tvTitle.setText(R.string.account_security);
        binding.titleBar.btnBack.setOnClickListener(view -> finish());
        binding.btnChangePassword.setOnClickListener(view -> viewModel.changePassword(
                binding.edtCurrentPassword.getText().toString(),
                binding.edtNewPassword.getText().toString(),
                binding.edtRepeatPassword.getText().toString()));
        binding.btnChangeEmail.setOnClickListener(view -> Navigator.openChangeEmail(this));
        binding.deleteAccountSection.setVisibility(
                viewModel.canDelete() ? View.VISIBLE : View.GONE);
        binding.btnDeleteAccount.setOnClickListener(view -> askToDelete());

        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
        viewModel.outcome().observe(this, event -> {
            Outcome outcome = event.take();
            if (outcome != null) {
                leave(outcome);
            }
        });
    }

    private void askToDelete() {
        Dialog dialog = Dialogs.create(this);
        DialogPasswordBinding views = Dialogs.setContent(dialog, DialogPasswordBinding::inflate);
        views.btnKeep.setOnClickListener(view -> dialog.dismiss());
        views.btnDelete.setOnClickListener(view -> {
            dialog.dismiss();
            viewModel.deleteAccount(views.edtPassword.getText().toString());
        });
        dialog.show();
    }

    private void leave(Outcome outcome) {
        switch (outcome) {
            case PASSWORD_CHANGED:
                Toast.makeText(this, R.string.password_changed, Toast.LENGTH_LONG).show();
                finish();
                break;
            case PASSWORD_CHANGED_SIGNED_OUT:
                Toast.makeText(this, R.string.password_changed_sign_in, Toast.LENGTH_LONG).show();
                Navigator.startAtLoginOverHome(this);
                break;
            default:
                Toast.makeText(this, R.string.account_deleted, Toast.LENGTH_LONG).show();
                Navigator.start(this, null);
        }
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
