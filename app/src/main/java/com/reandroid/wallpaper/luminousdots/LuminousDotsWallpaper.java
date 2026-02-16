package com.reandroid.wallpaper.luminousdots;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

public class LuminousDotsWallpaper extends GLESWallpaper {
    @Override
    protected GLESScene createScene(int width, int height) {
        return new LuminousDotsScene(width, height, getApplicationContext());
    }
}
