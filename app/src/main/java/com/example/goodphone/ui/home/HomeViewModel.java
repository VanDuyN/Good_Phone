package com.example.goodphone.ui.home;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.model.HomeSections;
import com.example.goodphone.data.repo.ProductRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.ui.common.UiState;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

@HiltViewModel
public class HomeViewModel extends ViewModel {
    private final ProductRepository products;
    private final SessionManager sessions;
    private final MutableLiveData<UiState<HomeSections>> sections = new MutableLiveData<>();
    private boolean loading;

    @Inject
    public HomeViewModel(@NonNull ProductRepository products, @NonNull SessionManager sessions) {
        this.sessions = sessions;
        this.products = products;
        load();
    }

    public boolean isSignedIn() {
        return sessions.isSignedIn();
    }

    public LiveData<UiState<HomeSections>> sections() {
        return sections;
    }

    /** Loads the sections. Sections that are already shown stay up until the new ones arrive. */
    public void load() {
        if (loading) {
            return;
        }
        loading = true;
        if (!isShown()) {
            sections.setValue(UiState.loading());
        }
        products.home(new ResultCallback<HomeSections>() {
            @Override
            public void onSuccess(HomeSections result) {
                loading = false;
                sections.setValue(UiState.of(result));
            }

            @Override
            public void onError(@NonNull AppError error) {
                loading = false;
                if (!isShown()) {
                    sections.setValue(UiState.failed(error));
                }
            }
        });
    }

    private boolean isShown() {
        UiState<HomeSections> current = sections.getValue();
        return current != null && current.data != null;
    }
}
