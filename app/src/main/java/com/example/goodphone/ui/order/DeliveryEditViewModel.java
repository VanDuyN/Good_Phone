package com.example.goodphone.ui.order;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Delivery;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Corrects the recipient and the address of an order, for its customer or for the staff. */
@HiltViewModel
public class DeliveryEditViewModel extends SubmitViewModel {
    private final OrderRepository orders;
    private final AdminOrderRepository adminOrders;
    private final String id;
    private final boolean staff;
    private final MutableLiveData<UiState<Order>> order = new MutableLiveData<>();
    private final MutableLiveData<CheckoutForm.Problem> problem = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();

    @Inject
    public DeliveryEditViewModel(@NonNull OrderRepository orders,
                                 @NonNull AdminOrderRepository adminOrders,
                                 @NonNull SavedStateHandle args) {
        this.orders = orders;
        this.adminOrders = adminOrders;
        id = args.get(OrderDetailViewModel.ARG_ID);
        staff = Boolean.TRUE.equals(args.get(OrderDetailViewModel.ARG_STAFF));
        load();
    }

    /** The order as it is now, to fill the form with. */
    public LiveData<UiState<Order>> order() {
        return order;
    }

    /** The first field to correct. */
    public LiveData<CheckoutForm.Problem> problem() {
        return problem;
    }

    public LiveData<Event<Boolean>> saved() {
        return saved;
    }

    public void load() {
        order.setValue(UiState.loading());
        ResultCallback<Order> callback = new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                order.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                order.setValue(UiState.failed(error));
            }
        };
        if (staff) {
            adminOrders.get(id, callback);
        } else {
            orders.get(id, callback);
        }
    }

    public void save(@NonNull CheckoutForm form) {
        UiState<Order> loaded = order.getValue();
        if (loaded == null || loaded.data == null) {
            return;
        }
        CheckoutForm.Problem found = form.check();
        problem.setValue(found);
        if (found != CheckoutForm.Problem.NONE || !begin()) {
            return;
        }
        Address before = loaded.data.shippingAddress;
        send(form.toDelivery(before == null ? null : before.city), new ResultCallback<Order>() {
            @Override
            public void onSuccess(Order result) {
                finish();
                saved.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    private void send(Delivery delivery, ResultCallback<Order> callback) {
        if (staff) {
            adminOrders.changeDelivery(id, delivery, callback);
        } else {
            orders.changeDelivery(id, delivery, callback);
        }
    }
}
