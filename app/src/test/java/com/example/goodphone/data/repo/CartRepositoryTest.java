package com.example.goodphone.data.repo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.api.RecordingCallback;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.result.AppError;

import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class CartRepositoryTest {
    private static final String CART = "{\"items\":[{\"product\":{\"id\":\"p1\",\"name\":\"A\","
            + "\"price\":1000,\"stock\":1},\"quantity\":2,\"lineTotal\":2000,"
            + "\"available\":false}],\"totalQuantity\":2,\"subtotal\":2000}";

    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private final RecordingCallback<Cart> callback = new RecordingCallback<>();
    private CartRepository cart;

    @Before
    public void setUp() {
        backend.signIn("customer");
        cart = new CartRepository(backend.api);
    }

    @Test
    public void readsTheCart() {
        backend.answer(200, CART);
        cart.get(callback);
        assertEquals(2000L, callback.result.subtotal);
        assertEquals("p1", callback.result.items.get(0).product.id);
        assertFalse(callback.result.items.get(0).available);
    }

    @Test
    public void addPostsAndSetPuts() throws Exception {
        backend.answer(200, CART);
        backend.answer(200, CART);

        cart.add("p1", 2, callback);
        cart.setQuantity("p1", 3, callback);

        RecordedRequest add = backend.request();
        assertEquals("POST /api/v1/cart/items HTTP/1.1", add.getRequestLine());
        assertEquals("{\"productId\":\"p1\",\"quantity\":2}", add.getBody().readUtf8());
        RecordedRequest set = backend.request();
        assertEquals("PUT /api/v1/cart/items/p1 HTTP/1.1", set.getRequestLine());
        assertEquals("{\"quantity\":3}", set.getBody().readUtf8());
    }

    @Test
    public void clearingAnswersWithTheEmptyCart() throws Exception {
        backend.answer(200, "{\"items\":[],\"totalQuantity\":0,\"subtotal\":0}");
        cart.clear(callback);
        assertEquals("DELETE /api/v1/cart HTTP/1.1", backend.request().getRequestLine());
        assertTrue(callback.result.items.isEmpty());
    }

    @Test
    public void stockErrorKeepsTheProductItIsAbout() {
        backend.answer(409, "{\"error\":{\"code\":\"INSUFFICIENT_STOCK\",\"message\":\"x\","
                + "\"details\":[{\"field\":\"p1\",\"message\":\"1 left\"}]}}");
        cart.setQuantity("p1", 9, callback);
        assertTrue(callback.error.is(AppError.INSUFFICIENT_STOCK));
        assertTrue(callback.error.concerns("p1"));
        assertFalse(callback.error.concerns("p2"));
    }
}
