package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

/** Result of a repository call, delivered on the main thread. Exactly one method runs. */
public interface ApiCallback<T> {
    /** @param result null only for routes that answer 204 */
    void onSuccess(T result);

    void onError(@NonNull ApiError error);
}
