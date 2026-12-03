package com.reandroid.wallpaper.seismo;

import android.content.SharedPreferences;

import com.reandroid.plugin.ColorPrefs;

import java.util.ArrayList;

/**
 * 地震波场景逻辑：采样、重力滤波、10 秒历史。纯 Java，不依赖 GL。
 *
 * <p>滤波是原版那套一阶高通：减去加速度的指数滑动平均（系数 0.1），
 * 只留下变化量，也就是"晃动"。关闭滤波时直接画原始加速度。
 */
final class SeismoScene {

    /** 原版常量：满量程加速度，单位 m/s²。 */
    static final float MAX_ACCELERATION = 29.41995f;
    /** 原版常量：x/y/z 三个轴。 */
    static final int AXIS_COUNT = 3;
    /** 波形窗口：10 秒。 */
    static final long DISPLAY_MS = 10000L;
    /** 原版采样周期：33 ms。 */
    static final long SAMPLE_PERIOD_MS = 33L;

    private static final float FILTERING_FACTOR = 0.1f;

    static final class Sample {
        final long timeMs;
        final float x;
        final float y;
        final float z;

        Sample(long timeMs, float x, float y, float z) {
            this.timeMs = timeMs;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }

    private final ArrayList<Sample> mHistory = new ArrayList<>();
    private final float[] mFiltered = new float[AXIS_COUNT];

    private boolean mFilter = true;
    private boolean mFilterPrimed;
    private int mAxis = 2;
    private int mLineColor = 0xFF000000;
    private int mBackgroundColor = 0xFFFFFFFF;
    private long mLastSampleMs = Long.MIN_VALUE;

    /** 只读设置；设置页与桌面引擎都会经 {@code PluginPrefsInjector} 调到这里。 */
    void setPluginPrefs(SharedPreferences prefs) {
        boolean filter = prefs.getBoolean("seismo_filter", true);
        if (filter != mFilter) {
            mFilter = filter;
            // 重新打开滤波时不要把停用期间的旧平均值带进来
            mFilterPrimed = false;
        }
        String axis = prefs.getString("seismo_axis", "2");
        try {
            mAxis = clamp(Integer.parseInt(axis), 0, AXIS_COUNT - 1);
        } catch (NumberFormatException ignored) {
            mAxis = 2;
        }
        mLineColor = ColorPrefs.getColor(prefs, "seismo_line_color", 0xFF000000);
        mBackgroundColor = ColorPrefs.getColor(prefs, "seismo_background_color", 0xFFFFFFFF);
    }

    /** 开始新的可见周期时清空历史（原版每次可见变化也重建视图线程）。 */
    void reset() {
        mHistory.clear();
        mFiltered[0] = 0f;
        mFiltered[1] = 0f;
        mFiltered[2] = 0f;
        mFilterPrimed = false;
        mLastSampleMs = Long.MIN_VALUE;
    }

    /**
     * 按 33 ms 的节奏收一个样本。渲染帧率高于采样率，所以这里做时间门控。
     */
    void update(long nowMs, float x, float y, float z) {
        if (mLastSampleMs != Long.MIN_VALUE && nowMs - mLastSampleMs < SAMPLE_PERIOD_MS) {
            return;
        }
        mLastSampleMs = nowMs;

        float sx;
        float sy;
        float sz;
        if (mFilter) {
            if (!mFilterPrimed) {
                // 第一个样本直接当作平均值，避免把静止时的重力当成一次大晃动
                mFiltered[0] = x;
                mFiltered[1] = y;
                mFiltered[2] = z;
                mFilterPrimed = true;
                sx = 0f;
                sy = 0f;
                sz = 0f;
            } else {
                mFiltered[0] = x * FILTERING_FACTOR + mFiltered[0] * (1f - FILTERING_FACTOR);
                mFiltered[1] = y * FILTERING_FACTOR + mFiltered[1] * (1f - FILTERING_FACTOR);
                mFiltered[2] = z * FILTERING_FACTOR + mFiltered[2] * (1f - FILTERING_FACTOR);
                sx = x - mFiltered[0];
                sy = y - mFiltered[1];
                sz = z - mFiltered[2];
            }
        } else {
            sx = x;
            sy = y;
            sz = z;
        }

        mHistory.add(new Sample(nowMs, sx, sy, sz));
        trim(nowMs);
    }

    private void trim(long newestMs) {
        while (!mHistory.isEmpty() && newestMs - mHistory.get(0).timeMs > DISPLAY_MS) {
            mHistory.remove(0);
        }
    }

    int size() {
        return mHistory.size();
    }

    Sample get(int index) {
        return mHistory.get(index);
    }

    int axis() {
        return mAxis;
    }

    int lineColor() {
        return mLineColor;
    }

    int backgroundColor() {
        return mBackgroundColor;
    }

    /** 当前轴上的加速度，单位 m/s²。 */
    float axisValue(Sample sample) {
        switch (mAxis) {
            case 0:
                return sample.x;
            case 1:
                return sample.y;
            case 2:
            default:
                return sample.z;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
