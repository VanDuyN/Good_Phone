package com.example.goodphone.data.repo;

import androidx.annotation.NonNull;

import com.example.goodphone.data.api.ApiCall;
import com.example.goodphone.data.model.ChatMessage;
import com.example.goodphone.data.result.AppError;
import com.example.goodphone.diagnostics.AppLog;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import okhttp3.ResponseBody;

import okio.BufferedSource;

import retrofit2.Call;
import retrofit2.Response;

import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.Executor;
import java.util.concurrent.TimeUnit;

/**
 * New chat messages as the server sends them (server-sent events). Opens the connection again
 * whenever it breaks, until closed. The server does not repeat what was sent in between, so the
 * listener has to ask for it each time {@link Listener#onOpen} is called.
 */
public final class ChatStream {
    /** Called on the main thread, and never after {@link #close}. */
    public interface Listener {
        /** From here on every new message arrives. Called again after each interruption. */
        void onOpen();

        void onMessage(@NonNull ChatMessage message);

        /** The connection is lost or could not be made; another attempt follows. */
        void onDown();

        /** The server will not open the stream for this account. No other attempt follows. */
        void onRefused(@NonNull AppError error);
    }

    interface Opener {
        Call<ResponseBody> open();
    }

    private static final String TAG = "ChatStream";
    private static final Gson GSON = new Gson();
    private static final int LONGEST_WAIT_SECONDS = 30;
    /**
     * A stream that lasted this long was fine: the server ends each one when its access token
     * runs out. It is opened again at once, without telling anyone.
     */
    private static final long STEADY_NANOS = TimeUnit.SECONDS.toNanos(30);

    private final Opener opener;
    private final Listener listener;
    private final Executor main;
    private final CountDownLatch closed = new CountDownLatch(1);
    private volatile Call<ResponseBody> call;

    private ChatStream(Opener opener, Listener listener, Executor main) {
        this.opener = opener;
        this.listener = listener;
        this.main = main;
    }

    /** Listens on a thread of its own, because reading the stream blocks for as long as it lives. */
    static ChatStream start(@NonNull Opener opener, @NonNull Listener listener,
                            @NonNull Executor main) {
        ChatStream stream = new ChatStream(opener, listener, main);
        Thread thread = new Thread(stream::run, TAG);
        thread.setDaemon(true);
        thread.start();
        return stream;
    }

    public void close() {
        closed.countDown();
        Call<ResponseBody> current = call;
        if (current != null) {
            current.cancel();
        }
    }

    /** 1, 2, 4, 8, 16 and then always 30 seconds. */
    static long waitSeconds(int failures) {
        return failures >= 5 ? LONGEST_WAIT_SECONDS : 1L << failures;
    }

    private void run() {
        int failures = 0;
        while (!isClosed()) {
            long start = System.nanoTime();
            boolean opened = false;
            call = opener.open();
            // close() may have run before there was a call to cancel.
            if (isClosed()) {
                return;
            }
            try {
                Response<ResponseBody> response = call.execute();
                if (response.isSuccessful()) {
                    opened = true;
                    read(response);
                } else {
                    AppError error = ApiCall.errorOf(response);
                    if (isFinal(error)) {
                        tell(() -> listener.onRefused(error));
                        return;
                    }
                }
            } catch (IOException e) {
                AppLog.debug(TAG, "Interrupted: " + e.getClass().getSimpleName());
            }
            if (opened && System.nanoTime() - start >= STEADY_NANOS) {
                failures = 0;
            } else {
                tell(listener::onDown);
                pause(waitSeconds(failures++));
            }
        }
    }

    private void read(Response<ResponseBody> response) throws IOException {
        try (ResponseBody body = response.body()) {
            if (body == null) {
                return;
            }
            tell(listener::onOpen);
            BufferedSource source = body.source();
            String event = "";
            StringBuilder data = new StringBuilder();
            String line = source.readUtf8Line();
            while (line != null) {
                if (line.isEmpty()) {
                    if ("message".equals(event)) {
                        deliver(data.toString());
                    }
                    event = "";
                    data.setLength(0);
                } else if (line.startsWith("event:")) {
                    event = line.substring("event:".length()).trim();
                } else if (line.startsWith("data:")) {
                    data.append(line.substring("data:".length()).trim());
                }
                line = source.readUtf8Line();
            }
        }
    }

    private void deliver(String json) {
        try {
            ChatMessage message = GSON.fromJson(json, ChatMessage.class);
            if (message != null && message.customerId != null && message.text != null) {
                tell(() -> listener.onMessage(message));
                return;
            }
        } catch (JsonParseException ignored) {
            // Logged below, without the content: a customer may have written it.
        }
        AppLog.warn(TAG, "Unreadable message", null);
    }

    /** Whether asking again cannot help: signed out, not allowed, or a server without chat. */
    private static boolean isFinal(AppError error) {
        return error.status == 401 || error.status == 403 || error.status == 404;
    }

    private void tell(Runnable news) {
        main.execute(() -> {
            if (!isClosed()) {
                news.run();
            }
        });
    }

    private boolean isClosed() {
        return closed.getCount() == 0;
    }

    private void pause(long seconds) {
        try {
            if (closed.await(seconds, TimeUnit.SECONDS)) {
                AppLog.debug(TAG, "Closed while waiting");
            }
        } catch (InterruptedException e) {
            closed.countDown();
        }
    }
}
