package com.example.goodphone.ui.admin;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AdminHomeActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin_home);
        findViewById(R.id.btnQLSP).setOnClickListener(
                view -> Navigator.openAdminProducts(this));
        findViewById(R.id.btn_Shipping).setOnClickListener(
                view -> Navigator.openAdminOrders(this));
        findViewById(R.id.btn_Profile_Admin).setOnClickListener(
                view -> Navigator.openProfile(this));
        findViewById(R.id.btnQLKH).setOnClickListener(view ->
                Toast.makeText(this, R.string.customers_not_available, Toast.LENGTH_SHORT).show());
        findViewById(R.id.btn_Logout).setOnClickListener(view -> Dialogs.confirm(this,
                R.string.logout_title, R.string.logout_detail, R.string.confirm, this::logout));
    }

    private void logout() {
        new ViewModelProvider(this).get(AdminHomeViewModel.class).logout();
        Navigator.startAtLogin(this);
    }
}
