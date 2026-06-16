package com.nexstudy.model.network;

import android.content.Context;
import android.content.SharedPreferences;

public class SessionManager {
    private static final String PREF_NAME = "nexstudy_session";
    private static final String KEY_ACCESS_TOKEN = "access_token";
    private static final String KEY_DARK_THEME = "dark_theme";
    private static final String KEY_NOTIF_IA = "notif_ia";
    private static final String KEY_NOTIF_NOTES = "notif_notes";
    private static final String KEY_BIOMETRIC_LOCK = "biometric_lock";

    private static String accessToken;
    private static SharedPreferences preferences;

    private SessionManager() {
    }

    public static void init(Context context) {
        if (preferences == null) {
            preferences = context.getApplicationContext().getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
            accessToken = preferences.getString(KEY_ACCESS_TOKEN, null);
        }
    }

    public static void saveToken(String token) {
        accessToken = token;
        if (preferences != null) {
            preferences.edit().putString(KEY_ACCESS_TOKEN, token).apply();
        }
    }

    public static String getToken() {
        return accessToken;
    }

    public static boolean isLoggedIn() {
        return accessToken != null && !accessToken.isEmpty();
    }

    public static void clear() {
        accessToken = null;
        if (preferences != null) {
            preferences.edit().remove(KEY_ACCESS_TOKEN).apply();
        }
    }

    public static boolean isDarkThemePreferred() {
        if (preferences == null) {
            return true;
        }
        return preferences.getBoolean(KEY_DARK_THEME, true);
    }

    public static void setDarkThemePreferred(boolean dark) {
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_DARK_THEME, dark).apply();
        }
    }

    public static boolean isNotifIaEnabled() {
        if (preferences == null) {
            return true;
        }
        return preferences.getBoolean(KEY_NOTIF_IA, true);
    }

    public static void setNotifIaEnabled(boolean enabled) {
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_NOTIF_IA, enabled).apply();
        }
    }

    public static boolean isNotifNotesEnabled() {
        if (preferences == null) {
            return true;
        }
        return preferences.getBoolean(KEY_NOTIF_NOTES, true);
    }

    public static void setNotifNotesEnabled(boolean enabled) {
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_NOTIF_NOTES, enabled).apply();
        }
    }

    public static boolean isBiometricLockEnabled() {
        if (preferences == null) {
            return true;
        }
        return preferences.getBoolean(KEY_BIOMETRIC_LOCK, true);
    }

    public static void setBiometricLockEnabled(boolean enabled) {
        if (preferences != null) {
            preferences.edit().putBoolean(KEY_BIOMETRIC_LOCK, enabled).apply();
        }
        if (!enabled) {
            com.nexstudy.util.BiometricLockHelper.unlock();
        }
    }
}
