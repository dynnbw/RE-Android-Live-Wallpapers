package com.reandroid.wallpaper.settings;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public abstract class BaseMusicVisSettingsFragment extends PreferenceFragmentCompat {
    private static final int REQ_AUDIO = 1001;

    /* JADX INFO: Access modifiers changed from: protected */
    /* renamed from: createScene, reason: merged with bridge method [inline-methods] */
    public abstract GLESScene m261xf36090e9(int i, int i2);

    protected abstract Class<?> getWallpaperClass();

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_musicvis, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment$$ExternalSyntheticLambda2
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return BaseMusicVisSettingsFragment.this.m261xf36090e9(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return BaseMusicVisSettingsFragment.this.m262xe6f0152a(preference);
                }
            });
        }
        ensureAudioPermission();
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-BaseMusicVisSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m262xe6f0152a(Preference preference) {
        if (!ensureAudioPermission()) {
            return true;
        }
        launchLivePreview(getWallpaperClass());
        return true;
    }

    private boolean ensureAudioPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.RECORD_AUDIO") == 0) {
            return true;
        }
        requestPermissions(new String[]{"android.permission.RECORD_AUDIO"}, 1001);
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == 1001) {
            if (iArr.length > 0 && iArr[0] == 0) {
                Toast.makeText(requireContext(), R.string.musicvis_permission_granted, 0).show();
            } else {
                Toast.makeText(requireContext(), R.string.musicvis_permission_denied, 0).show();
            }
        }
    }

    private void launchLivePreview(Class<?> cls) {
        if (isMIUI() && !hasShownMIUIPermissionDialog()) {
            showMIUIPermissionDialog(cls);
            return;
        }
        try {
            Intent intent = new Intent();
            ComponentName componentName = new ComponentName(requireContext(), cls);
            intent.setAction("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", componentName);
            startActivity(intent);
        } catch (ActivityNotFoundException unused) {
            Toast.makeText(requireContext(), R.string.wallpaper_preview_not_supported, 0).show();
        }
    }

    private boolean isMIUI() {
        return (getSystemProperty("ro.miui.ui.version.name", "").isEmpty() && getSystemProperty("ro.miui.ui.version.code", "").isEmpty()) ? false : true;
    }

    private String getSystemProperty(String str, String str2) {
        try {
            return (String) Class.forName("android.os.SystemProperties").getMethod("get", String.class, String.class).invoke(null, str, str2);
        } catch (Exception unused) {
            return str2;
        }
    }

    private boolean hasShownMIUIPermissionDialog() {
        return requireContext().getSharedPreferences("wallpaper_prefs", 0).getBoolean("miui_permission_dialog_shown", false);
    }

    private void setMIUIPermissionDialogShown() {
        requireContext().getSharedPreferences("wallpaper_prefs", 0).edit().putBoolean("miui_permission_dialog_shown", true).apply();
    }

    private void showMIUIPermissionDialog(final Class<?> cls) {
        new AlertDialog.Builder(requireContext()).setTitle(R.string.miui_permission_title).setMessage(R.string.miui_permission_message).setPositiveButton(R.string.miui_permission_go_settings, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BaseMusicVisSettingsFragment.this.m263x71d0978c(dialogInterface, i);
            }
        }).setNeutralButton(R.string.miui_permission_continue, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.BaseMusicVisSettingsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                BaseMusicVisSettingsFragment.this.m264x65601bcd(cls, dialogInterface, i);
            }
        }).setNegativeButton(android.R.string.cancel, (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$2$com-reandroid-wallpaper-settings-BaseMusicVisSettingsFragment, reason: not valid java name */
    /* synthetic */ void m263x71d0978c(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), R.string.miui_permission_open_failed, 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$3$com-reandroid-wallpaper-settings-BaseMusicVisSettingsFragment, reason: not valid java name */
    /* synthetic */ void m264x65601bcd(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }
}
