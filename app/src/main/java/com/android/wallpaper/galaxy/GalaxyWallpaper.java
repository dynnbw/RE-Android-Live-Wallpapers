package com.android.wallpaper.galaxy;

import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class GalaxyWallpaper extends GLESWallpaper {
    @Override // com.android.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new GalaxyGL(width, height);
    }
}
