package com.example.goodphone.data.session;

import android.content.Context;
import android.content.SharedPreferences;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import android.util.Base64;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.goodphone.data.model.Session;
import com.example.goodphone.diagnostics.AppLog;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.KeyStore;
import java.security.ProviderException;

import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;

/**
 * Keeps the session in preferences, encrypted with an AES-GCM key that never leaves the Android
 * Keystore. If the key is lost, the data does not decrypt or the Keystore itself
 * fails, the user simply signs in again.
 */
public final class KeystoreSessionStore implements SessionStore {
    private static final String TAG = "SessionStore";
    private static final String KEYSTORE = "AndroidKeyStore";
    private static final String KEY_ALIAS = "goodphone_session";
    private static final String TRANSFORMATION = "AES/GCM/NoPadding";
    private static final int TAG_BITS = 128;
    private static final String PREFS = "session";
    private static final String PREF_IV = "iv";
    private static final String PREF_DATA = "data";

    private final SharedPreferences prefs;
    private final Gson gson = new Gson();

    public KeystoreSessionStore(@NonNull Context context) {
        prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }

    @Nullable
    @Override
    public Session load() {
        String iv = prefs.getString(PREF_IV, null);
        String data = prefs.getString(PREF_DATA, null);
        if (iv == null || data == null) {
            return null;
        }
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.DECRYPT_MODE, key(),
                    new GCMParameterSpec(TAG_BITS, Base64.decode(iv, Base64.NO_WRAP)));
            byte[] json = cipher.doFinal(Base64.decode(data, Base64.NO_WRAP));
            return gson.fromJson(new String(json, StandardCharsets.UTF_8), Session.class);
        } catch (GeneralSecurityException | IOException | JsonParseException
                 | IllegalArgumentException | ProviderException e) {
            AppLog.warn(TAG, "Stored session is not readable, signing out", null);
            clear();
            return null;
        }
    }

    @Override
    public void save(Session session) {
        try {
            Cipher cipher = Cipher.getInstance(TRANSFORMATION);
            cipher.init(Cipher.ENCRYPT_MODE, key());
            byte[] data = cipher.doFinal(gson.toJson(session).getBytes(StandardCharsets.UTF_8));
            prefs.edit()
                    .putString(PREF_IV, Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                    .putString(PREF_DATA, Base64.encodeToString(data, Base64.NO_WRAP))
                    .apply();
        } catch (GeneralSecurityException | IOException | ProviderException e) {
            // Never fall back to plain text: the session then lasts until the app is closed.
            AppLog.warn(TAG, "Session could not be stored", e);
            clear();
        }
    }

    @Override
    public void clear() {
        prefs.edit().clear().apply();
    }

    private static SecretKey key() throws GeneralSecurityException, IOException {
        KeyStore keyStore = KeyStore.getInstance(KEYSTORE);
        keyStore.load(null);
        SecretKey existing = (SecretKey) keyStore.getKey(KEY_ALIAS, null);
        if (existing != null) {
            return existing;
        }
        KeyGenerator generator =
                KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE);
        generator.init(new KeyGenParameterSpec.Builder(KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return generator.generateKey();
    }
}
