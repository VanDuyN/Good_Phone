package com.example.goodphone.ui.checkout;

import android.app.Dialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.User;
import com.example.goodphone.databinding.ActivityCheckoutBinding;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.domain.Money;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Navigator;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.AndroidEntryPoint;

/** Delivery details and price of an order, for one product or for the ticked cart lines. */
@AndroidEntryPoint
public class CheckoutActivity extends AppCompatActivity {
    private final CheckoutAdapter lines = new CheckoutAdapter();
    private ActivityCheckoutBinding binding;
    private CheckoutFields fields;
    private CheckoutViewModel viewModel;
    private BusyDialog busy;
    private Dialog success;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityCheckoutBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        fields = new CheckoutFields(binding);
        viewModel = new ViewModelProvider(this).get(CheckoutViewModel.class);
        busy = new BusyDialog(this, R.string.placing_order);

        binding.rcvPayment.setLayoutManager(new LinearLayoutManager(this));
        binding.rcvPayment.setAdapter(lines);
        binding.icBack.setOnClickListener(view -> finish());
        binding.btnOderPayment.setOnClickListener(view -> confirm());
        binding.btnDiscount.setOnClickListener(view -> viewModel.useDiscount(
                binding.edtDiscount.isEnabled() ? binding.edtDiscount.getText().toString() : ""));
        User user = viewModel.customer();
        if (savedInstanceState == null && user != null) {
            fields.show(user);
        }

        viewModel.quote().observe(this, this::show);
        viewModel.savedAddress().observe(this, fields::suggest);
        viewModel.busy().observe(this, this::showBusy);
        viewModel.placed().observe(this, this::showPlaced);
        viewModel.earlierOrder().observe(this, this::showEarlierOrder);
        viewModel.message().observe(this, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(this, text, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void show(UiState<Quote> loaded) {
        Quote quote = loaded.data;
        binding.checkoutContent.setVisibility(quote == null ? View.GONE : View.VISIBLE);
        binding.btnOderPayment.setEnabled(viewModel.canPlace());
        if (loaded.isLoading()) {
            binding.checkoutState.showLoading();
        } else if (loaded.error != null) {
            binding.checkoutState.showError(loaded.error, viewModel::loadQuote);
        } else {
            binding.checkoutState.hide();
            lines.submitList(quote.items);
            binding.tvSumPriceProductPayment.setText(Money.format(quote.subtotal));
            showDiscount(quote);
            binding.tvShippingFeePayment.setText(Money.format(quote.shippingFee));
            binding.tvSumPricePayment.setText(Money.format(quote.total));
        }
        binding.pricePayment.setText(quote == null ? "—" : Money.format(quote.total));
    }

    /** A code that is in use can only be taken off, so the field always tells what is applied. */
    private void showDiscount(Quote quote) {
        boolean used = quote.discountCode != null;
        if (used) {
            binding.edtDiscount.setText(quote.discountCode);
        }
        binding.edtDiscount.setEnabled(!used);
        binding.btnDiscount.setText(used ? R.string.discount_remove : R.string.discount_apply);
        binding.rowDiscount.setVisibility(used ? View.VISIBLE : View.GONE);
        binding.tvDiscount.setText(Money.format(-quote.discount));
    }

    private void confirm() {
        CheckoutForm form = fields.form();
        CheckoutForm.Problem problem = form.check();
        if (problem == CheckoutForm.Problem.NONE) {
            Dialogs.confirm(this, R.string.checkout_confirm_title,
                    getString(R.string.checkout_confirm_detail, binding.pricePayment.getText()),
                    R.string.checkout_confirm_title,
                    () -> viewModel.place(form));
        } else {
            fields.reject(problem);
        }
    }

    /** Stays until the answer has been drawn over it; the form must not light up in between. */
    private void showBusy(boolean placing) {
        if (placing || success == null) {
            busy.show(placing);
        } else {
            busy.dismissBehind(success);
        }
    }

    private void showPlaced(Order placed) {
        binding.btnOderPayment.setEnabled(false);
        success = OrderPlacedDialog.show(this, placed, this::goHome);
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

    @Override
    protected void onDestroy() {
        busy.dismiss();
        if (success != null) {
            success.dismiss();
        }
        super.onDestroy();
    }
}
