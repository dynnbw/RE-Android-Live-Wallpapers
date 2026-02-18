package com.reandroid.wallpaper.settings;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.musicvis.MusicVisWallpaper3;
import com.reandroid.wallpaper.musicvis.MusicVisWaveScene;

/* loaded from: classes.dex */
public class MusicVis3SettingsFragment extends BaseMusicVisSettingsFragment {
    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment
    /* renamed from: createScene */
    public GLESScene m261xf36090e9(int i, int i2) {
        return new MusicVisWaveScene(i, i2, requireContext(), MusicVisWaveScene.Mode.FFT, R.drawable.musicvis_ice);
    }

    @Override // com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment
    protected Class<?> getWallpaperClass() {
        return MusicVisWallpaper3.class;
    }
}
