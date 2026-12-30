package com.example.goodphone.ui.common;

import android.content.Context;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.appcompat.app.AlertDialog;

import java.util.List;
import java.util.function.Consumer;
import java.util.function.Function;

/** A dialog with a few choices, one of them ticked or none. A tap picks one and closes it. */
public final class Choices {
    private Choices() {
    }

    public static <T> void ask(@NonNull Context context, @StringRes int title,
                               @NonNull List<T> choices, @Nullable T chosen,
                               @NonNull Function<T, Integer> label, @NonNull Consumer<T> pick) {
        askNamed(context, title, choices, chosen,
                choice -> context.getText(label.apply(choice)), pick);
    }

    /** For choices whose names come from the server. */
    public static <T> void askNamed(@NonNull Context context, @StringRes int title,
                                    @NonNull List<T> choices, @Nullable T chosen,
                                    @NonNull Function<T, CharSequence> name,
                                    @NonNull Consumer<T> pick) {
        CharSequence[] labels = new CharSequence[choices.size()];
        for (int i = 0; i < labels.length; i++) {
            labels[i] = name.apply(choices.get(i));
        }
        new AlertDialog.Builder(context)
                .setTitle(title)
                .setSingleChoiceItems(labels, choices.indexOf(chosen), (dialog, index) -> {
                    dialog.dismiss();
                    pick.accept(choices.get(index));
                })
                .show();
    }
}
