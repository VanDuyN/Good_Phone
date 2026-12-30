package com.example.goodphone.ui.common;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.FavouriteRepository;

import org.junit.Rule;
import org.junit.Test;

public class FavouritesViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void aGuestIsAskedToSignInAndNothingIsSent() {
        FavouritesViewModel hearts = open();
        hearts.load();
        hearts.toggle("p1");

        assertNotNull(hearts.signInNeeded().getValue().take());
        assertTrue(hearts.ids().getValue().isEmpty());
        assertEquals(0, backend.server.getRequestCount());
    }

    @Test
    public void heartsAreLoadedAndCanBeEmptiedAndFilled() throws Exception {
        backend.signIn("customer");
        FavouritesViewModel hearts = open();
        backend.answer(200, "{\"productIds\":[\"p1\"]}");
        hearts.load();
        assertEquals("/api/v1/me/favourites/ids", backend.request().getPath());
        assertTrue(hearts.ids().getValue().contains("p1"));

        backend.answerNoContent();
        hearts.toggle("p1");
        assertEquals("DELETE /api/v1/me/favourites/p1 HTTP/1.1",
                backend.request().getRequestLine());
        assertFalse(hearts.ids().getValue().contains("p1"));

        backend.answerNoContent();
        hearts.toggle("p2");
        assertEquals("PUT /api/v1/me/favourites/p2 HTTP/1.1", backend.request().getRequestLine());
        assertTrue(hearts.ids().getValue().contains("p2"));
        assertEquals("only a product that was added is announced",
                "p2", hearts.saved().getValue().take());
        assertNull(hearts.message().getValue());
    }

    @Test
    public void aRefusedChangeIsTakenBackAndExplained() {
        backend.signIn("customer");
        FavouritesViewModel hearts = open();
        backend.answerError(404, "NOT_FOUND");
        hearts.toggle("gone");

        assertFalse(hearts.ids().getValue().contains("gone"));
        assertNull(hearts.saved().getValue());
        assertNotNull(hearts.message().getValue().take());
    }

    @Test
    public void heartsStayAsTheyAreWhenTheListCannotBeLoaded() {
        backend.signIn("customer");
        FavouritesViewModel hearts = open();
        backend.answerNoContent();
        hearts.toggle("p1");
        backend.answerError(500, "INTERNAL");
        hearts.load();

        assertTrue(hearts.ids().getValue().contains("p1"));
        assertNull(hearts.message().getValue());
    }

    private FavouritesViewModel open() {
        return new FavouritesViewModel(new FavouriteRepository(backend.api), backend.sessions);
    }
}
