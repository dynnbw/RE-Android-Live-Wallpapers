package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.bluesea.BlueSeaGL;
import com.reandroid.wallpaper.bluesea.BlueSeaWallpaper;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class BlueSeaSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_bluesea, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.BlueSeaSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return BlueSeaSettingsFragment.lambda$onCreatePreferences$0(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.BlueSeaSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return BlueSeaSettingsFragment.this.m265x607c389d(preference);
                }
            });
        }
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$0(int i, int i2) {
        return new BlueSeaGL(i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-BlueSeaSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m265x607c389d(Preference preference) {
        launchLivePreview();
        return true;
    }

    private void launchLivePreview() {
        try {
            ComponentName componentName = new ComponentName(requireContext(), (Class<?>) BlueSeaWallpaper.class);
            Intent intent = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", componentName);
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(requireContext(), R.string.no_live_wallpaper_support, 0).show();
        }
    }
}
