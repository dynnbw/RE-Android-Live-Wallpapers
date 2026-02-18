package com.reandroid.wallpaper.musicvis;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.musicvis.MusicVisWaveScene;

/* loaded from: classes.dex */
public class MusicVisWallpaper2 extends GLESWallpaper {
    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int i, int i2) {
        return new MusicVisWaveScene(i, i2, getApplicationContext(), MusicVisWaveScene.Mode.PCM, R.drawable.musicvis_fire);
    }
}
