package com.example.goodphone.ui.common;

import android.view.View;

import androidx.annotation.NonNull;
import androidx.appcompat.widget.SearchView;

/** Searches while the user types, once they pause, and at once when they submit. */
public final class SearchInput {
    private static final long TYPING_PAUSE_MS = 350;

    public interface Listener {
        void onSearch(@NonNull String text);
    }

    private SearchInput() {
    }

    public static void bind(@NonNull SearchView search, @NonNull Listener listener) {
        Runnable run = () -> listener.onSearch(search.getQuery().toString());
        search.setOnQueryTextListener(new SearchView.OnQueryTextListener() {
            @Override
            public boolean onQueryTextSubmit(String text) {
                search.removeCallbacks(run);
                run.run();
                search.clearFocus();
                return true;
            }

            @Override
            public boolean onQueryTextChange(String text) {
                search.removeCallbacks(run);
                search.postDelayed(run, TYPING_PAUSE_MS);
                return true;
            }
        });
        search.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(@NonNull View view) {
            }

            @Override
            public void onViewDetachedFromWindow(@NonNull View view) {
                search.removeCallbacks(run);
            }
        });
    }
}
