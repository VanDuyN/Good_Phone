package com.example.goodphone;

import android.app.Application;

import com.example.goodphone.ui.common.SystemBarInsets;

public class GoodPhoneApp extends Application {
    @Override
    public void onCreate() {
        super.onCreate();
        SystemBarInsets.applyToAllActivities(this);
    }
}
