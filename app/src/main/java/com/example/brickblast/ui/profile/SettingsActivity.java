package com.example.brickblast.ui.profile;

import android.os.Bundle;
import android.widget.Toast;

import com.example.brickblast.ui.BaseActivity;

import com.example.brickblast.R;
import com.example.brickblast.databinding.ActivitySettingsBinding;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;
import com.example.brickblast.utils.SettingsManager;
import com.example.brickblast.utils.ThemeHelper;
import com.example.brickblast.utils.VibrationHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * SETTINGS (Lab 8): switches and the colour theme, saved in SharedPreferences through SettingsManager.
 * The game reads the same values, so turning sound off here mutes the game.
 */
public class SettingsActivity extends BaseActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        ActivitySettingsBinding binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());
        InsetsHelper.applySystemBarPadding(binding.settingsRoot);

        binding.header.tvHeaderTitle.setText(R.string.settings);
        binding.header.btnHeaderBack.setOnClickListener(v -> finish());

        SettingsManager settings = new SettingsManager(this);
        VibrationHelper vibration = new VibrationHelper(this);

        // Show the saved values
        binding.switchSound.setChecked(settings.isSoundOn());
        binding.switchVibration.setChecked(settings.isVibrationOn());

        // Save immediately when a switch changes
        binding.switchSound.setOnCheckedChangeListener((b, checked) -> settings.setSoundOn(checked));
        binding.switchVibration.setOnCheckedChangeListener((b, checked) -> {
            settings.setVibrationOn(checked);
            if (checked) vibration.medium();
        });

        // THEME PICKER: show the saved theme, save the new one and redraw the screen
        String[] keys = {ThemeHelper.OLIVE, ThemeHelper.SAGE, ThemeHelper.SAND, ThemeHelper.NIGHT};
        int[] chipIds = {R.id.chip_olive, R.id.chip_sage, R.id.chip_sand, R.id.chip_night};
        for (int i = 0; i < keys.length; i++) {
            if (keys[i].equals(settings.getTheme())) binding.chipGroupTheme.check(chipIds[i]);
        }
        binding.chipGroupTheme.setOnCheckedStateChangeListener((group, checkedIds) -> {
            if (checkedIds.isEmpty()) return;
            for (int i = 0; i < chipIds.length; i++) {
                if (chipIds[i] == checkedIds.get(0) && !keys[i].equals(settings.getTheme())) {
                    settings.setTheme(keys[i]);
                    recreate();   // rebuild this screen with the new colours
                }
            }
        });

        binding.btnResetBest.setOnClickListener(v ->
                new MaterialAlertDialogBuilder(this)
                        .setTitle(R.string.reset_best_title)
                        .setNegativeButton(R.string.cancel, null)
                        .setPositiveButton(R.string.reset_best, (d, w) -> {
                            new ScoreManager(this).resetHighScore();
                            Toast.makeText(this, R.string.reset_best_done, Toast.LENGTH_SHORT).show();
                        })
                        .show());
    }
}
