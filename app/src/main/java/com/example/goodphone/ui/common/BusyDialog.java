package com.example.goodphone.ui.common;

import android.app.Dialog;
import android.content.Context;
import android.view.Window;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.databinding.DialogBusyBinding;

/** Blocks the screen while something is being sent, so that it cannot be sent twice. */
public final class BusyDialog {
    private final Dialog dialog;

    public BusyDialog(@NonNull Context context, @StringRes int text) {
        dialog = Dialogs.create(context);
        Dialogs.setContent(dialog, DialogBusyBinding::inflate).busyMessage.setText(text);
        dialog.setCancelable(false);
    }

    public void show(boolean busy) {
        if (busy) {
            dialog.show();
        } else {
            dialog.dismiss();
        }
    }

    /** Goes away once the dialog that comes after it is on screen. */
    public void dismissBehind(@NonNull Dialog next) {
        Window window = next.getWindow();
        if (window == null) {
            dialog.dismiss();
        } else {
            // Runs after the first frame of the next dialog.
            window.getDecorView().post(dialog::dismiss);
        }
    }

    /** Call from onDestroy, so that the window does not outlive its activity. */
    public void dismiss() {
        dialog.dismiss();
    }
}
