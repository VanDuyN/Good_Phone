package com.example.goodphone.ui.product;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.QuantityRules;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class ProductDetailViewModel extends SubmitViewModel {
    public static final String ARG_ID = "id";

    private final ProductRepository products;
    private final CartRepository cart;
    private final SessionManager sessions;
    private final String productId;
    private final MutableLiveData<UiState<Product>> product = new MutableLiveData<>();

    @Inject
    public ProductDetailViewModel(@NonNull ProductRepository products, @NonNull CartRepository cart,
                                  @NonNull SessionManager sessions,
                                  @NonNull SavedStateHandle args) {
        this.products = products;
        this.cart = cart;
        this.sessions = sessions;
        this.productId = args.get(ARG_ID);
        load();
    }

    public boolean isSignedIn() {
        return sessions.isSignedIn();
    }

    /** How many of this product one order may hold; 0 when there are none. */
    public int maxQuantity() {
        UiState<Product> shown = product.getValue();
        return shown == null || shown.data == null
                ? 0 : QuantityRules.max(isSignedIn(), shown.data.stock);
    }

    public LiveData<UiState<Product>> product() {
        return product;
    }

    /** Also used to refresh price and stock when the screen is shown again. */
    public void load() {
        UiState<Product> shown = product.getValue();
        if (shown == null || shown.data == null) {
            product.setValue(UiState.loading());
        }
        products.get(productId, new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                product.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                UiState<Product> current = product.getValue();
                if (current == null || current.data == null || error.is(AppError.NOT_FOUND)) {
                    product.setValue(UiState.failed(error));
                }
            }
        });
    }

    public void addToCart(int quantity) {
        if (!begin()) {
            return;
        }
        cart.add(productId, quantity, new ResultCallback<Cart>() {
            @Override
            public void onSuccess(Cart result) {
                finish();
                show(R.string.added_to_cart);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
                if (error.is(AppError.INSUFFICIENT_STOCK)) {
                    load();
                }
            }
        });
    }
}
