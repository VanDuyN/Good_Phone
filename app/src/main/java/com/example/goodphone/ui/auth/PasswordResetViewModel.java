package com.example.goodphone.ui.auth;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.Validators;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Two steps: ask for a code by mail, then set a new password with it. */
@HiltViewModel
public class PasswordResetViewModel extends SubmitViewModel {
    /** Kept in the saved state: reading the mail means leaving the app, which may be killed. */
    private static final String SENT_TO = "sentTo";

    private final AuthRepository auth;
    private final MutableLiveData<String> sentTo;
    private final MutableLiveData<Event<Boolean>> done = new MutableLiveData<>();

    @Inject
    public PasswordResetViewModel(@NonNull AuthRepository auth, @NonNull SavedStateHandle state) {
        this.auth = auth;
        sentTo = state.getLiveData(SENT_TO, null);
    }

    /** The address the code went to, or null while the first step is open. */
    public LiveData<String> sentTo() {
        return sentTo;
    }

    public LiveData<Event<Boolean>> done() {
        return done;
    }

    public void sendCode(String email) {
        if (!Validators.isEmail(email)) {
            show(R.string.invalid_email);
            return;
        }
        if (!begin()) {
            return;
        }
        String address = email.trim();
        auth.requestPasswordReset(address, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                sentTo.setValue(address);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    public void startAgain() {
        sentTo.setValue(null);
    }

    public void reset(String code, String password, String repeated) {
        String email = sentTo.getValue();
        if (email == null) {
            return;
        }
        int problem = problemOf(code, password, repeated);
        if (problem != 0) {
            show(problem);
            return;
        }
        if (!begin()) {
            return;
        }
        auth.resetPassword(email, code.trim(), password, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                done.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    @StringRes
    private static int problemOf(String code, String password, String repeated) {
        if (!Validators.isResetCode(code)) {
            return R.string.reset_code_format;
        }
        if (!Validators.isPassword(password)) {
            return R.string.invalid_password;
        }
        return password.equals(repeated) ? 0 : R.string.password_mismatch;
    }
}
