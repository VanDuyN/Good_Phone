package com.example.goodphone.ui.checkout;

import android.widget.EditText;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.ActivityCheckoutBinding;
import com.example.goodphone.domain.CheckoutForm;

/** The input fields of the checkout: which one holds what. */
final class CheckoutFields {
    private final ActivityCheckoutBinding views;

    CheckoutFields(@NonNull ActivityCheckoutBinding views) {
        this.views = views;
    }

    void show(@NonNull User customer) {
        views.edtNamePayment.setText(customer.fullName());
        views.edtPhoneNumberPayment.setText(customer.phone);
    }

    /** Leaves alone whatever the customer has typed while the address was on its way. */
    void suggest(@NonNull Address address) {
        fillIfEmpty(views.edtDistrictPayment, address.district);
        fillIfEmpty(views.edtWardsPayment, address.ward);
        fillIfEmpty(views.edtHouseNumberPayment, address.street);
    }

    @NonNull
    CheckoutForm form() {
        return new CheckoutForm(typed(views.edtNamePayment),
                typed(views.edtPhoneNumberPayment), typed(views.edtDistrictPayment),
                typed(views.edtWardsPayment), typed(views.edtHouseNumberPayment),
                typed(views.edtNoteAddressPayment));
    }

    /** Points at the field to correct. */
    void reject(@NonNull CheckoutForm.Problem problem) {
        switch (problem) {
            case NAME:
                reject(views.edtNamePayment, R.string.checkout_name_invalid);
                break;
            case PHONE:
                reject(views.edtPhoneNumberPayment, R.string.invalid_phone);
                break;
            case DISTRICT:
                reject(views.edtDistrictPayment, R.string.address_part_invalid);
                break;
            case WARD:
                reject(views.edtWardsPayment, R.string.address_part_invalid);
                break;
            case STREET:
                reject(views.edtHouseNumberPayment, R.string.address_part_invalid);
                break;
            case NOTE:
                reject(views.edtNoteAddressPayment, R.string.checkout_note_invalid);
                break;
            default:
        }
    }

    private static void fillIfEmpty(EditText field, String value) {
        if (field.length() == 0) {
            field.setText(value);
        }
    }

    private static void reject(EditText field, @StringRes int message) {
        field.setError(field.getContext().getString(message));
        field.requestFocus();
    }

    private static String typed(EditText field) {
        return field.getText().toString();
    }
}
