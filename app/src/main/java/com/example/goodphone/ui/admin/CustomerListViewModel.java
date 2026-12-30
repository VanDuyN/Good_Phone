package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class CustomerListViewModel extends PagedViewModel<Customer> {
    private final CustomerRepository customers;
    private String text = "";
    private boolean topSpendingFirst;
    private boolean blockedOnly;

    @Inject
    public CustomerListViewModel(@NonNull CustomerRepository customers) {
        this.customers = customers;
        reload();
    }

    /** Whether the list leaves customers out, so that an empty one says little about the shop. */
    public boolean isNarrowed() {
        return blockedOnly || !text.isEmpty();
    }

    public void search(@NonNull String wanted) {
        if (!wanted.trim().equals(text)) {
            text = wanted.trim();
            reload();
        }
    }

    public void putTopSpendingFirst(boolean wanted) {
        if (wanted != topSpendingFirst) {
            topSpendingFirst = wanted;
            reload();
        }
    }

    public void showBlockedOnly(boolean wanted) {
        if (wanted != blockedOnly) {
            blockedOnly = wanted;
            reload();
        }
    }

    /** Closes the account, or opens a closed one again: the caller says which. */
    public void setBlocked(@NonNull Customer customer, boolean blocked) {
        if (!begin()) {
            return;
        }
        customers.setBlocked(customer.id, blocked, new ResultCallback<Customer>() {
            @Override
            public void onSuccess(Customer changed) {
                finish();
                show(changed.isBlocked
                        ? R.string.customer_now_blocked : R.string.customer_now_unblocked);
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
    protected String keyOf(@NonNull Customer customer) {
        return customer.id;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Customer>> callback) {
        customers.list(text, topSpendingFirst, blockedOnly, page, callback);
    }
}
