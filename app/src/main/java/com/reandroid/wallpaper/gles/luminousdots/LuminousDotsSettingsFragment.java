package com.reandroid.wallpaper.gles.luminousdots;

import android.os.Bundle;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;

public class LuminousDotsSettingsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(Bundle savedInstanceState, String rootKey) {
        setPreferencesFromResource(R.xml_luminousdots.luminousdots_settings, rootKey);
    }
}
