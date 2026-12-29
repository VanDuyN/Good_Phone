package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** A list that arrives page by page while the user scrolls. */
public abstract class PagedViewModel<T> extends SubmitViewModel {
    private final MutableLiveData<UiState<List<T>>> items = new MutableLiveData<>();
    private final MutableLiveData<Boolean> pulled = new MutableLiveData<>(false);
    private int page;
    private boolean hasNext;
    private boolean loading;
    private boolean stalled;
    /** Answers to an older request carry an older number and are dropped. */
    private int request;

    /** Asks the server for one page; pages count from 1. */
    protected abstract void fetch(int page, @NonNull ResultCallback<Page<T>> callback);

    /** What tells one item from another. */
    @NonNull
    protected abstract String keyOf(@NonNull T item);

    public final LiveData<UiState<List<T>>> items() {
        return items;
    }

    /** Whether the user pulled the list down and the answer has not arrived yet. */
    public final LiveData<Boolean> pulled() {
        return pulled;
    }

    /** The user pulled the list down. */
    public final void pull() {
        pulled.setValue(true);
        refresh();
    }

    /** Starts over with an empty screen. Use when the filter changes. */
    public final void reload() {
        items.setValue(UiState.loading());
        load(1, new ArrayList<>());
    }

    /** Starts over but keeps what is shown until the answer arrives. */
    public final void refresh() {
        if (shown().isEmpty()) {
            reload();
        } else {
            load(1, new ArrayList<>());
        }
    }

    /** Called near the end of the list; does nothing while a page is loading or none is left. */
    public final void loadMore() {
        if (!loading && hasNext && !stalled) {
            load(page + 1, shown());
        }
    }

    /** After a failed page, waits for the user's next gesture instead of trying in a loop. */
    public final void allowRetry() {
        stalled = false;
    }

    private List<T> shown() {
        UiState<List<T>> state = items.getValue();
        return state == null || state.data == null ? new ArrayList<>() : state.data;
    }

    /** A new item at the top pushes others onto the next page; those would show up twice. */
    private List<T> joined(List<T> before, List<T> next) {
        List<T> all = new ArrayList<>(before);
        Set<String> known = new HashSet<>();
        for (T item : before) {
            known.add(keyOf(item));
        }
        for (T item : next) {
            if (known.add(keyOf(item))) {
                all.add(item);
            }
        }
        return all;
    }

    private void load(int wanted, List<T> before) {
        int number = ++request;
        loading = true;
        stalled = false;
        fetch(wanted, new ResultCallback<Page<T>>() {
            @Override
            public void onSuccess(Page<T> result) {
                if (number != request) {
                    return;
                }
                loading = false;
                pulled.setValue(false);
                page = wanted;
                hasNext = result.hasNext();
                items.setValue(UiState.of(joined(before, result.items)));
            }

            @Override
            public void onError(@NonNull AppError error) {
                if (number != request) {
                    return;
                }
                loading = false;
                pulled.setValue(false);
                if (shown().isEmpty()) {
                    items.setValue(UiState.failed(error));
                } else {
                    stalled = true;
                    show(ErrorMessages.of(error));
                }
            }
        });
    }
}
