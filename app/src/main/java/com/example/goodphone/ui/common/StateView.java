package com.example.goodphone.ui.common;

import android.content.Context;
import android.util.AttributeSet;
import android.view.Gravity;
import android.view.LayoutInflater;
import android.view.View;
import android.widget.LinearLayout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;

import com.example.goodphone.R;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.databinding.ViewStateBinding;

/** Fills the place of a list while it loads, when it is empty, and when it could not be loaded. */
public class StateView extends LinearLayout {
    private final ViewStateBinding binding;

    public StateView(@NonNull Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        setOrientation(VERTICAL);
        setGravity(Gravity.CENTER);
        binding = ViewStateBinding.inflate(LayoutInflater.from(context), this);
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
        if (binding.stateProgress.getVisibility() == VISIBLE) {
            Motion.dismiss(this);
        } else {
            setVisibility(GONE);
        }
    }

    private void show(boolean loading, @StringRes int text, @StringRes int actionLabel,
                      @Nullable Runnable run) {
        Motion.settle(this);
        setVisibility(VISIBLE);
        binding.stateProgress.setVisibility(loading ? View.VISIBLE : View.GONE);
        binding.stateMessage.setVisibility(loading ? View.GONE : View.VISIBLE);
        binding.stateAction.setVisibility(run == null ? View.GONE : View.VISIBLE);
        if (!loading) {
            binding.stateMessage.setText(text);
        }
        if (run != null) {
            binding.stateAction.setText(actionLabel);
            binding.stateAction.setOnClickListener(view -> run.run());
        }
    }
}
