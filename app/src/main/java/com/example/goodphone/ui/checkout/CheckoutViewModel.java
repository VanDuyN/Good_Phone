package com.example.goodphone.ui.checkout;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Order;
import com.example.goodphone.data.model.OrderRequest;
import com.example.goodphone.data.model.Quote;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.CheckoutForm;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.List;
import java.util.UUID;

import javax.inject.Inject;

/** Shows what an order costs and places it. Every amount comes from the server's quote. */
@HiltViewModel
public class CheckoutViewModel extends SubmitViewModel {
    public static final String ARG_PRODUCT = "product";
    public static final String ARG_QUANTITY = "quantity";
    public static final String ARG_CART_PRODUCTS = "cartProducts";
    private static final String STATE_ATTEMPT = "attempt";
    private static final String STATE_DISCOUNT = "discount";

    private final OrderRepository orders;
    private final SavedStateHandle args;
    private final OrderRequest selection;
    private final User customer;
    private final MutableLiveData<UiState<Quote>> quote = new MutableLiveData<>();
    private final MutableLiveData<Address> savedAddress = new MutableLiveData<>();
    private final MutableLiveData<Order> placed = new MutableLiveData<>();
    private final MutableLiveData<String> earlierOrder = new MutableLiveData<>();
    /** The same for every try from this screen, so a repeated request cannot order twice. */
    private final String attempt;
    /** True once the server has said that the account has no address. */
    private boolean firstAddress;

    @Inject
    public CheckoutViewModel(@NonNull OrderRepository orders, @NonNull AddressRepository addresses,
                             @NonNull SessionManager sessions, @NonNull SavedStateHandle args) {
        this.orders = orders;
        this.args = args;
        this.selection = selection(args);
        this.selection.discountCode = args.get(STATE_DISCOUNT);
        this.attempt = attempt(args);
        this.customer = sessions.user();
        loadQuote();
        if (customer != null) {
            loadAddress(addresses);
        }
    }

    /** Kept when the system stops the app, so trying again cannot place a second order. */
    private static String attempt(@NonNull SavedStateHandle args) {
        String attempt = args.get(STATE_ATTEMPT);
        if (attempt == null) {
            attempt = UUID.randomUUID().toString();
            args.set(STATE_ATTEMPT, attempt);
        }
        return attempt;
    }

    private static OrderRequest selection(@NonNull SavedStateHandle args) {
        List<String> cartProducts = args.get(ARG_CART_PRODUCTS);
        if (cartProducts != null) {
            return OrderRequest.fromCart(cartProducts);
        }
        Integer quantity = args.get(ARG_QUANTITY);
        return OrderRequest.buyNow(args.get(ARG_PRODUCT), quantity == null ? 1 : quantity);
    }

    /** Whose name and phone number to start the form with; null for a guest. */
    @Nullable
    public User customer() {
        return customer;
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

    /** Asks for the price with this code; an empty one takes the code off again. */
    public void useDiscount(@NonNull String typed) {
        String code = typed.trim();
        if (Boolean.TRUE.equals(busy().getValue())
                || code.isEmpty() && selection.discountCode == null) {
            return;
        }
        setDiscount(code.isEmpty() ? null : code);
        loadQuote();
    }

    private void setDiscount(@Nullable String code) {
        selection.discountCode = code;
        args.set(STATE_DISCOUNT, code);
    }

    private static boolean refusesDiscount(AppError error) {
        return error.is(AppError.DISCOUNT_NOT_VALID) || error.is(AppError.DISCOUNT_BELOW_MINIMUM);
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
                if (selection.discountCode != null && refusesDiscount(error)) {
                    setDiscount(null);
                    show(ErrorMessages.of(error));
                    loadQuote();
                    return;
                }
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
        orders.place(form.toOrder(selection, total, customer != null && firstAddress), attempt,
                new ResultCallback<Order>() {
                    @Override
                    public void onSuccess(Order result) {
                        // The answer goes first, so that the form never shows in between.
                        placed.setValue(result);
                        finish();
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        String code = error.detail("code");
                        if (error.is(AppError.IDEMPOTENCY_KEY_REUSED) && code != null) {
                            earlierOrder.setValue(code);
                            finish();
                            return;
                        }
                        fail(error);
                        if (refusesDiscount(error)) {
                            setDiscount(null);
                        }
                        if (refusesDiscount(error)
                                || error.is(AppError.TOTAL_CHANGED)
                                || error.is(AppError.INSUFFICIENT_STOCK)
                                || error.is(AppError.PRODUCT_UNAVAILABLE)
                                || error.is(AppError.CART_ITEM_MISSING)) {
                            loadQuote();
                        }
                    }
                });
    }
}
