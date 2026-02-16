package com.reandroid.wallpaper.settings;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;

public class LuminousDotsSettingsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml.luminousdots_preferences, rootKey);
        // TODO: 迁移发光点设置项，适配app风格
    }
}
