package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.model.ProductInput;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Creates or changes one product; the picture is sent in a second request. */
@HiltViewModel
public class ProductEditViewModel extends SubmitViewModel {
    public static final String ARG_ID = "id";

    private final ProductRepository products;
    private final boolean editing;
    private final MutableLiveData<UiState<Product>> product = new MutableLiveData<>();
    private final MutableLiveData<Boolean> done = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Integer>> newStock = new MutableLiveData<>();
    /** Null until the product exists on the server. */
    private String id;
    /** The stock the user has been editing from. */
    private Integer knownStock;
    private byte[] image;

    @Inject
    public ProductEditViewModel(@NonNull ProductRepository products,
                                @NonNull SavedStateHandle args) {
        this.products = products;
        this.id = args.get(ARG_ID);
        editing = id != null;
        if (id != null) {
            load();
        }
    }

    /** False when the screen was opened to add a product. */
    public boolean isEditing() {
        return editing;
    }

    /** Never sent for a new product. */
    public LiveData<UiState<Product>> product() {
        return product;
    }

    /** The stock on the server when it changed while the form was open. */
    public LiveData<Event<Integer>> newStock() {
        return newStock;
    }

    /** True once everything is saved. */
    public LiveData<Boolean> done() {
        return done;
    }

    public void load() {
        product.setValue(UiState.loading());
        products.getAny(id, new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                knownStock = result.stock;
                product.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                product.setValue(UiState.failed(error));
            }
        });
    }

    /** A JPEG to upload with the next save. */
    public void setImage(@NonNull byte[] jpeg) {
        image = jpeg;
    }

    @Nullable
    public byte[] image() {
        return image;
    }

    public void save(@NonNull ProductInput input) {
        if (!begin()) {
            return;
        }
        ResultCallback<Product> saved = new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                // If the picture fails, saving again must not create a second product.
                id = result.id;
                knownStock = result.stock;
                if (image == null) {
                    complete();
                } else {
                    upload();
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
                if (error.is(AppError.STOCK_CHANGED)) {
                    loadStock();
                }
            }
        };
        if (id == null) {
            products.create(input, saved);
        } else {
            if (input.stock != null && input.stock.equals(knownStock)) {
                input.stock = null;
            } else {
                input.expectedStock = knownStock;
            }
            products.update(id, input, saved);
        }
    }

    private void loadStock() {
        products.getAny(id, new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                knownStock = result.stock;
                newStock.setValue(new Event<>(result.stock));
            }

            @Override
            public void onError(@NonNull AppError error) {
                // Saving again reports the change again.
            }
        });
    }

    private void upload() {
        products.uploadImage(id, image, "image/jpeg", new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                image = null;
                complete();
            }

            @Override
            public void onError(@NonNull AppError error) {
                finish();
                show(R.string.product_image_not_saved);
            }
        });
    }

    private void complete() {
        finish();
        show(R.string.product_saved);
        done.setValue(true);
    }
}
