package com.example.goodphone.data.model;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.Collections;

import org.junit.Test;

public class ProductTest {
    @Test
    public void theMainPhotoComesFirst() {
        Product product = new Product();
        assertTrue(product.allPhotos().isEmpty());

        Photo side = new Photo();
        side.url = "/side";
        product.photos = Collections.singletonList(side);
        product.imageUrl = "/main";
        assertEquals(Arrays.asList("/main", "/side"), product.allPhotos());
    }
}
