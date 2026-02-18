package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.widget.Toast;
import androidx.preference.EditTextPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;

/* loaded from: classes.dex */
public class ConfigSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_config, str);
        final EditTextPreference editTextPreference = (EditTextPreference) findPreference("openweather_api_key");
        if (editTextPreference != null) {
            updateApiKeySummary(editTextPreference, editTextPreference.getText());
            editTextPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.ConfigSettingsFragment$$ExternalSyntheticLambda0
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return ConfigSettingsFragment.this.m266xbc1b99ff(editTextPreference, preference, obj);
                }
            });
        }
        final EditTextPreference editTextPreference2 = (EditTextPreference) findPreference("pref_preview_ratio");
        if (editTextPreference2 != null) {
            updatePreviewRatioSummary(editTextPreference2, editTextPreference2.getText());
            editTextPreference2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.ConfigSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return ConfigSettingsFragment.this.m267xe1afa300(editTextPreference2, preference, obj);
                }
            });
        }
        Preference findPreference = findPreference("pref_apply_api");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.ConfigSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return ConfigSettingsFragment.this.m268x743ac01(preference);
                }
            });
        }
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-ConfigSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m266xbc1b99ff(EditTextPreference editTextPreference, Preference preference, Object obj) {
        updateApiKeySummary(editTextPreference, obj);
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-ConfigSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m267xe1afa300(EditTextPreference editTextPreference, Preference preference, Object obj) {
        String normalizeRatio = normalizeRatio(obj);
        if (normalizeRatio == null) {
            Toast.makeText(requireContext(), R.string.pref_preview_ratio_invalid, 0).show();
            return false;
        }
        if (!normalizeRatio.equals(obj == null ? "" : obj.toString().trim())) {
            editTextPreference.setText(normalizeRatio);
            updatePreviewRatioSummary(editTextPreference, normalizeRatio);
            return false;
        }
        updatePreviewRatioSummary(editTextPreference, normalizeRatio);
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$2$com-reandroid-wallpaper-settings-ConfigSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m268x743ac01(Preference preference) {
        try {
            startActivity(new Intent("android.intent.action.VIEW", Uri.parse("https://zhuanlan.zhihu.com/p/656012235")));
            return true;
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(requireContext(), "无法打开浏览器", 0).show();
            return true;
        }
    }

    private void updateApiKeySummary(EditTextPreference editTextPreference, Object obj) {
        if (TextUtils.isEmpty(obj == null ? "" : obj.toString())) {
            editTextPreference.setSummary(R.string.pref_openweather_api_key_summary_unset);
        } else {
            editTextPreference.setSummary(R.string.pref_openweather_api_key_summary_set);
        }
    }

    private void updatePreviewRatioSummary(EditTextPreference editTextPreference, Object obj) {
        String trim = obj == null ? "" : obj.toString().trim();
        if (TextUtils.isEmpty(trim)) {
            editTextPreference.setSummary(R.string.pref_preview_ratio_summary);
        } else {
            editTextPreference.setSummary(trim);
        }
    }

    private String normalizeRatio(Object obj) {
        if (obj == null) {
            return null;
        }
        String trim = obj.toString().trim();
        if (TextUtils.isEmpty(trim)) {
            return null;
        }
        String[] split = trim.split(":");
        if (split.length != 2) {
            return null;
        }
        try {
            int parseInt = Integer.parseInt(split[0].trim());
            int parseInt2 = Integer.parseInt(split[1].trim());
            if (parseInt > 0 && parseInt2 > 0) {
                return parseInt + ":" + parseInt2;
            }
        } catch (NumberFormatException unused) {
        }
        return null;
    }
}
