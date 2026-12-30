package com.example.goodphone.ui.cart;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Cart;
import com.example.goodphone.data.model.CartLine;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.result.ResultCallback;

import com.google.gson.Gson;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import okhttp3.mockwebserver.RecordedRequest;

public class CartViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private CartViewModel viewModel;

    @Before
    public void setUp() {
        backend.signIn("customer");
        viewModel = new CartViewModel(new CartRepository(backend.api));
    }

    @Test
    public void oneMoreIsSentAsTheNewQuantity() throws Exception {
        open(cart(2, 5, true));
        backend.answer(200, cart(3, 5, true));
        viewModel.increase(line());
        RecordedRequest request = backend.request();
        assertEquals("PUT", request.getMethod());
        assertEquals("{\"quantity\":3}", request.getBody().readUtf8());
        assertEquals(3, line().quantity);
    }

    @Test
    public void theStockIsTheLimit() throws Exception {
        open(cart(2, 2, true));
        viewModel.increase(line());
        assertEquals(1, backend.server.getRequestCount());
        assertEquals((Integer) R.string.error_insufficient_stock,
                viewModel.message().getValue().take());
    }

    @Test
    public void oneIsTheLeast() throws Exception {
        open(cart(1, 5, true));
        viewModel.decrease(line());
        assertEquals(1, backend.server.getRequestCount());
    }

    @Test
    public void aLineAboveTheStockDropsToWhatIsLeft() throws Exception {
        open(cart(6, 2, false));
        backend.answer(200, cart(2, 2, true));
        viewModel.decrease(line());
        assertEquals("{\"quantity\":2}", backend.request().getBody().readUtf8());
    }

    @Test
    public void unavailableLinesCannotBeOrdered() throws Exception {
        open(cart(6, 2, false));
        viewModel.tickAll(true);
        assertTrue(viewModel.selection().isEmpty());
    }

    @Test
    public void aRejectedChangeReloadsTheCart() throws Exception {
        open(cart(2, 5, true));
        backend.answerError(409, "INSUFFICIENT_STOCK");
        backend.answer(200, cart(2, 2, true));
        viewModel.increase(line());
        assertEquals(2, line().product.stock);
        assertNotNull(viewModel.message().getValue().take());
        assertFalse(viewModel.busy().getValue());
    }

    @Test
    public void clearingEmptiesTheCartAndTheTicks() throws Exception {
        open(cart(2, 5, true));
        viewModel.tickAll(true);
        backend.answer(200, "{\"items\":[],\"totalQuantity\":0,\"subtotal\":0}");
        viewModel.clear();
        assertEquals("DELETE /api/v1/cart HTTP/1.1", backend.request().getRequestLine());
        assertTrue(viewModel.cart().getValue().data.items.isEmpty());
        assertTrue(viewModel.selection().isEmpty());
    }

    @Test
    public void aCartThatCouldNotBeClearedStays() throws Exception {
        open(cart(2, 5, true));
        backend.answerError(500, "INTERNAL_ERROR");
        backend.answer(200, cart(2, 5, true));
        viewModel.clear();
        assertEquals(2, line().quantity);
        assertNotNull(viewModel.message().getValue().take());
    }

    @Test
    @SuppressWarnings("unchecked")
    public void anOldAnswerDoesNotUndoAChange() {
        CartRepository slow = mock(CartRepository.class);
        CartViewModel screen = new CartViewModel(slow);
        ArgumentCaptor<ResultCallback<Cart>> load = ArgumentCaptor.forClass(ResultCallback.class);
        screen.load();
        verify(slow).get(load.capture());
        load.getValue().onSuccess(parsed(2));
        screen.load();
        verify(slow, times(2)).get(load.capture());

        ArgumentCaptor<ResultCallback<Cart>> change = ArgumentCaptor.forClass(ResultCallback.class);
        screen.increase(screen.cart().getValue().data.items.get(0));
        verify(slow).setQuantity(anyString(), eq(3), change.capture());
        change.getValue().onSuccess(parsed(3));
        load.getValue().onSuccess(parsed(2));
        assertEquals(3, screen.cart().getValue().data.items.get(0).quantity);
    }

    private static Cart parsed(int quantity) {
        return new Gson().fromJson(cart(quantity, 5, true), Cart.class);
    }

    private void open(String json) throws Exception {
        backend.answer(200, json);
        viewModel.load();
        backend.request();
    }

    private CartLine line() {
        Cart cart = viewModel.cart().getValue().data;
        return cart.items.get(0);
    }

    private static String cart(int quantity, int stock, boolean available) {
        return "{\"items\":[{\"product\":{\"id\":\"p1\",\"name\":\"A\",\"price\":1000,\"stock\":"
                + stock + "},\"quantity\":" + quantity + ",\"lineTotal\":" + quantity * 1000
                + ",\"available\":" + available + "}],\"totalQuantity\":" + quantity
                + ",\"subtotal\":" + quantity * 1000 + "}";
    }
}
