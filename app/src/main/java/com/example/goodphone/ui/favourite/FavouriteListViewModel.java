package com.example.goodphone.ui.favourite;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.model.ProductSummary;
import com.example.goodphone.data.repo.FavouriteRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The products the signed-in customer marked with a heart, last added first. */
@HiltViewModel
public class FavouriteListViewModel extends PagedViewModel<ProductSummary> {
    private final FavouriteRepository favourites;

    @Inject
    public FavouriteListViewModel(@NonNull FavouriteRepository favourites) {
        this.favourites = favourites;
        reload();
    }

    @NonNull
    @Override
    protected String keyOf(@NonNull ProductSummary product) {
        return product.id;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<ProductSummary>> callback) {
        favourites.list(page, callback);
    }
}
