package com.android.wallpaper.wildworld;

import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class WildWorldWallpaper extends GLESWallpaper {
    @Override // com.android.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new WildWorldGL(width, height);
    }
}
