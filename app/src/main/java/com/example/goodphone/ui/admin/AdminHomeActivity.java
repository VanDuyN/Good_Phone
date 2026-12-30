package com.example.goodphone.ui.admin;

import android.os.Bundle;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.databinding.ActivityAdminHomeBinding;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AdminHomeActivity extends AppCompatActivity {
    private ActivityAdminHomeBinding binding;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityAdminHomeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        binding.btnQLSP.setOnClickListener(
                view -> Navigator.openAdminProducts(this));
        binding.btnShipping.setOnClickListener(
                view -> Navigator.openAdminOrders(this));
        binding.btnProfileAdmin.setOnClickListener(
                view -> Navigator.openProfile(this));
        binding.btnQLKH.setOnClickListener(
                view -> Navigator.openCustomers(this));
        binding.btnStats.setOnClickListener(view -> Navigator.openStats(this));
        binding.btnReviews.setOnClickListener(view -> Navigator.openAllReviews(this));
        binding.btnChats.setOnClickListener(view -> Navigator.openChats(this));
        binding.btnDiscounts.setOnClickListener(view -> Navigator.openDiscounts(this));
        binding.btnLogout.setOnClickListener(view -> Dialogs.confirm(this,
                R.string.logout_title, R.string.logout_detail, R.string.confirm, this::logout));
    }

    private void logout() {
        new ViewModelProvider(this).get(AdminHomeViewModel.class).logout();
        Navigator.startAtLogin(this);
    }
}
