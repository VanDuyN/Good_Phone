package com.example.goodphone.data.result;

import androidx.annotation.NonNull;

/** Result of a repository call, delivered on the main thread. Exactly one method runs. */
public interface ResultCallback<T> {
    /** @param result null only for routes that answer 204 */
    void onSuccess(T result);

    void onError(@NonNull AppError error);
}
