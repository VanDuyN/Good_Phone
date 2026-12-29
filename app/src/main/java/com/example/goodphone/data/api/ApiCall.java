package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import java.io.IOException;

import okhttp3.ResponseBody;
import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

/** Turns Retrofit responses into the app's success and error types, in one place. */
public final class ApiCall {
    private ApiCall() {
    }

    public static <T> void enqueue(@NonNull Call<T> call, @NonNull ApiCallback<T> callback) {
        call.enqueue(new Callback<T>() {
            @Override
            public void onResponse(@NonNull Call<T> call, @NonNull Response<T> response) {
                if (response.isSuccessful()) {
                    boolean noContent = response.code() == 204;
                    if (response.body() == null && !noContent) {
                        callback.onError(ApiError.unexpected(response.code()));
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
                callback.onError(error instanceof IOException
                        ? ApiError.network()
                        : ApiError.unexpected(0));
            }
        });
    }

    public static ApiError errorOf(@NonNull Response<?> response) {
        try (ResponseBody body = response.errorBody()) {
            return ApiError.parse(response.code(), body == null ? null : body.string());
        } catch (IOException e) {
            return ApiError.network();
        }
    }
}
