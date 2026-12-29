package com.example.goodphone.ui.product;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.CartRepository;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;

public class ProductDetailViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    private ProductDetailViewModel detail;

    @Before
    public void setUp() throws Exception {
        backend.signIn("customer");
        backend.answer(200, product(3));
        detail = new ProductDetailViewModel(new ProductRepository(backend.api),
                new CartRepository(backend.api), backend.sessions,
                new SavedStateHandle(Collections.singletonMap(
                        ProductDetailViewModel.ARG_ID, "p1")));
        assertEquals("/api/v1/products/p1", backend.request().getPath());
    }

    @Test
    public void theStockLimitsTheQuantity() {
        assertEquals(3, detail.maxQuantity());
    }

    @Test
    public void addingToTheCartSendsTheQuantity() throws Exception {
        backend.answer(200, "{\"items\":[],\"subtotal\":0}");
        detail.addToCart(2);

        assertEquals("{\"productId\":\"p1\",\"quantity\":2}",
                backend.request().getBody().readUtf8());
        assertEquals((Integer) R.string.added_to_cart, detail.message().getValue().take());
    }

    @Test
    public void soldOutMeanwhileLoadsTheNewStock() {
        backend.answerError(409, AppError.INSUFFICIENT_STOCK);
        backend.answer(200, product(0));
        detail.addToCart(2);

        assertEquals(0, detail.maxQuantity());
        assertEquals(Boolean.FALSE, detail.busy().getValue());
    }

    @Test
    public void aFailedRefreshKeepsTheProductUnlessItIsGone() {
        backend.answerError(500, "INTERNAL");
        detail.load();
        assertEquals("p1", detail.product().getValue().data.id);

        backend.answerError(404, AppError.NOT_FOUND);
        detail.load();
        assertNull(detail.product().getValue().data);
        assertTrue(detail.product().getValue().error.is(AppError.NOT_FOUND));
    }

    private static String product(int stock) {
        return "{\"id\":\"p1\",\"name\":\"Phone\",\"price\":1000,\"stock\":" + stock + "}";
    }
}
