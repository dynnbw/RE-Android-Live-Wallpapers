package com.reandroid.wallpaper.gles.luminousdots;

import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.GLESScene;

public class LuminousDotsWallpaper extends GLESWallpaper {
    @Override
    protected GLESScene createScene(int width, int height) {
        return new LuminousDotsScene(width, height);
    }
}
