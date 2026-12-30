package com.example.goodphone.ui.review;

import android.app.Dialog;
import android.content.Context;
import android.text.InputFilter;
import android.view.View;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.databinding.DialogConfirmBinding;
import com.example.goodphone.ui.common.Dialogs;

/** Asks staff for the shop's answer to a review. */
final class ReplyDialog {
    private static final int MAX_LENGTH = 500;

    interface Listener {
        void onReply(@NonNull String text);
    }

    private ReplyDialog() {
    }

    static void show(@NonNull Context context, @NonNull Review review,
                     @NonNull Listener listener) {
        Dialog dialog = Dialogs.create(context);
        DialogConfirmBinding views = Dialogs.setContent(dialog, DialogConfirmBinding::inflate);
        views.tvTitleConfirm.setText(R.string.review_reply_title);
        views.tvDetailConfirm.setText(review.reply == null
                ? R.string.review_reply_detail : R.string.review_reply_edit_detail);
        views.edtConfirm.setVisibility(View.VISIBLE);
        views.edtConfirm.setHint(R.string.review_reply_hint);
        views.edtConfirm.setFilters(
                new InputFilter[]{new InputFilter.LengthFilter(MAX_LENGTH)});
        views.edtConfirm.setText(review.replyText());
        views.btnConfirm.setText(R.string.review_reply);
        views.btnConfirm.setOnClickListener(view -> {
            view.setEnabled(false);
            dialog.dismiss();
            listener.onReply(views.edtConfirm.getText().toString());
        });
        views.btnRefuse.setOnClickListener(view -> dialog.dismiss());
        dialog.show();
    }
}
