package com.example.goodphone.ui.review;

import android.app.Dialog;
import android.content.Context;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.databinding.DialogReviewBinding;
import com.example.goodphone.ui.common.Dialogs;

/** Stars and a comment. */
final class ReviewDialog {
    interface Listener {
        void onSave(int rating, @NonNull String comment);

        void onDelete();
    }

    private ReviewDialog() {
    }

    /** {@code written} is the customer's review so far, or null. */
    static void show(@NonNull Context context, @Nullable Review written,
                     @NonNull Listener listener) {
        Dialog dialog = Dialogs.create(context);
        DialogReviewBinding views = Dialogs.setContent(dialog, DialogReviewBinding::inflate);
        views.tvReviewTitle.setText(written == null ? R.string.review_write : R.string.review_edit);
        if (written != null) {
            views.ratingInput.setRating(written.rating);
            views.edtComment.setText(written.comment);
        }
        views.btnSaveReview.setOnClickListener(view -> {
            int rating = Math.round(views.ratingInput.getRating());
            if (rating == 0) {
                Toast.makeText(context, R.string.review_rating_missing, Toast.LENGTH_SHORT).show();
                return;
            }
            dialog.dismiss();
            listener.onSave(rating, views.edtComment.getText().toString());
        });
        views.btnDeleteReview.setVisibility(written == null ? View.GONE : View.VISIBLE);
        views.btnDeleteReview.setOnClickListener(view -> {
            dialog.dismiss();
            listener.onDelete();
        });
        dialog.show();
    }
}
