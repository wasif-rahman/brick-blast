package com.example.brickblast.ui;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.utils.SettingsManager;
import com.example.brickblast.utils.ThemeHelper;

/**
 * Every screen extends this class. It applies the theme the player picked in Settings.
 * setTheme() must run BEFORE super.onCreate(), otherwise the old colours are used.
 */
public abstract class BaseActivity extends AppCompatActivity {

    private String appliedTheme;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        appliedTheme = new SettingsManager(this).getTheme();
        setTheme(ThemeHelper.styleFor(appliedTheme));
        super.onCreate(savedInstanceState);
    }

    @Override
    protected void onResume() {
        super.onResume();
        // LIFECYCLE: if the theme was changed on another screen, rebuild this one with the new colours
        if (!appliedTheme.equals(new SettingsManager(this).getTheme())) {
            recreate();
        }
    }
}
