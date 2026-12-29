package com.example.goodphone.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;

/** Blocks the screen while something is being sent, so that it cannot be sent twice. */
public final class BusyDialog {
    private final Dialog dialog;

    public BusyDialog(@NonNull Context context, @StringRes int text) {
        dialog = Dialogs.create(context, R.layout.dialog_busy);
        ((TextView) dialog.findViewById(R.id.busy_message)).setText(text);
        dialog.setCancelable(false);
    }

    public void show(boolean busy) {
        if (busy) {
            dialog.show();
        } else {
            dialog.dismiss();
        }
    }

    /** Call from onDestroy, so that the window does not outlive its activity. */
    public void dismiss() {
        dialog.dismiss();
    }
}
