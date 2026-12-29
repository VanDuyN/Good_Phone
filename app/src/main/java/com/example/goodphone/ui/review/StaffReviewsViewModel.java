package com.example.goodphone.ui.review;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.result.ResultCallback;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/**
 * The reviews of all products, first those that wait for an answer; or all reviews of one product,
 * which may be hidden from the shop.
 */
@HiltViewModel
public class StaffReviewsViewModel extends ReviewModerationViewModel {
    /** The product, or nothing for all products. */
    public static final String ARG_PRODUCT = "product_id";

    @Nullable
    private final String productId;
    private boolean unansweredOnly;

    @Inject
    public StaffReviewsViewModel(@NonNull ReviewRepository reviews,
                                 @NonNull SavedStateHandle args) {
        super(reviews);
        productId = args.get(ARG_PRODUCT);
        unansweredOnly = productId == null;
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
        reviews.listAll(productId, unansweredOnly, page, callback);
    }
}
