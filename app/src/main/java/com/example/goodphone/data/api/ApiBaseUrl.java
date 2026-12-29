package com.example.goodphone.data.api;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import okhttp3.HttpUrl;

/** Refuses a backend address the app must not talk to, before any request is made. */
public final class ApiBaseUrl {
    private ApiBaseUrl() {
    }

    /**
     * Returns the address when it is usable. Plain HTTP is accepted in the dev flavour only.
     *
     * @throws IllegalStateException when the build was configured with a wrong address
     */
    @NonNull
    public static String require(@Nullable String url, boolean allowHttp) {
        if (url == null || url.trim().isEmpty()) {
            throw new IllegalStateException("No backend address: build with "
                    + "-Pgoodphone.apiBaseUrl=https://your-server/");
        }
        HttpUrl parsed = HttpUrl.parse(url);
        if (parsed == null || !url.endsWith("/")) {
            throw new IllegalStateException(
                    "goodphone.apiBaseUrl must be a full address ending in '/': " + url);
        }
        if (!parsed.isHttps() && !allowHttp) {
            throw new IllegalStateException(
                    "goodphone.apiBaseUrl must use https in the prod flavour: " + url);
        }
        return url;
    }
}
