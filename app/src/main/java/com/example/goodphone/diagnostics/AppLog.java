package com.example.goodphone.diagnostics;

import android.util.Log;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.annotation.VisibleForTesting;

/**
 * The only way the app writes to the log. Never pass a token, a password, an address or anything
 * a customer typed: other tools on the device can read the log.
 */
public final class AppLog {
    /** Where messages go. */
    public interface Sink {
        void write(int priority, @NonNull String tag, @NonNull String message,
                   @Nullable Throwable error);
    }

    private static final Sink SILENT = (priority, tag, message, error) -> {
    };

    private static volatile Sink sink = SILENT;

    private AppLog() {
    }

    /** Starts writing to Logcat. Until then, as in unit tests, messages are dropped. */
    public static void toLogcat(boolean debug) {
        sink = (priority, tag, message, error) -> {
            if (priority < Log.WARN && !debug) {
                return;
            }
            Log.println(priority, tag, error == null
                    ? message : message + '\n' + Log.getStackTraceString(error));
        };
    }

    @VisibleForTesting
    public static void setSink(@Nullable Sink replacement) {
        sink = replacement == null ? SILENT : replacement;
    }

    /** Detail for developers; not written by release builds. */
    public static void debug(@NonNull String tag, @NonNull String message) {
        sink.write(Log.DEBUG, tag, message, null);
    }

    /** Something went wrong and the app carried on. */
    public static void warn(@NonNull String tag, @NonNull String message,
                            @Nullable Throwable error) {
        sink.write(Log.WARN, tag, message, error);
    }
}
