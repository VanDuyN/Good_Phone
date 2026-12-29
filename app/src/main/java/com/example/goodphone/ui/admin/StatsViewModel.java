package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.repo.StatsRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class StatsViewModel extends ViewModel {
    private final StatsRepository repository;
    private final MutableLiveData<UiState<Stats>> stats = new MutableLiveData<>();

    @Inject
    public StatsViewModel(@NonNull StatsRepository repository) {
        this.repository = repository;
        load();
    }

    public LiveData<UiState<Stats>> stats() {
        return stats;
    }

    public void load() {
        stats.setValue(UiState.loading());
        repository.get(new ResultCallback<Stats>() {
            @Override
            public void onSuccess(Stats result) {
                stats.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                stats.setValue(UiState.failed(error));
            }
        });
    }
}
