package com.reandroid.wallpaper.galaxy;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class GalaxyWallpaper extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int i, int i2) {
        return new GalaxyGL(i, i2, this);
    }
}
