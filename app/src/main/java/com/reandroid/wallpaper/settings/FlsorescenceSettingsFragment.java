package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.flsorescence.FlsorescenceGL;
import com.reandroid.wallpaper.flsorescence.FlsorescenceWallpaper;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class FlsorescenceSettingsFragment extends PreferenceFragmentCompat {
    private static final String KEY_FLSORESCENCE_AMOUNT = "flsorescence_amount";
    private static final String KEY_FLSORESCENCE_COLOR = "flsorescence_color";
    private static final String KEY_FLSORESCENCE_PATTERN = "flsorescence_pattern";
    private static final String KEY_FLSORESCENCE_SCALE = "flsorescence_scale";
    private static final String KEY_FLSORESCENCE_SHAPE = "flsorescence_shape";
    private static final String KEY_FLSORESCENCE_SPEED = "flsorescence_speed";

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_flsorescence, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return FlsorescenceSettingsFragment.lambda$onCreatePreferences$0(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FlsorescenceSettingsFragment.this.m290xdaa4a42e(preference);
                }
            });
        }
        initPreferences();
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$0(int i, int i2) {
        return new FlsorescenceGL(i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m290xdaa4a42e(Preference preference) {
        launchLivePreview();
        return true;
    }

    private void initPreferences() {
        updatePreferenceSummary(KEY_FLSORESCENCE_SHAPE);
        updatePreferenceSummary(KEY_FLSORESCENCE_COLOR);
        updatePreferenceSummary(KEY_FLSORESCENCE_SCALE);
        updatePreferenceSummary(KEY_FLSORESCENCE_SPEED);
        updatePreferenceSummary(KEY_FLSORESCENCE_PATTERN);
        updatePreferenceSummary(KEY_FLSORESCENCE_AMOUNT);
    }

    private void updatePreferenceSummary(String str) {
        int value;
        String valueOf;
        Preference findPreference = findPreference(str);
        if (findPreference == null) {
            return;
        }
        if (findPreference instanceof ListPreference) {
            ListPreference listPreference = (ListPreference) findPreference;
            int findIndexOfValue = listPreference.findIndexOfValue(listPreference.getValue());
            findPreference.setSummary(findIndexOfValue >= 0 ? listPreference.getEntries()[findIndexOfValue] : null);
            return;
        }
        if (findPreference instanceof SeekBarPreference) {
            value = ((SeekBarPreference) findPreference).getValue();
            valueOf = String.valueOf(value);
            str.hashCode();
            switch (str) {
                case "flsorescence_scale":
                    valueOf = value + " (" + String.format("%.2f", Float.valueOf(((value - 50) * 0.01f) + 0.5f)) + ")";
                    break;
                case "flsorescence_speed":
                    valueOf = value + " (" + String.format("%.2f", Float.valueOf(((value - 50) * 0.01f) + 0.5f)) + ")";
                    break;
                case "flsorescence_amount":
                    valueOf = value + " dots";
                    break;
            }
            findPreference.setSummary(valueOf);
        }
    }

    private void launchLivePreview() {
        try {
            ComponentName componentName = new ComponentName(requireContext(), (Class<?>) FlsorescenceWallpaper.class);
            Intent intent = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", componentName);
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(requireContext(), R.string.no_live_wallpaper_support, 0).show();
        }
    }

    @Override // androidx.fragment.app.Fragment
    public void onResume() {
        super.onResume();
        ListPreference listPreference = (ListPreference) findPreference(KEY_FLSORESCENCE_COLOR);
        if (listPreference != null) {
            listPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m291x9bc24bb8(preference, obj);
                }
            });
        }
        SeekBarPreference seekBarPreference = (SeekBarPreference) findPreference(KEY_FLSORESCENCE_SCALE);
        if (seekBarPreference != null) {
            seekBarPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m292x8f51cff9(preference, obj);
                }
            });
        }
        SeekBarPreference seekBarPreference2 = (SeekBarPreference) findPreference(KEY_FLSORESCENCE_SPEED);
        if (seekBarPreference2 != null) {
            seekBarPreference2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m293x82e1543a(preference, obj);
                }
            });
        }
        SeekBarPreference seekBarPreference3 = (SeekBarPreference) findPreference(KEY_FLSORESCENCE_AMOUNT);
        if (seekBarPreference3 != null) {
            seekBarPreference3.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda5
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m294x7670d87b(preference, obj);
                }
            });
        }
        ListPreference listPreference2 = (ListPreference) findPreference(KEY_FLSORESCENCE_PATTERN);
        if (listPreference2 != null) {
            listPreference2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda6
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m295x6a005cbc(preference, obj);
                }
            });
        }
        ListPreference listPreference3 = (ListPreference) findPreference(KEY_FLSORESCENCE_SHAPE);
        if (listPreference3 != null) {
            listPreference3.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.FlsorescenceSettingsFragment$$ExternalSyntheticLambda7
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return FlsorescenceSettingsFragment.this.m296x5d8fe0fd(preference, obj);
                }
            });
        }
    }

    /* renamed from: lambda$onResume$2$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m291x9bc24bb8(Preference preference, Object obj) {
        int i;
        try {
            i = Integer.parseInt(obj.toString());
        } catch (Exception unused) {
            i = 0;
        }
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setColorScheme(i);
        return true;
    }

    /* renamed from: lambda$onResume$3$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m292x8f51cff9(Preference preference, Object obj) {
        float intValue = ((((Integer) obj).intValue() - 50) * 0.01f) + 0.5f;
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setScale(intValue);
        return true;
    }

    /* renamed from: lambda$onResume$4$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m293x82e1543a(Preference preference, Object obj) {
        float intValue = ((((Integer) obj).intValue() - 50) * 0.01f) + 0.5f;
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setSpeed(intValue);
        return true;
    }

    /* renamed from: lambda$onResume$5$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m294x7670d87b(Preference preference, Object obj) {
        int intValue = ((Integer) obj).intValue();
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setActiveDots(intValue);
        return true;
    }

    /* renamed from: lambda$onResume$6$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m295x6a005cbc(Preference preference, Object obj) {
        int i;
        try {
            i = Integer.parseInt(obj.toString());
        } catch (Exception unused) {
            i = 0;
        }
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setPattern(i);
        return true;
    }

    /* renamed from: lambda$onResume$7$com-reandroid-wallpaper-settings-FlsorescenceSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m296x5d8fe0fd(Preference preference, Object obj) {
        int i;
        try {
            i = Integer.parseInt(obj.toString());
        } catch (Exception unused) {
            i = 0;
        }
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference == null || !(previewPreference.getScene() instanceof FlsorescenceGL)) {
            return true;
        }
        ((FlsorescenceGL) previewPreference.getScene()).setShape(i);
        return true;
    }
}
