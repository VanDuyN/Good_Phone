package com.example.goodphone.data.api;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Requests;
import com.example.goodphone.data.model.Session;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.session.SessionManager;

import java.io.IOException;
import java.util.Objects;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Adds the access token to every request and renews it when the server says it has expired.
 *
 * <p>A refresh token works once, so only one thread may use it: requests that expire together
 * wait on the lock and then find the new token already stored. When the sign-in can no longer be
 * renewed the session is dropped, which is what sends the user back to the login screen.
 */
public final class AuthInterceptor implements Interceptor {
    private static final long MAX_ERROR_BODY = 64 * 1024;

    private final SessionManager sessions;
    private final ApiService refreshApi;
    private final Object refreshLock = new Object();

    /** @param refreshApi a service whose client does not contain this interceptor */
    public AuthInterceptor(@NonNull SessionManager sessions, @NonNull ApiService refreshApi) {
        this.sessions = sessions;
        this.refreshApi = refreshApi;
    }

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        Session session = sessions.current();
        if (session == null || request.url().encodedPath().contains("/auth/")) {
            return chain.proceed(request);
        }

        String usedToken = session.accessToken;
        Response response = chain.proceed(withToken(request, usedToken));
        if (response.code() != 401) {
            return response;
        }

        String code = ApiErrorParser.parse(401, response.peekBody(MAX_ERROR_BODY).string()).code;
        if (AppError.UNAUTHORIZED.equals(code)) {
            // For example after the password was changed on another device.
            sessions.expire(usedToken);
            return response;
        }
        if (!AppError.TOKEN_EXPIRED.equals(code)) {
            return response;
        }

        String newToken = renew(session);
        if (newToken == null) {
            return response;
        }
        response.close();
        return chain.proceed(withToken(request, newToken));
    }

    /**
     * Returns a token that differs from the expired one, or null when the sign-in is over. A
     * request of one account is never repeated with the token of another.
     */
    @Nullable
    private String renew(Session expired) throws IOException {
        String expiredToken = expired.accessToken;
        synchronized (refreshLock) {
            Session session = sessions.current();
            if (session == null || !Objects.equals(session.user.id, expired.user.id)) {
                return null;
            }
            if (!session.accessToken.equals(expiredToken)) {
                return session.accessToken;
            }
            retrofit2.Response<Session> answer =
                    refreshApi.refresh(new Requests.RefreshToken(session.refreshToken)).execute();
            Session renewed = answer.body();
            if (answer.isSuccessful() && renewed != null && renewed.isUsable()) {
                // False when the user signed out while the request was running.
                return sessions.replace(expiredToken, renewed) ? renewed.accessToken : null;
            }
            if (answer.code() == 401 || answer.code() == 403) {
                sessions.expire(expiredToken);
                return null;
            }
            // A server fault says nothing about the sign-in, so keep it.
            throw new IOException("Token refresh failed with status " + answer.code());
        }
    }

    private static Request withToken(Request request, String token) {
        return request.newBuilder().header("Authorization", "Bearer " + token).build();
    }
}
