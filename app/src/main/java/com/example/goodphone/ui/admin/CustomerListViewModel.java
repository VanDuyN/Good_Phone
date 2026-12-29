package com.example.goodphone.ui.admin;

import androidx.annotation.NonNull;

import com.example.goodphone.data.model.Customer;
import com.example.goodphone.data.model.Page;
import com.example.goodphone.data.repo.CustomerRepository;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.ui.common.PagedViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class CustomerListViewModel extends PagedViewModel<Customer> {
    private final CustomerRepository customers;
    private String text = "";
    private boolean topSpendingFirst;

    @Inject
    public CustomerListViewModel(@NonNull CustomerRepository customers) {
        this.customers = customers;
        reload();
    }

    public String text() {
        return text;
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

    @NonNull
    @Override
    protected String keyOf(@NonNull Customer customer) {
        return customer.id;
    }

    @Override
    protected void fetch(int page, @NonNull ResultCallback<Page<Customer>> callback) {
        customers.list(text, topSpendingFirst, page, callback);
    }
}
