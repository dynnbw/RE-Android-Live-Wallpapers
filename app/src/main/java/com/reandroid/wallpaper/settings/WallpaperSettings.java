package com.reandroid.wallpaper.settings;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import androidx.preference.PreferenceManager;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class WallpaperSettings {
    public static final String KEY_FALL_GREEN_LEAVES = "pref_fall_green_leaves";
    public static final String KEY_FALL_LEAF_COUNT = "pref_fall_leaf_count";
    public static final String KEY_FALL_MAX_DROPS = "pref_fall_max_drops";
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
    public static final String KEY_GRASS_MOON = "pref_grass_moon";
    public static final String KEY_GRASS_NIGHT_DESATURATE = "pref_grass_night_desaturate";
    public static final String KEY_GRASS_NIGHT_INVERT = "pref_grass_night_invert";
    public static final String KEY_GRASS_SUN = "pref_grass_sun";
    public static final String KEY_GRASS_WIDTH = "pref_grass_width";

    private static Context getContext() {
        return GLESWallpaper.getAppContext();
    }

    private static SharedPreferences prefs() {
        Context context = getContext();
        if (context == null) {
            return null;
        }
        return PreferenceManager.getDefaultSharedPreferences(context);
    }

    public static int getFallLeafCount(int i) {
        SharedPreferences prefs = prefs();
        return prefs == null ? i : prefs.getInt(KEY_FALL_LEAF_COUNT, i);
    }

    public static boolean isGreenLeavesEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_FALL_GREEN_LEAVES, z);
    }

    public static int getFallMaxDrops(int i) {
        SharedPreferences prefs = prefs();
        return prefs == null ? i : prefs.getInt(KEY_FALL_MAX_DROPS, i);
    }

    public static boolean isGrassEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_ENABLED, z);
    }

    public static int getGrassBladeCount(int i) {
        SharedPreferences prefs = prefs();
        return prefs == null ? i : prefs.getInt(KEY_GRASS_COUNT, i);
    }

    public static float getGrassHeightScale(float f) {
        SharedPreferences prefs = prefs();
        if (prefs == null) {
            return f;
        }
        int i = prefs.getInt(KEY_GRASS_HEIGHT, Math.round(f * 100.0f));
        if (i < 10) {
            i = 10;
        }
        return i / 100.0f;
    }

    public static float getGrassWidthScale(float f) {
        SharedPreferences prefs = prefs();
        if (prefs == null) {
            return f;
        }
        int i = prefs.getInt(KEY_GRASS_WIDTH, Math.round(f * 100.0f));
        if (i < 10) {
            i = 10;
        }
        return i / 100.0f;
    }

    public static boolean isNightInvert(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_NIGHT_INVERT, z);
    }

    public static boolean isGrassNightDesaturateEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_NIGHT_DESATURATE, z);
    }

    public static boolean isAccurateSunEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_ACCURATE_SUN, z);
    }

    public static boolean isSunEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_SUN, z);
    }

    public static boolean isMoonEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_MOON, z);
    }

    public static boolean isDandelionEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_DANDELION, z);
    }

    public static boolean isFireflyEnabled(boolean z) {
        SharedPreferences prefs = prefs();
        return prefs == null ? z : prefs.getBoolean(KEY_GRASS_FIREFLY, z);
    }

    public static int getDandelionCount(int i) {
        SharedPreferences prefs = prefs();
        return prefs == null ? i : prefs.getInt(KEY_GRASS_DANDELION_COUNT, i);
    }

    public static int getFireflyCount(int i) {
        SharedPreferences prefs = prefs();
        return prefs == null ? i : prefs.getInt(KEY_GRASS_FIREFLY_COUNT, i);
    }

    public static float getDandelionSpeedScale(float f) {
        SharedPreferences prefs = prefs();
        if (prefs == null) {
            return f;
        }
        int i = prefs.getInt(KEY_GRASS_DANDELION_SPEED, Math.round(f * 100.0f));
        if (i < 100) {
            i = 100;
        }
        return i / 100.0f;
    }

    public static GrassTint getGrassTint() {
        SharedPreferences prefs = prefs();
        if (prefs == null) {
            return new GrassTint(false, -1);
        }
        String string = prefs.getString(KEY_GRASS_COLOR, "default");
        if (string == null || "default".equals(string)) {
            return new GrassTint(false, -1);
        }
        try {
            return new GrassTint(true, Color.parseColor(string));
        } catch (IllegalArgumentException unused) {
            return new GrassTint(false, -1);
        }
    }

    public static class GrassTint {
        public final int color;
        public final boolean enabled;

        public GrassTint(boolean z, int i) {
            this.enabled = z;
            this.color = i;
        }
    }
}
