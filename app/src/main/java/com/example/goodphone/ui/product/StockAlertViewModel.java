package com.example.goodphone.ui.product;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.SavedStateHandle;

import com.example.goodphone.R;
import com.example.goodphone.data.repo.StockAlertRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** The button "tell me when it is back" on a sold-out product. */
@HiltViewModel
public class StockAlertViewModel extends SubmitViewModel {
    private final StockAlertRepository alerts;
    private final SessionManager sessions;
    private final String productId;
    private final MutableLiveData<Boolean> waiting = new MutableLiveData<>(false);
    private final MutableLiveData<Event<Boolean>> backInStock = new MutableLiveData<>();
    /** An answer asked for before a change must not undo it on the screen. */
    private int changes;

    @Inject
    public StockAlertViewModel(@NonNull StockAlertRepository alerts,
                               @NonNull SessionManager sessions,
                               @NonNull SavedStateHandle args) {
        this.alerts = alerts;
        this.sessions = sessions;
        this.productId = args.get(ProductDetailViewModel.ARG_ID);
    }

    /** True when the customer has asked to be told. */
    public LiveData<Boolean> waiting() {
        return waiting;
    }

    /** The product can be bought again, so what the screen shows is old. */
    public LiveData<Event<Boolean>> backInStock() {
        return backInStock;
    }

    /** When this fails the button keeps its text; asking twice does no harm. */
    public void load() {
        if (!sessions.isSignedIn()) {
            waiting.setValue(false);
            return;
        }
        int before = changes;
        alerts.isWaiting(productId, new ResultCallback<Boolean>() {
            @Override
            public void onSuccess(Boolean result) {
                if (before == changes) {
                    waiting.setValue(result);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                // Nothing the user asked for.
            }
        });
    }

    public void toggle() {
        if (!begin()) {
            return;
        }
        changes++;
        boolean wanted = !Boolean.TRUE.equals(waiting.getValue());
        alerts.set(productId, wanted, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                finish();
                changes++;
                waiting.setValue(wanted);
                show(wanted ? R.string.stock_alert_set : R.string.stock_alert_removed);
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
                if (error.is(AppError.IN_STOCK)) {
                    backInStock.setValue(new Event<>(true));
                }
            }
        });
    }
}
