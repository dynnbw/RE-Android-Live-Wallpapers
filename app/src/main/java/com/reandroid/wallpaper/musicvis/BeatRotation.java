package com.reandroid.wallpaper.musicvis;

/**
 * 节拍驱动的旋转状态机。
 *
 * <p>每次跳变在基准角两侧之间交替：奇数拍偏正、偶数拍偏负。幅度由节拍强度决定，
 * 每档 {@link #STEP_DEGREES} 度，最多 {@link #MAX_STEPS} 档。强度拉满时两侧是 ±120°；
 * 由于过渡走最短路径, 相邻两个强拍的实际转动仍是 120°。
 *
 * <p>每次换目标用 {@link #TWEEN_MS} 毫秒沿最短路径过渡，观感仍然是"跳"，但不会单帧
 * 闪一下。纯逻辑，不依赖 Android。
 */
public final class BeatRotation {

    /** 角度量化步长。 */
    public static final int STEP_DEGREES = 60;

    /** 单侧最多几档：2 档 = 120°，即两侧正负 120°。 */
    private static final int MAX_STEPS = 2;

    private static final float HALF_DEGREES = 180f;

    /** 跳变过渡时长。 */
    private static final long TWEEN_MS = 200L;

    private boolean mPositiveSide = true;
    private float mFrom;
    private float mTarget;
    private float mCurrent;
    private long mTweenStartMs = Long.MIN_VALUE;

    /**
     * 来了一拍。
     *
     * @param strength 0..1 的节拍强度（来自 {@link BeatDetector}）
     */
    public void onBeat(float strength, long nowMs) {
        float clamped = Math.max(0f, Math.min(1f, strength));
        int steps = 1 + Math.round(clamped);
        float amplitude = steps * STEP_DEGREES;
        mFrom = mCurrent;
        mTarget = mPositiveSide ? amplitude : -amplitude;
        mPositiveSide = !mPositiveSide;
        mTweenStartMs = nowMs;
    }

    /** 每帧推进过渡，返回当前角度。 */
    public float update(long nowMs) {
        if (mTweenStartMs == Long.MIN_VALUE) return mCurrent;
        float progress = (nowMs - mTweenStartMs) / (float) TWEEN_MS;
        if (progress >= 1f) {
            mCurrent = mTarget;
        } else if (progress > 0f) {
            mCurrent = mFrom + shortestDelta(mFrom, mTarget) * progress;
        }
        return mCurrent;
    }

    /** 两个角度之间的最短有向差，落在 {@code [-180, 180]}。 */
    static float shortestDelta(float from, float to) {
        float delta = (to - from) % 360f;
        if (delta > HALF_DEGREES) delta -= 360f;
        if (delta < -HALF_DEGREES) delta += 360f;
        return delta;
    }
}
