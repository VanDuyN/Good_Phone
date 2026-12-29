package com.example.goodphone.ui.review;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

/** A list of reviews that staff can act on. */
abstract class ReviewModerationViewModel extends PagedViewModel<Review> {
    protected final ReviewRepository reviews;

    ReviewModerationViewModel(@NonNull ReviewRepository reviews) {
        this.reviews = reviews;
    }

    public void delete(@NonNull Review review) {
        if (begin()) {
            reviews.delete(review.id, changed(R.string.review_deleted));
        }
    }

    /** Answers in the name of the shop. An empty text takes back an earlier answer. */
    public void reply(@NonNull Review review, @NonNull String text) {
        String answer = text.trim();
        if (answer.isEmpty() && review.reply == null) {
            show(R.string.review_reply_missing);
        } else if (begin()) {
            if (answer.isEmpty()) {
                reviews.deleteReply(review.id, changed(R.string.review_reply_deleted));
            } else {
                reviews.reply(review.id, answer, changed(R.string.review_reply_saved));
            }
        }
    }

    @NonNull
    @Override
    protected String keyOf(@NonNull Review review) {
        return review.id;
    }

    /** After every change that the server accepted. */
    protected void onChanged() {
        refresh();
    }

    /** Tells the user, and reads the list again. */
    protected <T> ResultCallback<T> changed(@StringRes int text) {
        return new ResultCallback<T>() {
            @Override
            public void onSuccess(T result) {
                finish();
                show(text);
                onChanged();
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        };
    }
}
