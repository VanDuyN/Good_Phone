package com.example.goodphone.ui.admin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.profile.ProfileActivity;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AdminHomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);
        open(R.id.btnQLSP, AdminProductsActivity.class);
        open(R.id.btn_Shipping, AdminOrdersActivity.class);
        open(R.id.btn_Profile_Admin, ProfileActivity.class);
        findViewById(R.id.btnQLKH).setOnClickListener(view ->
                Toast.makeText(this, R.string.customers_not_available, Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_Logout).setOnClickListener(view -> Dialogs.confirm(this,
                R.string.logout_title, R.string.logout_detail, R.string.confirm, this::logout));
    }

    private void open(int button, Class<?> screen) {
        findViewById(button).setOnClickListener(view -> startActivity(new Intent(this, screen)));
    }

    private void logout() {
        new ViewModelProvider(this).get(AdminHomeViewModel.class).logout();
        startActivity(new Intent(this, LoginActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK));
    }
}
