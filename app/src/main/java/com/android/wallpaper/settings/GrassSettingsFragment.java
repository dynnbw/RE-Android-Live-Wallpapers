package com.android.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SwitchPreferenceCompat;
import com.android.wallpaper.R;
import com.android.wallpaper.gles.GLESPreviewView;
import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.grass.GrassGLRS;
import com.android.wallpaper.grass.GrassWallpaper;

/* loaded from: classes.dex */
public class GrassSettingsFragment extends PreferenceFragmentCompat {
    private static final int REQ_LOCATION = 1001;
    private SwitchPreferenceCompat mAccurateSunPref;
    private SwitchPreferenceCompat mSunPref;

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.prefs_grass, rootKey);
        PreviewPreference preview = (PreviewPreference) findPreference("pref_preview");
        if (preview != null) {
            preview.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.android.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.android.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return GrassSettingsFragment.lambda$onCreatePreferences$0(i, i2);
                }
            });
        }
        this.mAccurateSunPref = (SwitchPreferenceCompat) findPreference(WallpaperSettings.KEY_GRASS_ACCURATE_SUN);
        this.mSunPref = (SwitchPreferenceCompat) findPreference(WallpaperSettings.KEY_GRASS_SUN);
        updateSunToggleState();
        SwitchPreferenceCompat switchPreferenceCompat = this.mAccurateSunPref;
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.android.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return GrassSettingsFragment.this.m1147xafa64c8b(preference, obj);
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = this.mSunPref;
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.android.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return GrassSettingsFragment.this.m1148xc9c1cb2a(preference, obj);
                }
            });
        }
        Preference openPicker = findPreference("pref_open_wallpaper_picker");
        if (openPicker != null) {
            openPicker.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.android.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return GrassSettingsFragment.this.m1149xe3dd49c9(preference);
                }
            });
        }
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$0(int width, int height) {
        return new GrassGLRS(width, height);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-android-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m1147xafa64c8b(Preference preference, Object newValue) {
        if (!(newValue instanceof Boolean) || !((Boolean) newValue).booleanValue()) {
            updateSunToggleState();
            return true;
        }
        if (getContext() == null) {
            return false;
        }
        boolean hasFine = ContextCompat.checkSelfPermission(requireContext(), "android.permission.ACCESS_FINE_LOCATION") == 0;
        boolean hasCoarse = ContextCompat.checkSelfPermission(requireContext(), "android.permission.ACCESS_COARSE_LOCATION") == 0;
        if (hasFine || hasCoarse) {
            return true;
        }
        requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 1001);
        return false;
    }

    /* renamed from: lambda$onCreatePreferences$2$com-android-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m1148xc9c1cb2a(Preference preference, Object newValue) {
        updateSunToggleState();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$3$com-android-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m1149xe3dd49c9(Preference pref) {
        launchLivePreview(GrassWallpaper.class);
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
            fallback.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", component);
            startActivity(fallback);
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int requestCode, String[] permissions, int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == 1001 && this.mAccurateSunPref != null) {
            boolean granted = false;
            if (grantResults != null) {
                int length = grantResults.length;
                int i = 0;
                while (true) {
                    if (i >= length) {
                        break;
                    }
                    int result = grantResults[i];
                    if (result != 0) {
                        i++;
                    } else {
                        granted = true;
                        break;
                    }
                }
            }
            this.mAccurateSunPref.setChecked(granted);
            updateSunToggleState();
        }
    }

    private void updateSunToggleState() {
        SwitchPreferenceCompat switchPreferenceCompat;
        if (this.mSunPref == null || (switchPreferenceCompat = this.mAccurateSunPref) == null) {
            return;
        }
        boolean enabled = switchPreferenceCompat.isChecked();
        this.mSunPref.setEnabled(enabled);
        if (!enabled && this.mSunPref.isChecked()) {
            this.mSunPref.setChecked(false);
        }
    }
}
