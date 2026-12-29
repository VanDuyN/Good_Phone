package com.example.goodphone;

import android.app.Application;

import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.common.SessionExpiryHandler;
import com.example.goodphone.ui.common.SystemBarInsets;

import dagger.hilt.android.HiltAndroidApp;

import javax.inject.Inject;

@HiltAndroidApp
public class GoodPhoneApp extends Application {
    @Inject
    SessionManager sessions;

    @Override
    public void onCreate() {
        super.onCreate();
        SystemBarInsets.applyToAllActivities(this);
        SessionExpiryHandler.install(this, sessions);
    }
}
