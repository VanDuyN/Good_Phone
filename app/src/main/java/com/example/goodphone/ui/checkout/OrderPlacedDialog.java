package com.example.goodphone.ui.checkout;

import android.app.Dialog;
import android.content.Context;
import android.view.View;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.databinding.DialogOrderPlacedBinding;
import com.example.goodphone.domain.Money;
import com.example.goodphone.domain.Timestamps;
import com.example.goodphone.ui.common.Dialogs;
import com.example.goodphone.ui.common.Motion;

/** The receipt shown once the server has accepted an order. */
final class OrderPlacedDialog {
    private OrderPlacedDialog() {
    }

    @NonNull
    static Dialog show(@NonNull Context context, @NonNull Order placed,
                       @NonNull Runnable onContinue) {
        Dialog dialog = Dialogs.create(context);
        DialogOrderPlacedBinding views =
                Dialogs.setContent(dialog, DialogOrderPlacedBinding::inflate);
        dialog.setCancelable(false);
        views.tvIdOther.setText(placed.code);
        views.tvDateTime.setText(Timestamps.format(placed.createdAt));
        views.tvPhoneNumber.setText(placed.phone);
        views.tvNameUser.setText(placed.recipientName);
        views.tvAddress.setText(placed.shippingAddress == null
                ? "" : placed.shippingAddress.singleLine());
        views.tvSumPrice.setText(Money.format(placed.total));
        views.guestOrderHint.setVisibility(placed.isGuest ? View.VISIBLE : View.GONE);
        views.btnContinue.setOnClickListener(view -> onContinue.run());
        dialog.show();
        Motion.draw(views.imgDone, R.drawable.avd_done);
        return dialog;
    }
}
