package com.reandroid.wallpaper.nexus;

import java.util.Random;

class NexusPulseController {
    static final int PULSE_NORMAL = 0;
    static final int PULSE_EXTRA = 1;

    static final class Pulse {
        int pulseType;
        float originX;
        float originY;
        int color;
        int startTime;
        float dx;
        float dy;
        float scale;
        int active;
    }

    private final Random random = new Random();
    private Pulse[] pulses;
    private Pulse[] extras;

    /**
     * 配色循环的颜色数:默认 4(原版 nexus.rs 的 colors[4] 循环),
     * "多彩"模式为 8。单色模式不受影响(取色不看索引)。
     */
    private int mPaletteSize = 4;
    /** true = Nexus S：脉冲尺寸随速度缩放；false = 2009 原版：尺寸固定，速度单独变化。 */
    private boolean mPulseScaling = true;
    /** 背景网格一格与第一格偏移（模型单位）；脉冲起点落在格线上。 */
    private float mGridCell = 14f;

    private float mGridOffsetX;
    private float mGridOffsetY;

    void setPaletteSize(int paletteSize) {
        mPaletteSize = paletteSize > 0 ? paletteSize : 4;
    }

    void setPulseScaling(boolean pulseScaling) {
        mPulseScaling = pulseScaling;
    }

    void setGrid(float cell, float offsetX, float offsetY) {
        if (cell > 0f) {
            mGridCell = cell;
            mGridOffsetX = offsetX;
            mGridOffsetY = offsetY;
        }
    }

    void ensureCapacity(int maxPulses, int maxExtras) {
        if (pulses == null || pulses.length != maxPulses) {
            pulses = new Pulse[maxPulses];
        }
        if (extras == null || extras.length != maxExtras) {
            extras = new Pulse[maxExtras];
        }
    }

    Pulse[] getPulses() {
        return pulses;
    }

    Pulse[] getExtras() {
        return extras;
    }

    void initPulses(
            int maxPulses,
            int maxExtras,
            int width,
            int height,
            int pulseSize,
            float speedDeltaMin,
            float speedDeltaMax,
            int maxDelay,
            long nowMs) {
        ensureCapacity(maxPulses, maxExtras);

        for (int i = 0; i < maxPulses; i++) {
            pulses[i] = new Pulse();
            resetPulse(
                    pulses[i],
                    PULSE_NORMAL,
                    width,
                    height,
                    pulseSize,
                    speedDeltaMin,
                    speedDeltaMax,
                    maxDelay,
                    nowMs);
        }

        for (int i = 0; i < maxExtras; i++) {
            extras[i] = new Pulse();
            extras[i].pulseType = PULSE_EXTRA;
            extras[i].active = 0;
        }
    }

    void resetPulse(
            Pulse pulse,
            int pulseType,
            int width,
            int height,
            int pulseSize,
            float speedDeltaMin,
            float speedDeltaMax,
            int maxDelay,
            long nowMs) {
        float speedFactor = rand(speedDeltaMin, speedDeltaMax);
        // 2009 原版只让速度变化，脉冲本身不缩放；Nexus S 则把同一个系数当作整条脉冲的缩放。
        float modelScale = mPulseScaling ? speedFactor : 1f;
        float edgeDivider = mPulseScaling ? speedFactor : 1f;
        pulse.scale = modelScale;

        int columns = Math.max(1, (int) ((width * 2f - mGridOffsetX) / mGridCell));
        int rows = Math.max(1, (int) ((height - mGridOffsetY) / mGridCell));

        if (rand(1f) > 0.5f) {
            pulse.originX = mGridOffsetX + (int) rand(columns) * mGridCell;
            pulse.dx = 0;
            if (rand(1f) > 0.5f) {
                pulse.originY = 0;
                pulse.dy = speedFactor;
            } else {
                pulse.originY = height / edgeDivider;
                pulse.dy = -speedFactor;
            }
        } else {
            pulse.originY = mGridOffsetY + (int) rand(rows) * mGridCell;
            pulse.dy = 0;
            if (rand(1f) > 0.5f) {
                pulse.originX = 0;
                pulse.dx = speedFactor;
            } else {
                pulse.originX = width * 2f / edgeDivider;
                pulse.dx = -speedFactor;
            }
        }

        pulse.startTime = (int) nowMs + (int) rand(maxDelay);
        pulse.color = (int) rand(mPaletteSize);
        pulse.pulseType = pulseType;
        pulse.active = pulseType == PULSE_EXTRA ? 0 : 1;
    }

    void addTap(int x, int y, int maxExtras, int pulseSize, long nowMs) {
        if (extras == null || pulseSize <= 0 || maxExtras <= 0) {
            return;
        }

        int count = 0;
        int color = (int) rand(mPaletteSize);
        float scale = mPulseScaling ? rand(0.9f, 1.9f) : 1f;
        // 2009 原版四向脉冲固定 1.5× 速度、尺寸不变；Nexus S 用随机缩放兼作速度。
        float speed = mPulseScaling ? scale : 1.5f;

        x = (int) (mGridOffsetX + Math.round((x - mGridOffsetX) / mGridCell) * mGridCell);
        y = (int) (mGridOffsetY + Math.round((y - mGridOffsetY) / mGridCell) * mGridCell);

        for (int i = 0; i < maxExtras; i++) {
            Pulse p = extras[i];
            if (p == null) {
                p = new Pulse();
                p.pulseType = PULSE_EXTRA;
                extras[i] = p;
            }
            if (p.active == 0) {
                p.originX = mPulseScaling ? x / scale : x;
                p.originY = mPulseScaling ? y / scale : y;
                p.scale = scale;

                if (count == 0) {
                    p.dx = speed;
                    p.dy = 0.0f;
                } else if (count == 1) {
                    p.dx = -speed;
                    p.dy = 0.0f;
                } else if (count == 2) {
                    p.dx = 0.0f;
                    p.dy = speed;
                } else if (count == 3) {
                    p.dx = 0.0f;
                    p.dy = -speed;
                }

                p.active = 1;
                p.color = color;
                color++;
                if (color >= mPaletteSize) {
                    color = 0;
                }
                p.startTime = (int) nowMs;
                p.pulseType = PULSE_EXTRA;
                count++;
                if (count == 4) {
                    break;
                }
            }
        }
    }

    private float rand(float max) {
        return random.nextFloat() * max;
    }

    private float rand(float min, float max) {
        return min + random.nextFloat() * (max - min);
    }
}
