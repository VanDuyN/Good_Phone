package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Brand;
import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductEvent;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.result.ResultCallback;

import okhttp3.MediaType;
import okhttp3.MultipartBody;
import okhttp3.RequestBody;

import javax.inject.Inject;

/** Catalogue, and its upkeep by an admin. */
public class ProductRepository {
    private static final int HOME_ITEMS_PER_SECTION = 10;

    private final ApiService api;

    @Inject
    public ProductRepository(@NonNull ApiService api) {
        this.api = api;
    }

    public void home(@NonNull ResultCallback<HomeSections> callback) {
        ApiCall.enqueue(api.home(HOME_ITEMS_PER_SECTION), callback);
    }

    public void list(@NonNull ProductQuery query, int page,
                     @NonNull ResultCallback<Page<ProductSummary>> callback) {
        ApiCall.enqueue(api.products(query.toParameters(page)), callback);
    }

    /** The brands in the shop, by name. */
    public void brands(@NonNull ResultCallback<ItemList<Brand>> callback) {
        ApiCall.enqueue(api.brands(), callback);
    }

    public void get(String id, @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.product(id), callback);
    }

    /** For staff: the products customers see, and the hidden ones. */
    public void listAll(@NonNull ProductQuery query, int page,
                        @NonNull ResultCallback<Page<ProductSummary>> callback) {
        ApiCall.enqueue(api.allProducts(query.toParameters(page)), callback);
    }

    /** For staff: also finds a hidden product. */
    public void getAny(String id, @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.anyProduct(id), callback);
    }

    /** Phones in stock that resemble this one: the same brand first, then the nearest price. */
    public void related(String id, @NonNull ResultCallback<ItemList<ProductSummary>> callback) {
        ApiCall.enqueue(api.relatedProducts(id), callback);
    }

    public void create(@NonNull ProductInput input, @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.createProduct(input), callback);
    }

    public void update(String id, @NonNull ProductInput input,
                       @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.updateProduct(id, input), callback);
    }

    public void uploadImage(String id, @NonNull byte[] image, @NonNull String mimeType,
                            @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.uploadProductImage(id, part(image, mimeType)), callback);
    }

    /** Adds a photo besides the main one. */
    public void addPhoto(String id, @NonNull byte[] image, @NonNull String mimeType,
                         @NonNull ResultCallback<Product> callback) {
        ApiCall.enqueue(api.addProductPhoto(id, part(image, mimeType)), callback);
    }

    public void deletePhoto(String id, String photoId, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteProductPhoto(id, photoId), callback);
    }

    private static MultipartBody.Part part(byte[] image, String mimeType) {
        return MultipartBody.Part.createFormData(
                "image", "image", RequestBody.create(image, MediaType.parse(mimeType)));
    }

    /** What staff did to the product, newest first. */
    public void history(@NonNull String id, int page,
                        @NonNull ResultCallback<Page<ProductEvent>> callback) {
        ApiCall.enqueue(api.productHistory(id, page), callback);
    }

    public void delete(String id, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteProduct(id), callback);
    }
}
