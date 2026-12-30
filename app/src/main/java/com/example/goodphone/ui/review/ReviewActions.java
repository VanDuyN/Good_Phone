package com.example.goodphone.ui.review;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.ui.common.Dialogs;

/** Asks before staff change something about a review. */
final class ReviewActions implements ReviewAdapter.Listener {
    private final Context context;
    private final ReviewModerationViewModel viewModel;

    ReviewActions(@NonNull Context context, @NonNull ReviewModerationViewModel viewModel) {
        this.context = context;
        this.viewModel = viewModel;
    }

    @Override
    public void onDelete(@NonNull Review review) {
        Dialogs.confirm(context, R.string.review_delete,
                context.getString(R.string.review_delete_detail, review.authorName),
                R.string.review_delete, () -> viewModel.delete(review));
    }

    @Override
    public void onReply(@NonNull Review review) {
        ReplyDialog.show(context, review, text -> viewModel.reply(review, text));
    }
}
