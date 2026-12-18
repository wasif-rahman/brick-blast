package com.example.brickblast;

import android.content.Context;
import android.content.SharedPreferences;

public class ScoreManager {
    private static final String PREF_NAME = "BlockPuzzlePrefs";
    private static final String KEY_HIGH_SCORE = "key_high_score";
    private static final String KEY_CURRENT_SCORE = "key_current_score";

    private final SharedPreferences preferences;

    public ScoreManager(Context context) {
        this.preferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE);
    }

    public int getHighScore() {
        return preferences.getInt(KEY_HIGH_SCORE, 0);
    }

    public boolean checkAndSaveHighScore(int newScore) {
        int currentHigh = getHighScore();
        if (newScore > currentHigh) {
            preferences.edit().putInt(KEY_HIGH_SCORE, newScore).apply();
            return true;
        }
        return false;
    }

    public void saveCurrentScore(int score) {
        preferences.edit().putInt(KEY_CURRENT_SCORE, score).apply();
    }

    public int getCurrentScore() {
        return preferences.getInt(KEY_CURRENT_SCORE, 0);
    }

    public void resetCurrentScore() {
        saveCurrentScore(0);
    }
}
