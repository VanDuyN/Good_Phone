package com.example.goodphone.ui.review;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.ReviewRepository;

import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Rule;
import org.junit.Test;

public class StaffReviewsViewModelTest {
    private static final String REVIEW = "{\"id\":\"r1\",\"rating\":2,\"comment\":\"Slow\","
            + "\"authorName\":\"An N.\",\"product\":{\"id\":\"p1\",\"name\":\"Phone\"},"
            + "\"reply\":";
    private static final String WAITING = page(REVIEW + "null}");
    private static final String ANSWERED = page(REVIEW + "{\"text\":\"Sorry\"}}");

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void startsWithTheReviewsThatWait() throws Exception {
        backend.answer(200, WAITING);
        StaffReviewsViewModel list = open();
        assertEquals("/api/v1/admin/reviews?answered=false&page=1&limit=20",
                backend.request().getPath());
        assertEquals("Phone", list.items().getValue().data.get(0).product.name);

        backend.answer(200, ANSWERED);
        list.showUnansweredOnly(false);
        list.showUnansweredOnly(false);
        assertEquals("/api/v1/admin/reviews?page=1&limit=20", backend.request().getPath());
        assertEquals("Sorry", list.items().getValue().data.get(0).replyText());
        assertEquals(2, backend.server.getRequestCount());
    }

    @Test
    public void showsAllReviewsOfOneProduct() throws Exception {
        backend.answer(200, ANSWERED);
        SavedStateHandle args = new SavedStateHandle();
        args.set(StaffReviewsViewModel.ARG_PRODUCT, "p1");
        StaffReviewsViewModel list = open(args);

        assertEquals("/api/v1/admin/reviews?product=p1&page=1&limit=20",
                backend.request().getPath());
        assertFalse(list.unansweredOnly());
    }

    @Test
    public void anAnsweredReviewLeavesTheList() throws Exception {
        backend.answer(200, WAITING);
        StaffReviewsViewModel list = open();
        backend.request();
        backend.answer(200, REVIEW + "{\"text\":\"Sorry\"}}");
        backend.answer(200, page(""));
        list.reply(list.items().getValue().data.get(0), " Sorry ");

        RecordedRequest sent = backend.request();
        assertEquals("PUT /api/v1/admin/reviews/r1/reply HTTP/1.1", sent.getRequestLine());
        assertEquals("{\"text\":\"Sorry\"}", sent.getBody().readUtf8());
        assertTrue(list.items().getValue().data.isEmpty());
        assertEquals((Integer) R.string.review_reply_saved, list.message().getValue().take());
    }

    @Test
    public void anEmptyTextTakesTheAnswerBack() throws Exception {
        backend.answer(200, ANSWERED);
        StaffReviewsViewModel list = open();
        backend.request();
        backend.answerNoContent();
        backend.answer(200, WAITING);
        list.reply(list.items().getValue().data.get(0), "  ");

        assertEquals("DELETE /api/v1/admin/reviews/r1/reply HTTP/1.1",
                backend.request().getRequestLine());
        assertEquals("", list.items().getValue().data.get(0).replyText());
    }

    @Test
    public void nothingIsSentForAnEmptyFirstAnswer() {
        backend.answer(200, WAITING);
        StaffReviewsViewModel list = open();
        list.reply(list.items().getValue().data.get(0), "  ");

        assertEquals((Integer) R.string.review_reply_missing, list.message().getValue().take());
        assertEquals(1, backend.server.getRequestCount());
    }

    private StaffReviewsViewModel open() {
        return open(new SavedStateHandle());
    }

    private StaffReviewsViewModel open(SavedStateHandle args) {
        return new StaffReviewsViewModel(new ReviewRepository(backend.api), args);
    }

    private static String page(String items) {
        return "{\"items\":[" + items + "],\"pagination\":{\"page\":1,\"limit\":20,"
                + "\"total\":1,\"totalPages\":1}}";
    }
}
