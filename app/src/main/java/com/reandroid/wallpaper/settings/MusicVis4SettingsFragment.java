package com.reandroid.wallpaper.settings;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.musicvis.MusicVisVuScene;
import com.reandroid.wallpaper.musicvis.MusicVisWallpaper4;

/* loaded from: classes.dex */
public class MusicVis4SettingsFragment extends BaseMusicVisSettingsFragment {
    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment
    /* renamed from: createScene */
    public GLESScene m261xf36090e9(int i, int i2) {
        return new MusicVisVuScene(i, i2, requireContext());
    }

    @Override // com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment
    protected Class<?> getWallpaperClass() {
        return MusicVisWallpaper4.class;
    }
}
