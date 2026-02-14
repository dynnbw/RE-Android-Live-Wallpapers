package com.reandroid.wallpaper.fireworks;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class FireworksWallpaper extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new FireworksGL(width, height);
    }
}
