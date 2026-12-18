package com.example.brickblast.utils;

import android.content.Context;
import android.media.AudioManager;
import android.media.ToneGenerator;

/**
 * Plays short sound effects with Android's built-in ToneGenerator
 * (no sound files needed). Respects the "Sound" setting.
 */
public class SoundManager {

    private ToneGenerator toneGenerator;
    private final SettingsManager settings;

    public SoundManager(Context context) {
        settings = new SettingsManager(context);
        try {
            toneGenerator = new ToneGenerator(AudioManager.STREAM_MUSIC, 70);
        } catch (RuntimeException e) {
            toneGenerator = null;   // some devices can't create it; the game still works silently
        }
    }

    private void play(int tone, int durationMs) {
        if (toneGenerator == null || !settings.isSoundOn()) return;
        try {
            toneGenerator.startTone(tone, durationMs);
        } catch (RuntimeException ignored) {
            // ignore sound errors, they should never crash the game
        }
    }

    public void playPlace()   { play(ToneGenerator.TONE_PROP_BEEP, 50); }
    public void playClear()   { play(ToneGenerator.TONE_PROP_ACK, 160); }
    public void playCombo()   { play(ToneGenerator.TONE_CDMA_ALERT_CALL_GUARD, 260); }
    public void playInvalid() { play(ToneGenerator.TONE_PROP_NACK, 120); }
    public void playGameOver(){ play(ToneGenerator.TONE_CDMA_SOFT_ERROR_LITE, 500); }

    public void release() {
        if (toneGenerator != null) {
            toneGenerator.release();
            toneGenerator = null;
        }
    }
}
