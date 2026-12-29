package com.example.goodphone.diagnostics;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.OutputStreamWriter;
import java.io.PrintWriter;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Keeps the last crash in a file of the app's private storage, then lets the system end the app
 * as usual. Nothing is sent anywhere.
 */
public final class CrashHandler implements Thread.UncaughtExceptionHandler {
    private static final String FILE = "last_crash.txt";

    private final File report;
    private final String version;
    @Nullable
    private final Thread.UncaughtExceptionHandler next;

    CrashHandler(@NonNull File directory, @NonNull String version,
                 @Nullable Thread.UncaughtExceptionHandler next) {
        this.report = new File(directory, FILE);
        this.version = version;
        this.next = next;
    }

    public static void install(@NonNull File directory, @NonNull String version) {
        Thread.setDefaultUncaughtExceptionHandler(new CrashHandler(directory, version,
                Thread.getDefaultUncaughtExceptionHandler()));
    }

    @Override
    public void uncaughtException(@NonNull Thread thread, @NonNull Throwable error) {
        try (PrintWriter out = new PrintWriter(new OutputStreamWriter(
                new FileOutputStream(report), StandardCharsets.UTF_8))) {
            out.println(new Date() + ", version " + version + ", thread " + thread.getName());
            error.printStackTrace(out);
        } catch (IOException | RuntimeException ignored) {
            // The crash itself matters more than the note about it.
        } finally {
            if (next != null) {
                next.uncaughtException(thread, error);
            }
        }
    }
}
