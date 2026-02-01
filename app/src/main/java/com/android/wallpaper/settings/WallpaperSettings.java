package com.android.wallpaper.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import androidx.preference.PreferenceManager;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class WallpaperSettings {
    public static final String KEY_FALL_LEAF_COUNT = "pref_fall_leaf_count";
    public static final String KEY_GRASS_ACCURATE_SUN = "pref_grass_accurate_sun";
    public static final String KEY_GRASS_COLOR = "pref_grass_color";
    public static final String KEY_GRASS_COUNT = "pref_grass_count";
    public static final String KEY_GRASS_DANDELION = "pref_grass_dandelion";
    public static final String KEY_GRASS_DANDELION_COUNT = "pref_grass_dandelion_count";
    public static final String KEY_GRASS_DANDELION_SPEED = "pref_grass_dandelion_speed";
    public static final String KEY_GRASS_ENABLED = "pref_grass_enabled";
    public static final String KEY_GRASS_FIREFLY = "pref_grass_firefly";
    public static final String KEY_GRASS_FIREFLY_COUNT = "pref_grass_firefly_count";
    public static final String KEY_GRASS_HEIGHT = "pref_grass_height";
    public static final String KEY_GRASS_NIGHT_INVERT = "pref_grass_night_invert";
    public static final String KEY_GRASS_SUN = "pref_grass_sun";
    public static final String KEY_GRASS_WIDTH = "pref_grass_width";

    private static Context getContext() {
        return GLESWallpaper.getAppContext();
    }

    private static SharedPreferences prefs() {
        Context ctx = getContext();
        if (ctx == null) {
            return null;
        }
        return PreferenceManager.getDefaultSharedPreferences(ctx);
    }

    public static int getFallLeafCount(int defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getInt(KEY_FALL_LEAF_COUNT, defValue);
    }

    public static boolean isGrassEnabled(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_ENABLED, defValue);
    }

    public static int getGrassBladeCount(int defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getInt(KEY_GRASS_COUNT, defValue);
    }

    public static float getGrassHeightScale(float defValue) {
        SharedPreferences p = prefs();
        if (p == null) {
            return defValue;
        }
        int percent = p.getInt(KEY_GRASS_HEIGHT, Math.round(defValue * 100.0f));
        if (percent < 10) {
            percent = 10;
        }
        return percent / 100.0f;
    }

    public static float getGrassWidthScale(float defValue) {
        SharedPreferences p = prefs();
        if (p == null) {
            return defValue;
        }
        int percent = p.getInt(KEY_GRASS_WIDTH, Math.round(defValue * 100.0f));
        if (percent < 10) {
            percent = 10;
        }
        return percent / 100.0f;
    }

    public static boolean isNightInvert(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_NIGHT_INVERT, defValue);
    }

    public static boolean isAccurateSunEnabled(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_ACCURATE_SUN, defValue);
    }

    public static boolean isSunEnabled(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_SUN, defValue);
    }

    public static boolean isDandelionEnabled(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_DANDELION, defValue);
    }

    public static boolean isFireflyEnabled(boolean defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getBoolean(KEY_GRASS_FIREFLY, defValue);
    }

    public static int getDandelionCount(int defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getInt(KEY_GRASS_DANDELION_COUNT, defValue);
    }

    public static int getFireflyCount(int defValue) {
        SharedPreferences p = prefs();
        return p == null ? defValue : p.getInt(KEY_GRASS_FIREFLY_COUNT, defValue);
    }

    public static float getDandelionSpeedScale(float defValue) {
        SharedPreferences p = prefs();
        if (p == null) {
            return defValue;
        }
        int percent = p.getInt(KEY_GRASS_DANDELION_SPEED, Math.round(defValue * 100.0f));
        if (percent < 100) {
            percent = 100;
        }
        return percent / 100.0f;
    }

    public static GrassTint getGrassTint() {
        SharedPreferences p = prefs();
        if (p == null) {
            return new GrassTint(false, -1);
        }
        String value = p.getString(KEY_GRASS_COLOR, "default");
        if (value == null || "default".equals(value)) {
            return new GrassTint(false, -1);
        }
        try {
            return new GrassTint(true, Color.parseColor(value));
        } catch (IllegalArgumentException e) {
            return new GrassTint(false, -1);
        }
    }

    public static class GrassTint {
        public final int color;
        public final boolean enabled;

        public GrassTint(boolean enabled, int color) {
            this.enabled = enabled;
            this.color = color;
        }
    }
}
