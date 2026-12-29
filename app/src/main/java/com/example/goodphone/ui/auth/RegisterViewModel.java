package com.example.goodphone.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Requests;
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
public class RegisterViewModel extends SubmitViewModel {
    private final AuthRepository auth;
    private final MutableLiveData<Event<User>> registered = new MutableLiveData<>();

    @Inject
    public RegisterViewModel(@NonNull AuthRepository auth) {
        this.auth = auth;
    }

    public LiveData<Event<User>> registered() {
        return registered;
    }

    /** Checks the form before the user is asked to confirm. */
    public boolean validate(@NonNull Requests.Register form) {
        int problem = problemOf(form);
        if (problem != 0) {
            show(problem);
        }
        return problem == 0;
    }

    public void register(@NonNull Requests.Register form) {
        if (!validate(form) || !begin()) {
            return;
        }
        auth.register(form, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                finish();
                registered.setValue(new Event<>(user));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    @StringRes
    private static int problemOf(Requests.Register form) {
        if (!Validators.isEmail(form.email)) {
            return R.string.invalid_email;
        }
        if (!Validators.isPassword(form.password)) {
            return R.string.invalid_password;
        }
        if (!Validators.isName(form.firstName) || !Validators.isName(form.lastName)) {
            return R.string.invalid_name;
        }
        return Validators.isPhone(form.phone) ? 0 : R.string.invalid_phone;
    }
}
