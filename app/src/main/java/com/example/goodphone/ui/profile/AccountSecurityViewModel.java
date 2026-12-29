package com.example.goodphone.ui.profile;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.Validators;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class AccountSecurityViewModel extends SubmitViewModel {
    /** What the account looks like after a request went through. */
    public enum Outcome { PASSWORD_CHANGED, PASSWORD_CHANGED_SIGNED_OUT, ACCOUNT_DELETED }

    private final AuthRepository auth;
    private final SessionManager sessions;
    private final MutableLiveData<Event<Outcome>> outcome = new MutableLiveData<>();

    @Inject
    public AccountSecurityViewModel(@NonNull AuthRepository auth,
                                    @NonNull SessionManager sessions) {
        this.auth = auth;
        this.sessions = sessions;
    }

    /** The server refuses to delete an admin account, so the button is not offered. */
    public boolean canDelete() {
        return !sessions.isAdmin();
    }

    public LiveData<Event<Outcome>> outcome() {
        return outcome;
    }

    public void changePassword(String current, String wanted, String repeated) {
        int problem = problemOf(current, wanted, repeated);
        if (problem != 0) {
            show(problem);
            return;
        }
        if (!begin()) {
            return;
        }
        auth.changePassword(current, wanted, new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                finish();
                outcome.setValue(new Event<>(user == null
                        ? Outcome.PASSWORD_CHANGED_SIGNED_OUT : Outcome.PASSWORD_CHANGED));
            }

            @Override
            public void onError(@NonNull AppError error) {
                refused(error);
            }
        });
    }

    public void deleteAccount(String password) {
        if (!Validators.isPassword(password)) {
            show(R.string.password_wrong);
            return;
        }
        if (!begin()) {
            return;
        }
        auth.deleteAccount(password, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                outcome.setValue(new Event<>(Outcome.ACCOUNT_DELETED));
            }

            @Override
            public void onError(@NonNull AppError error) {
                refused(error);
            }
        });
    }

    private void refused(AppError error) {
        if (error.is(AppError.INVALID_CREDENTIALS)) {
            finish();
            show(R.string.password_wrong);
        } else {
            fail(error);
        }
    }

    @StringRes
    private static int problemOf(String current, String wanted, String repeated) {
        if (!Validators.isPassword(current)) {
            return R.string.password_wrong;
        }
        if (!Validators.isPassword(wanted)) {
            return R.string.invalid_password;
        }
        if (!wanted.equals(repeated)) {
            return R.string.password_mismatch;
        }
        return wanted.equals(current) ? R.string.password_same : 0;
    }
}
