package com.example.goodphone.ui.checkout;

import android.app.Dialog;
import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.IdRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.goodphone.AppContainer;
import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.User;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.BusyDialog;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.StateView;
import com.example.goodphone.ui.common.UiState;
import com.example.goodphone.ui.common.ViewModels;
import com.example.goodphone.ui.home.HomeActivity;

import java.util.ArrayList;
import java.util.List;

/** Delivery details and price of an order, for one product or for the ticked cart lines. */
public class CheckoutActivity extends AppCompatActivity {
    private static final String EXTRA_PRODUCT = "product";
    private static final String EXTRA_QUANTITY = "quantity";
    private static final String EXTRA_CART_PRODUCTS = "cartProducts";

    private CheckoutViewModel viewModel;
    private StateView state;
    private View content;
    private Button order;
    private BusyDialog busy;
    private Dialog success;

    public static Intent buyNow(@NonNull Context context, @NonNull String productId,
                                int quantity) {
        return new Intent(context, CheckoutActivity.class)
                .putExtra(EXTRA_PRODUCT, productId).putExtra(EXTRA_QUANTITY, quantity);
    }

    public static Intent fromCart(@NonNull Context context, @NonNull List<String> productIds) {
        return new Intent(context, CheckoutActivity.class)
                .putStringArrayListExtra(EXTRA_CART_PRODUCTS, new ArrayList<>(productIds));
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_payment);
        AppContainer app = AppContainer.of(this);
        boolean signedIn = app.sessions.isSignedIn();
        viewModel = ViewModels.get(this, CheckoutViewModel.class, () ->
                new CheckoutViewModel(app.orders, app.addresses, signedIn, selection()));
        state = findViewById(R.id.checkout_state);
        content = findViewById(R.id.checkout_content);
        order = findViewById(R.id.btn_Oder_Payment);
        busy = new BusyDialog(this, R.string.placing_order);

        RecyclerView list = findViewById(R.id.rcv_Payment);
        list.setLayoutManager(new LinearLayoutManager(this));
        findViewById(R.id.ic_back).setOnClickListener(view -> finish());
        order.setOnClickListener(view -> confirm());
        if (savedInstanceState == null && signedIn) {
            User user = app.sessions.user();
            field(R.id.edt_Name_Payment).setText(user.fullName());
            field(R.id.edt_PhoneNumber_Payment).setText(user.phone);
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

    private OrderRequest selection() {
        List<String> cartProducts = getIntent().getStringArrayListExtra(EXTRA_CART_PRODUCTS);
        return cartProducts != null ? OrderRequest.fromCart(cartProducts)
                : OrderRequest.buyNow(getIntent().getStringExtra(EXTRA_PRODUCT),
                        getIntent().getIntExtra(EXTRA_QUANTITY, 1));
    }

    private void show(UiState<Quote> loaded, RecyclerView list) {
        Quote quote = loaded.data;
        content.setVisibility(quote == null ? View.GONE : View.VISIBLE);
        order.setEnabled(viewModel.canPlace());
        if (loaded.isLoading()) {
            state.showLoading();
        } else if (loaded.error != null) {
            state.showError(loaded.error, viewModel::loadQuote);
        } else {
            state.hide();
            list.setAdapter(new CheckoutAdapter(quote.items));
            text(R.id.tv_SumPrice_Product_Payment, Money.format(quote.subtotal));
            text(R.id.tv_ShippingFee_Payment, Money.format(quote.shippingFee));
            text(R.id.tvSumPrice_Payment, Money.format(quote.total));
        }
        text(R.id.pricePayment, quote == null ? "—" : Money.format(quote.total));
    }

    /** Leaves alone whatever the customer has typed while the address was on its way. */
    private void fill(Address address) {
        fillIfEmpty(R.id.edt_District_Payment, address.district);
        fillIfEmpty(R.id.edt_Wards_Payment, address.ward);
        fillIfEmpty(R.id.edt_HouseNumber_Payment, address.street);
    }

    private void fillIfEmpty(@IdRes int id, String value) {
        if (field(id).length() == 0) {
            field(id).setText(value);
        }
    }

    private void confirm() {
        CheckoutForm form = new CheckoutForm(typed(R.id.edt_Name_Payment),
                typed(R.id.edt_PhoneNumber_Payment), typed(R.id.edt_District_Payment),
                typed(R.id.edt_Wards_Payment), typed(R.id.edt_HouseNumber_Payment),
                typed(R.id.edt_NoteAddress_Payment));
        switch (form.check()) {
            case NAME:
                reject(R.id.edt_Name_Payment, R.string.checkout_name_invalid);
                break;
            case PHONE:
                reject(R.id.edt_PhoneNumber_Payment, R.string.invalid_phone);
                break;
            case DISTRICT:
                reject(R.id.edt_District_Payment, R.string.address_part_invalid);
                break;
            case WARD:
                reject(R.id.edt_Wards_Payment, R.string.address_part_invalid);
                break;
            case STREET:
                reject(R.id.edt_HouseNumber_Payment, R.string.address_part_invalid);
                break;
            case NOTE:
                reject(R.id.edt_NoteAddress_Payment, R.string.checkout_note_invalid);
                break;
            default:
                Dialogs.confirm(this, R.string.checkout_confirm_title,
                        R.string.checkout_confirm_detail, R.string.confirm,
                        () -> viewModel.place(form));
        }
    }

    private void reject(@IdRes int id, @StringRes int message) {
        field(id).setError(getString(message));
        field(id).requestFocus();
    }

    private void showPlaced(Order placed) {
        order.setEnabled(false);
        success = Dialogs.create(this, R.layout.dialog_successful_payment);
        success.setCancelable(false);
        set(success, R.id.tv_idOther, placed.code);
        set(success, R.id.tv_DateTime, Timestamps.format(placed.createdAt));
        set(success, R.id.tvPhoneNumber, placed.phone);
        set(success, R.id.tvNameUser, placed.recipientName);
        set(success, R.id.tvAddress, placed.shippingAddress == null
                ? "" : placed.shippingAddress.singleLine());
        set(success, R.id.tvSumPrice, Money.format(placed.total));
        success.findViewById(R.id.guest_order_hint)
                .setVisibility(placed.isGuest ? View.VISIBLE : View.GONE);
        success.findViewById(R.id.btnContinue).setOnClickListener(view -> goHome());
        success.show();
    }

    /** An earlier try went through, although its answer never arrived. */
    private void showEarlierOrder(String code) {
        order.setEnabled(false);
        success = Dialogs.confirm(this, R.string.checkout_earlier_title,
                getString(R.string.checkout_earlier_detail, code), R.string.checkout_go_home,
                this::goHome);
        success.setCancelable(false);
        success.findViewById(R.id.btn_Refuse).setVisibility(View.GONE);
    }

    private void goHome() {
        startActivity(new Intent(this, HomeActivity.class)
                .addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP));
        finish();
    }

    private EditText field(@IdRes int id) {
        return findViewById(id);
    }

    private String typed(@IdRes int id) {
        return field(id).getText().toString();
    }

    private void text(@IdRes int id, String value) {
        ((TextView) findViewById(id)).setText(value);
    }

    private static void set(Dialog dialog, @IdRes int id, String value) {
        ((TextView) dialog.findViewById(id)).setText(value);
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
