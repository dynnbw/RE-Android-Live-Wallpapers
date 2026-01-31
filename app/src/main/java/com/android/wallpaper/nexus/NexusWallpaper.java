package com.android.wallpaper.nexus;

import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class NexusWallpaper extends GLESWallpaper {
    @Override // com.android.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new NexusGL(width, height);
    }
}
