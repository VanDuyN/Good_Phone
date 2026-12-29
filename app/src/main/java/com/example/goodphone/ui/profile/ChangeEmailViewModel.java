package com.example.goodphone.ui.profile;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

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

/** Changes the address the account signs in with, once a code mailed to it came back. */
@HiltViewModel
public class ChangeEmailViewModel extends SubmitViewModel {
    /** Kept in the saved state: reading the mail means leaving the app, which may be killed. */
    private static final String SENT_TO = "sentTo";

    private final AuthRepository auth;
    private final MutableLiveData<String> sentTo;
    private final MutableLiveData<Event<Boolean>> done = new MutableLiveData<>();

    @Inject
    public ChangeEmailViewModel(@NonNull AuthRepository auth, @NonNull SavedStateHandle state) {
        this.auth = auth;
        sentTo = state.getLiveData(SENT_TO, null);
    }

    /** The new address the code went to, or null while the first step is open. */
    public LiveData<String> sentTo() {
        return sentTo;
    }

    public LiveData<Event<Boolean>> done() {
        return done;
    }

    public void sendCode(String email, String password) {
        if (!Validators.isEmail(email)) {
            show(R.string.invalid_email);
            return;
        }
        if (!Validators.isPassword(password)) {
            show(R.string.password_wrong);
            return;
        }
        if (!begin()) {
            return;
        }
        String address = email.trim();
        auth.requestEmailChange(address, password, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                sentTo.setValue(address);
            }

            @Override
            public void onError(@NonNull AppError error) {
                if (error.is(AppError.INVALID_CREDENTIALS)) {
                    finish();
                    show(R.string.password_wrong);
                } else {
                    fail(error);
                }
            }
        });
    }

    public void startAgain() {
        sentTo.setValue(null);
    }

    public void confirm(String code) {
        if (!Validators.isResetCode(code)) {
            show(R.string.reset_code_format);
            return;
        }
        if (!begin()) {
            return;
        }
        auth.confirmEmailChange(code.trim(), new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                finish();
                done.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }
}
