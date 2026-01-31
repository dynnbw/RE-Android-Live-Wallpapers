package com.android.wallpaper.fall;

import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class FallWallpaper extends GLESWallpaper {
    @Override // com.android.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new FallGL(width, height);
    }
}
