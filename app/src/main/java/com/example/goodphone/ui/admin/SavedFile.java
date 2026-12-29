package com.example.goodphone.ui.admin;

import android.content.Context;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;

import java.io.IOException;
import java.io.OutputStream;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Writes a file to the place the user chose in the system's own dialog. */
final class SavedFile {

    interface Listener {
        void onWritten(boolean complete);
    }

    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private SavedFile() {
    }

    /** Answers on the main thread. */
    static void write(@NonNull Context context, @NonNull Uri place, @NonNull byte[] content,
                      @NonNull Listener listener) {
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            boolean complete = write(app, place, content);
            new Handler(Looper.getMainLooper()).post(() -> listener.onWritten(complete));
        });
    }

    private static boolean write(Context context, Uri place, byte[] content) {
        try (OutputStream out = context.getContentResolver().openOutputStream(place, "wt")) {
            if (out == null) {
                return false;
            }
            out.write(content);
            return true;
        } catch (IOException | RuntimeException e) {
            // The place belongs to another app, which can refuse in its own way.
            return false;
        }
    }
}
