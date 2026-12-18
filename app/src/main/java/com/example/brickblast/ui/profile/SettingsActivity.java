package com.example.brickblast.ui.profile;

import android.os.Bundle;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.brickblast.R;
import com.example.brickblast.databinding.ActivitySettingsBinding;
import com.example.brickblast.utils.InsetsHelper;
import com.example.brickblast.utils.ScoreManager;
import com.example.brickblast.utils.SettingsManager;
import com.example.brickblast.utils.VibrationHelper;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

/**
 * SETTINGS (Lab 8): switches saved in SharedPreferences through SettingsManager.
 * The game reads the same values, so turning sound off here mutes the game.
 */
public class SettingsActivity extends AppCompatActivity {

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
