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
import androidx.preference.SwitchPreferenceCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.grass.GrassGL;
import com.reandroid.wallpaper.grass.GrassWallpaper;

/* loaded from: classes.dex */
public class GrassSettingsFragment extends PreferenceFragmentCompat {
    private static final int REQ_LOCATION = 1001;
    private SwitchPreferenceCompat mAccurateSunPref;
    private SwitchPreferenceCompat mMoonPref;
    private SwitchPreferenceCompat mSunPref;

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_grass, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return GrassSettingsFragment.lambda$onCreatePreferences$0(i, i2);
                }
            });
        }
        this.mAccurateSunPref = (SwitchPreferenceCompat) findPreference(WallpaperSettings.KEY_GRASS_ACCURATE_SUN);
        this.mSunPref = (SwitchPreferenceCompat) findPreference(WallpaperSettings.KEY_GRASS_SUN);
        this.mMoonPref = (SwitchPreferenceCompat) findPreference(WallpaperSettings.KEY_GRASS_MOON);
        SwitchPreferenceCompat switchPreferenceCompat = this.mAccurateSunPref;
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return GrassSettingsFragment.this.m305x30daebfe(preference, obj);
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat2 = this.mSunPref;
        if (switchPreferenceCompat2 != null) {
            switchPreferenceCompat2.setOnPreferenceChangeListener(new Preference.OnPreferenceChangeListener() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceChangeListener
                public final boolean onPreferenceChange(Preference preference, Object obj) {
                    return GrassSettingsFragment.this.m306x32113edd(preference, obj);
                }
            });
        }
        SwitchPreferenceCompat switchPreferenceCompat3 = this.mAccurateSunPref;
        updateSunToggleState(switchPreferenceCompat3 != null && switchPreferenceCompat3.isChecked());
        SwitchPreferenceCompat switchPreferenceCompat4 = this.mAccurateSunPref;
        updateMoonToggleState(switchPreferenceCompat4 != null && switchPreferenceCompat4.isChecked());
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return GrassSettingsFragment.this.m307x334791bc(preference);
                }
            });
        }
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$0(int i, int i2) {
        return new GrassGL(i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m305x30daebfe(Preference preference, Object obj) {
        if (!((obj instanceof Boolean) && ((Boolean) obj).booleanValue())) {
            updateSunToggleState(false);
            updateMoonToggleState(false);
            return true;
        }
        if (getContext() == null) {
            return false;
        }
        boolean z = ContextCompat.checkSelfPermission(requireContext(), "android.permission.ACCESS_FINE_LOCATION") == 0;
        boolean z2 = ContextCompat.checkSelfPermission(requireContext(), "android.permission.ACCESS_COARSE_LOCATION") == 0;
        if (z || z2) {
            updateSunToggleState(true);
            updateMoonToggleState(true);
            return true;
        }
        requestPermissions(new String[]{"android.permission.ACCESS_FINE_LOCATION", "android.permission.ACCESS_COARSE_LOCATION"}, 1001);
        return false;
    }

    /* renamed from: lambda$onCreatePreferences$2$com-reandroid-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m306x32113edd(Preference preference, Object obj) {
        boolean z = (obj instanceof Boolean) && ((Boolean) obj).booleanValue();
        SwitchPreferenceCompat switchPreferenceCompat = this.mAccurateSunPref;
        boolean z2 = switchPreferenceCompat != null && switchPreferenceCompat.isChecked();
        if (!z || z2) {
            return true;
        }
        this.mSunPref.setChecked(false);
        return false;
    }

    /* renamed from: lambda$onCreatePreferences$3$com-reandroid-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m307x334791bc(Preference preference) {
        launchLivePreview(GrassWallpaper.class);
        return true;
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
            Toast.makeText(requireContext(), "不支持壁纸预览", 0).show();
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
        new AlertDialog.Builder(requireContext()).setTitle("需要授予权限").setMessage("小米系统需要手动授予\"动态壁纸服务\"权限，否则无法正常打开壁纸预览。\n\n点击确定后，请在权限管理页面找到\"动态壁纸服务\"并开启。").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GrassSettingsFragment.this.m308x8896199a(dialogInterface, i);
            }
        }).setNeutralButton("继续", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.GrassSettingsFragment$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                GrassSettingsFragment.this.m309x89cc6c79(cls, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$4$com-reandroid-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ void m308x8896199a(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "无法打开设置页面", 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$5$com-reandroid-wallpaper-settings-GrassSettingsFragment, reason: not valid java name */
    /* synthetic */ void m309x89cc6c79(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i != 1001 || this.mAccurateSunPref == null) {
            return;
        }
        boolean z = false;
        if (iArr != null) {
            int length = iArr.length;
            int i2 = 0;
            while (true) {
                if (i2 >= length) {
                    break;
                }
                if (iArr[i2] == 0) {
                    z = true;
                    break;
                }
                i2++;
            }
        }
        this.mAccurateSunPref.setChecked(z);
        updateSunToggleState(z);
        updateMoonToggleState(z);
    }

    private void updateSunToggleState(boolean z) {
        SwitchPreferenceCompat switchPreferenceCompat = this.mSunPref;
        if (switchPreferenceCompat == null) {
            return;
        }
        if (!z) {
            switchPreferenceCompat.setChecked(false);
            this.mSunPref.setEnabled(false);
        } else {
            switchPreferenceCompat.setEnabled(true);
        }
    }

    private void updateMoonToggleState(boolean z) {
        SwitchPreferenceCompat switchPreferenceCompat = this.mMoonPref;
        if (switchPreferenceCompat == null) {
            return;
        }
        if (!z) {
            switchPreferenceCompat.setChecked(false);
            this.mMoonPref.setEnabled(false);
        } else {
            switchPreferenceCompat.setEnabled(true);
        }
    }
}
