package com.example.brickblast.utils;

import android.content.Context;
import android.os.Build;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.os.VibratorManager;

/**
 * Small vibrations (haptic feedback) for game events.
 * Needs <uses-permission android:name="android.permission.VIBRATE"/> in the manifest.
 * Respects the "Vibration" setting.
 */
public class VibrationHelper {

    private final Vibrator vibrator;
    private final SettingsManager settings;

    public VibrationHelper(Context context) {
        settings = new SettingsManager(context);
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            // Android 12+ uses VibratorManager
            VibratorManager manager = context.getSystemService(VibratorManager.class);
            vibrator = manager != null ? manager.getDefaultVibrator() : null;
        } else {
            vibrator = (Vibrator) context.getSystemService(Context.VIBRATOR_SERVICE);
        }
    }

    private void vibrate(long milliseconds, int strength) {
        if (vibrator == null || !vibrator.hasVibrator() || !settings.isVibrationOn()) return;
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator.vibrate(VibrationEffect.createOneShot(milliseconds, strength));
            } else {
                vibrator.vibrate(milliseconds);   // old phones (Android 7)
            }
        } catch (RuntimeException ignored) {
            // vibration is optional
        }
    }

    public void light()  { vibrate(15, 60); }    // picking up / placing a piece
    public void medium() { vibrate(40, 150); }   // clearing a line
    public void strong() { vibrate(90, 255); }   // combo or game over
    public void error()  { vibrate(60, 100); }   // invalid drop
}
