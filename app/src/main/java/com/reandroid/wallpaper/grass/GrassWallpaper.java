package com.reandroid.wallpaper.grass;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class GrassWallpaper extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new GrassGLRS(width, height);
    }
}
