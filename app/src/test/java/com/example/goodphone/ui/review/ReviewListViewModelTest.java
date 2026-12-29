package com.example.goodphone.ui.review;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Review;
import com.example.goodphone.data.repo.ReviewRepository;
import com.example.goodphone.data.result.AppError;

import java.util.Collections;

import org.junit.Rule;
import org.junit.Test;

public class ReviewListViewModelTest {
    private static final String REVIEW = "{\"id\":\"r1\",\"rating\":4,\"comment\":\"\","
            + "\"authorName\":\"An N.\",\"createdAt\":\"2026-12-29T16:45:00.000Z\","
            + "\"updatedAt\":\"2026-12-29T16:45:00.000Z\"}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void aGuestReadsButIsNotOfferedToWrite() throws Exception {
        backend.answer(200, page(REVIEW));
        ReviewListViewModel list = open();

        assertEquals("/api/v1/products/p1/reviews?page=1&limit=20", backend.request().getPath());
        Review review = list.items().getValue().data.get(0);
        assertEquals(4, review.rating);
        assertFalse(review.hasComment());
        assertFalse(review.isEdited());
        assertFalse(list.mine().getValue().canReview);
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void aBuyerWritesAReviewAndSeesItInTheList() throws Exception {
        backend.signIn("customer");
        backend.answer(200, page(""));
        backend.answer(200, "{\"canReview\":true,\"review\":null}");
        ReviewListViewModel list = open();
        assertTrue(list.mine().getValue().canReview);
        backend.request();
        backend.request();

        backend.answer(200, REVIEW);
        backend.answer(200, page(REVIEW));
        backend.answer(200, "{\"canReview\":true,\"review\":" + REVIEW + "}");
        list.save(4, "  ");

        assertEquals("{\"rating\":4}", backend.request().getBody().readUtf8());
        assertEquals(1, list.items().getValue().data.size());
        assertEquals("r1", list.mine().getValue().review.id);
        assertEquals((Integer) R.string.review_saved, list.message().getValue().take());
    }

    @Test
    public void reviewsAreCountedAndFilteredByStars() throws Exception {
        String counts = ",\"ratingCounts\":{\"1\":0,\"2\":1,\"3\":0,\"4\":6,\"5\":12}}";
        String body = page(REVIEW);
        backend.answer(200, body.substring(0, body.length() - 1) + counts);
        ReviewListViewModel list = open();
        backend.request();
        assertEquals(19, list.counts().getValue().countAll());

        backend.answer(200, body.substring(0, body.length() - 1) + counts);
        list.filter(4);
        list.filter(4);
        assertEquals("/api/v1/products/p1/reviews?rating=4&page=1&limit=20",
                backend.request().getPath());
        assertEquals(6, list.counts().getValue().count(4));
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void starsAreRequired() {
        backend.answer(200, page(""));
        ReviewListViewModel list = open();
        list.save(0, "Good");

        assertEquals((Integer) R.string.review_rating_missing, list.message().getValue().take());
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void someoneWhoDidNotBuyIsTold() {
        backend.answer(200, page(""));
        ReviewListViewModel list = open();
        backend.answerError(403, AppError.NOT_PURCHASED);
        list.save(5, "Good");

        assertEquals((Integer) R.string.error_not_purchased, list.message().getValue().take());
        assertEquals(Boolean.FALSE, list.busy().getValue());
        assertNull(list.mine().getValue().review);
    }

    @Test
    public void staffRemoveAReview() throws Exception {
        backend.signIn("admin");
        backend.answer(200, page(REVIEW));
        backend.answer(200, "{\"canReview\":false,\"review\":null}");
        ReviewListViewModel list = open();
        assertTrue(list.isStaff());
        backend.request();
        backend.request();

        backend.answerNoContent();
        backend.answer(200, page(""));
        backend.answer(200, "{\"canReview\":false,\"review\":null}");
        list.delete(list.items().getValue().data.get(0));

        assertEquals("DELETE /api/v1/admin/reviews/r1 HTTP/1.1",
                backend.request().getRequestLine());
        assertTrue(list.items().getValue().data.isEmpty());
    }

    private ReviewListViewModel open() {
        return new ReviewListViewModel(new ReviewRepository(backend.api), backend.sessions,
                new SavedStateHandle(Collections.singletonMap(
                        ReviewListViewModel.ARG_PRODUCT, "p1")));
    }

    private static String page(String items) {
        return "{\"items\":[" + items + "],\"pagination\":{\"page\":1,\"limit\":20,"
                + "\"total\":1,\"totalPages\":1},\"ratingCounts\":{\"1\":0,\"2\":0,"
                + "\"3\":0,\"4\":1,\"5\":0}}";
    }
}
