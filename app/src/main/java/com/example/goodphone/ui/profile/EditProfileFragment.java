package com.example.goodphone.ui.profile;

import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class EditProfileFragment extends Fragment {
    private EditText lastName;
    private EditText firstName;
    private EditText phone;
    private EditText street;
    private EditText ward;
    private EditText district;
    private boolean addressFilled;

    public EditProfileFragment() {
        super(R.layout.fragment_edit_profile);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        lastName = view.findViewById(R.id.edt_LastName_edit_Profile);
        firstName = view.findViewById(R.id.edt_FirstName_edit_Profile);
        phone = view.findViewById(R.id.edt_PhoneNumber_edit_Profile);
        street = view.findViewById(R.id.edt_Address_Number_Profile);
        ward = view.findViewById(R.id.edt_Address_Wards_Profile);
        district = view.findViewById(R.id.edt_Address_District_Profile);

        ProfileViewModel viewModel = new ViewModelProvider(requireActivity()).get(ProfileViewModel.class);
        // After a rotation the fields restore what the user typed, so they are filled only once.
        addressFilled = savedInstanceState != null;
        User user = viewModel.user().getValue();
        if (user != null) {
            ((TextView) view.findViewById(R.id.tv_Email_edit_Profile)).setText(user.email);
            ((TextView) view.findViewById(R.id.tv_Role_edit_Profile))
                    .setText(user.isAdmin() ? R.string.role_admin : R.string.role_customer);
            if (savedInstanceState == null) {
                lastName.setText(user.lastName);
                firstName.setText(user.firstName);
                phone.setText(user.phone);
            }
        }
        viewModel.address().observe(getViewLifecycleOwner(), this::fillAddress);

        View save = view.findViewById(R.id.btn_Save_Profile);
        save.setOnClickListener(button -> viewModel.save(readAccount(), readAddress()));
        viewModel.busy().observe(getViewLifecycleOwner(), busy -> save.setEnabled(!busy));
        viewModel.saved().observe(getViewLifecycleOwner(), event -> {
            if (event.take() != null) {
                getParentFragmentManager().popBackStack();
            }
        });
    }

    private void fillAddress(@Nullable Address address) {
        // A slow answer must not overwrite an address the user has started to type.
        if (address == null || addressFilled || readAddress() != null) {
            return;
        }
        addressFilled = true;
        street.setText(address.street);
        ward.setText(address.ward);
        district.setText(address.district);
    }

    private Requests.UpdateProfile readAccount() {
        Requests.UpdateProfile changes = new Requests.UpdateProfile();
        changes.lastName = text(lastName);
        changes.firstName = text(firstName);
        changes.phone = text(phone);
        return changes;
    }

    @Nullable
    private Address readAddress() {
        String streetText = text(street);
        String wardText = text(ward);
        String districtText = text(district);
        if (streetText.isEmpty() && wardText.isEmpty() && districtText.isEmpty()) {
            return null;
        }
        return Address.of(streetText, wardText, districtText);
    }

    private static String text(EditText field) {
        return field.getText().toString().trim();
    }
}
