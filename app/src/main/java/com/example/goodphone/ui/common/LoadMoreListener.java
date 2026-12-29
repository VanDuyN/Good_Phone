package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

/** Asks for the next page a little before the user reaches the end. */
public final class LoadMoreListener extends RecyclerView.OnScrollListener {
    private static final int ITEMS_AHEAD = 6;

    private final PagedViewModel<?> viewModel;

    public LoadMoreListener(@NonNull PagedViewModel<?> viewModel) {
        this.viewModel = viewModel;
    }

    @Override
    public void onScrollStateChanged(@NonNull RecyclerView list, int state) {
        if (state == RecyclerView.SCROLL_STATE_DRAGGING) {
            viewModel.allowRetry();
        }
    }

    /** Also runs after a layout, so a first page shorter than the screen is continued. */
    @Override
    public void onScrolled(@NonNull RecyclerView list, int dx, int dy) {
        LinearLayoutManager layout = (LinearLayoutManager) list.getLayoutManager();
        RecyclerView.Adapter<?> adapter = list.getAdapter();
        if (layout != null && adapter != null && adapter.getItemCount() > 0
                && layout.findLastVisibleItemPosition() >= adapter.getItemCount() - ITEMS_AHEAD) {
            // Not allowed to change the list from inside a scroll callback.
            list.post(viewModel::loadMore);
        }
    }
}
