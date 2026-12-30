package com.example.goodphone.ui.common;

import androidx.annotation.NonNull;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import com.example.goodphone.data.repo.FavouriteRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;

import dagger.hilt.android.lifecycle.HiltViewModel;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

import javax.inject.Inject;

/** The hearts on a screen with products. */
@HiltViewModel
public class FavouritesViewModel extends ViewModel {
    private final FavouriteRepository favourites;
    private final SessionManager sessions;
    private final MutableLiveData<Set<String>> ids = new MutableLiveData<>(Collections.emptySet());
    private final MutableLiveData<Event<Boolean>> signInNeeded = new MutableLiveData<>();
    private final MutableLiveData<Event<Integer>> message = new MutableLiveData<>();
    private final MutableLiveData<Event<String>> saved = new MutableLiveData<>();
    /** Products with a change on its way; a second tap waits for the first. */
    private final Set<String> changing = new HashSet<>();
    /** A list asked for before a change must not undo it on the screen. */
    private int changes;

    @Inject
    public FavouritesViewModel(@NonNull FavouriteRepository favourites,
                               @NonNull SessionManager sessions) {
        this.favourites = favourites;
        this.sessions = sessions;
    }

    /** Ids of the products with a filled heart. Never null, never changed in place. */
    public LiveData<Set<String>> ids() {
        return ids;
    }

    public LiveData<Event<Boolean>> signInNeeded() {
        return signInNeeded;
    }

    /** Id of a product the server has just accepted as a favourite. */
    public LiveData<Event<String>> saved() {
        return saved;
    }

    /** String resource to show. */
    public LiveData<Event<Integer>> message() {
        return message;
    }

    /** Hearts are an extra: when they cannot be loaded the screen stays as it is. */
    public void load() {
        if (!sessions.isSignedIn()) {
            ids.setValue(Collections.emptySet());
            return;
        }
        int before = changes;
        favourites.ids(new ResultCallback<Set<String>>() {
            @Override
            public void onSuccess(Set<String> result) {
                if (before == changes) {
                    ids.setValue(result);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                // Nothing to undo and nothing the user asked for.
            }
        });
    }

    /** Fills or empties the heart at once, and puts it back if the server refuses. */
    public void toggle(@NonNull String productId) {
        if (!sessions.isSignedIn()) {
            signInNeeded.setValue(new Event<>(true));
            return;
        }
        if (!changing.add(productId)) {
            return;
        }
        boolean favourite = !ids.getValue().contains(productId);
        mark(productId, favourite);
        favourites.set(productId, favourite, new ResultCallback<Void>() {
            @Override
            public void onSuccess(Void result) {
                changing.remove(productId);
                changes++;
                if (favourite) {
                    saved.setValue(new Event<>(productId));
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                changing.remove(productId);
                mark(productId, !favourite);
                message.setValue(new Event<>(ErrorMessages.of(error)));
            }
        });
    }

    private void mark(String productId, boolean favourite) {
        changes++;
        Set<String> changed = new HashSet<>(ids.getValue());
        if (favourite) {
            changed.add(productId);
        } else {
            changed.remove(productId);
        }
        ids.setValue(changed);
    }
}
