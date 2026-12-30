package com.example.goodphone.ui.admin;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import androidx.arch.core.executor.testing.InstantTaskExecutorRule;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.api.ApiServerRule;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import com.google.gson.Gson;

import okhttp3.mockwebserver.RecordedRequest;

import org.junit.Before;
import org.junit.Rule;
import org.junit.Test;
import org.mockito.ArgumentCaptor;

import java.util.Collections;

public class ProductPhotosViewModelTest {
    private static final String ONE = "{\"id\":\"p1\",\"name\":\"Phone\",\"imageUrl\":\"/uploads/m.webp\","
            + "\"photos\":[{\"id\":\"f1\",\"url\":\"/uploads/a.webp\"}]}";
    private static final String NONE = "{\"id\":\"p1\",\"name\":\"Phone\",\"photos\":[]}";

    @Rule
    public final InstantTaskExecutorRule instant = new InstantTaskExecutorRule();
    @Rule
    public final ApiServerRule backend = new ApiServerRule();

    @Before
    public void signIn() {
        backend.signIn("admin");
    }

    @Test
    public void photosAreAddedAndDeleted() throws Exception {
        backend.answer(200, NONE);
        ProductPhotosViewModel screen = open();
        assertTrue(screen.photos().getValue().data.isEmpty());
        backend.request();

        backend.answer(201, ONE);
        screen.add(new byte[]{1, 2});
        assertEquals("f1", screen.photos().getValue().data.get(0).id);
        RecordedRequest upload = backend.request();
        assertEquals("POST /api/v1/admin/products/p1/photos HTTP/1.1", upload.getRequestLine());

        backend.answerNoContent();
        backend.answer(200, NONE);
        screen.delete(screen.photos().getValue().data.get(0));
        assertTrue(screen.photos().getValue().data.isEmpty());
        assertEquals("DELETE /api/v1/admin/products/p1/photos/f1 HTTP/1.1",
                backend.request().getRequestLine());
    }

    @Test
    public void aFullGalleryIsExplainedAndStays() {
        backend.answer(200, ONE);
        ProductPhotosViewModel screen = open();
        backend.answerError(409, AppError.TOO_MANY_PHOTOS);
        screen.add(new byte[]{1});
        assertEquals((Integer) R.string.error_too_many_photos, screen.message().getValue().take());
        assertEquals(1, screen.photos().getValue().data.size());
    }

    @Test
    public void aDeletedPhotoIsGoneEvenWhenReadingAgainFails() {
        backend.answer(200, ONE);
        ProductPhotosViewModel screen = open();
        backend.answerNoContent();
        backend.answerError(500, "INTERNAL_ERROR");
        screen.delete(screen.photos().getValue().data.get(0));
        assertTrue(screen.photos().getValue().data.isEmpty());
    }

    @Test
    public void photosReadBeforeAnUploadDoNotHideIt() {
        ProductRepository products = mock(ProductRepository.class);
        ProductPhotosViewModel screen = new ProductPhotosViewModel(products,
                new SavedStateHandle(Collections.singletonMap(ProductPhotosViewModel.ARG_ID, "p1")));
        ArgumentCaptor<ResultCallback<Product>> read = ArgumentCaptor.captor();
        verify(products).getAny(eq("p1"), read.capture());

        screen.add(new byte[]{1});
        ArgumentCaptor<ResultCallback<Product>> upload = ArgumentCaptor.captor();
        verify(products).addPhoto(eq("p1"), any(), any(), upload.capture());
        upload.getValue().onSuccess(new Gson().fromJson(ONE, Product.class));
        read.getValue().onSuccess(new Gson().fromJson(NONE, Product.class));

        assertEquals(1, screen.photos().getValue().data.size());
    }

    private ProductPhotosViewModel open() {
        return new ProductPhotosViewModel(new ProductRepository(backend.api),
                new SavedStateHandle(Collections.singletonMap(ProductPhotosViewModel.ARG_ID, "p1")));
    }
}
