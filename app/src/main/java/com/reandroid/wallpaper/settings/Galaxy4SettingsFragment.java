package com.reandroid.wallpaper.settings;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.galaxy4.Galaxy4GL;
import com.reandroid.wallpaper.galaxy4.Galaxy4Wallpaper;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class Galaxy4SettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private PreviewPreference previewPreference;

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_galaxy4, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        this.previewPreference = previewPreference;
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.Galaxy4SettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return Galaxy4SettingsFragment.this.m297x5609e50d(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.Galaxy4SettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return Galaxy4SettingsFragment.this.m298xe2f6fc2c(preference);
                }
            });
        }
        SeekBarPreference seekBarPreference = (SeekBarPreference) findPreference("galaxy4_bg_star_count");
        if (seekBarPreference != null) {
            seekBarPreference.setOnPreferenceChangeListener(this);
        }
        SeekBarPreference seekBarPreference2 = (SeekBarPreference) findPreference("galaxy4_space_cloud_count");
        if (seekBarPreference2 != null) {
            seekBarPreference2.setOnPreferenceChangeListener(this);
        }
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-Galaxy4SettingsFragment, reason: not valid java name */
    /* synthetic */ GLESScene m297x5609e50d(int i, int i2) {
        return new Galaxy4GL(i, i2, requireContext());
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-Galaxy4SettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m298xe2f6fc2c(Preference preference) {
        launchLivePreview(Galaxy4Wallpaper.class);
        return true;
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object obj) {
        PreviewPreference previewPreference = this.previewPreference;
        if (previewPreference == null || !(previewPreference.getScene() instanceof Galaxy4GL)) {
            return false;
        }
        Galaxy4GL galaxy4GL = (Galaxy4GL) this.previewPreference.getScene();
        if ("galaxy4_bg_star_count".equals(preference.getKey())) {
            galaxy4GL.setBgStarCount(((Integer) obj).intValue());
            return true;
        }
        if (!"galaxy4_space_cloud_count".equals(preference.getKey())) {
            return false;
        }
        galaxy4GL.setSpaceCloudCount(((Integer) obj).intValue());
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
        new AlertDialog.Builder(requireContext()).setTitle("需要授予权限").setMessage("小米系统需要手动授予\"动态壁纸服务\"权限，否则无法正常打开壁纸预览。\n\n点击确定后，请在权限管理页面找到\"动态壁纸服务\"并开启。").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.Galaxy4SettingsFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Galaxy4SettingsFragment.this.m299x1ec3048a(dialogInterface, i);
            }
        }).setNeutralButton("继续", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.Galaxy4SettingsFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                Galaxy4SettingsFragment.this.m300xabb01ba9(cls, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$2$com-reandroid-wallpaper-settings-Galaxy4SettingsFragment, reason: not valid java name */
    /* synthetic */ void m299x1ec3048a(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "无法打开设置页面", 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$3$com-reandroid-wallpaper-settings-Galaxy4SettingsFragment, reason: not valid java name */
    /* synthetic */ void m300xabb01ba9(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }
}
