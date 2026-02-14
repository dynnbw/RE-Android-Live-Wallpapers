package com.reandroid.wallpaper.settings;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;

/* loaded from: classes.dex */
public class ConfigSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.prefs_config, rootKey);
    }
}
