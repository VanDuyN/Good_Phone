package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

/** One tab of orders at a time. */
public class OrderListViewModel extends PagedViewModel<Order> {
    private final OrderSource source;
    private OrderGroup group = OrderGroup.ACTIVE;
    private String text = "";

    public OrderListViewModel(@NonNull OrderSource source) {
        this.source = source;
    }

    public OrderGroup group() {
        return group;
    }

    public void open(@NonNull OrderGroup wanted) {
        if (wanted != group) {
            group = wanted;
            reload();
        }
    }

    public void search(@NonNull String wanted) {
        if (!wanted.trim().equals(text)) {
            text = wanted.trim();
            reload();
        }
    }

    public String text() {
        return text;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Order>> callback) {
        source.list(group, text, page, callback);
    }

    public void cancel(@NonNull Order order, @NonNull String reason) {
        if (begin()) {
            source.cancel(order, reason, new Change(R.string.order_cancelled));
        }
    }

    public void proceed(@NonNull Order order) {
        if (begin()) {
            source.proceed(order, new Change(R.string.order_updated));
        }
    }

    private final class Change implements ResultCallback<Order> {
        private final int done;

        Change(int done) {
            this.done = done;
        }

        @Override
        public void onSuccess(Order result) {
            finish();
            show(done);
            // The order may now belong to another tab.
            refresh();
        }

        @Override
        public void onError(@NonNull AppError error) {
            fail(error);
            if (error.is(AppError.INVALID_STATUS_CHANGE) || error.is(AppError.NOT_FOUND)) {
                refresh();
            }
        }
    }
}
