package com.example.goodphone.ui.home;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.MemorySessionStore;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.ArrayDeque;
import java.util.Queue;

public class HomeViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final ProductRepository products = mock(ProductRepository.class);
    private final Queue<ResultCallback<HomeSections>> pending = new ArrayDeque<>();
    private HomeViewModel home;

    @Before
    public void setUp() {
        doAnswer(call -> pending.add(call.getArgument(0))).when(products).home(any());
        home = new HomeViewModel(products, new SessionManager(new MemorySessionStore()));
    }

    @Test
    public void asksOnceWhileAnAnswerIsPending() {
        assertTrue(home.sections().getValue().isLoading());
        home.load();
        verify(products, times(1)).home(any());
    }

    @Test
    public void aFailedFirstLoadCanBeRetried() {
        pending.remove().onError(AppError.network());
        assertEquals(AppError.NETWORK, home.sections().getValue().error.code);

        home.load();
        HomeSections sections = new HomeSections();
        pending.remove().onSuccess(sections);
        assertSame(sections, home.sections().getValue().data);
    }

    @Test
    public void aFailedReloadLeavesTheSectionsOnTheScreen() {
        HomeSections sections = new HomeSections();
        pending.remove().onSuccess(sections);

        home.load();
        assertSame(sections, home.sections().getValue().data);
        pending.remove().onError(AppError.network());
        assertSame(sections, home.sections().getValue().data);
    }
}
