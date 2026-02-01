package com.android.wallpaper.settings;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.android.wallpaper.R;

/* loaded from: classes.dex */
public class FallSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.prefs_fall, rootKey);
    }
}
