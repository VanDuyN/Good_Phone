package com.example.goodphone.ui.common;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.app.ActivityOptions;
import android.content.Context;
import android.graphics.drawable.Animatable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.view.animation.DecelerateInterpolator;
import android.widget.ImageView;

import androidx.annotation.ColorRes;
import androidx.annotation.DrawableRes;
import androidx.annotation.NonNull;
import androidx.core.content.ContextCompat;

import com.example.goodphone.R;

/** Every animation of the app. With animations off, each one shows its end at once. */
public final class Motion {
    private static final int REVEAL_MS = 160;
    private static final int DISMISS_MS = 100;
    private static final int PHOTO_MS = 150;
    private static final int POP_MS = 120;
    private static final int GLOW_MS = 220;
    private static final float POP_FROM = 0.96f;
    /** The placeholder is gone by then; from nothing at all the photo would blink. */
    private static final float PHOTO_FROM = 0.4f;
    private static final int OPAQUE = 255;

    private Motion() {
    }

    /** False when the user turned animations off in the system settings. */
    public static boolean isOn(@NonNull Context context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            return ValueAnimator.areAnimatorsEnabled();
        }
        return Settings.Global.getFloat(context.getContentResolver(),
                Settings.Global.ANIMATOR_DURATION_SCALE, 1f) != 0f;
    }

    /** Shows content that has just loaded. Content that is already there does not move. */
    public static void reveal(@NonNull View content) {
        if (content.getVisibility() == View.VISIBLE) {
            return;
        }
        content.setVisibility(View.VISIBLE);
        if (isOnScreen(content)) {
            fadeIn(content, 0f, REVEAL_MS);
        }
    }

    /** Takes a view away, quicker than it came. */
    public static void dismiss(@NonNull View view) {
        if (view.getVisibility() != View.VISIBLE || !isOnScreen(view)) {
            settle(view);
            view.setVisibility(View.GONE);
            return;
        }
        view.animate().alpha(0f).setDuration(DISMISS_MS).withEndAction(() -> {
            view.setVisibility(View.GONE);
            view.setAlpha(1f);
        });
    }

    /** Fades in a photo that had to be fetched. */
    static void showPhoto(@NonNull View photo) {
        if (isOn(photo.getContext())) {
            fadeIn(photo, PHOTO_FROM, PHOTO_MS);
        }
    }

    /** A small bounce that says a tap was accepted. */
    public static void pop(@NonNull View view) {
        if (!isOnScreen(view)) {
            return;
        }
        settle(view);
        view.setScaleX(POP_FROM);
        view.setScaleY(POP_FROM);
        view.animate().scaleX(1f).scaleY(1f).setDuration(POP_MS)
                .setInterpolator(new DecelerateInterpolator());
    }

    /** Stops whatever a view was doing, for views that are used again for something else. */
    public static void settle(@NonNull View view) {
        view.animate().cancel();
        view.setAlpha(1f);
        view.setScaleX(1f);
        view.setScaleY(1f);
    }

    /** Lights up the background behind a value that has changed, and lets it fade. */
    public static void glow(@NonNull View value, @ColorRes int color) {
        if (!isOnScreen(value)) {
            return;
        }
        Drawable light = new ColorDrawable(ContextCompat.getColor(value.getContext(), color));
        value.setBackground(light);
        ValueAnimator fade = ValueAnimator.ofInt(OPAQUE, 0).setDuration(GLOW_MS);
        fade.setInterpolator(new DecelerateInterpolator());
        fade.addUpdateListener(step -> light.setAlpha((int) step.getAnimatedValue()));
        fade.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(@NonNull Animator animation) {
                // A later change may have lit it up again.
                if (value.getBackground() == light) {
                    value.setBackground(null);
                }
            }
        });
        fade.start();
    }

    /** Draws an animated picture once. With animations off the still one stays. */
    public static void draw(@NonNull ImageView view, @DrawableRes int picture) {
        if (!isOn(view.getContext())) {
            return;
        }
        view.setImageResource(picture);
        if (view.getDrawable() instanceof Animatable) {
            ((Animatable) view.getDrawable()).start();
        }
    }

    /** Options for a screen that fades in over the one before it. */
    @NonNull
    static Bundle fadeToScreen(@NonNull Context from) {
        boolean on = isOn(from);
        return ActivityOptions.makeCustomAnimation(from, on ? R.anim.screen_enter : 0,
                on ? R.anim.screen_stay : 0).toBundle();
    }

    private static void fadeIn(View view, float from, int duration) {
        view.animate().cancel();
        view.setAlpha(from);
        view.animate().alpha(1f).setDuration(duration)
                .setInterpolator(new DecelerateInterpolator());
    }

    /** A view that has not been drawn yet has nothing to move from. */
    private static boolean isOnScreen(View view) {
        View parent = view.getParent() instanceof View ? (View) view.getParent() : view;
        return isOn(view.getContext()) && parent.isShown() && parent.isLaidOut();
    }
}
