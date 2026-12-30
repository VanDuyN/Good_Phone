package com.example.goodphone.ui.common;

import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.GenericTransitionOptions;
import com.bumptech.glide.Glide;
import com.example.goodphone.BuildConfig;
import com.example.goodphone.R;

/** Loads product photos from the backend. */
public final class ProductImages {
    private ProductImages() {
    }

    /** @param path path given by the API, or null when the product has no photo */
    public static void load(@NonNull ImageView view, @Nullable String path) {
        Motion.settle(view);
        if (path == null) {
            Glide.with(view).clear(view);
            view.setImageResource(R.drawable.product_placeholder);
            return;
        }
        Glide.with(view)
                .load(url(BuildConfig.API_BASE_URL, path))
                .placeholder(R.drawable.product_placeholder)
                .error(R.drawable.product_placeholder)
                // Glide skips this for photos that are still in memory.
                .transition(GenericTransitionOptions.with(Motion::showPhoto))
                .into(view);
    }

    /** Shows a photo that has not been uploaded yet. */
    public static void load(@NonNull ImageView view, @NonNull byte[] jpeg) {
        Glide.with(view).load(jpeg).into(view);
    }

    static String url(String baseUrl, String path) {
        return baseUrl + (path.startsWith("/") ? path.substring(1) : path);
    }
}
