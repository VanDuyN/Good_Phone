package com.example.goodphone.ui.checkout;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.ActivityCheckoutBinding;
import com.example.goodphone.databinding.DialogOrderPlacedBinding;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Delivery details and price of an binding.btnOderPayment, for one product or for the ticked cart lines. */
@AndroidEntryPoint
public class CheckoutActivity extends AppCompatActivity {
    private ActivityCheckoutBinding binding;
    private CheckoutViewModel viewModel;
    private BusyDialog busy;
    private Dialog success;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        viewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);
        busy = new BusyDialog(this, R.string.placing_order);

        RecyclerView list = binding.rcvPayment;
        list.setLayoutManager(new LinearLayoutManager(this));
        binding.icBack.setOnClickListener(view -> finish());
        binding.btnOderPayment.setOnClickListener(view -> confirm());
        User user = viewModel.customer();
        if (savedInstanceState == null && user != null) {
            binding.edtNamePayment.setText(user.fullName());
            binding.edtPhoneNumberPayment.setText(user.phone);
        }

        viewModel.quote().observe(this, quote -> show(quote, list));
        viewModel.savedAddress().observe(this, this::fill);
        viewModel.busy().observe(this, busy::show);
        viewModel.placed().observe(this, this::showPlaced);
        viewModel.earlierOrder().observe(this, this::showEarlierOrder);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void show(UiState<Quote> loaded, RecyclerView list) {
        Quote quote = loaded.data;
        binding.checkoutContent.setVisibility(quote == null ? View.GONE : View.VISIBLE);
        binding.btnOderPayment.setEnabled(viewModel.canPlace());
        if (loaded.isLoading()) {
            binding.checkoutState.showLoading();
        } else if (loaded.error != null) {
            binding.checkoutState.showError(loaded.error, viewModel::loadQuote);
        } else {
            binding.checkoutState.hide();
            list.setAdapter(new CheckoutAdapter(quote.items));
            text(binding.tvSumPriceProductPayment, Money.format(quote.subtotal));
            text(binding.tvShippingFeePayment, Money.format(quote.shippingFee));
            text(binding.tvSumPricePayment, Money.format(quote.total));
        }
        text(binding.pricePayment, quote == null ? "—" : Money.format(quote.total));
    }

    /** Leaves alone whatever the customer has typed while the address was on its way. */
    private void fill(Address address) {
        fillIfEmpty(binding.edtDistrictPayment, address.district);
        fillIfEmpty(binding.edtWardsPayment, address.ward);
        fillIfEmpty(binding.edtHouseNumberPayment, address.street);
    }

    private void fillIfEmpty(EditText field, String value) {
        if (field.length() == 0) {
            field.setText(value);
        }
    }

    private void confirm() {
        CheckoutForm form = new CheckoutForm(typed(binding.edtNamePayment),
                typed(binding.edtPhoneNumberPayment), typed(binding.edtDistrictPayment),
                typed(binding.edtWardsPayment), typed(binding.edtHouseNumberPayment),
                typed(binding.edtNoteAddressPayment));
        switch (form.check()) {
            case NAME:
                reject(binding.edtNamePayment, R.string.checkout_name_invalid);
                break;
            case PHONE:
                reject(binding.edtPhoneNumberPayment, R.string.invalid_phone);
                break;
            case DISTRICT:
                reject(binding.edtDistrictPayment, R.string.address_part_invalid);
                break;
            case WARD:
                reject(binding.edtWardsPayment, R.string.address_part_invalid);
                break;
            case STREET:
                reject(binding.edtHouseNumberPayment, R.string.address_part_invalid);
                break;
            case NOTE:
                reject(binding.edtNoteAddressPayment, R.string.checkout_note_invalid);
                break;
            default:
                Dialogs.confirm(this, R.string.checkout_confirm_title,
                        R.string.checkout_confirm_detail, R.string.confirm,
                        () -> viewModel.place(form));
        }
    }

    private void reject(EditText field, @StringRes int message) {
        field.setError(getString(message));
        field.requestFocus();
    }

    private void showPlaced(Order placed) {
        binding.btnOderPayment.setEnabled(false);
        success = Dialogs.create(this);
        DialogOrderPlacedBinding views =
                Dialogs.setContent(success, DialogOrderPlacedBinding::inflate);
        success.setCancelable(false);
        views.tvIdOther.setText(placed.code);
        views.tvDateTime.setText(Timestamps.format(placed.createdAt));
        views.tvPhoneNumber.setText(placed.phone);
        views.tvNameUser.setText(placed.recipientName);
        views.tvAddress.setText(placed.shippingAddress == null
                ? "" : placed.shippingAddress.singleLine());
        views.tvSumPrice.setText(Money.format(placed.total));
        views.guestOrderHint.setVisibility(placed.isGuest ? View.VISIBLE : View.GONE);
        views.btnContinue.setOnClickListener(view -> goHome());
        success.show();
    }

    /** An earlier try went through, although its answer never arrived. */
    private void showEarlierOrder(String code) {
        binding.btnOderPayment.setEnabled(false);
        success = Dialogs.inform(this, R.string.checkout_earlier_title,
                getString(R.string.checkout_earlier_detail, code), R.string.checkout_go_home,
                this::goHome);
        success.setCancelable(false);
    }

    private void goHome() {
        Navigator.backToHome(this);
        finish();
    }

    private String typed(EditText field) {
        return field.getText().toString();
    }

    private void text(TextView view, String value) {
        view.setText(value);
    }


    @Override
    protected void onDestroy() {
        busy.dismiss();
        if (success != null) {
            success.dismiss();
        }
        super.onDestroy();
    }
}
