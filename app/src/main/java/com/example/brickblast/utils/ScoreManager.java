package com.example.brickblast.utils;

import android.content.Context;
import android.content.SharedPreferences;

/**
 * Saves the best score on the phone using SharedPreferences.
 * SharedPreferences = a small key-value file (like a mini dictionary) that
 * stays on the phone even after the app is closed.
 */
public class ScoreManager {

    private static final String PREF_NAME = "BlockPuzzlePrefs";
    private static final String KEY_HIGH_SCORE = "key_high_score";

    private final SharedPreferences preferences;

    public ScoreManager(Context context) {
        preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getHighScore() {
        return preferences.getInt(KEY_HIGH_SCORE, 0);
    }

    /** Saves the score if it beats the old best. Returns true for a new record. */
    public boolean checkAndSaveHighScore(int newScore) {
        if (newScore > getHighScore()) {
            preferences.edit().putInt(KEY_HIGH_SCORE, newScore).apply();
            return true;
        }
        return false;
    }

    public void resetHighScore() {
        preferences.edit().putInt(KEY_HIGH_SCORE, 0).apply();
    }
}
