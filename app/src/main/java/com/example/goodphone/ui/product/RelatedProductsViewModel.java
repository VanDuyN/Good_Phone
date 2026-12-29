package com.example.goodphone.ui.product;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.ItemList;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.List;

import javax.inject.Inject;

/** Suggestions below a product. They are an extra, so the page stays quiet when they fail. */
@HiltViewModel
public class RelatedProductsViewModel extends ViewModel {
    private final MutableLiveData<List<ProductSummary>> items = new MutableLiveData<>();

    @Inject
    public RelatedProductsViewModel(@NonNull ProductRepository products,
                                    @NonNull SavedStateHandle args) {
        products.related(args.get(ProductDetailViewModel.ARG_ID),
                new ResultCallback<ItemList<ProductSummary>>() {
                    @Override
                    public void onSuccess(ItemList<ProductSummary> result) {
                        items.setValue(result.items);
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        // Without suggestions the page is still complete.
                    }
                });
    }

    /** Set only when the suggestions have arrived. */
    public LiveData<List<ProductSummary>> items() {
        return items;
    }
}
