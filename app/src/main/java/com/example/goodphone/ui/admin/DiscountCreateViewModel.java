package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Discount;
import com.example.goodphone.data.repo.DiscountRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.DiscountForm;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class DiscountCreateViewModel extends SubmitViewModel {
    private final DiscountRepository discounts;
    private final MutableLiveData<Event<Boolean>> created = new MutableLiveData<>();

    @Inject
    public DiscountCreateViewModel(@NonNull DiscountRepository discounts) {
        this.discounts = discounts;
    }

    public LiveData<Event<Boolean>> created() {
        return created;
    }

    public void create(@NonNull DiscountForm form) {
        DiscountForm.Problem problem = form.check();
        if (problem != DiscountForm.Problem.NONE) {
            show(textOf(problem));
            return;
        }
        if (!begin()) {
            return;
        }
        discounts.create(form.toInput(), new ResultCallback<Discount>() {
            @Override
            public void onSuccess(Discount result) {
                finish();
                created.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    private static int textOf(DiscountForm.Problem problem) {
        switch (problem) {
            case CODE:
                return R.string.discount_invalid_code;
            case VALUE:
                return R.string.discount_invalid_value;
            case MAX_AMOUNT:
                return R.string.discount_invalid_max_amount;
            case MIN_SUBTOTAL:
                return R.string.discount_invalid_min_subtotal;
            case START:
                return R.string.discount_invalid_start;
            case END:
                return R.string.discount_invalid_end;
            default:
                return R.string.discount_invalid_uses;
        }
    }
}
