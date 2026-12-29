package com.example.goodphone.ui.product;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.repo.ProductRepository;

import org.junit.Rule;
import org.junit.Test;

import java.util.Collections;

public class RelatedProductsViewModelTest {
    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Test
    public void suggestionsOfTheShownProductAreRead() throws Exception {
        backend.answer(200, "{\"items\":[{\"id\":\"p2\",\"name\":\"Other\",\"price\":1000}]}");

        assertEquals("p2", open().items().getValue().get(0).id);
        assertEquals("/api/v1/products/p1/related", backend.request().getPath());
    }

    @Test
    public void aFailureShowsNothing() {
        backend.answerError(500, "INTERNAL");

        assertNull(open().items().getValue());
    }

    private RelatedProductsViewModel open() {
        return new RelatedProductsViewModel(new ProductRepository(backend.api),
                new SavedStateHandle(Collections.singletonMap(
                        ProductDetailViewModel.ARG_ID, "p1")));
    }
}
