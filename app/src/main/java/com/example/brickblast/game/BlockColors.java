package com.example.brickblast.game;

import android.graphics.Color;

/**
 * The colour palette for the blocks.
 * The board stores a number (0..7) in each square, and this class turns that
 * number into a real colour. 0 means "empty".
 */
public final class BlockColors {

    private static final int[] COLORS = {
            Color.TRANSPARENT,          // 0 = empty square
            Color.parseColor("#8E7CFF"), // 1 purple
            Color.parseColor("#3FA9F5"), // 2 blue
            Color.parseColor("#2ED47A"), // 3 green
            Color.parseColor("#FF9F43"), // 4 orange
            Color.parseColor("#FFD43B"), // 5 yellow
            Color.parseColor("#FF5C8A"), // 6 pink
            Color.parseColor("#22D3EE")  // 7 cyan
    };

    private BlockColors() { }   // no objects needed: only static methods

    public static int get(int colorIndex) {
        if (colorIndex < 0 || colorIndex >= COLORS.length) {
            return COLORS[1];
        }
        return COLORS[colorIndex];
    }

    /** Mixes a colour with white (amount 0..1) to make a lighter shade. */
    public static int lighten(int color, float amount) {
        int r = (int) (Color.red(color) + (255 - Color.red(color)) * amount);
        int g = (int) (Color.green(color) + (255 - Color.green(color)) * amount);
        int b = (int) (Color.blue(color) + (255 - Color.blue(color)) * amount);
        return Color.rgb(r, g, b);
    }

    /** Multiplies a colour by a factor (0..1) to make a darker shade. */
    public static int darken(int color, float factor) {
        int r = (int) (Color.red(color) * factor);
        int g = (int) (Color.green(color) * factor);
        int b = (int) (Color.blue(color) * factor);
        return Color.rgb(r, g, b);
    }
}
