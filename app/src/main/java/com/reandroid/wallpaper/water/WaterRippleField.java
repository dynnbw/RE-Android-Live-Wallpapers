package com.reandroid.wallpaper.water;

/**
 * 涟漪场的纯逻辑状态。
 *
 * <p>与 GL 无关，单独拿出来是为了能做"按帧率无关"的单元测试：同一段真实时间，
 * 不论分成多少帧推进，扩散半径与振幅都必须一致。
 */
final class WaterRippleField {

    static final int MAX_DROPS = 10;

    private final float[] mSourceAmp = new float[MAX_DROPS];
    private final float[] mAmp = new float[MAX_DROPS];
    private final float[] mSpread = new float[MAX_DROPS];
    private final float[] mX = new float[MAX_DROPS];
    private final float[] mY = new float[MAX_DROPS];

    /** 复位成"没有涟漪"；半径从 1 格起步，与落下瞬间的旧行为一致。 */
    void reset() {
        for (int i = 0; i < MAX_DROPS; i++) {
            mSourceAmp[i] = 0f;
            mAmp[i] = 0f;
            mSpread[i] = 1f;
            mX[i] = 0f;
            mY[i] = 0f;
        }
    }

    /**
     * 放下一圈涟漪，占用当前振幅最小的槽位（满了就互相覆盖）。
     *
     * @param x         网格列
     * @param y         网格行
     * @param sourceAmp 初始振幅
     */
    void add(float x, float y, float sourceAmp) {
        int slot = 0;
        float minAmp = Float.MAX_VALUE;
        for (int i = 0; i < MAX_DROPS; i++) {
            if (mAmp[i] < minAmp) {
                minAmp = mAmp[i];
                slot = i;
            }
        }
        mSourceAmp[slot] = sourceAmp;
        mAmp[slot] = sourceAmp;
        mSpread[slot] = 1f;
        mX[slot] = x;
        mY[slot] = y;
    }

    /**
     * 推进 {@code frameScale} 个参考帧（30fps 下 1 帧 = 1）。
     *
     * <p>半径按时间线性扩散，振幅按 1/半径 衰减 —— 两条都是时间量，
     * 乘上由真实帧间隔换算出的 frameScale 才能与刷新率无关。
     */
    void advance(float frameScale) {
        for (int i = 0; i < MAX_DROPS; i++) {
            mSpread[i] += frameScale;
            mAmp[i] = mSpread[i] > 1.0E-4f ? mSourceAmp[i] / mSpread[i] : mSourceAmp[i];
        }
    }

    float amplitude(int i) {
        return mAmp[i];
    }

    float spread(int i) {
        return mSpread[i];
    }

    float x(int i) {
        return mX[i];
    }

    float y(int i) {
        return mY[i];
    }
}
