package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.domain.Timestamps;

import org.junit.Rule;
import org.junit.Test;

public class StatsViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void figuresAreReadAndAFailureCanBeRetried() throws Exception {
        backend.signIn("admin");
        backend.answerError(403, AppError.FORBIDDEN);
        StatsViewModel screen = new StatsViewModel(new StatsRepository(backend.api));
        assertTrue(screen.stats().getValue().error.is(AppError.FORBIDDEN));
        assertEquals("/api/v1/admin/stats", backend.request().getPath());

        backend.answer(200, "{\"ordersByStatus\":{\"pending\":3,\"completed\":12},"
                + "\"revenueToday\":8020000,\"revenueMonth\":96480000,"
                + "\"salesByDay\":[{\"day\":\"2026-12-24\",\"orders\":2,\"revenue\":15040000}],"
                + "\"lowStock\":[{\"id\":\"p1\",\"name\":\"Phone\",\"stock\":1}],"
                + "\"lowStockTotal\":4}");
        screen.load();

        Stats stats = screen.stats().getValue().data;
        assertEquals(8_020_000L, stats.revenueToday);
        assertEquals((Integer) 3, stats.ordersByStatus.get("pending"));
        assertEquals("24/12", Timestamps.shortDay(stats.salesByDay.get(0).day));
        assertEquals("p1", stats.lowStock.get(0).id);
        assertEquals(4, stats.lowStockTotal);
    }
}
