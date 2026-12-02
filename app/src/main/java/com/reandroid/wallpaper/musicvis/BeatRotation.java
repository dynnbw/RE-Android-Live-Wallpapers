package com.reandroid.wallpaper.musicvis;

/**
 * 节拍驱动的旋转状态机。
 *
 * <p>每次跳变在基准角两侧之间交替：奇数拍偏正、偶数拍偏负。幅度由节拍强度决定，
 * 每档 {@link #STEP_DEGREES} 度，最多 {@link #MAX_STEPS} 档。强度拉满时两侧是 ±120°；
 * 由于过渡走最短路径, 相邻两个强拍的实际转动仍是 120°。每一拍至少摆一档（60°），
 * 这样高灵敏度下的大量弱拍也是看得见的；久未收到节拍时缓慢回到 0°（正对屏幕）。
 *
 * <p>每次换目标沿最短路径过渡，时长可配置（默认 {@link #DEFAULT_TWEEN_MS} 毫秒），
 * 观感仍然是"跳"，但不会单帧闪一下。纯逻辑，不依赖 Android。
 */
public final class BeatRotation {

    /** 角度量化步长。 */
    public static final int STEP_DEGREES = 60;

    /** 单侧最多几档：2 档 = 120°，即两侧正负 120°。 */
    private static final int MAX_STEPS = 2;

    private static final float HALF_DEGREES = 180f;

    /** 跳变过渡时长的默认值。 */
    public static final long DEFAULT_TWEEN_MS = 200L;

    /** 跳变过渡时长；0 表示立即到位。 */
    private long mTweenMs = DEFAULT_TWEEN_MS;

    /** 超过这个时间没有节拍就缓慢回到 0°。 */
    private static final long RELAX_AFTER_MS = 1500L;

    /** 回到 0° 的时间常数。 */
    private static final float RELAX_TIME_MS = 1500f;

    private boolean mPositiveSide = true;
    private float mFrom;
    private float mTarget;
    private float mCurrent;
    private long mTweenStartMs = Long.MIN_VALUE;
    private long mLastBeatMs = Long.MIN_VALUE;
    private long mLastUpdateMs;

    /**
     * 来了一拍。
     *
     * @param strength 0..1 的节拍强度（来自 {@link BeatDetector}）
     */
    public void onBeat(float strength, long nowMs) {
        float clamped = Math.max(0f, Math.min(1f, strength));
        int steps = 1 + Math.round(clamped * (MAX_STEPS - 1));
        float amplitude = steps * STEP_DEGREES;
        mFrom = mCurrent;
        mTarget = mPositiveSide ? amplitude : -amplitude;
        mPositiveSide = !mPositiveSide;
        mTweenStartMs = nowMs;
        mLastBeatMs = nowMs;
    }

    /** 设置跳变过渡时长；0 表示立即到位。 */
    public void setTweenMs(long tweenMs) {
        mTweenMs = Math.max(0L, tweenMs);
    }

    /** 每帧推进过渡，返回当前角度。 */
    public float update(long nowMs) {
        if (mTweenStartMs != Long.MIN_VALUE) {
            float progress = mTweenMs <= 0L ? 1f : (nowMs - mTweenStartMs) / (float) mTweenMs;
            if (progress >= 1f) {
                mCurrent = mTarget;
            } else if (progress > 0f) {
                mCurrent = mFrom + shortestDelta(mFrom, mTarget) * progress;
            }
        }
        // 久未收到节拍：缓慢回到正对屏幕的角度
        if (mLastBeatMs != Long.MIN_VALUE && nowMs - mLastBeatMs > RELAX_AFTER_MS) {
            float dt = mLastUpdateMs == 0L ? 16f : nowMs - mLastUpdateMs;
            mCurrent += (0f - mCurrent) * Math.min(1f, dt / RELAX_TIME_MS);
            mTarget = mCurrent;
        }
        mLastUpdateMs = nowMs;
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
