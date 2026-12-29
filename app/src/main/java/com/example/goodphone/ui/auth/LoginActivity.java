package com.example.goodphone.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.ui.common.BusyDialog;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class LoginActivity extends AppCompatActivity {
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.log_in);
        busyDialog = new BusyDialog(this, R.string.signing_in);
        LoginViewModel viewModel = new ViewModelProvider(this).get(LoginViewModel.class);

        EditText email = findViewById(R.id.edtEmailLogin);
        EditText password = findViewById(R.id.edtPassLogin);
        findViewById(R.id.btnLogin).setOnClickListener(view ->
                viewModel.login(email.getText().toString(), password.getText().toString()));
        findViewById(R.id.RegisterNow).setOnClickListener(view ->
                startActivity(new Intent(this, RegisterActivity.class)));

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
                StartScreen.open(this, user);
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
