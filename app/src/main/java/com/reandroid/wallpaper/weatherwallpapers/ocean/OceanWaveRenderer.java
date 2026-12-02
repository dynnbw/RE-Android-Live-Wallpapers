package com.reandroid.wallpaper.weatherwallpapers.ocean;

import com.reandroid.wallpaper.weatherwallpapers.ScreenSprite;

class OceanWaveRenderer {
    interface Drawer extends ScreenSprite.Drawer {}

    private static final float SAND_SCALE_X = 1.6f;
    private static final float SAND_SCALE_Y = 0.6f;
    private static final float WAVE_SCALE_X = 0.825f;
    private static final float WAVE_SCALE_Y = 0.37f;

    void drawWaves(
            Drawer drawer, int frameCnt, float offset, float landscape, int waveBack, int[] wave) {
        ScreenSprite.drawMirrored(
                drawer,
                waveBack,
                (1.25f - offset) * 5.0f,
                -6.2f,
                -22.0f,
                SAND_SCALE_X,
                SAND_SCALE_Y,
                1.0f,
                landscape);

        float baseX = (-5.0f) + ((1.25f - (offset / 5.0f)) * 5.0f);
        int waveCnt = frameCnt % 200;
        if (waveCnt < 54) {
            drawWave(drawer, wave[(waveCnt / 3) + 4], baseX, landscape, 1.0f);
        } else if (waveCnt < 84) {
            float alpha1 = (waveCnt - 54) / 30.0f;
            drawWave(drawer, wave[(waveCnt / 3) + 4], baseX, landscape, 1.0f);
            drawWave(drawer, wave[((waveCnt - 54) / 3) + 10], baseX, landscape, alpha1);
        } else if (waveCnt < 108) {
            drawWave(drawer, wave[((waveCnt - 54) / 3) + 10], baseX, landscape, 1.0f);
        } else if (waveCnt < 120) {
            float alpha2 = (waveCnt - 108) / 12.0f;
            drawWave(drawer, wave[((waveCnt - 54) / 3) + 10], baseX, landscape, 1.0f);
            drawWave(drawer, wave[(waveCnt - 108) / 3], baseX, landscape, alpha2);
        } else if (waveCnt < 188) {
            drawWave(drawer, wave[(waveCnt - 108) / 3], baseX, landscape, 1.0f);
        } else {
            float alpha3 = (waveCnt - 188) / 12.0f;
            drawWave(drawer, wave[(waveCnt - 108) / 3], baseX, landscape, 1.0f);
            drawWave(drawer, wave[(waveCnt - 188) / 3], baseX, landscape, alpha3);
        }
    }

    private void drawWave(Drawer drawer, int texture, float x, float landscape, float alpha) {
        ScreenSprite.drawMirrored(
                drawer, texture, x, -4.3f, -21.5f, WAVE_SCALE_X, WAVE_SCALE_Y, alpha, landscape);
    }
}
