package com.reandroid.wallpaper.settings;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;
import androidx.preference.SwitchPreferenceCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.phasebeam.PhaseBeamGL;
import com.reandroid.wallpaper.phasebeam.PhaseBeamWallpaper;

/* loaded from: classes.dex */
public class PhaseBeamSettingsFragment extends PreferenceFragmentCompat implements Preference.OnPreferenceChangeListener {
    private static final int SEEKBAR_MAX = 1000;
    private SeekBarPreference mBrightness;
    private SwitchPreferenceCompat mEnableRecolor;
    private SeekBarPreference mHue;
    private PreviewPreference mPreview;
    private SeekBarPreference mSaturation;

    private float progressToFloat(int i, float f, float f2) {
        return f + (((f2 - f) * i) / 1000.0f);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_phasebeam, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        this.mPreview = previewPreference;
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.PhaseBeamSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return PhaseBeamSettingsFragment.this.m332x234dc033(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.PhaseBeamSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return PhaseBeamSettingsFragment.this.m333x29518b92(preference);
                }
            });
        }
        this.mEnableRecolor = (SwitchPreferenceCompat) findPreference("phasebeam_recolor_enabled");
        this.mHue = (SeekBarPreference) findPreference("phasebeam_hue");
        this.mSaturation = (SeekBarPreference) findPreference("phasebeam_saturation");
        this.mBrightness = (SeekBarPreference) findPreference("phasebeam_brightness");
        SwitchPreferenceCompat switchPreferenceCompat = this.mEnableRecolor;
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setOnPreferenceChangeListener(this);
        }
        SeekBarPreference seekBarPreference = this.mHue;
        if (seekBarPreference != null) {
            seekBarPreference.setOnPreferenceChangeListener(this);
        }
        SeekBarPreference seekBarPreference2 = this.mSaturation;
        if (seekBarPreference2 != null) {
            seekBarPreference2.setOnPreferenceChangeListener(this);
        }
        SeekBarPreference seekBarPreference3 = this.mBrightness;
        if (seekBarPreference3 != null) {
            seekBarPreference3.setOnPreferenceChangeListener(this);
        }
        syncFromPrefs();
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-PhaseBeamSettingsFragment, reason: not valid java name */
    /* synthetic */ GLESScene m332x234dc033(int i, int i2) {
        return new PhaseBeamGL(i, i2, requireContext());
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-PhaseBeamSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m333x29518b92(Preference preference) {
        launchLivePreview(PhaseBeamWallpaper.class);
        return true;
    }

    private void syncFromPrefs() {
        Context requireContext = requireContext();
        Context applicationContext = requireContext.getApplicationContext();
        if (applicationContext != null) {
            requireContext = applicationContext;
        }
        boolean z = requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).getBoolean(PhaseBeamGL.KEY_ENABLED, getResources().getBoolean(R.bool.recolor_enabled));
        float f = requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).getFloat(PhaseBeamGL.KEY_HUE, Float.parseFloat(getString(R.string.hue)));
        float f2 = requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).getFloat(PhaseBeamGL.KEY_SATURATION, Float.parseFloat(getString(R.string.saturation)));
        float f3 = requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).getFloat(PhaseBeamGL.KEY_BRIGHTNESS, Float.parseFloat(getString(R.string.brightness)));
        SwitchPreferenceCompat switchPreferenceCompat = this.mEnableRecolor;
        if (switchPreferenceCompat != null) {
            switchPreferenceCompat.setChecked(z);
        }
        SeekBarPreference seekBarPreference = this.mHue;
        if (seekBarPreference != null) {
            seekBarPreference.setValue(floatToProgress(f, 0.0f, 1.0f));
        }
        SeekBarPreference seekBarPreference2 = this.mSaturation;
        if (seekBarPreference2 != null) {
            seekBarPreference2.setValue(floatToProgress(f2, 0.0f, 1.0f));
        }
        SeekBarPreference seekBarPreference3 = this.mBrightness;
        if (seekBarPreference3 != null) {
            seekBarPreference3.setValue(floatToProgress(f3, 0.5f, 1.5f));
        }
        updatePreview();
    }

    @Override // androidx.preference.Preference.OnPreferenceChangeListener
    public boolean onPreferenceChange(Preference preference, Object obj) {
        Context requireContext = requireContext();
        Context applicationContext = requireContext.getApplicationContext();
        if (applicationContext != null) {
            requireContext = applicationContext;
        }
        String key = preference.getKey();
        if ("phasebeam_recolor_enabled".equals(key)) {
            requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).edit().putBoolean(PhaseBeamGL.KEY_ENABLED, ((Boolean) obj).booleanValue()).apply();
            updatePreview();
            return true;
        }
        if ("phasebeam_hue".equals(key)) {
            requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).edit().putFloat(PhaseBeamGL.KEY_HUE, progressToFloat(((Integer) obj).intValue(), 0.0f, 1.0f)).apply();
            updatePreview();
            return true;
        }
        if ("phasebeam_saturation".equals(key)) {
            requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).edit().putFloat(PhaseBeamGL.KEY_SATURATION, progressToFloat(((Integer) obj).intValue(), 0.0f, 1.0f)).apply();
            updatePreview();
            return true;
        }
        if (!"phasebeam_brightness".equals(key)) {
            return false;
        }
        requireContext.getSharedPreferences(PhaseBeamGL.PREFS_NAME, 0).edit().putFloat(PhaseBeamGL.KEY_BRIGHTNESS, progressToFloat(((Integer) obj).intValue(), 0.5f, 1.5f)).apply();
        updatePreview();
        return true;
    }

    private void updatePreview() {
        PreviewPreference previewPreference = this.mPreview;
        if (previewPreference == null || !(previewPreference.getScene() instanceof PhaseBeamGL)) {
            return;
        }
        ((PhaseBeamGL) this.mPreview.getScene()).reloadPreferences();
    }

    private int floatToProgress(float f, float f2, float f3) {
        return Math.round(((Math.max(f2, Math.min(f3, f)) - f2) * 1000.0f) / (f3 - f2));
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
        new AlertDialog.Builder(requireContext()).setTitle("需要授予权限").setMessage("小米系统需要手动授予\"动态壁纸服务\"权限，否则无法正常打开壁纸预览。\n\n点击确定后，请在权限管理页面找到\"动态壁纸服务\"并开启。").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.PhaseBeamSettingsFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                PhaseBeamSettingsFragment.this.m334xa23cf470(dialogInterface, i);
            }
        }).setNeutralButton("继续", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.PhaseBeamSettingsFragment$$ExternalSyntheticLambda3
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                PhaseBeamSettingsFragment.this.m335xa840bfcf(cls, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$2$com-reandroid-wallpaper-settings-PhaseBeamSettingsFragment, reason: not valid java name */
    /* synthetic */ void m334xa23cf470(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "无法打开设置页面", 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$3$com-reandroid-wallpaper-settings-PhaseBeamSettingsFragment, reason: not valid java name */
    /* synthetic */ void m335xa840bfcf(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }
}
