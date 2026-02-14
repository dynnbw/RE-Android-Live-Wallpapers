package com.reandroid.wallpaper.nexus;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class NexusWallpaper extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int width, int height) {
        return new NexusGL(width, height);
    }
}
