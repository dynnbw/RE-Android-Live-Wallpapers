package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.EditTextPreference;

import com.reandroid.wallpaper.R;

public class ConfigSettingsFragment extends PreferenceFragmentCompat {
    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.prefs_config, rootKey);

        EditTextPreference apiKeyPref = findPreference("openweather_api_key");
        if (apiKeyPref != null) {
            updateApiKeySummary(apiKeyPref, apiKeyPref.getText());
            apiKeyPref.setOnPreferenceChangeListener((preference, newValue) -> {
                updateApiKeySummary(apiKeyPref, newValue);
                return true;
            });
        }

        Preference applyApi = findPreference("pref_apply_api");
        if (applyApi != null) {
            applyApi.setOnPreferenceClickListener(pref -> {
                try {
                    Intent intent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://zhuanlan.zhihu.com/p/656012235"));
                    startActivity(intent);
                } catch (ActivityNotFoundException e) {
                    Toast.makeText(requireContext(), "无法打开浏览器", Toast.LENGTH_SHORT).show();
                }
                return true;
            });
        }
    }

    private void updateApiKeySummary(EditTextPreference preference, Object value) {
        String text = value == null ? "" : value.toString();
        if (TextUtils.isEmpty(text)) {
            preference.setSummary(R.string.pref_openweather_api_key_summary_unset);
        } else {
            preference.setSummary(R.string.pref_openweather_api_key_summary_set);
        }
    }
}
