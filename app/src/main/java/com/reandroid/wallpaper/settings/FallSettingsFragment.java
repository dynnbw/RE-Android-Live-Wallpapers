package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.fall.FallGL;
import com.reandroid.wallpaper.fall.FallWallpaper;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class FallSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.prefs_fall, rootKey);
        PreviewPreference preview = (PreviewPreference) findPreference("pref_preview");
        if (preview != null) {
            preview.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.FallSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return FallSettingsFragment.lambda$onCreatePreferences$0(i, i2);
                }
            });
        }
        Preference openPicker = findPreference("pref_open_wallpaper_picker");
        if (openPicker != null) {
            openPicker.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.FallSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FallSettingsFragment.this.m1146x871cc5cc(preference);
                }
            });
        }
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$0(int width, int height) {
        return new FallGL(width, height);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-android-wallpaper-settings-FallSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m1146x871cc5cc(Preference pref) {
        launchLivePreview(FallWallpaper.class);
        return true;
    }

    private void launchLivePreview(Class<?> wallpaperClass) {
        ComponentName component = new ComponentName(requireContext(), wallpaperClass);
        Intent intent = new Intent("android.service.wallpaper.LIVE_WALLPAPER_CHOOSER");
        intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", component);
        try {
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Intent fallback = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            startActivity(fallback);
        }
    }
}
