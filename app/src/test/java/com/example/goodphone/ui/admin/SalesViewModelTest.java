package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.SalesPeriod;
import com.example.goodphone.domain.Timestamps;

import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Arrays;
import java.util.List;

public class SalesViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();

    private final StatsRepository repository = mock(StatsRepository.class);

    @Test
    public void aLateAnswerForAnotherPeriodIsDropped() {
        SalesViewModel screen = new SalesViewModel(repository);
        screen.choose(SalesPeriod.LAST_YEAR);
        screen.choose(SalesPeriod.LAST_YEAR);

        @SuppressWarnings("unchecked")
        ArgumentCaptor<ResultCallback<SalesReport>> answers =
                ArgumentCaptor.forClass(ResultCallback.class);
        verify(repository, times(2)).sales(any(), any(), answers.capture());
        SalesReport year = new SalesReport();
        answers.getAllValues().get(0).onSuccess(new SalesReport());
        assertTrue(screen.report().getValue().isLoading());
        answers.getAllValues().get(1).onSuccess(year);
        assertEquals(year, screen.report().getValue().data);
    }

    @Test
    public void daysAddUpPerMonth() {
        List<Stats.Day> months = SalesViewModel.byMonth(Arrays.asList(
                day("2026-11-29", 1, 100), day("2026-11-30", 2, 200), day("2026-12-01", 0, 0)));

        assertEquals(2, months.size());
        assertEquals("11/2026", Timestamps.month(months.get(0).day));
        assertEquals(3, months.get(0).orders);
        assertEquals(300, months.get(0).revenue);
        assertEquals(0, months.get(1).orders);
    }

    private static Stats.Day day(String day, int orders, long revenue) {
        Stats.Day line = new Stats.Day();
        line.day = day;
        line.orders = orders;
        line.revenue = revenue;
        return line;
    }
}
