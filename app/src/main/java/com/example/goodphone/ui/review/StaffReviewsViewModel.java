package com.example.goodphone.ui.review;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.result.ResultCallback;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The reviews of all products; first those that wait for an answer. */
@HiltViewModel
public class StaffReviewsViewModel extends ReviewModerationViewModel {
    private boolean unansweredOnly = true;

    @Inject
    public StaffReviewsViewModel(@NonNull ReviewRepository reviews) {
        super(reviews);
        reload();
    }

    public boolean unansweredOnly() {
        return unansweredOnly;
    }

    public void showUnansweredOnly(boolean wanted) {
        if (wanted != unansweredOnly) {
            unansweredOnly = wanted;
            reload();
        }
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Review>> callback) {
        reviews.listAll(unansweredOnly, page, callback);
    }
}
