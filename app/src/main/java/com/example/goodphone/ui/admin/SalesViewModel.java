package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.SalesReport;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.SalesPeriod;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.ArrayList;
import java.util.List;

import javax.inject.Inject;

/** A sales report for the chosen period. */
@HiltViewModel
public class SalesViewModel extends SubmitViewModel {
    private final StatsRepository repository;
    private final AdminOrderRepository orders;
    private final MutableLiveData<UiState<SalesReport>> report = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> fileReady = new MutableLiveData<>();
    private SalesPeriod period = SalesPeriod.THIS_MONTH;
    /** Waits here while the user chooses where to save it. */
    private byte[] file;

    @Inject
    public SalesViewModel(@NonNull StatsRepository repository,
                          @NonNull AdminOrderRepository orders) {
        this.repository = repository;
        this.orders = orders;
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

    /** The name to suggest for a file of orders that has arrived and can be saved. */
    public LiveData<Event<String>> fileReady() {
        return fileReady;
    }

    /** Fetches the orders placed in the period, whatever became of them. */
    public void export() {
        if (!begin()) {
            return;
        }
        long now = System.currentTimeMillis();
        String from = period.from(now);
        String to = period.to(now);
        orders.export(from, to, new ResultCallback<byte[]>() {
            @Override
            public void onSuccess(byte[] result) {
                finish();
                file = result;
                fileReady.setValue(new Event<>("orders-" + from + "-" + to + ".csv"));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    /** Hands the file over once; null when the system stopped the app in the meantime. */
    @Nullable
    public byte[] takeFile() {
        byte[] taken = file;
        file = null;
        return taken;
    }

    public void saved(boolean complete) {
        show(complete ? R.string.export_saved : R.string.export_failed);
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
