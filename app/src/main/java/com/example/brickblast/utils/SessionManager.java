package com.example.brickblast.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Remembers the logged-in player's nickname and email in SharedPreferences,
 * so the Home screen can greet them instantly (even before Firestore loads).
 * The real login state is kept by Firebase Authentication.
 */
public class SessionManager {

    private static final String PREF_NAME = "BrickBlastSession";
    private static final String KEY_NICKNAME = "nickname";
    private static final String KEY_EMAIL = "email";

    private final SharedPreferences preferences;

    public SessionManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public void saveSession(String nickname, String email) {
        preferences.edit()
                .putString(KEY_NICKNAME, nickname)
                .putString(KEY_EMAIL, email)
                .apply();
    }

    public String getNickname() {
        return preferences.getString(KEY_NICKNAME, "Player");
    }

    public String getEmail() {
        return preferences.getString(KEY_EMAIL, "");
    }

    public void clear() {
        preferences.edit().clear().apply();
    }
}
