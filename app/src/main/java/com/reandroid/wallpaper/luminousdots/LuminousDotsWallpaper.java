package com.reandroid.wallpaper.luminousdots;

import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.GLESScene;

/**
 * 发光点动态壁纸 - 从三星Luminous Dots完全移植
 * 100%还原视觉效果，展示发光点在屏幕上平滑移动
 */
public class LuminousDotsWallpaper extends GLESWallpaper {
    @Override
    protected GLESScene createScene(int width, int height) {
        return new LuminousDotsGL(width, height);
    }
}