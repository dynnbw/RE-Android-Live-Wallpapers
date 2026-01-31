package com.samsung.android.livewallpaper.luminousdots.classes;

import com.samsung.android.livewallpaper.luminousdots.LuminousDotsRenderer;

public class SaveState {
    public int rotateIdxLeftUp = 1;
    public int rotateIdxRightUp = 1;
    public int rotateIdxLeftDown = 1;
    public int rotateIdxRightDown = 1;
    public int rotateIdxGlow = 1;
    public int rotateLayerIdx = 4;
    public float uAlpha = 1.0f;
    public long noViewedTime = System.currentTimeMillis();
    public long noViewedTimeGap = 0;
    public long alphaEventTimer = 0;
    public int maxRandomCnt = 0;

    public void savedIn(LuminousDotsRenderer luminousDotsRenderer) {
        this.rotateLayerIdx = luminousDotsRenderer.rotateLayerIdx;
        this.rotateIdxLeftUp = luminousDotsRenderer.rotateIdxLeftUp;
        this.rotateIdxRightUp = luminousDotsRenderer.rotateIdxRightUp;
        this.rotateIdxLeftDown = luminousDotsRenderer.rotateIdxLeftDown;
        this.rotateIdxRightDown = luminousDotsRenderer.rotateIdxRightDown;
        this.rotateIdxGlow = luminousDotsRenderer.rotateIdxGlow;
        this.uAlpha = luminousDotsRenderer.uAlpha;
        this.alphaEventTimer = luminousDotsRenderer.alphaEventTimer;
        this.noViewedTime = System.currentTimeMillis();
        this.noViewedTimeGap = luminousDotsRenderer.mNoViewedTimerGap;
        this.maxRandomCnt = luminousDotsRenderer.mMaxRandomCnt;
    }

    public LuminousDotsRenderer savedOut(LuminousDotsRenderer luminousDotsRenderer) {
        luminousDotsRenderer.rotateLayerIdx = this.rotateLayerIdx;
        luminousDotsRenderer.rotateIdxLeftUp = this.rotateIdxLeftUp;
        luminousDotsRenderer.rotateIdxRightUp = this.rotateIdxRightUp;
        luminousDotsRenderer.rotateIdxLeftDown = this.rotateIdxLeftDown;
        luminousDotsRenderer.rotateIdxRightDown = this.rotateIdxRightDown;
        luminousDotsRenderer.rotateIdxGlow = this.rotateIdxGlow;
        luminousDotsRenderer.uAlpha = this.uAlpha;
        luminousDotsRenderer.alphaEventTimer = this.alphaEventTimer;
        luminousDotsRenderer.mNoViewedTimerGap = this.noViewedTimeGap + (System.currentTimeMillis() - this.noViewedTime);
        luminousDotsRenderer.batteryUpdateTimer += System.currentTimeMillis() - this.noViewedTime;
        luminousDotsRenderer.mMaxRandomCnt = this.maxRandomCnt;
        return luminousDotsRenderer;
    }
}