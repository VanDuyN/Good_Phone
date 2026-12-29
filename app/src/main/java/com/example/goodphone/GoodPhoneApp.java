package com.example.goodphone;

import android.app.Application;

import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.diagnostics.AppLog;
import com.example.goodphone.diagnostics.CrashHandler;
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
        CrashHandler.install(getFilesDir(), BuildConfig.VERSION_NAME);
        AppLog.toLogcat(BuildConfig.DEBUG);
        super.onCreate();
        SystemBarInsets.applyToAllActivities(this);
        SessionExpiryHandler.install(this, sessions);
    }
}
