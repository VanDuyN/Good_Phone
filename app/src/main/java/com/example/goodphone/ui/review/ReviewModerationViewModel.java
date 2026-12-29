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
