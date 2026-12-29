package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiCallback;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSummary;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

/** Catalogue, and its upkeep by an admin. */
public class ProductRepository {
    private static final int HOME_ITEMS_PER_SECTION = 10;

    private final ApiService api;

    public ProductRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void home(@NonNull ApiCallback<HomeSections> callback) {
        ApiCall.enqueue(api.home(HOME_ITEMS_PER_SECTION), callback);
    }

    public void list(@NonNull ProductQuery query, int page,
                     @NonNull ApiCallback<Page<ProductSummary>> callback) {
        ApiCall.enqueue(api.products(query.toParameters(page)), callback);
    }

    public void get(String id, @NonNull ApiCallback<Product> callback) {
        ApiCall.enqueue(api.product(id), callback);
    }

    public void create(@NonNull ProductInput input, @NonNull ApiCallback<Product> callback) {
        ApiCall.enqueue(api.createProduct(input), callback);
    }

    public void update(String id, @NonNull ProductInput input,
                       @NonNull ApiCallback<Product> callback) {
        ApiCall.enqueue(api.updateProduct(id, input), callback);
    }

    public void uploadImage(String id, @NonNull byte[] image, @NonNull String mimeType,
                            @NonNull ApiCallback<Product> callback) {
        RequestBody body = RequestBody.create(image, MediaType.parse(mimeType));
        ApiCall.enqueue(api.uploadProductImage(id,
                MultipartBody.Part.createFormData("image", "image", body)), callback);
    }

    public void delete(String id, @NonNull ApiCallback<Void> callback) {
        ApiCall.enqueue(api.deleteProduct(id), callback);
    }
}
