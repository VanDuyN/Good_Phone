package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import com.example.goodphone.diagnostics.AppLog;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.Interceptor;
import okhttp3.Request;
import okhttp3.Response;

/**
 * Notes method, path, status and duration of every request in debug builds. Headers, bodies and
 * query strings are left out because they carry tokens, passwords, names and phone numbers.
 */
final class RequestLogInterceptor implements Interceptor {
    private static final String TAG = "Http";

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();
        String line = request.method() + ' ' + request.url().encodedPath() + ' ';
        long start = System.nanoTime();
        try {
            Response response = chain.proceed(request);
            AppLog.debug(TAG, line + response.code() + ' ' + since(start));
            return response;
        } catch (IOException e) {
            AppLog.debug(TAG, line + e.getClass().getSimpleName() + ' ' + since(start));
            throw e;
        }
    }

    private static String since(long start) {
        return TimeUnit.NANOSECONDS.toMillis(System.nanoTime() - start) + " ms";
    }
}
