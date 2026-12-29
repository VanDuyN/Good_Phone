package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import com.example.goodphone.data.result.AppError;
import com.example.goodphone.data.result.ResultCallback;
import com.example.goodphone.diagnostics.AppLog;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Turns Retrofit responses into the app's success and error types, in one place. */
public final class ApiCall {
    private static final String TAG = "ApiCall";

    private ApiCall() {
    }

    public static <T> void enqueue(@NonNull Call<T> call, @NonNull ResultCallback<T> callback) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    boolean noContent = response.code() == 204;
                    if (response.body() == null && !noContent) {
                        callback.onError(AppError.unexpected(response.code()));
                    } else {
                        callback.onSuccess(response.body());
                    }
                } else {
                    callback.onError(errorOf(response));
                }
            }

            @Override
            public void onFailure(@NonNull Call<T> call, @NonNull Throwable error) {
                if (call.isCanceled()) {
                    return;
                }
                if (error instanceof IOException) {
                    callback.onError(AppError.network());
                } else {
                    // The answer did not fit the model: a bug here or a change on the server.
                    AppLog.warn(TAG, "Unreadable answer from " + call.request().url().encodedPath(),
                            error);
                    callback.onError(AppError.unexpected(0));
                }
            }
        });
    }

    public static AppError errorOf(@NonNull Response<?> response) {
        try (ResponseBody body = response.errorBody()) {
            return ApiErrorParser.parse(response.code(), body == null ? null : body.string());
        } catch (IOException e) {
            return AppError.network();
        }
    }
}
