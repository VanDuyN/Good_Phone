package com.example.goodphone.ui.common;

import android.widget.ImageView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.DefaultLifecycleObserver;
import androidx.lifecycle.LifecycleOwner;
import androidx.lifecycle.ViewModelProvider;

import com.example.goodphone.R;

import java.util.Collection;

/** Connects a screen with products to its hearts. */
public final class Favourites {
    private Favourites() {
    }

    /** Loads the hearts whenever the screen is shown, and speaks up when one cannot be changed. */
    @NonNull
    public static FavouritesViewModel bind(@NonNull AppCompatActivity screen) {
        FavouritesViewModel hearts = new ViewModelProvider(screen).get(FavouritesViewModel.class);
        screen.getLifecycle().addObserver(new DefaultLifecycleObserver() {
            @Override
            public void onStart(@NonNull LifecycleOwner owner) {
                hearts.load();
            }
        });
        hearts.signInNeeded().observe(screen, event -> {
            if (event.take() != null) {
                Dialogs.confirm(screen, R.string.sign_in_required_title,
                        R.string.sign_in_required_detail, R.string.sign_in,
                        () -> Navigator.openLogin(screen));
            }
        });
        hearts.message().observe(screen, event -> {
            Integer text = event.take();
            if (text != null) {
                Toast.makeText(screen, text, Toast.LENGTH_SHORT).show();
            }
        });
        return hearts;
    }

    /** As {@link #bind(AppCompatActivity)}, for lists of product cards. */
    @NonNull
    public static FavouritesViewModel bind(@NonNull AppCompatActivity screen,
                                           @NonNull Collection<ProductAdapter> lists) {
        FavouritesViewModel hearts = bind(screen);
        for (ProductAdapter list : lists) {
            list.setHeartListener(hearts::toggle);
            hearts.ids().observe(screen, list::showFavourites);
        }
        hearts.saved().observe(screen, event -> {
            String saved = event.take();
            if (saved != null) {
                for (ProductAdapter list : lists) {
                    list.popHeart(saved);
                }
            }
        });
        return hearts;
    }

    public static void show(@NonNull ImageView heart, boolean favourite) {
        heart.setImageResource(favourite ? R.drawable.ic_heart_filled : R.drawable.ic_heart_outline);
        heart.setContentDescription(heart.getContext().getString(
                favourite ? R.string.favourite_remove : R.string.favourite_add));
    }
}
