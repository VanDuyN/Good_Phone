package com.example.goodphone.ui.profile;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.StringRes;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.goodphone.R;
import com.example.goodphone.data.model.Address;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.repo.AddressRepository;
import com.example.goodphone.data.repo.AuthRepository;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;
import com.example.goodphone.domain.Validators;
import com.example.goodphone.ui.common.ErrorMessages;
import com.example.goodphone.ui.common.Event;
import com.example.goodphone.ui.common.SubmitViewModel;

import dagger.hilt.android.lifecycle.HiltViewModel;

import javax.inject.Inject;

/** Shared by the profile screen and its two fragments. */
@HiltViewModel
public class ProfileViewModel extends SubmitViewModel {
    private final AuthRepository auth;
    private final AddressRepository addresses;
    private final SessionManager sessions;
    private final MutableLiveData<User> user = new MutableLiveData<>();
    private final MutableLiveData<Address> address = new MutableLiveData<>();
    private final MutableLiveData<Event<Boolean>> saved = new MutableLiveData<>();
    private boolean addressLoaded;

    @Inject
    public ProfileViewModel(@NonNull AuthRepository auth, @NonNull AddressRepository addresses,
                            @NonNull SessionManager sessions) {
        this.auth = auth;
        this.addresses = addresses;
        this.sessions = sessions;
        user.setValue(sessions.user());
        if (sessions.isSignedIn()) {
            load();
        }
    }

    public boolean isSignedIn() {
        return sessions.isSignedIn();
    }

    public boolean isAdmin() {
        return sessions.isAdmin();
    }

    /** Null for a guest. Starts with the stored account, then the server's version. */
    public LiveData<User> user() {
        return user;
    }

    /** Null until loaded, and when the account has no address. */
    public LiveData<Address> address() {
        return address;
    }

    public LiveData<Event<Boolean>> saved() {
        return saved;
    }

    /** Shows what another screen changed meanwhile, such as the email. */
    public void showStored() {
        User stored = sessions.user();
        if (stored != null && user.getValue() != stored) {
            user.setValue(stored);
        }
    }

    public void load() {
        auth.refreshProfile(new ResultCallback<User>() {
            @Override
            public void onSuccess(User fresh) {
                user.setValue(fresh);
            }

            @Override
            public void onError(@NonNull AppError error) {
                // Not fail(): a save may be running, and it is not the one that failed.
                show(ErrorMessages.of(error));
            }
        });
        loadAddress();
    }

    private void loadAddress() {
        addresses.getDefault(new ResultCallback<Address>() {
            @Override
            public void onSuccess(Address result) {
                addressLoaded = true;
                address.setValue(result);
            }

            @Override
            public void onError(@NonNull AppError error) {
                show(ErrorMessages.of(error));
            }
        });
    }

    public void logout() {
        auth.logout();
    }

    /**
     * Saves the account, then the address if one was entered.
     *
     * @param newAddress null when the three address fields are empty
     */
    public void save(@NonNull Requests.UpdateProfile changes, @Nullable Address newAddress) {
        int problem = problemOf(changes, newAddress);
        if (problem != 0) {
            show(problem);
            return;
        }
        if (newAddress != null && !addressLoaded) {
            // Without the current address, saving could create a second one.
            show(R.string.address_not_loaded);
            loadAddress();
            return;
        }
        if (!begin()) {
            return;
        }
        auth.updateProfile(changes, new ResultCallback<User>() {
            @Override
            public void onSuccess(User updated) {
                user.setValue(updated);
                if (newAddress == null) {
                    done();
                } else {
                    saveAddress(newAddress);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                fail(error);
            }
        });
    }

    private void saveAddress(Address newAddress) {
        Address current = address.getValue();
        addresses.saveDefault(current == null ? null : current.id, newAddress,
                new ResultCallback<Address>() {
                    @Override
                    public void onSuccess(Address result) {
                        address.setValue(result);
                        done();
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        fail(error);
                    }
                });
    }

    private void done() {
        finish();
        saved.setValue(new Event<>(true));
    }

    @StringRes
    private static int problemOf(Requests.UpdateProfile changes, @Nullable Address newAddress) {
        if (!Validators.isName(changes.firstName) || !Validators.isName(changes.lastName)) {
            return R.string.invalid_name;
        }
        if (!Validators.isPhone(changes.phone)) {
            return R.string.invalid_phone;
        }
        if (newAddress != null && !(Validators.isAddressPart(newAddress.street)
                && Validators.isAddressPart(newAddress.ward)
                && Validators.isAddressPart(newAddress.district))) {
            return R.string.invalid_address;
        }
        return 0;
    }
}
