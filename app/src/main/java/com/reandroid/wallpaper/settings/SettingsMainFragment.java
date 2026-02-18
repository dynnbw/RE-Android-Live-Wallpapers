package com.reandroid.wallpaper.settings;

import android.content.Intent;
import android.os.Bundle;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;

/* loaded from: classes.dex */
public class SettingsMainFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_settings, str);
        Preference findPreference = findPreference("pref_open_wallpaper_chooser");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.SettingsMainFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return SettingsMainFragment.this.m340x5b031876(preference);
                }
            });
        }
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-SettingsMainFragment, reason: not valid java name */
    /* synthetic */ boolean m340x5b031876(Preference preference) {
        openLiveWallpaperChooser();
        return true;
    }

    private void openLiveWallpaperChooser() {
        startActivity(new Intent("android.service.wallpaper.LIVE_WALLPAPER_CHOOSER"));
    }
}
