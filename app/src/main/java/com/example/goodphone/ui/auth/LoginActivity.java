package com.example.goodphone.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.ViewModels;

public class LoginActivity extends AppCompatActivity {
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.log_in);
        busyDialog = new BusyDialog(this, R.string.signing_in);
        LoginViewModel viewModel = ViewModels.get(this, LoginViewModel.class,
                () -> new LoginViewModel(AppContainer.of(this).auth));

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
