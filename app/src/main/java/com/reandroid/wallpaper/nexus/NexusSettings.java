package com.reandroid.wallpaper.nexus;

import android.content.SharedPreferences;
import android.content.res.Resources;
import android.util.Log;

final class NexusSettings {
    private static final int DEFAULT_MAX_PULSES = 20;
    private static final int DEFAULT_MAX_EXTRAS = 40;
    private static final int DEFAULT_PULSE_SIZE = 14;
    private static final int DEFAULT_GLOW_SIZE = 64;
    private static final int DEFAULT_TRAIL_SIZE = 40;
    private static final int DEFAULT_MAX_DELAY = 2000;

    final int maxPulses;
    final int maxExtras;
    final int pulseSize;
    final int halfPulseSize;
    final int glowSize;
    final int halfGlowSize;
    final float speed;
    final float speedDeltaMin;
    final float speedDeltaMax;
    final int trailSize;
    final int maxDelay;
    final int mode;
    /** true = Nexus S 行为（脉冲尺寸/速度一起按 scale 缩放）；false = 2009 原版（尺寸固定）。 */
    final boolean pulseScaling;

    private NexusSettings(
            int maxPulses,
            int maxExtras,
            int pulseSize,
            int glowSize,
            float speed,
            float speedDeltaMin,
            float speedDeltaMax,
            int trailSize,
            int maxDelay,
            int mode,
            boolean pulseScaling) {
        this.maxPulses = maxPulses;
        this.maxExtras = maxExtras;
        this.pulseSize = pulseSize;
        this.halfPulseSize = pulseSize / 2;
        this.glowSize = glowSize;
        this.halfGlowSize = glowSize / 2;
        this.speed = speed;
        this.speedDeltaMin = speedDeltaMin;
        this.speedDeltaMax = speedDeltaMax;
        this.trailSize = trailSize;
        this.maxDelay = maxDelay;
        this.mode = mode;
        this.pulseScaling = pulseScaling;
    }

    static NexusSettings load(Resources resources) {
        return load(resources, null);
    }

    static NexusSettings load(Resources resources, SharedPreferences pluginPrefs) {
        // 只认注入的设置；getInt / getFloat 等辅助方法都已判空，传 null 会返回各自默认值
        SharedPreferences prefs = pluginPrefs;

        int maxPulses = getInt(prefs, "nexus_max_pulses", DEFAULT_MAX_PULSES);
        int maxExtras = getInt(prefs, "nexus_max_extras", DEFAULT_MAX_EXTRAS);
        int pulseSize = getInt(prefs, "nexus_pulse_size", DEFAULT_PULSE_SIZE);
        int glowSize = getInt(prefs, "nexus_glow_size", DEFAULT_GLOW_SIZE);
        float speed = getInt(prefs, "nexus_speed", 20) / 100.0f;
        float speedDeltaMin = getInt(prefs, "nexus_speed_delta_min", 70) / 100.0f;
        float speedDeltaMax = getInt(prefs, "nexus_speed_delta_max", 170) / 100.0f;
        int trailSize = getInt(prefs, "nexus_trail_size", DEFAULT_TRAIL_SIZE);

        // 0 = Nexus S 行为（默认，保持现有观感）；1 = 2009 原版：尺寸固定、速度系数 0.7–1.3。
        boolean pulseScaling = true;
        if (prefs != null) {
            pulseScaling = !"1".equals(prefs.getString("nexus_pulse_style", "0"));
        }
        if (!pulseScaling) {
            // 2009 原版不使用界面上被禁用的尺寸值，回退到默认。
            pulseSize = DEFAULT_PULSE_SIZE;
            glowSize = DEFAULT_GLOW_SIZE;
            speedDeltaMin = 0.7f;
            speedDeltaMax = 1.3f;
        }

        int mode = 0;
        if (prefs != null) {
            try {
                mode = Integer.parseInt(prefs.getString("nexus_mode", "0"));
            } catch (Exception e) {
                Log.w("NexusSettings", "Failed to parse nexus_mode", e);
                mode = 0;
            }
        }
        if (mode == 0 && resources != null) {
            try {
                mode = resources.getInteger(com.reandroid.wallpaper.R.integer.nexus_mode);
            } catch (Resources.NotFoundException ignored) {
                mode = 0;
            }
        }

        return new NexusSettings(
                maxPulses,
                maxExtras,
                pulseSize,
                glowSize,
                speed,
                speedDeltaMin,
                speedDeltaMax,
                trailSize,
                DEFAULT_MAX_DELAY,
                mode,
                pulseScaling);
    }

    private static int getInt(SharedPreferences prefs, String key, int fallback) {
        if (prefs == null) {
            return fallback;
        }
        try {
            return prefs.getInt(key, fallback);
        } catch (Exception e) {
            Log.w("NexusSettings", "Failed to read int pref: " + key, e);
            return fallback;
        }
    }
}
