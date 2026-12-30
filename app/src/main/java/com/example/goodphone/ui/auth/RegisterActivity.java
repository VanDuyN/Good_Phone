package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.ActivityRegisterBinding;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class RegisterActivity extends AppCompatActivity {
    private ActivityRegisterBinding binding;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.registering);
        RegisterViewModel viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        binding.btnRegister.setOnClickListener(view -> {
            Requests.Register form = readForm();
            if (viewModel.validate(form)) {
                Dialogs.confirm(this, R.string.register_confirm_title,
                        R.string.register_confirm_detail, R.string.register,
                        () -> viewModel.register(form));
            }
        });
        binding.loginNow.setOnClickListener(view -> finish());

        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.registered().observe(this, event -> {
            User user = event.take();
            if (user != null) {
                Toast.makeText(this, R.string.register_done, Toast.LENGTH_SHORT).show();
                Navigator.start(this, user);
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }

    private Requests.Register readForm() {
        Requests.Register form = new Requests.Register();
        form.email = trimmed(binding.edtEmailRe);
        form.firstName = trimmed(binding.edtTenRe);
        form.lastName = trimmed(binding.edtHoRe);
        form.phone = trimmed(binding.edtSdtRe);
        // Spaces are allowed in a password, so it is sent exactly as typed.
        form.password = binding.edtPassRe.getText().toString();
        return form;
    }

    private String trimmed(EditText field) {
        return field.getText().toString().trim();
    }
}
