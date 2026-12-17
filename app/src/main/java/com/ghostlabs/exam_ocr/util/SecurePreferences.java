package com.ghostlabs.exam_ocr.util;

import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;

import androidx.security.crypto.EncryptedSharedPreferences;
import androidx.security.crypto.MasterKey;

public class SecurePreferences {
    private static final String TAG = "SecurePreferences";
    private static final String PREF_NAME = "exam_ocr_secure_prefs";
    private static final String KEY_SERVER_URL = "server_url";
    private static final String KEY_BEARER_TOKEN = "bearer_token";
    private static final String KEY_MAX_IMAGE_SIZE_MB = "max_image_size_mb";
    private static final String KEY_IMAGE_QUALITY = "image_quality";

    private static SecurePreferences instance;
    private SharedPreferences sharedPreferences;

    private SecurePreferences(Context context) {
        try {
            MasterKey masterKey = new MasterKey.Builder(context.getApplicationContext())
                    .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
                    .build();

            sharedPreferences = EncryptedSharedPreferences.create(
                    context.getApplicationContext(),
                    PREF_NAME,
                    masterKey,
                    EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
                    EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
            );
        } catch (Exception e) {
            Log.e(TAG, "Failed to initialize EncryptedSharedPreferences, falling back to standard SharedPrefs", e);
            sharedPreferences = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
        }
    }

    public static synchronized SecurePreferences getInstance(Context context) {
        if (instance == null) {
            instance = new SecurePreferences(context);
        }
        return instance;
    }

    public void saveServerUrl(String url) {
        String normalizedUrl = normalizeUrl(url);
        sharedPreferences.edit().putString(KEY_SERVER_URL, normalizedUrl).apply();
    }

    public String getServerUrl() {
        return sharedPreferences.getString(KEY_SERVER_URL, "https://mushroom-lyrically-unvented.ngrok-free.dev");
    }

    public void saveBearerToken(String token) {
        sharedPreferences.edit().putString(KEY_BEARER_TOKEN, token != null ? token.trim() : "").apply();
    }

    public String getBearerToken() {
        return sharedPreferences.getString(KEY_BEARER_TOKEN, "_BgNpXVOn_WZJiK_O61FLhv-4pDvwps2korCoTAtO6E");
    }

    public void saveMaxImageSizeMb(int sizeMb) {
        sharedPreferences.edit().putInt(KEY_MAX_IMAGE_SIZE_MB, sizeMb).apply();
    }

    public int getMaxImageSizeMb() {
        return sharedPreferences.getInt(KEY_MAX_IMAGE_SIZE_MB, 20);
    }

    public void saveImageQuality(int quality) {
        sharedPreferences.edit().putInt(KEY_IMAGE_QUALITY, quality).apply();
    }

    public int getImageQuality() {
        return sharedPreferences.getInt(KEY_IMAGE_QUALITY, 85);
    }

    public void clearCredentials() {
        sharedPreferences.edit()
                .remove(KEY_SERVER_URL)
                .remove(KEY_BEARER_TOKEN)
                .apply();
    }

    public static String normalizeUrl(String url) {
        if (url == null) return "";
        String trimmed = url.trim();
        if (trimmed.isEmpty()) return "";
        if (!trimmed.startsWith("https://") && !trimmed.startsWith("http://")) {
            trimmed = "https://" + trimmed;
        } else if (trimmed.startsWith("http://")) {
            // Enforce HTTPS
            trimmed = "https://" + trimmed.substring(7);
        }
        if (trimmed.endsWith("/")) {
            trimmed = trimmed.substring(0, trimmed.length() - 1);
        }
        return trimmed;
    }
}
