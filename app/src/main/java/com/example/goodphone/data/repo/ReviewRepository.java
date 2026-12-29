package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.model.ReviewInput;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** Reviews of a product. Each customer has at most one per product. */
public class ReviewRepository {
    private static final int PAGE_SIZE = 20;

    private final ApiService api;

    @Inject
    public ReviewRepository(@NonNull ApiService api) {
        this.api = api;
    }

    /** Newest first. */
    public void list(String productId, int page, @NonNull ResultCallback<Page<Review>> callback) {
        ApiCall.enqueue(api.reviews(productId, page, PAGE_SIZE), callback);
    }

    public void mine(String productId, @NonNull ResultCallback<MyReview> callback) {
        ApiCall.enqueue(api.myReview(productId), callback);
    }

    /** Writes the customer's review, or replaces the one already there. */
    public void save(String productId, @NonNull ReviewInput review,
                     @NonNull ResultCallback<Review> callback) {
        ApiCall.enqueue(api.saveReview(productId, review), callback);
    }

    public void deleteMine(String productId, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteMyReview(productId), callback);
    }

    /** Staff only. */
    public void delete(String reviewId, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteReview(reviewId), callback);
    }
}
