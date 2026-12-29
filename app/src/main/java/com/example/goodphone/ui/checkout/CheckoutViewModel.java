package com.example.goodphone.ui.checkout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import java.util.UUID;

/** Shows what an order costs and places it. Every amount comes from the server's quote. */
public class CheckoutViewModel extends SubmitViewModel {
    private final OrderRepository orders;
    private final OrderRequest selection;
    private final boolean signedIn;
    private final MutableLiveData<UiState<Quote>> quote = new MutableLiveData<>();
    private final MutableLiveData<Address> savedAddress = new MutableLiveData<>();
    private final MutableLiveData<Order> placed = new MutableLiveData<>();
    private final MutableLiveData<String> earlierOrder = new MutableLiveData<>();
    /** The same for every try from this screen, so a repeated request cannot order twice. */
    private final String attempt = UUID.randomUUID().toString();
    /** True once the server has said that the account has no address. */
    private boolean firstAddress;

    public CheckoutViewModel(@NonNull OrderRepository orders, @NonNull AddressRepository addresses,
                             boolean signedIn, @NonNull OrderRequest selection) {
        this.orders = orders;
        this.selection = selection;
        this.signedIn = signedIn;
        loadQuote();
        if (signedIn) {
            loadAddress(addresses);
        }
    }

    public LiveData<UiState<Quote>> quote() {
        return quote;
    }

    /** Arrives once, to fill the form in. */
    public LiveData<Address> savedAddress() {
        return savedAddress;
    }

    /** The order, once it exists. */
    public LiveData<Order> placed() {
        return placed;
    }

    /**
     * The code of the order an earlier try had placed after all, when its answer was lost and
     * the customer then changed the form.
     */
    public LiveData<String> earlierOrder() {
        return earlierOrder;
    }

    public void loadQuote() {
        quote.setValue(UiState.loading());
        orders.quote(selection, new ResultCallback<Quote>() {
            @Override
            public void onSuccess(Quote result) {
                quote.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                quote.setValue(UiState.failed(error));
            }
        });
    }

    private void loadAddress(AddressRepository addresses) {
        addresses.getDefault(new ResultCallback<Address>() {
            @Override
            public void onSuccess(@Nullable Address result) {
                if (result == null) {
                    firstAddress = true;
                } else {
                    savedAddress.setValue(result);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                // The customer can still type the address.
            }
        });
    }

    /** True when there is something to order at a price the customer can see. */
    public boolean canPlace() {
        UiState<Quote> shown = quote.getValue();
        return shown != null && shown.data != null && shown.data.isOrderable()
                && placed.getValue() == null && earlierOrder.getValue() == null;
    }

    public void place(@NonNull CheckoutForm form) {
        if (!canPlace() || !begin()) {
            return;
        }
        long total = quote.getValue().data.total;
        orders.place(form.toOrder(selection, total, signedIn && firstAddress), attempt,
                new ResultCallback<Order>() {
                    @Override
                    public void onSuccess(Order result) {
                        finish();
                        placed.setValue(result);
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        String code = error.detail("code");
                        if (error.is(AppError.IDEMPOTENCY_KEY_REUSED) && code != null) {
                            finish();
                            earlierOrder.setValue(code);
                            return;
                        }
                        fail(error);
                        if (error.is(AppError.TOTAL_CHANGED)
                                || error.is(AppError.INSUFFICIENT_STOCK)
                                || error.is(AppError.PRODUCT_UNAVAILABLE)
                                || error.is(AppError.CART_ITEM_MISSING)) {
                            loadQuote();
                        }
                    }
                });
    }
}
