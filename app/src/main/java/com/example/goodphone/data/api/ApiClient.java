package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import com.example.goodphone.data.session.SessionManager;

import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/** Builds the Retrofit service. */
public final class ApiClient {
    private static final String API_PATH = "api/v1/";

    private ApiClient() {
    }

    /** @param baseUrl server root ending in a slash, for example {@code http://10.0.2.2:4000/} */
    public static ApiService create(@NonNull String baseUrl, @NonNull SessionManager sessions) {
        return create(baseUrl, sessions, new OkHttpClient.Builder()
                .connectTimeout(10, TimeUnit.SECONDS)
                .readTimeout(20, TimeUnit.SECONDS)
                .writeTimeout(60, TimeUnit.SECONDS)
                .addInterceptor(new RequestLogInterceptor())
                .build());
    }

    /** Lets tests bring their own client. */
    static ApiService create(String baseUrl, SessionManager sessions, OkHttpClient plain) {
        ApiService refreshApi = service(baseUrl, plain);
        OkHttpClient authenticated = plain.newBuilder()
                .addInterceptor(new AuthInterceptor(sessions, refreshApi))
                .build();
        return service(baseUrl, authenticated);
    }

    private static ApiService service(String baseUrl, OkHttpClient client) {
        return new Retrofit.Builder()
                .baseUrl(baseUrl + API_PATH)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(ApiService.class);
    }
}
