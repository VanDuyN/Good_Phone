package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.LifecycleOwner;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.goodphone.R;

/** Pulling a list down asks the server for it again. */
public final class PullToRefresh {
    private PullToRefresh() {
    }

    public static void bind(@NonNull LifecycleOwner screen, @NonNull SwipeRefreshLayout area,
                            @NonNull PagedViewModel<?> viewModel) {
        area.setColorSchemeResources(R.color.brand_action);
        area.setOnRefreshListener(viewModel::pull);
        viewModel.pulled().observe(screen, area::setRefreshing);
    }
}
