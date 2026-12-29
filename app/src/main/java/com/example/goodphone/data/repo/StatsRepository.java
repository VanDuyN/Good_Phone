package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Stats;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** Sales figures. The server refuses them to anyone but an admin. */
public class StatsRepository {
    private final ApiService api;

    @Inject
    public StatsRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void get(@NonNull ResultCallback<Stats> callback) {
        ApiCall.enqueue(api.stats(), callback);
    }
}
