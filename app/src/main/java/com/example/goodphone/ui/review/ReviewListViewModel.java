package com.example.goodphone.ui.review;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.MyReview;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.model.ReviewInput;
import com.example.goodphone.data.model.ReviewPage;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.Objects;

import javax.inject.Inject;

/** Reviews of one product. Buyers write theirs here, staff remove what does not belong. */
@HiltViewModel
public class ReviewListViewModel extends PagedViewModel<Review> {
    public static final String ARG_PRODUCT = "product_id";

    private final ReviewRepository reviews;
    private final SessionManager sessions;
    private final String productId;
    /** Null while all reviews are listed. */
    private Integer stars;
    private final MutableLiveData<ReviewPage> counts = new MutableLiveData<>();
    private final MutableLiveData<MyReview> mine = new MutableLiveData<>(new MyReview());

    @Inject
    public ReviewListViewModel(@NonNull ReviewRepository reviews, @NonNull SessionManager sessions,
                               @NonNull SavedStateHandle args) {
        this.reviews = reviews;
        this.sessions = sessions;
        this.productId = args.get(ARG_PRODUCT);
        reload();
        loadMine();
    }

    /** Whether the user may write a review, and the one they wrote. Never null. */
    public LiveData<MyReview> mine() {
        return mine;
    }

    /** The page that arrived last, for its counts per star. */
    public LiveData<ReviewPage> counts() {
        return counts;
    }

    @Nullable
    public Integer stars() {
        return stars;
    }

    /** Lists only the reviews with this many stars, or all of them for null. */
    public void filter(@Nullable Integer wanted) {
        if (!Objects.equals(stars, wanted)) {
            stars = wanted;
            reload();
        }
    }

    public boolean isStaff() {
        return sessions.isAdmin();
    }

    public void save(int rating, String comment) {
        if (rating < 1) {
            show(R.string.review_rating_missing);
        } else if (begin()) {
            reviews.save(productId, new ReviewInput(rating, comment),
                    changed(R.string.review_saved));
        }
    }

    public void deleteMine() {
        if (begin()) {
            reviews.deleteMine(productId, changed(R.string.review_deleted));
        }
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

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Review>> callback) {
        reviews.list(productId, stars, page, new ResultCallback<ReviewPage>() {
            @Override
            public void onSuccess(ReviewPage result) {
                counts.setValue(result);
                callback.onSuccess(result);
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
    }

    private void loadMine() {
        if (!sessions.isSignedIn()) {
            return;
        }
        reviews.mine(productId, new ResultCallback<MyReview>() {
            @Override
            public void onSuccess(MyReview result) {
                mine.setValue(result);
            }

            @Override
            public void onError(@NonNull AppError error) {
                // The button to write a review stays hidden; reading works without it.
            }
        });
    }

    private <T> ResultCallback<T> changed(int text) {
        return new ResultCallback<T>() {
            @Override
            public void onSuccess(T result) {
                finish();
                show(text);
                refresh();
                loadMine();
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        };
    }
}
