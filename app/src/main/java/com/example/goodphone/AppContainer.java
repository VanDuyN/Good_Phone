package com.example.goodphone;

import android.content.Context;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiBaseUrl;
import com.example.goodphone.data.api.ApiClient;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.AdminOrderRepository;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.repo.OrderRepository;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.session.KeystoreSessionStore;
import com.example.goodphone.data.session.SessionManager;

/** The objects that live as long as the app, wired by hand. */
public final class AppContainer {
    public final SessionManager sessions;
    public final AuthRepository auth;
    public final ProductRepository products;
    public final CartRepository cart;
    public final AddressRepository addresses;
    public final OrderRepository orders;
    public final AdminOrderRepository adminOrders;

    AppContainer(@NonNull Context context) {
        sessions = new SessionManager(new KeystoreSessionStore(context));
        ApiService api = ApiClient.create(
                ApiBaseUrl.require(BuildConfig.API_BASE_URL, BuildConfig.DEBUG), sessions);
        auth = new AuthRepository(api, sessions);
        products = new ProductRepository(api);
        cart = new CartRepository(api);
        addresses = new AddressRepository(api);
        orders = new OrderRepository(api);
        adminOrders = new AdminOrderRepository(api);
    }

    public static AppContainer of(@NonNull Context context) {
        return ((GoodPhoneApp) context.getApplicationContext()).container();
    }
}
