package com.example.goodphone.ui.product;

import android.app.Dialog;
import android.content.Context;
import android.view.Gravity;
import android.view.Window;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.domain.QuantityRules;
import com.example.goodphone.ui.common.Dialogs;

/** Asks how many units to buy or to add to the cart. */
final class QuantityDialog {
    interface Listener {
        void onQuantity(int quantity);
    }

    private QuantityDialog() {
    }

    /** @param max highest quantity the user may choose, at least 1 */
    static void show(@NonNull Context context, @StringRes int title, @StringRes int action,
                     int max, @NonNull Listener listener) {
        Dialog dialog = Dialogs.create(context, R.layout.dialog_quantity_product);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setGravity(Gravity.BOTTOM);
        }
        ((TextView) dialog.findViewById(R.id.tvDialogQuantity)).setText(title);
        EditText field = dialog.findViewById(R.id.edt_Quantity);
        dialog.findViewById(R.id.btn_Delete_Quantity).setOnClickListener(view ->
                step(field, -1, max));
        dialog.findViewById(R.id.btn_Add_Quantity).setOnClickListener(view ->
                step(field, 1, max));
        Button confirm = dialog.findViewById(R.id.btn_Add_Quantity_Cart_Product);
        confirm.setText(action);
        confirm.setOnClickListener(view -> {
            int quantity = QuantityRules.parse(field.getText());
            if (quantity < 1 || quantity > max) {
                Toast.makeText(context, context.getString(R.string.quantity_range, max),
                        Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            listener.onQuantity(quantity);
        });
        dialog.show();
    }

    private static void step(EditText field, int change, int max) {
        int next = QuantityRules.parse(field.getText()) + change;
        field.setText(String.valueOf(Math.max(1, Math.min(max, next))));
        field.setSelection(field.length());
    }
}
