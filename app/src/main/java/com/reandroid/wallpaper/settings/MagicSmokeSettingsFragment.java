package com.reandroid.wallpaper.settings;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.magicsmoke.MagicSmokeGL;
import com.reandroid.wallpaper.magicsmoke.MagicSmokeWallpaper;

/* loaded from: classes.dex */
public class MagicSmokeSettingsFragment extends PreferenceFragmentCompat {
    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        getPreferenceManager().setSharedPreferencesName("magicsmoke");
        setPreferencesFromResource(R.xml.prefs_magicsmoke, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.MagicSmokeSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return MagicSmokeSettingsFragment.this.m312x53dbb57f(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.MagicSmokeSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return MagicSmokeSettingsFragment.this.m313xe515600(preference);
                }
            });
        }
        ListPreference listPreference = (ListPreference) findPreference("preset");
        if (listPreference != null) {
            updatePresetSummary(listPreference);
            listPreference.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.MagicSmokeSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return MagicSmokeSettingsFragment.this.m314xc8c6f681(preference, obj);
                }
            });
        }
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-MagicSmokeSettingsFragment, reason: not valid java name */
    /* synthetic */ GLESScene m312x53dbb57f(int i, int i2) {
        return new MagicSmokeGL(requireContext(), i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-MagicSmokeSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m313xe515600(Preference preference) {
        launchLivePreview(MagicSmokeWallpaper.class);
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$2$com-reandroid-wallpaper-settings-MagicSmokeSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m314xc8c6f681(Preference preference, Object obj) {
        updatePresetSummary((ListPreference) preference);
        return true;
    }

    private void updatePresetSummary(ListPreference listPreference) {
        CharSequence entry = listPreference.getEntry();
        if (entry != null) {
            listPreference.setSummary(entry);
        }
    }

    private void launchLivePreview(Class<?> cls) {
        if (isMIUI() && !hasShownMIUIPermissionDialog()) {
            showMIUIPermissionDialog(cls);
            return;
        }
        try {
            ComponentName componentName = new ComponentName(requireContext(), cls);
            Intent intent = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", componentName);
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(requireContext(), R.string.no_live_wallpaper_support, 0).show();
        }
    }

    private boolean isMIUI() {
        return "Xiaomi".equalsIgnoreCase(Build.MANUFACTURER) || !getSystemProperty("ro.miui.ui.version.name", "").isEmpty();
    }

    private String getSystemProperty(String str, String str2) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, str2);
        } catch (Exception unused) {
            return str2;
        }
    }

    private boolean hasShownMIUIPermissionDialog() {
        return requireContext().getSharedPreferences("app_prefs", 0).getBoolean("miui_permission_dialog_shown", false);
    }

    private void setMIUIPermissionDialogShown() {
        requireContext().getSharedPreferences("app_prefs", 0).edit().putBoolean("miui_permission_dialog_shown", true).apply();
    }

    private void showMIUIPermissionDialog(final Class<?> cls) {
        new AlertDialog.Builder(requireContext()).setTitle(R.string.miui_permission_title).setMessage(R.string.miui_permission_message).setPositiveButton(R.string.miui_permission_go_settings, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.MagicSmokeSettingsFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MagicSmokeSettingsFragment.this.m315x6d48a963(dialogInterface, i);
            }
        }).setNegativeButton(R.string.miui_permission_continue, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.MagicSmokeSettingsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                MagicSmokeSettingsFragment.this.m316x27be49e4(cls, dialogInterface, i);
            }
        }).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$3$com-reandroid-wallpaper-settings-MagicSmokeSettingsFragment, reason: not valid java name */
    /* synthetic */ void m315x6d48a963(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), R.string.miui_permission_open_failed, 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$4$com-reandroid-wallpaper-settings-MagicSmokeSettingsFragment, reason: not valid java name */
    /* synthetic */ void m316x27be49e4(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }
}
