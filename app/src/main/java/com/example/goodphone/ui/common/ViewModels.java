package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.ViewModel;
import androidx.lifecycle.ViewModelProvider;
import androidx.lifecycle.ViewModelStoreOwner;

/** Creates view models that take constructor arguments. */
public final class ViewModels {
    public interface Creator<T> {
        T create();
    }

    private ViewModels() {
    }

    public static <T extends ViewModel> T get(@NonNull ViewModelStoreOwner owner,
                                              @NonNull Class<T> type,
                                              @NonNull Creator<T> creator) {
        return new ViewModelProvider(owner, new ViewModelProvider.Factory() {
            @NonNull
            @Override
            public <V extends ViewModel> V create(@NonNull Class<V> requested) {
                V created = requested.cast(creator.create());
                if (created == null) {
                    throw new IllegalStateException("No view model for " + requested);
                }
                return created;
            }
        }).get(type);
    }
}
