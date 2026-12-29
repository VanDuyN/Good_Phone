package com.example.goodphone;

import android.app.Application;

import androidx.annotation.NonNull;

import com.example.goodphone.ui.common.SystemBarInsets;

public class GoodPhoneApp extends Application {
    private AppContainer container;

    @Override
    public void onCreate() {
        super.onCreate();
        container = new AppContainer(this);
        SystemBarInsets.applyToAllActivities(this);
    }

    @NonNull
    AppContainer container() {
        return container;
    }
}
