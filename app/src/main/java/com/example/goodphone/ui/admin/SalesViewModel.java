package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.SalesPeriod;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

/** A sales report for the chosen period. */
@HiltViewModel
public class SalesViewModel extends ViewModel {
    private final StatsRepository repository;
    private final MutableLiveData<UiState<SalesReport>> report = new MutableLiveData<>();
    private SalesPeriod period = SalesPeriod.THIS_MONTH;

    @Inject
    public SalesViewModel(@NonNull StatsRepository repository) {
        this.repository = repository;
        load();
    }

    public LiveData<UiState<SalesReport>> report() {
        return report;
    }

    @NonNull
    public SalesPeriod period() {
        return period;
    }

    public void choose(@NonNull SalesPeriod chosen) {
        if (chosen != period) {
            period = chosen;
            load();
        }
    }

    public void load() {
        SalesPeriod asked = period;
        long now = System.currentTimeMillis();
        report.setValue(UiState.loading());
        repository.sales(asked.from(now), asked.to(now), new ResultCallback<SalesReport>() {
            @Override
            public void onSuccess(SalesReport result) {
                if (asked == period) {
                    report.setValue(UiState.of(result));
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                if (asked == period) {
                    report.setValue(UiState.failed(error));
                }
            }
        });
    }

    /** Adds the days up per month, named by the first day that the report has of it. */
    @NonNull
    static List<Stats.Day> byMonth(@NonNull List<Stats.Day> days) {
        List<Stats.Day> months = new ArrayList<>();
        Stats.Day month = null;
        for (Stats.Day day : days) {
            if (month == null || !day.day.startsWith(month.day.substring(0, 7))) {
                month = new Stats.Day();
                month.day = day.day;
                months.add(month);
            }
            month.orders += day.orders;
            month.revenue += day.revenue;
        }
        return months;
    }
}
