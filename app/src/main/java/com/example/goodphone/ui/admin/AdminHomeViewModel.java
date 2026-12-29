package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.repo.AuthRepository;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class AdminHomeViewModel extends ViewModel {
    private final AuthRepository auth;

    @Inject
    public AdminHomeViewModel(@NonNull AuthRepository auth) {
        this.auth = auth;
    }

    public void logout() {
        auth.logout();
    }
}
