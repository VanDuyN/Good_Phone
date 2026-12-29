package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class RegisterActivity extends AppCompatActivity {
    private BusyDialog busyDialog;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);
        busyDialog = new BusyDialog(this, R.string.registering);
        RegisterViewModel viewModel = new ViewModelProvider(this).get(RegisterViewModel.class);

        findViewById(R.id.btnRegister).setOnClickListener(view -> {
            Requests.Register form = readForm();
            if (viewModel.validate(form)) {
                Dialogs.confirm(this, R.string.register_confirm_title,
                        R.string.register_confirm_detail, R.string.confirm,
                        () -> viewModel.register(form));
            }
        });
        findViewById(R.id.LoginNow).setOnClickListener(view -> finish());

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
        form.email = trimmed(R.id.edtEmailRe);
        form.firstName = trimmed(R.id.edtTenRe);
        form.lastName = trimmed(R.id.edtHoRe);
        form.phone = trimmed(R.id.edtSdtRe);
        // Spaces are allowed in a password, so it is sent exactly as typed.
        form.password = ((EditText) findViewById(R.id.edtPassRe)).getText().toString();
        return form;
    }

    private String trimmed(int id) {
        return ((EditText) findViewById(id)).getText().toString().trim();
    }
}
