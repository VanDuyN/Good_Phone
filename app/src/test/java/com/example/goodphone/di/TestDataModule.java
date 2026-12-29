package com.example.goodphone.di;

import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.data.session.SessionStore;
import com.example.goodphone.ui.FakeBackend;

import dagger.Module;
import dagger.Provides;
import dagger.hilt.components.SingletonComponent;
import dagger.hilt.testing.TestInstallIn;

import javax.inject.Singleton;

/** Screens under test talk to {@link FakeBackend} and keep the session in memory. */
@Module
@TestInstallIn(components = SingletonComponent.class, replaces = DataModule.class)
final class TestDataModule {
    private TestDataModule() {
    }

    @Provides
    @Singleton
    static SessionStore sessionStore() {
        return FakeBackend.current().store;
    }

    @Provides
    @Singleton
    static ApiService api(SessionManager sessions) {
        return FakeBackend.current().api(sessions);
    }
}
