package com.example.brickblast.utils;

import android.content.Context;
import android.util.TypedValue;

import androidx.annotation.AttrRes;
import androidx.annotation.StyleRes;

import com.example.brickblast.R;

/**
 * The app has 4 colour themes. The chosen one is saved in SharedPreferences (SettingsManager)
 * and every screen applies it before drawing (see BaseActivity).
 */
public final class ThemeHelper {

    public static final String OLIVE = "olive";
    public static final String SAGE = "sage";
    public static final String SAND = "sand";
    public static final String NIGHT = "night";

    private ThemeHelper() { }

    /** Theme key -> theme style from themes.xml */
    @StyleRes
    public static int styleFor(String key) {
        switch (key) {
            case OLIVE: return R.style.Theme_BrickBlast;
            case SAGE:  return R.style.Theme_BrickBlast_Sage;
            case SAND:  return R.style.Theme_BrickBlast_Sand;
            default:    return R.style.Theme_BrickBlast_Night;   // Night is the default
        }
    }

    /** Reads a colour from the current theme, e.g. color(context, R.attr.bb_accent). */
    public static int color(Context context, @AttrRes int attr) {
        TypedValue value = new TypedValue();
        context.getTheme().resolveAttribute(attr, value, true);
        return value.data;
    }
}
