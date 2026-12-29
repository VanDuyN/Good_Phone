package com.example.goodphone.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.result.AppError;

/** Fills the place of a list while it loads, when it is empty, and when it could not be loaded. */
public class StateView extends LinearLayout {
    private final ProgressBar progress;
    private final TextView message;
    private final Button action;

    public StateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        LayoutInflater.from(context).inflate(R.layout.view_state, this, true);
        progress = findViewById(R.id.state_progress);
        message = findViewById(R.id.state_message);
        action = findViewById(R.id.state_action);
        setVisibility(GONE);
    }

    public void showLoading() {
        show(true, 0, 0, null);
    }

    public void showEmpty(@StringRes int text) {
        show(false, text, 0, null);
    }

    public void showEmpty(@StringRes int text, @StringRes int actionLabel, @NonNull Runnable run) {
        show(false, text, actionLabel, run);
    }

    public void showError(@NonNull AppError error, @NonNull Runnable retry) {
        show(false, ErrorMessages.of(error), R.string.retry, retry);
    }

    public void hide() {
        setVisibility(GONE);
    }

    private void show(boolean loading, @StringRes int text, @StringRes int actionLabel,
                      @Nullable Runnable run) {
        setVisibility(VISIBLE);
        progress.setVisibility(loading ? View.VISIBLE : View.GONE);
        message.setVisibility(loading ? View.GONE : View.VISIBLE);
        action.setVisibility(run == null ? View.GONE : View.VISIBLE);
        if (!loading) {
            message.setText(text);
        }
        if (run != null) {
            action.setText(actionLabel);
            action.setOnClickListener(view -> run.run());
        }
    }
}
