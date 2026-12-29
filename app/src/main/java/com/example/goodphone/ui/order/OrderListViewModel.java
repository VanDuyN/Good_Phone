package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.OrderGroup;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

/** Three tabs of orders. Where they come from is up to the customer or the staff version. */
public abstract class OrderListViewModel extends PagedViewModel<Order> {
    private OrderGroup group;
    private String text = "";

    /** Starts on that tab. */
    protected OrderListViewModel(@NonNull OrderGroup first) {
        group = first;
    }

    protected abstract void cancel(@NonNull String id, @NonNull String reason,
                                   @NonNull ResultCallback<Order> callback);

    /** Moves the order to its next status. */
    protected abstract void proceed(@NonNull Order order, @NonNull ResultCallback<Order> callback);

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

    public void cancel(@NonNull Order order, @NonNull String reason) {
        if (begin()) {
            cancel(order.id, reason, new Change(R.string.order_cancelled));
        }
    }

    public void proceed(@NonNull Order order) {
        if (begin()) {
            proceed(order, new Change(R.string.order_updated));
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

    @NonNull
    @Override
    protected final String keyOf(@NonNull Order order) {
        return order.id;
    }
}
