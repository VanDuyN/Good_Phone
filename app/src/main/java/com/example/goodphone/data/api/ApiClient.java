package com.example.goodphone.data.api;

import androidx.annotation.NonNull;

import com.example.goodphone.data.session.SessionManager;

import okhttp3.Cache;
import okhttp3.Interceptor;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

import java.io.File;
import java.io.IOException;
import java.util.concurrent.TimeUnit;

/** Builds the Retrofit service. */
public final class ApiClient {
    private static final String API_PATH = "api/v1/";
    private static final long CACHE_BYTES = 5L * 1024 * 1024;
    /** The server writes to an open stream every 25 seconds, so two may go missing. */
    private static final int STREAM_SILENCE_SECONDS = 60;

    private ApiClient() {
    }

    /**
     * @param baseUrl server root ending in a slash, for example {@code http://10.0.2.2:4000/}
     * @param cache   where answers are kept that the server allows to keep. It still asks every
     *                time, but a list that did not change is not sent again
     */
    public static ApiService create(@NonNull String baseUrl, @NonNull SessionManager sessions,
                                    @NonNull File cache) {
        return create(baseUrl, sessions, new OkHttpClient.Builder()
                .cache(new Cache(cache, CACHE_BYTES))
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
                .addInterceptor(ApiClient::waitLongerForStreams)
                .build();
        return service(baseUrl, authenticated);
    }

    private static Response waitLongerForStreams(Interceptor.Chain chain) throws IOException {
        Request request = chain.request();
        return ApiService.EVENT_STREAM.equals(request.header("Accept"))
                ? chain.withReadTimeout(STREAM_SILENCE_SECONDS, TimeUnit.SECONDS).proceed(request)
                : chain.proceed(request);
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
