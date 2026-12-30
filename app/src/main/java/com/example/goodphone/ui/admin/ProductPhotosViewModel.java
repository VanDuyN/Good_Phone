package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Photo;
import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import javax.inject.Inject;

/** The photos of one product besides its main one. Every change is sent at once. */
@HiltViewModel
public class ProductPhotosViewModel extends SubmitViewModel {
    public static final String ARG_ID = "id";

    private final ProductRepository products;
    private final String id;
    private final MutableLiveData<UiState<List<Photo>>> photos = new MutableLiveData<>();
    /** Counts changes: photos read before one must not undo it on the screen. */
    private int changes;

    @Inject
    public ProductPhotosViewModel(@NonNull ProductRepository products,
                                  @NonNull SavedStateHandle args) {
        this.products = products;
        this.id = args.get(ARG_ID);
        load();
    }

    public LiveData<UiState<List<Photo>>> photos() {
        return photos;
    }

    public void load() {
        photos.setValue(UiState.loading());
        read();
    }

    public void add(@NonNull byte[] jpeg) {
        if (!begin()) {
            return;
        }
        products.addPhoto(id, jpeg, "image/jpeg", new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                finish();
                show(R.string.photos_added);
                changes++;
                put(result);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    public void delete(@NonNull Photo photo) {
        if (!begin()) {
            return;
        }
        products.deletePhoto(id, photo.id, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                show(R.string.photos_deleted);
                changes++;
                remove(photo);
                read();
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    private void read() {
        int before = changes;
        products.getAny(id, new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                if (before == changes) {
                    put(result);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                UiState<List<Photo>> shown = photos.getValue();
                if (shown == null || shown.data == null) {
                    photos.setValue(UiState.failed(error));
                } else {
                    show(ErrorMessages.of(error));
                }
            }
        });
    }

    /** Takes it off the screen at once, so it is gone even when reading again fails. */
    private void remove(Photo deleted) {
        UiState<List<Photo>> shown = photos.getValue();
        if (shown == null || shown.data == null) {
            return;
        }
        List<Photo> left = new ArrayList<>();
        for (Photo photo : shown.data) {
            if (!photo.id.equals(deleted.id)) {
                left.add(photo);
            }
        }
        photos.setValue(UiState.of(left));
    }

    private void put(Product product) {
        photos.setValue(UiState.of(
                product.photos == null ? Collections.emptyList() : product.photos));
    }
}
