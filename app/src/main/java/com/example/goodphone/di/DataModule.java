package com.example.goodphone.di;

import android.content.Context;

import com.example.goodphone.BuildConfig;
import com.example.goodphone.data.api.ApiBaseUrl;
import com.example.goodphone.data.api.ApiClient;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.session.KeystoreSessionStore;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.data.session.SessionStore;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.InstallIn;
import dagger.hilt.android.qualifiers.ApplicationContext;
import dagger.hilt.components.SingletonComponent;

import java.io.File;

import javax.inject.Singleton;

/** What Hilt cannot build from a constructor. Everything else is marked with {@code @Inject}. */
@Module
@InstallIn(SingletonComponent.class)
final class DataModule {
    private DataModule() {
    }

    @Provides
    @Singleton
    static SessionStore sessionStore(@ApplicationContext Context context) {
        return new KeystoreSessionStore(context);
    }

    @Provides
    @Singleton
    static ApiService api(@ApplicationContext Context context, SessionManager sessions) {
        return ApiClient.create(
                ApiBaseUrl.require(BuildConfig.API_BASE_URL, BuildConfig.ALLOW_HTTP), sessions,
                new File(context.getCacheDir(), "answers"));
    }
}
