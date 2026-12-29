package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.FragmentEditProfileBinding;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class EditProfileFragment extends Fragment {
    private FragmentEditProfileBinding binding;
    private boolean addressFilled;

    public EditProfileFragment() {
        super(R.layout.fragment_edit_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        binding = FragmentEditProfileBinding.bind(view);

        ProfileViewModel viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        // After a rotation the fields restore what the user typed, so they are filled only once.
        addressFilled = savedInstanceState != null;
        User user = viewModel.user().getValue();
        if (user != null) {
            binding.tvEmailEditProfile.setText(user.email);
            binding.tvRoleEditProfile
                    .setText(user.isAdmin() ? R.string.role_admin : R.string.role_customer);
            if (savedInstanceState == null) {
                binding.edtLastNameEditProfile.setText(user.lastName);
                binding.edtFirstNameEditProfile.setText(user.firstName);
                binding.edtPhoneNumberEditProfile.setText(user.phone);
            }
        }
        viewModel.address().observe(getViewLifecycleOwner(), this::fillAddress);

        binding.btnSaveProfile.setOnClickListener(button -> viewModel.save(readAccount(), readAddress()));
        viewModel.busy().observe(getViewLifecycleOwner(), busy ->
                binding.btnSaveProfile.setEnabled(!busy));
        viewModel.saved().observe(getViewLifecycleOwner(), event -> {
            if (event.take() != null) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void fillAddress(@Nullable Address address) {
        // A slow answer must not overwrite an address the user has started to type.
        if (address == null || addressFilled || readAddress() != null) {
            return;
        }
        addressFilled = true;
        binding.edtAddressNumberProfile.setText(address.street);
        binding.edtAddressWardsProfile.setText(address.ward);
        binding.edtAddressDistrictProfile.setText(address.district);
    }

    private Requests.UpdateProfile readAccount() {
        Requests.UpdateProfile changes = new Requests.UpdateProfile();
        changes.lastName = text(binding.edtLastNameEditProfile);
        changes.firstName = text(binding.edtFirstNameEditProfile);
        changes.phone = text(binding.edtPhoneNumberEditProfile);
        return changes;
    }

    @Nullable
    private Address readAddress() {
        String streetText = text(binding.edtAddressNumberProfile);
        String wardText = text(binding.edtAddressWardsProfile);
        String districtText = text(binding.edtAddressDistrictProfile);
        if (streetText.isEmpty() && wardText.isEmpty() && districtText.isEmpty()) {
            return null;
        }
        return Address.of(streetText, wardText, districtText);
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }
}
