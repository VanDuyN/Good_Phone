package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.FragmentInfoProfileBinding;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;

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
        FragmentInfoProfileBinding binding = FragmentInfoProfileBinding.bind(view);
        binding.btnAccountSecurity.setOnClickListener(
                button -> Navigator.openAccountSecurity(requireContext()));
        binding.btnFavourites.setOnClickListener(
                button -> Navigator.openFavourites(requireContext()));
        binding.btnSupportChat.setOnClickListener(
                button -> Navigator.openSupportChat(requireContext()));
        viewModel.user().observe(getViewLifecycleOwner(), user -> showUser(binding, user));
        viewModel.address().observe(getViewLifecycleOwner(), address ->
                binding.tvAddressProfile.setText(address == null ? "" : address.singleLine()));
    }

    private void showUser(FragmentInfoProfileBinding binding, @Nullable User user) {
        LinearLayout sessionButton = binding.btnLogOutProfile;
        binding.btnAccountSecurity.setVisibility(user == null ? View.GONE : View.VISIBLE);
        binding.btnFavourites.setVisibility(user == null ? View.GONE : View.VISIBLE);
        // Staff have no chat of their own; they answer from the management screens.
        binding.btnSupportChat.setVisibility(
                user == null || user.isAdmin() ? View.GONE : View.VISIBLE);
        if (user == null) {
            binding.imgLogout.setVisibility(View.GONE);
            binding.tvLogout.setText(R.string.sign_in);
            sessionButton.setGravity(Gravity.CENTER);
            sessionButton.setBackgroundResource(R.drawable.bg_line_green);
            sessionButton.setOnClickListener(button ->
                    Navigator.openLogin(requireContext()));
            return;
        }
        binding.tvLastNameProfile.setText(user.lastName);
        binding.tvFirstNameProfile.setText(user.firstName);
        binding.tvEmailProfile.setText(user.email);
        binding.tvPhoneNumberProfile.setText(user.phone);
        binding.tvRoleProfile
                .setText(user.isAdmin() ? R.string.role_admin : R.string.role_customer);
        sessionButton.setOnClickListener(button -> Dialogs.confirm(requireContext(),
                R.string.logout_title, R.string.logout_detail, R.string.confirm, this::logout));
    }

    private void logout() {
        viewModel.logout();
        Navigator.start(requireActivity(), null);
    }
}
