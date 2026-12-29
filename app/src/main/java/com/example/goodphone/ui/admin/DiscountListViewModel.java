package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.DiscountRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class DiscountListViewModel extends PagedViewModel<Discount> {
    private final DiscountRepository discounts;

    @Inject
    public DiscountListViewModel(@NonNull DiscountRepository discounts) {
        this.discounts = discounts;
        reload();
    }

    /** Stops a code that works, or lets a stopped one work again. */
    public void toggle(@NonNull Discount discount) {
        if (!begin()) {
            return;
        }
        discounts.setActive(discount.code, !discount.isActive, new ResultCallback<Discount>() {
            @Override
            public void onSuccess(Discount changed) {
                finish();
                show(changed.isActive ? R.string.discount_started : R.string.discount_stopped);
                refresh();
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    @NonNull
    @Override
    protected String keyOf(@NonNull Discount discount) {
        return discount.code;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Discount>> callback) {
        discounts.list(page, callback);
    }
}
