package com.example.goodphone.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.graphics.Color;
import android.graphics.drawable.ColorDrawable;
import android.text.Editable;
import android.text.InputFilter;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowManager;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.viewbinding.ViewBinding;

import com.example.goodphone.R;
import com.example.goodphone.databinding.DialogConfirmBinding;
import com.example.goodphone.domain.Validators;

/** The app's dialogs, all built on the same window setup. */
public final class Dialogs {
    public interface ReasonListener {
        void onReason(@NonNull String reason);
    }

    private Dialogs() {
    }

    /** How a generated binding class inflates its layout. */
    public interface Inflate<B extends ViewBinding> {
        B inflate(LayoutInflater inflater, ViewGroup parent, boolean attach);
    }

    @NonNull
    public static Dialog create(@NonNull Context context) {
        Dialog dialog = new Dialog(context);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        return dialog;
    }

    /** Centres the layout in a transparent window, so that it draws its own rounded shape. */
    @NonNull
    public static <B extends ViewBinding> B setContent(@NonNull Dialog dialog,
                                                       @NonNull Inflate<B> inflate) {
        ViewGroup parent = dialog.findViewById(android.R.id.content);
        B binding = inflate.inflate(dialog.getLayoutInflater(), parent, false);
        dialog.setContentView(binding.getRoot(), binding.getRoot().getLayoutParams());
        Window window = dialog.getWindow();
        if (window != null) {
            window.setLayout(WindowManager.LayoutParams.MATCH_PARENT,
                    WindowManager.LayoutParams.WRAP_CONTENT);
            window.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            window.setGravity(Gravity.CENTER);
        }
        return binding;
    }

    /** Asks before doing something. The action runs at most once. */
    public static void confirm(@NonNull Context context, @StringRes int title,
                               @StringRes int detail, @StringRes int confirmLabel,
                               @NonNull Runnable onConfirm) {
        confirm(context, title, context.getText(detail), confirmLabel, onConfirm);
    }

    public static void confirm(@NonNull Context context, @StringRes int title,
                               @NonNull CharSequence detail, @StringRes int confirmLabel,
                               @NonNull Runnable onConfirm) {
        ask(context, title, detail, confirmLabel, onConfirm, true);
    }

    /**
     * Runs the action once and closes the dialog behind the first frame of whatever the action
     * shows, so that the dimmed background does not light up in between.
     */
    public static void finish(@NonNull Dialog dialog, @NonNull View button,
                              @NonNull Runnable action) {
        button.setEnabled(false);
        action.run();
        button.post(dialog::dismiss);
    }

    /** Tells something the user can only acknowledge. */
    @NonNull
    public static Dialog inform(@NonNull Context context, @StringRes int title,
                                @NonNull CharSequence detail, @StringRes int label,
                                @NonNull Runnable onAcknowledge) {
        return ask(context, title, detail, label, onAcknowledge, false);
    }

    private static Dialog ask(Context context, @StringRes int title, CharSequence detail,
                              @StringRes int confirmLabel, Runnable onConfirm, boolean refusable) {
        Dialog dialog = create(context);
        DialogConfirmBinding views = setContent(dialog, DialogConfirmBinding::inflate);
        views.tvTitleConfirm.setText(title);
        views.tvDetailConfirm.setText(detail);
        views.btnConfirm.setText(confirmLabel);
        views.btnConfirm.setOnClickListener(view -> {
            finish(dialog, view, onConfirm);
        });
        views.btnRefuse.setVisibility(refusable ? View.VISIBLE : View.GONE);
        views.btnRefuse.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
        return dialog;
    }

    /** Asks for the reason of a cancellation. */
    public static void cancelReason(@NonNull Context context, @StringRes int detail,
                                    @NonNull ReasonListener listener) {
        // "Cancel" next to "Cancel order" would leave it open which one keeps the order.
        reason(context, R.string.cancel_order_title, detail, R.string.keep_order, listener);
    }

    /** Asks for a reason, in the length that the server wants. */
    public static void reason(@NonNull Context context, @StringRes int title,
                              @StringRes int detail, @NonNull ReasonListener listener) {
        reason(context, title, detail, R.string.cancel, listener);
    }

    private static void reason(Context context, @StringRes int title, @StringRes int detail,
                               @StringRes int refuseLabel, ReasonListener listener) {
        Dialog dialog = create(context);
        DialogConfirmBinding views = setContent(dialog, DialogConfirmBinding::inflate);
        views.tvTitleConfirm.setText(title);
        views.tvDetailConfirm.setText(detail);
        views.btnConfirm.setText(title);
        views.btnRefuse.setText(refuseLabel);
        bindReasonField(views);
        views.btnConfirm.setOnClickListener(view -> {
            String text = reasonIn(views);
            if (!Validators.isCancelReason(text)) {
                showReasonError(views, true);
                views.edtConfirm.requestFocus();
                return;
            }
            finish(dialog, view, () -> listener.onReason(text));
        });
        views.btnRefuse.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }

    /** The field with its limits and a count under it. */
    private static void bindReasonField(DialogConfirmBinding views) {
        views.edtConfirm.setVisibility(View.VISIBLE);
        views.edtConfirm.setFilters(
                new InputFilter[]{new InputFilter.LengthFilter(Validators.REASON_MAX)});
        views.rowConfirmHelp.setVisibility(View.VISIBLE);
        showReasonLength(views);
        views.edtConfirm.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence text, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence text, int start, int before, int count) {
            }

            @Override
            public void afterTextChanged(Editable text) {
                showReasonError(views, false);
                showReasonLength(views);
            }
        });
    }

    /** Counts what is checked and sent: spaces around the reason do not help. */
    private static void showReasonLength(DialogConfirmBinding views) {
        views.tvConfirmCount.setText(views.getRoot().getContext().getString(
                R.string.cancel_reason_count, reasonIn(views).length(), Validators.REASON_MAX));
    }

    /** The error takes the place of the help, so that the dialog does not jump. */
    private static void showReasonError(DialogConfirmBinding views, boolean refused) {
        views.edtConfirm.setActivated(refused);
        views.tvConfirmError.setVisibility(refused ? View.VISIBLE : View.GONE);
        views.tvConfirmHelp.setVisibility(refused ? View.GONE : View.VISIBLE);
    }

    private static String reasonIn(DialogConfirmBinding views) {
        return views.edtConfirm.getText().toString().trim();
    }
}
