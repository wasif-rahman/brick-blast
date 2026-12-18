package com.example.brickblast.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Stores the player's settings (sound on/off, vibration on/off, colour theme) in SharedPreferences,
 * so they are remembered the next time the app opens.
 */
public class SettingsManager {

    private static final String PREF_NAME = "BrickBlastSettings";
    private static final String KEY_SOUND = "sound_on";
    private static final String KEY_VIBRATION = "vibration_on";
    private static final String KEY_THEME = "theme";

    private final SharedPreferences preferences;

    public SettingsManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public boolean isSoundOn() {
        return preferences.getBoolean(KEY_SOUND, true);       // default: ON
    }

    public void setSoundOn(boolean on) {
        preferences.edit().putBoolean(KEY_SOUND, on).apply();
    }

    public boolean isVibrationOn() {
        return preferences.getBoolean(KEY_VIBRATION, true);   // default: ON
    }

    public void setVibrationOn(boolean on) {
        preferences.edit().putBoolean(KEY_VIBRATION, on).apply();
    }

    /** Colour theme: "night" (default), "olive", "sage" or "sand" (see ThemeHelper). */
    public String getTheme() {
        return preferences.getString(KEY_THEME, ThemeHelper.NIGHT);
    }

    public void setTheme(String theme) {
        preferences.edit().putString(KEY_THEME, theme).apply();
    }
}
