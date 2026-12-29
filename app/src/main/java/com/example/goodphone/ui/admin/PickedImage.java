package com.example.goodphone.ui.admin;

import android.content.Context;
import android.graphics.Bitmap;
import android.net.Uri;
import android.os.Handler;
import android.os.Looper;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.request.FutureTarget;

import java.io.ByteArrayOutputStream;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Turns a photo from the gallery into a JPEG small enough to upload. */
final class PickedImage {
    interface Listener {
        /** Null when the photo cannot be read. */
        void onRead(@Nullable byte[] jpeg);
    }

    private static final int LONGEST_SIDE = 1600;
    private static final int QUALITY = 85;
    private static final ExecutorService WORKER = Executors.newSingleThreadExecutor();

    private PickedImage() {
    }

    /** Answers on the main thread. */
    static void read(@NonNull Context context, @NonNull Uri photo, @NonNull Listener listener) {
        Context app = context.getApplicationContext();
        WORKER.execute(() -> {
            byte[] jpeg = convert(app, photo);
            new Handler(Looper.getMainLooper()).post(() -> listener.onRead(jpeg));
        });
    }

    /** Glide scales while decoding and applies the rotation stored by the camera. */
    private static byte[] convert(Context context, Uri photo) {
        FutureTarget<Bitmap> target = Glide.with(context).asBitmap().load(photo)
                .fitCenter().submit(LONGEST_SIDE, LONGEST_SIDE);
        try {
            ByteArrayOutputStream out = new ByteArrayOutputStream();
            return target.get().compress(Bitmap.CompressFormat.JPEG, QUALITY, out)
                    ? out.toByteArray() : null;
        } catch (ExecutionException e) {
            return null;
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return null;
        } finally {
            Glide.with(context).clear(target);
        }
    }
}
