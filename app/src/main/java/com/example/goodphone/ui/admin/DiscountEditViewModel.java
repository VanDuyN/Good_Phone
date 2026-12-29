package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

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
public class DiscountEditViewModel extends SubmitViewModel {
    /** The {@link DiscountForm} of the code to change; absent for a new code. */
    public static final String ARG_FORM = "discount_form";

    private final DiscountRepository discounts;
    private final DiscountForm existing;
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();

    @Inject
    public DiscountEditViewModel(@NonNull DiscountRepository discounts,
                                 @NonNull SavedStateHandle args) {
        this.discounts = discounts;
        existing = args.get(ARG_FORM);
    }

    /** The code as it was when the screen opened, or null for a new one. */
    @Nullable
    public DiscountForm existing() {
        return existing;
    }

    public LiveData<Event<Boolean>> saved() {
        return saved;
    }

    public void save(@NonNull DiscountForm form) {
        DiscountForm.Problem problem = form.check();
        if (problem != DiscountForm.Problem.NONE) {
            show(textOf(problem));
            return;
        }
        if (!begin()) {
            return;
        }
        ResultCallback<Discount> callback = new ResultCallback<Discount>() {
            @Override
            public void onSuccess(Discount result) {
                finish();
                saved.setValue(new Event<>(true));
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        };
        if (existing == null) {
            discounts.create(form.toInput(), callback);
        } else {
            discounts.change(existing.code, form.toLimits(), callback);
        }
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
