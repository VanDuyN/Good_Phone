package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.model.ReviewInput;
import com.example.goodphone.data.model.ReviewPage;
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

    /**
     * Newest first.
     *
     * @param stars only the reviews with this many, or null for all
     */
    public void list(String productId, @Nullable Integer stars, int page,
                     @NonNull ResultCallback<ReviewPage> callback) {
        ApiCall.enqueue(api.reviews(productId, stars, page, PAGE_SIZE), callback);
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

    /**
     * Staff only. Newest first, those of hidden products included.
     *
     * @param productId only the reviews of this product, or null for all
     */
    public void listAll(@Nullable String productId, boolean unansweredOnly, int page,
                        @NonNull ResultCallback<Page<Review>> callback) {
        ApiCall.enqueue(api.allReviews(productId, unansweredOnly ? false : null, page, PAGE_SIZE),
                callback);
    }

    /** Staff only. Replaces an earlier answer. */
    public void reply(String reviewId, @NonNull String text,
                      @NonNull ResultCallback<Review> callback) {
        ApiCall.enqueue(api.replyToReview(reviewId, new Requests.Reply(text)), callback);
    }

    /** Staff only. */
    public void deleteReply(String reviewId, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteReply(reviewId), callback);
    }
}
