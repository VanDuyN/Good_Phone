package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.result.AppError;

/** Base for screens that send something: one request at a time, and messages shown once. */
public abstract class SubmitViewModel extends ViewModel {
    private final MutableLiveData<Boolean> busy = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();

    public final LiveData<Boolean> busy() {
        return busy;
    }

    /** String resource to show. */
    public final LiveData<Event<Integer>> message() {
        return message;
    }

    /** False when a request is already running, so a double tap sends nothing. */
    protected final boolean begin() {
        if (Boolean.TRUE.equals(busy.getValue())) {
            return false;
        }
        busy.setValue(true);
        return true;
    }

    protected final void finish() {
        busy.setValue(false);
    }

    protected final void fail(@NonNull AppError error) {
        finish();
        show(ErrorMessages.of(error));
    }

    protected final void show(@StringRes int text) {
        message.setValue(new Event<>(text));
    }
}
