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
            Color.parseColor("#8A9A4B"), // 1 olive
            Color.parseColor("#6F938D"), // 2 dusty teal
            Color.parseColor("#7FA07A"), // 3 sage
            Color.parseColor("#C9704F"), // 4 terracotta
            Color.parseColor("#D6A83E"), // 5 mustard
            Color.parseColor("#B58C6A"), // 6 clay
            Color.parseColor("#5E7144")  // 7 moss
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
