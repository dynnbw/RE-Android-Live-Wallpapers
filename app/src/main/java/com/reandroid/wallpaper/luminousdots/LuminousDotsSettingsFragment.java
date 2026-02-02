package com.reandroid.wallpaper.luminousdots;

import android.os.Bundle;

import android.content.SharedPreferences;
import androidx.annotation.Nullable;
import androidx.preference.PreferenceFragmentCompat;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.settings.PreviewPreference;

public class LuminousDotsSettingsFragment extends PreferenceFragmentCompat {
    private SharedPreferences.OnSharedPreferenceChangeListener mPrefListener;
    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.prefs_luminousdots, rootKey);

        PreviewPreference preview = findPreference("pref_preview");
        if (preview != null) {
            preview.setSceneFactory((w, h) -> new com.reandroid.wallpaper.luminousdots.LuminousDotsGL(w, h));
        }

        final SharedPreferences sp = getPreferenceManager().getSharedPreferences();
        mPrefListener = (sharedPreferences, key) -> {
            if ("luminous_speed".equals(key) || "luminous_touch_feedback".equals(key)) {
                PreviewPreference p = findPreference("pref_preview");
                if (p != null) {
                    com.reandroid.wallpaper.gles.GLESScene scene = p.getScene();
                    if (scene instanceof com.reandroid.wallpaper.luminousdots.LuminousDotsGL) {
                        int speed = sharedPreferences.getInt("luminous_speed", 5);
                        boolean touch = sharedPreferences.getBoolean("luminous_touch_feedback", true);
                        ((com.reandroid.wallpaper.luminousdots.LuminousDotsGL) scene).updateSettings((float) speed, touch);
                    }
                }
            }
        };
        sp.registerOnSharedPreferenceChangeListener(mPrefListener);
    }

    @Override
    public void onDestroy() {
        SharedPreferences sp = getPreferenceManager().getSharedPreferences();
        if (sp != null && mPrefListener != null) {
            sp.unregisterOnSharedPreferenceChangeListener(mPrefListener);
            mPrefListener = null;
        }
        super.onDestroy();
    }
}
