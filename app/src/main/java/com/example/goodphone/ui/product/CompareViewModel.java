package com.example.goodphone.ui.product;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.Product;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.domain.PhoneComparison;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.List;

import javax.inject.Inject;

/** Two phones side by side. Both must load: half a comparison says nothing. */
@HiltViewModel
public class CompareViewModel extends ViewModel {
    public static final String ARG_FIRST = "first";
    public static final String ARG_SECOND = "second";
    private static final String ONLY_DIFFERENCES = "onlyDifferences";

    private final ProductRepository products;
    private final SavedStateHandle args;
    private final MutableLiveData<UiState<PhoneComparison>> comparison = new MutableLiveData<>();
    private final MutableLiveData<List<PhoneComparison.Row>> rows = new MutableLiveData<>();
    /** Counts loads: an answer to an earlier one, or after a failure, is ignored. */
    private int version;

    @Inject
    public CompareViewModel(@NonNull ProductRepository products, @NonNull SavedStateHandle args) {
        this.products = products;
        this.args = args;
        load();
    }

    public LiveData<UiState<PhoneComparison>> comparison() {
        return comparison;
    }

    /** The lines to show: all of them, or only those that differ. */
    public LiveData<List<PhoneComparison.Row>> rows() {
        return rows;
    }

    @NonNull
    public String firstId() {
        return args.get(ARG_FIRST);
    }

    public boolean isOnlyDifferences() {
        return Boolean.TRUE.equals(args.get(ONLY_DIFFERENCES));
    }

    public void showOnlyDifferences(boolean wanted) {
        if (wanted != isOnlyDifferences()) {
            args.set(ONLY_DIFFERENCES, wanted);
            showRows();
        }
    }

    public void load() {
        version++;
        comparison.setValue(UiState.loading());
        Product[] loaded = new Product[2];
        ask(firstId(), loaded, 0);
        ask(args.get(ARG_SECOND), loaded, 1);
    }

    private void ask(String id, Product[] loaded, int place) {
        int asked = version;
        products.get(id, new ResultCallback<Product>() {
            @Override
            public void onSuccess(Product result) {
                loaded[place] = result;
                if (asked == version && loaded[0] != null && loaded[1] != null) {
                    comparison.setValue(UiState.of(new PhoneComparison(loaded[0], loaded[1])));
                    showRows();
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                if (asked == version) {
                    version++;
                    comparison.setValue(UiState.failed(error));
                }
            }
        });
    }

    private void showRows() {
        UiState<PhoneComparison> shown = comparison.getValue();
        if (shown != null && shown.data != null) {
            rows.setValue(isOnlyDifferences() ? shown.data.differences() : shown.data.rows);
        }
    }
}
