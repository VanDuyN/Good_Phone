package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSpecs;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.domain.ProductForm;

import okhttp3.mockwebserver.RecordedRequest;
import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;

public class ProductEditViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Before
    public void setUp() {
        backend.signIn("admin");
    }

    @Test
    public void aFailedPictureDoesNotCreateTheProductTwice() throws Exception {
        ProductEditViewModel edit = open(null);
        edit.setImage(new byte[]{1, 2, 3});
        backend.answer(201, product(5));
        backend.answerError(400, "INVALID_UPLOAD");
        edit.save(input("5"));
        assertEquals("POST", backend.request().getMethod());
        assertTrue(backend.request().getPath().endsWith("/admin/products/p1/image"));
        assertFalse(edit.done().getValue());
        assertEquals((Integer) R.string.product_image_not_saved, edit.message().getValue().take());

        backend.answer(200, product(5));
        backend.answer(200, product(5));
        edit.save(input("5"));
        RecordedRequest second = backend.request();
        assertEquals("PATCH", second.getMethod());
        assertTrue(second.getPath().endsWith("/admin/products/p1"));
        assertTrue(edit.done().getValue());
    }

    @Test
    public void untouchedStockIsNotSent() throws Exception {
        ProductEditViewModel edit = openLoaded(7);
        backend.answer(200, product(7));
        edit.save(input("7"));
        assertFalse(backend.request().getBody().readUtf8().contains("tock\""));
    }

    @Test
    public void stockSoldMeanwhileIsShownAndNotOverwritten() throws Exception {
        ProductEditViewModel edit = openLoaded(7);
        backend.answerError(409, "STOCK_CHANGED");
        backend.answer(200, product(6));
        edit.save(input("20"));
        String sent = backend.request().getBody().readUtf8();
        assertTrue(sent, sent.contains("\"stock\":20"));
        assertTrue(sent, sent.contains("\"expectedStock\":7"));
        backend.request();
        assertEquals((Integer) 6, edit.newStock().getValue().take());
        assertFalse(edit.done().getValue());

        backend.answer(200, product(20));
        edit.save(input("20"));
        assertTrue(backend.request().getBody().readUtf8().contains("\"expectedStock\":6"));
        assertTrue(edit.done().getValue());
    }

    @Test
    public void anEmptyPriceBeforeTheSaleEndsTheSale() throws Exception {
        ProductEditViewModel edit = openLoaded(7);
        backend.answer(200, product(7));
        edit.save(input("7"));
        String sent = backend.request().getBody().readUtf8();
        assertTrue(sent, sent.contains("\"originalPrice\":null"));
        assertFalse(sent, sent.contains("expectedStock"));
    }

    private ProductEditViewModel open(String id) {
        SavedStateHandle args = new SavedStateHandle();
        args.set(ProductEditViewModel.ARG_ID, id);
        return new ProductEditViewModel(new ProductRepository(backend.api), args);
    }

    private ProductEditViewModel openLoaded(int stock) throws Exception {
        backend.answer(200, product(stock));
        ProductEditViewModel edit = open("p1");
        backend.request();
        return edit;
    }

    private static ProductInput input(String stock) {
        return new ProductForm("Phone", "OPPO", "1000", "", stock).toInput(new ProductSpecs());
    }

    private static String product(int stock) {
        return "{\"id\":\"p1\",\"name\":\"Phone\",\"brand\":\"OPPO\",\"price\":1000,\"stock\":"
                + stock + "}";
    }
}
