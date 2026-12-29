package com.example.goodphone.ui.profile;

import android.content.Intent;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.User;
import com.example.goodphone.ui.auth.LoginActivity;
import com.example.goodphone.ui.auth.StartScreen;
import com.example.goodphone.ui.common.Dialogs;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class InfoProfileFragment extends Fragment {
    private ProfileViewModel viewModel;

    public InfoProfileFragment() {
        super(R.layout.fragment_info_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        viewModel.user().observe(getViewLifecycleOwner(), user -> showUser(view, user));
        viewModel.address().observe(getViewLifecycleOwner(), address -> showAddress(view, address));
    }

    private void showUser(View view, @Nullable User user) {
        LinearLayout sessionButton = view.findViewById(R.id.btn_LogOut_Profile);
        if (user == null) {
            view.findViewById(R.id.img_Logout).setVisibility(View.GONE);
            ((TextView) view.findViewById(R.id.tv_Logout)).setText(R.string.sign_in);
            sessionButton.setGravity(Gravity.CENTER);
            sessionButton.setBackgroundResource(R.drawable.bg_line_green);
            sessionButton.setOnClickListener(button ->
                    startActivity(new Intent(requireContext(), LoginActivity.class)));
            return;
        }
        setText(view, R.id.tv_LastName_Profile, user.lastName);
        setText(view, R.id.tv_FirstName_Profile, user.firstName);
        setText(view, R.id.tv_Email_Profile, user.email);
        setText(view, R.id.tv_PhoneNumber_Profile, user.phone);
        setText(view, R.id.tv_Role_Profile,
                getString(user.isAdmin() ? R.string.role_admin : R.string.role_customer));
        sessionButton.setOnClickListener(button -> Dialogs.confirm(requireContext(),
                R.string.logout_title, R.string.logout_detail, R.string.confirm, this::logout));
    }

    private void logout() {
        viewModel.logout();
        StartScreen.open(requireActivity(), null);
    }

    private static void showAddress(View view, @Nullable Address address) {
        setText(view, R.id.tv_Address_Profile, address == null ? "" : address.singleLine());
    }

    private static void setText(View view, int id, String text) {
        ((TextView) view.findViewById(id)).setText(text);
    }
}
