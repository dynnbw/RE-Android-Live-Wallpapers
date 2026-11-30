package com.reandroid.wallpaper.forest;

import com.reandroid.astronomy.DayNightResolver;
import com.reandroid.astronomy.DeviceLocation;
import com.reandroid.utils.MathUtils;

import java.util.TimeZone;

/**
 * 森林壁纸只有两张背景图时的日夜过渡系数。
 *
 * 做法与 fall/grass 一致：太阳高度角落在 {@link #NIGHT_FULL_DEG}..{@link #DAY_FULL_DEG}
 * 之间时平滑过渡，高于/低于这两条线就是纯白天/纯夜晚。位置、时区来自共用的
 * {@link DayNightResolver}；拿不到位置就按时区反推。
 *
 * 预览模式把一天压进 {@link #PREVIEW_CYCLE_MS}，与 fall/grass 的预览行为一致。
 */
final class ForestDayNight {

    /** 太阳升到这个高度角就完全是白天。 */
    private static final float DAY_FULL_DEG = 12.0f;

    /** 太阳落到这个高度角就完全是夜晚。 */
    private static final float NIGHT_FULL_DEG = -10.0f;

    /** 实机的权重更新间隔；一秒一次的变化肉眼不可见。 */
    private static final long UPDATE_INTERVAL_MS = 1000L;

    /** 预览下每帧都算：压缩后的一天只有 30 秒，节流会变成台阶。 */
    private static final long PREVIEW_UPDATE_INTERVAL_MS = 0L;

    /** 预览把一天压进 30 秒，与 grass/fall 相同。 */
    private static final long PREVIEW_CYCLE_MS = 30000L;

    private final DayNightResolver mResolver = new DayNightResolver();
    private final DeviceLocation mDeviceLocation = new DeviceLocation();
    private float[] mResolvedLocation;

    private boolean mPreview;
    private long mLastUpdateMs;
    private float mDayFactor = 1.0f;

    void setPreview(boolean preview) {
        mPreview = preview;
    }

    /** 预览用：把真实时刻压进一天，见 {@link DayNightResolver#compressedClockMs}。 */
    long compressedClockMs(long realMs) {
        return mResolver.compressedClockMs(realMs, PREVIEW_CYCLE_MS);
    }

    /** 每帧调用；传入的 {@code nowMs} 是模拟时刻（预览会给压缩后的时间）。 */
    void update(long nowMs) {
        long realNowMs = System.currentTimeMillis();
        long interval = mPreview ? PREVIEW_UPDATE_INTERVAL_MS : UPDATE_INTERVAL_MS;
        // 时间被手动调回时差值为负，不能当成"还没到下一次" —— 否则会一直卡在
        // 上一次算出的昼夜状态里，直到墙上时钟重新追上旧时间点。
        long elapsed = realNowMs - mLastUpdateMs;
        if (mLastUpdateMs != 0L && elapsed >= 0L && elapsed < interval) {
            return;
        }
        mLastUpdateMs = realNowMs;

        updateLocation();
        mResolver.setTimeZone(TimeZone.getDefault());

        double altitude = mResolver.sunAltitude(nowMs);
        float t = (float) ((altitude - NIGHT_FULL_DEG) / (DAY_FULL_DEG - NIGHT_FULL_DEG));
        t = MathUtils.clamp(t, 0.0f, 1.0f);
        mDayFactor = t * t * (3.0f - 2.0f * t);
    }

    /** 1 = 纯白天（暖阳背景），0 = 纯夜晚（夜色背景）。 */
    float dayFactor() {
        return mDayFactor;
    }

    private void updateLocation() {
        float[] resolved = mDeviceLocation.resolve();
        if (resolved == mResolvedLocation) {
            return;
        }
        mResolvedLocation = resolved;
        if (resolved != null) {
            mResolver.setLocation(resolved[0], resolved[1]);
        } else {
            mResolver.applyFallbackLocation(TimeZone.getDefault());
        }
    }
}
