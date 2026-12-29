package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.ActivityLoginBinding;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LoginActivity extends AppCompatActivity {
    private ActivityLoginBinding binding;
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        busyDialog = new BusyDialog(this, R.string.signing_in);
        LoginViewModel viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        EditText email = binding.edtEmailLogin;
        EditText password = binding.edtPassLogin;
        binding.btnLogin.setOnClickListener(view ->
                viewModel.login(email.getText().toString(), password.getText().toString()));
        binding.forgotPassword.setOnClickListener(view -> Navigator.openPasswordReset(this));
        binding.registerNow.setOnClickListener(view ->
                Navigator.openRegister(this));

        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_SHORT).show();
            }
        });
        viewModel.signedIn().observe(this, event -> {
            User user = event.take();
            if (user != null) {
                Navigator.start(this, user);
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
