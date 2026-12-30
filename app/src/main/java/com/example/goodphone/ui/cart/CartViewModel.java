package com.example.goodphone.ui.cart;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.CartSelection;
import com.example.goodphone.domain.QuantityRules;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The cart and which of its lines are ticked. The ticks live here, the cart on the server. */
@HiltViewModel
public class CartViewModel extends SubmitViewModel {
    private final CartRepository repository;
    private final CartSelection selection = new CartSelection();
    private final MutableLiveData<UiState<Cart>> cart = new MutableLiveData<>();

    /** Counts loads and changes: an older load must not bring back what a change removed. */
    private int version;

    @Inject
    public CartViewModel(@NonNull CartRepository repository) {
        this.repository = repository;
    }

    /** Sent again after every change of the ticks, so the screen has one thing to observe. */
    public LiveData<UiState<Cart>> cart() {
        return cart;
    }

    public CartSelection selection() {
        return selection;
    }

    /** Called whenever the screen is shown: ordering elsewhere changes the cart. */
    public void load() {
        if (current() == null) {
            cart.setValue(UiState.loading());
        }
        int asked = ++version;
        repository.get(new ResultCallback<Cart>() {
            @Override
            public void onSuccess(Cart result) {
                if (asked == version) {
                    publish(result);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                if (current() == null) {
                    cart.setValue(UiState.failed(error));
                } else {
                    show(ErrorMessages.of(error));
                }
            }
        });
    }

    public void increase(@NonNull CartLine line) {
        if (line.quantity >= QuantityRules.max(true, line.product.stock)) {
            show(line.product.stock < QuantityRules.MAX_SIGNED_IN
                    ? R.string.error_insufficient_stock : R.string.error_quantity_limit);
            return;
        }
        change(line, line.quantity + 1);
    }

    /** Does nothing at 1; removing a line is a separate, confirmed action. */
    public void decrease(@NonNull CartLine line) {
        int most = QuantityRules.max(true, line.product.stock);
        // A line that outgrew the stock goes straight to what is left.
        int next = Math.min(line.quantity - 1, Math.max(1, most));
        if (next >= 1) {
            change(line, next);
        }
    }

    private void change(CartLine line, int quantity) {
        if (begin()) {
            version++;
            repository.setQuantity(line.product.id, quantity, new Change());
        }
    }

    public void remove(@NonNull CartLine line) {
        if (begin()) {
            version++;
            repository.remove(line.product.id, new Change());
        }
    }

    public void clear() {
        if (begin()) {
            version++;
            repository.clear(new Change());
        }
    }

    public void tick(@NonNull CartLine line, boolean ticked) {
        selection.set(line.product.id, ticked);
        cart.setValue(cart.getValue());
    }

    public void tickAll(boolean ticked) {
        Cart shown = current();
        if (shown != null) {
            selection.setAll(shown, ticked);
            cart.setValue(cart.getValue());
        }
    }

    private Cart current() {
        UiState<Cart> state = cart.getValue();
        return state == null ? null : state.data;
    }

    private void publish(Cart result) {
        selection.retainOrderable(result);
        cart.setValue(UiState.of(result));
    }

    private final class Change implements ResultCallback<Cart> {
        @Override
        public void onSuccess(Cart result) {
            finish();
            publish(result);
        }

        @Override
        public void onError(@NonNull AppError error) {
            fail(error);
            if (!error.is(AppError.NETWORK)) {
                // The cart on the screen is out of date.
                load();
            }
        }
    }
}
