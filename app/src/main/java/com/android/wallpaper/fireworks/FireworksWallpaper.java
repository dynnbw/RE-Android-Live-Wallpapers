package com.android.wallpaper.fireworks;

import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class FireworksWallpaper extends GLESWallpaper {
    @Override // com.android.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new FireworksGL(width, height);
    }
}
