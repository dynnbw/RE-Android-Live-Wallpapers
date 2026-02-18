package com.reandroid.wallpaper.galaxy4;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class Galaxy4Wallpaper extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int i, int i2) {
        return new Galaxy4GL(i, i2, this);
    }
}
