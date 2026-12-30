package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.api.ApiService;
import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.model.User;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.data.session.SessionManager;

import javax.inject.Inject;

/** Sign-up, sign-in and the customer's own profile. */
public class AuthRepository {
    private final ApiService api;
    private final SessionManager sessions;

    @Inject
    public AuthRepository(@NonNull ApiService api, @NonNull SessionManager sessions) {
        this.api = api;
        this.sessions = sessions;
    }

    /** Creates the account and signs it in. */
    public void register(@NonNull Requests.Register form, @NonNull ResultCallback<User> callback) {
        ApiCall.enqueue(api.register(form), startSession(callback));
    }

    public void login(String email, String password, @NonNull ResultCallback<User> callback) {
        ApiCall.enqueue(api.login(new Requests.Login(email, password)), startSession(callback));
    }

    /**
     * Signs out on this device at once. The server is told as well, but a phone that is offline
     * must still be able to sign out.
     */
    public void logout() {
        Session session = sessions.current();
        sessions.end();
        if (session != null) {
            ApiCall.enqueue(api.logout(new Requests.RefreshToken(session.refreshToken)),
                    new ResultCallback<Void>() {
                        @Override
                        public void onSuccess(Void result) {
                        }

                        @Override
                        public void onError(@NonNull AppError error) {
                        }
                    });
        }
    }

    /**
     * Reads the account again, because its name or role may have changed on the server. When the
     * stored account changed while waiting, that newer one is kept and handed to the callback.
     */
    public void refreshProfile(@NonNull ResultCallback<User> callback) {
        User before = sessions.user();
        ResultCallback<User> store = storeUser(callback);
        ApiCall.enqueue(api.me(), new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                User stored = sessions.user();
                if (stored == null || stored == before) {
                    store.onSuccess(user);
                } else {
                    callback.onSuccess(stored);
                }
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        });
    }

    public void updateProfile(@NonNull Requests.UpdateProfile changes,
                              @NonNull ResultCallback<User> callback) {
        ApiCall.enqueue(api.updateMe(changes), storeUser(callback));
    }

    /**
     * Changes the password. The server then ends every sign-in of the account, so this device
     * signs in again with the new password.
     *
     * @param callback gets null when the password was changed but signing in again failed; the
     *                 user is then signed out
     */
    public void changePassword(String currentPassword, String newPassword,
                               @NonNull ResultCallback<User> callback) {
        User user = sessions.user();
        if (user == null) {
            callback.onError(new AppError(401, AppError.UNAUTHORIZED, null));
            return;
        }
        ApiCall.enqueue(api.changePassword(
                new Requests.ChangePassword(currentPassword, newPassword)),
                new ResultCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        sessions.end();
                        login(user.email, newPassword, new ResultCallback<User>() {
                            @Override
                            public void onSuccess(User again) {
                                callback.onSuccess(again);
                            }

                            @Override
                            public void onError(@NonNull AppError error) {
                                callback.onSuccess(null);
                            }
                        });
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        callback.onError(error);
                    }
                });
    }

    /** Has a reset code mailed. Succeeds for an unknown address too, and never says which. */
    public void requestPasswordReset(String email, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.requestPasswordReset(new Requests.Email(email)), callback);
    }

    /** Has a code mailed to the new address. The account keeps its old one until the code is in. */
    public void requestEmailChange(String email, String password,
                                   @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.requestEmailChange(new Requests.ChangeEmail(email, password)),
                callback);
    }

    public void confirmEmailChange(String code, @NonNull ResultCallback<User> callback) {
        ApiCall.enqueue(api.confirmEmailChange(new Requests.Code(code)), storeUser(callback));
    }

    /** Sets a new password with the mailed code. Does not sign in. */
    public void resetPassword(String email, String code, String newPassword,
                              @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.confirmPasswordReset(
                new Requests.PasswordReset(email, code, newPassword)), callback);
    }

    /** Deletes the account for good and signs out. */
    public void deleteAccount(String password, @NonNull ResultCallback<Void> callback) {
        ApiCall.enqueue(api.deleteAccount(new Requests.Password(password)),
                new ResultCallback<Void>() {
                    @Override
                    public void onSuccess(Void result) {
                        sessions.end();
                        callback.onSuccess(null);
                    }

                    @Override
                    public void onError(@NonNull AppError error) {
                        callback.onError(error);
                    }
                });
    }

    private ResultCallback<Session> startSession(ResultCallback<User> callback) {
        return new ResultCallback<Session>() {
            @Override
            public void onSuccess(Session session) {
                if (!session.isUsable()) {
                    callback.onError(AppError.unexpected(200));
                    return;
                }
                sessions.start(session);
                callback.onSuccess(session.user);
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        };
    }

    private ResultCallback<User> storeUser(ResultCallback<User> callback) {
        return new ResultCallback<User>() {
            @Override
            public void onSuccess(User user) {
                sessions.updateUser(user);
                callback.onSuccess(user);
            }

            @Override
            public void onError(@NonNull AppError error) {
                callback.onError(error);
            }
        };
    }
}
