package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.SubmitViewModel;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class CustomerDetailViewModel extends SubmitViewModel {
    public static final String ARG_ID = "id";

    private final CustomerRepository customers;
    private final SavedStateHandle args;
    private final MutableLiveData<UiState<Customer>> customer = new MutableLiveData<>();
    /** Counts changes: a refresh asked before one must not bring the old customer back. */
    private int version;

    @Inject
    public CustomerDetailViewModel(@NonNull CustomerRepository customers,
                                   @NonNull SavedStateHandle args) {
        this.customers = customers;
        this.args = args;
        load();
    }

    public LiveData<UiState<Customer>> customer() {
        return customer;
    }

    public void load() {
        customer.setValue(UiState.loading());
        customers.get(id(), new ResultCallback<Customer>() {
            @Override
            public void onSuccess(Customer result) {
                customer.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                customer.setValue(UiState.failed(error));
            }
        });
    }

    /** Asks again without hiding what is on the screen, which stays if there is no answer. */
    public void refresh() {
        if (shown() == null) {
            return;
        }
        int asked = version;
        customers.get(id(), new ResultCallback<Customer>() {
            @Override
            public void onSuccess(Customer result) {
                if (asked == version) {
                    customer.setValue(UiState.of(result));
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                show(ErrorMessages.of(error));
            }
        });
    }

    /**
     * Closes the account, or opens a closed one again. The caller says which, as the customer on
     * the screen may have changed since the question was asked.
     */
    public void setBlocked(boolean blocked) {
        if (shown() == null || !begin()) {
            return;
        }
        version++;
        customers.setBlocked(id(), blocked, new ResultCallback<Customer>() {
            @Override
            public void onSuccess(Customer changed) {
                finish();
                customer.setValue(UiState.of(changed));
                show(changed.isBlocked
                        ? R.string.customer_now_blocked : R.string.customer_now_unblocked);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    private Customer shown() {
        UiState<Customer> state = customer.getValue();
        return state == null ? null : state.data;
    }

    private String id() {
        return args.get(ARG_ID);
    }
}
