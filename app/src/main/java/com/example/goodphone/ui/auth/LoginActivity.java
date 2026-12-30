package com.example.goodphone.ui.auth;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.domain.Validators;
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
        binding.btnLogin.setOnClickListener(view -> {
            clearErrors();
            viewModel.login(email.getText().toString(), password.getText().toString());
        });
        clearWhenEdited(email, binding.tvEmailError);
        clearWhenEdited(password, binding.tvPasswordError);
        email.setOnFocusChangeListener((view, focused) -> {
            if (!focused) {
                checkEmail();
            }
        });
        binding.forgotPassword.setOnClickListener(view -> Navigator.openPasswordReset(this));
        binding.registerNow.setOnClickListener(view ->
                Navigator.openRegister(this));

        viewModel.busy().observe(this, busyDialog::show);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                showError(text);
            }
        });
        viewModel.signedIn().observe(this, event -> {
            User user = event.take();
            if (user != null) {
                Navigator.start(this, user);
            }
        });
    }

    /** Shows what is wrong next to the field it is about, or above the button. */
    private void showError(@StringRes int text) {
        if (text == R.string.invalid_email) {
            refuse(binding.edtEmailLogin, binding.tvEmailError, text);
        } else if (text == R.string.invalid_password) {
            refuse(binding.edtPassLogin, binding.tvPasswordError, text);
        } else {
            show(binding.tvLoginError, text);
        }
    }

    /** Speaks up once the field is left; an empty one is only refused by the button. */
    private void checkEmail() {
        String typed = binding.edtEmailLogin.getText().toString();
        if (!typed.trim().isEmpty() && !Validators.isEmail(typed)) {
            show(binding.tvEmailError, R.string.invalid_email);
            binding.edtEmailLogin.setActivated(true);
        }
    }

    private void refuse(EditText field, TextView reason, @StringRes int text) {
        show(reason, text);
        field.setActivated(true);
        field.requestFocus();
    }

    private void show(TextView reason, @StringRes int text) {
        reason.setText(text);
        reason.setVisibility(View.VISIBLE);
    }

    private void clearErrors() {
        binding.edtEmailLogin.setActivated(false);
        binding.edtPassLogin.setActivated(false);
        binding.tvEmailError.setVisibility(View.GONE);
        binding.tvPasswordError.setVisibility(View.GONE);
        binding.tvLoginError.setVisibility(View.GONE);
    }

    /** What is wrong with the other field stays wrong. */
    private void clearWhenEdited(EditText field, TextView reason) {
        field.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
                // Only what is typed matters.
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
                field.setActivated(false);
                reason.setVisibility(View.GONE);
                binding.tvLoginError.setVisibility(View.GONE);
            }

            @Override
            public void afterTextChanged(Editable text) {
                // Only what is typed matters.
            }
        });
    }

    @Override
    protected void onDestroy() {
        busyDialog.dismiss();
        super.onDestroy();
    }
}
