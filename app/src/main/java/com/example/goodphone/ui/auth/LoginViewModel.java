package com.example.goodphone.ui.auth;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.Validators;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class LoginViewModel extends SubmitViewModel {
    private final AuthRepository auth;
    private final MutableLiveData<Event<User>> signedIn = new MutableLiveData<>();

    @Inject
    public LoginViewModel(@NonNull AuthRepository auth) {
        this.auth = auth;
    }

    public LiveData<Event<User>> signedIn() {
        return signedIn;
    }

    public void login(String email, String password) {
        if (!Validators.isEmail(email)) {
            show(R.string.invalid_email);
            return;
        }
        if (!Validators.isPassword(password)) {
            show(R.string.invalid_password);
            return;
        }
        if (!begin()) {
            return;
        }
        auth.login(email.trim(), password, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                finish();
                signedIn.setValue(new Event<>(user));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }
}
