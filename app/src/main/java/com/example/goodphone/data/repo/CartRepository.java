package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.result.ResultCallback;

import javax.inject.Inject;

/** The customer's cart. It lives on the server; every change answers with the whole new cart. */
public class CartRepository {
    private final ApiService api;

    @Inject
    public CartRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void get(@NonNull ResultCallback<Cart> callback) {
        ApiCall.enqueue(api.cart(), callback);
    }

    /** Adds to what the cart already holds. */
    public void add(String productId, int quantity, @NonNull ResultCallback<Cart> callback) {
        ApiCall.enqueue(api.addToCart(new Requests.CartItem(productId, quantity)), callback);
    }

    public void setQuantity(String productId, int quantity, @NonNull ResultCallback<Cart> callback) {
        ApiCall.enqueue(api.setCartQuantity(productId, new Requests.Quantity(quantity)), callback);
    }

    public void remove(String productId, @NonNull ResultCallback<Cart> callback) {
        ApiCall.enqueue(api.removeFromCart(productId), callback);
    }

    public void clear(@NonNull ResultCallback<Cart> callback) {
        ApiCall.enqueue(api.clearCart(), callback);
    }
}
