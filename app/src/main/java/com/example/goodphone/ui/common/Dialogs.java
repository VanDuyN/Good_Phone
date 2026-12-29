package com.example.goodphone.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.Window;
import android.view.WindowManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.LayoutRes;
import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.domain.Validators;

/** The app's dialogs, all built on the same window setup. */
public final class Dialogs {
    public interface ReasonListener {
        void onReason(@NonNull String reason);
    }

    private Dialogs() {
    }

    /** A centred dialog with a transparent window, so the layout draws its own rounded shape. */
    @NonNull
    public static Dialog create(@NonNull Context context, @LayoutRes int layout) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        dialog.setContentView(layout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.CENTER);
        }
        return dialog;
    }

    /** Asks before doing something. The action runs at most once. */
    public static Dialog confirm(@NonNull Context context, @StringRes int title,
                                 @NonNull CharSequence detail, @StringRes int confirmLabel,
                                 @NonNull Runnable onConfirm) {
        Dialog dialog = create(context, R.layout.dialog_confirm);
        ((TextView) dialog.findViewById(R.id.tv_Title_Confirm)).setText(title);
        ((TextView) dialog.findViewById(R.id.tv_Detail_Confirm)).setText(detail);
        Button confirm = dialog.findViewById(R.id.btn_Confirm);
        confirm.setText(confirmLabel);
        confirm.setOnClickListener(view -> {
            view.setEnabled(false);
            dialog.dismiss();
            onConfirm.run();
        });
        dialog.findViewById(R.id.btn_Refuse).setOnClickListener(view -> dialog.dismiss());
        dialog.show();
        return dialog;
    }

    public static Dialog confirm(@NonNull Context context, @StringRes int title,
                                 @StringRes int detail, @StringRes int confirmLabel,
                                 @NonNull Runnable onConfirm) {
        return confirm(context, title, context.getText(detail), confirmLabel, onConfirm);
    }

    /** Asks for the reason of a cancellation. */
    public static Dialog cancelReason(@NonNull Context context, @StringRes int detail,
                                      @NonNull ReasonListener listener) {
        Dialog dialog = create(context, R.layout.dialog_confirm);
        ((TextView) dialog.findViewById(R.id.tv_Title_Confirm)).setText(R.string.cancel_order_title);
        ((TextView) dialog.findViewById(R.id.tv_Detail_Confirm)).setText(detail);
        EditText reason = dialog.findViewById(R.id.edt_Confirm);
        reason.setVisibility(View.VISIBLE);
        dialog.findViewById(R.id.btn_Confirm).setOnClickListener(view -> {
            String text = reason.getText().toString().trim();
            if (!Validators.isCancelReason(text)) {
                Toast.makeText(context, R.string.cancel_reason_invalid, Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            listener.onReason(text);
        });
        dialog.findViewById(R.id.btn_Refuse).setOnClickListener(view -> dialog.dismiss());
        dialog.show();
        return dialog;
    }
}
