package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.function.Consumer;

import javax.inject.Inject;

@HiltViewModel
public class OrderDetailViewModel extends SubmitViewModel {
    public static final String ARG_ID = "id";
    public static final String ARG_STAFF = "staff";
    public static final String ARG_CODE = "code";
    public static final String ARG_PHONE = "phone";

    private final OrderRepository orders;
    private final AdminOrderRepository adminOrders;
    private final SavedStateHandle args;
    private final MutableLiveData<UiState<Order>> order = new MutableLiveData<>();
    /** Counts changes: a refresh asked before one must not bring the old order back. */
    private int version;

    @Inject
    public OrderDetailViewModel(@NonNull OrderRepository orders,
                                @NonNull AdminOrderRepository adminOrders,
                                @NonNull SavedStateHandle args) {
        this.orders = orders;
        this.adminOrders = adminOrders;
        this.args = args;
        load();
    }

    public LiveData<UiState<Order>> order() {
        return order;
    }

    public void load() {
        order.setValue(UiState.loading());
        fetch(new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                order.setValue(UiState.failed(error));
            }
        });
    }

    /** Asks again without hiding what is on the screen, which stays if there is no answer. */
    public void refresh() {
        UiState<Order> shown = order.getValue();
        if (shown == null || shown.data == null) {
            return;
        }
        int asked = version;
        fetch(new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                if (asked == version) {
                    order.setValue(UiState.of(result));
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                show(ErrorMessages.of(error));
            }
        });
    }

    public void requestReturn(@NonNull String reason) {
        change(R.string.return_requested, done -> orders.requestReturn(id(), reason, done));
    }

    public void acceptReturn() {
        change(R.string.return_accepted, done -> adminOrders.acceptReturn(id(), done));
    }

    public void rejectReturn(@NonNull String reason) {
        change(R.string.return_rejected, done -> adminOrders.rejectReturn(id(), reason, done));
    }

    public void refundReturn(boolean restock) {
        change(R.string.return_refunded, done -> adminOrders.refundReturn(id(), restock, done));
    }

    /** Only for an order that a guest looked up; the lists have their own way to cancel. */
    public void cancelAsGuest(@NonNull String reason) {
        change(R.string.order_cancelled, done -> orders.cancelAsGuest(
                args.get(ARG_CODE), args.get(ARG_PHONE), reason, done));
    }

    private void change(@StringRes int done, @NonNull Consumer<ResultCallback<Order>> request) {
        if (!begin()) {
            return;
        }
        version++;
        request.accept(new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                finish();
                order.setValue(UiState.of(result));
                show(done);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
                if (error.is(AppError.RETURN_NOT_POSSIBLE)
                        || error.is(AppError.INVALID_STATUS_CHANGE)) {
                    refresh();
                }
            }
        });
    }

    private String id() {
        return args.get(ARG_ID);
    }

    public boolean isStaff() {
        return Boolean.TRUE.equals(args.get(ARG_STAFF));
    }

    /** The customer's own order, the staff's view of it, or a guest's lookup by code and phone. */
    private void fetch(@NonNull ResultCallback<Order> callback) {
        String id = args.get(ARG_ID);
        if (id == null) {
            orders.lookup(args.get(ARG_CODE), args.get(ARG_PHONE), callback);
        } else if (isStaff()) {
            adminOrders.get(id, callback);
        } else {
            orders.get(id, callback);
        }
    }
}
