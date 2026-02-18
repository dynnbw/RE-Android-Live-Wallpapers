package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.fireworks.FireworksGL;
import com.reandroid.wallpaper.fireworks.FireworksWallpaper;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;

/* loaded from: classes.dex */
public class FireworksSettingsFragment extends PreferenceFragmentCompat {
    private ActivityResultLauncher<Intent> imagePickerLauncher;

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda8
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                FireworksSettingsFragment.this.m283x42e035bc((ActivityResult) obj);
            }
        });
    }

    /* renamed from: lambda$onCreate$1$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ void m283x42e035bc(ActivityResult activityResult) {
        Uri data;
        if (activityResult.getResultCode() != -1 || activityResult.getData() == null || (data = activityResult.getData().getData()) == null) {
            return;
        }
        requireContext().getSharedPreferences("wallpaper_prefs", 0).edit().putString("fireworks_custom_background_uri", data.toString()).apply();
        try {
            requireContext().getContentResolver().takePersistableUriPermission(data, 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Toast.makeText(requireContext(), "自定义背景已设置，请重新设置壁纸以应用更改", 1).show();
        updateCustomBackgroundSummary();
        new AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_WallpaperSettings_AppCompatDialog).setTitle("背景已更换").setMessage("新背景已保存。是否立即重新设置壁纸以应用更改？").setPositiveButton("立即设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FireworksSettingsFragment.this.m282x3cdc6a5d(dialogInterface, i);
            }
        }).setNegativeButton("稍后", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$onCreate$0$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ void m282x3cdc6a5d(DialogInterface dialogInterface, int i) {
        launchLivePreview(FireworksWallpaper.class);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_fireworks, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda3
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return FireworksSettingsFragment.lambda$onCreatePreferences$2(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda4
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FireworksSettingsFragment.this.m284x36fb9992(preference);
                }
            });
        }
        Preference findPreference2 = findPreference("pref_custom_background");
        if (findPreference2 != null) {
            findPreference2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda5
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FireworksSettingsFragment.this.m285x3cff64f1(preference);
                }
            });
        }
        Preference findPreference3 = findPreference("pref_reset_background");
        if (findPreference3 != null) {
            findPreference3.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda6
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return FireworksSettingsFragment.this.m287x4906fbaf(preference);
                }
            });
        }
        updateCustomBackgroundSummary();
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$2(int i, int i2) {
        return new FireworksGL(i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$3$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m284x36fb9992(Preference preference) {
        launchLivePreview(FireworksWallpaper.class);
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$4$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m285x3cff64f1(Preference preference) {
        openImagePicker();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$6$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m287x4906fbaf(Preference preference) {
        requireContext().getSharedPreferences("wallpaper_prefs", 0).edit().remove("fireworks_custom_background_uri").apply();
        Toast.makeText(requireContext(), "已恢复默认背景", 0).show();
        updateCustomBackgroundSummary();
        new AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_WallpaperSettings_AppCompatDialog).setTitle("背景已重置").setMessage("已恢复为默认背景。是否立即重新设置壁纸以应用更改？").setPositiveButton("立即设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda2
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FireworksSettingsFragment.this.m286x43033050(dialogInterface, i);
            }
        }).setNegativeButton("稍后", (DialogInterface.OnClickListener) null).show();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$5$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ void m286x43033050(DialogInterface dialogInterface, int i) {
        launchLivePreview(FireworksWallpaper.class);
    }

    private void openImagePicker() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        this.imagePickerLauncher.launch(intent);
    }

    private void updateCustomBackgroundSummary() {
        Preference findPreference = findPreference("pref_custom_background");
        if (findPreference != null) {
            if (requireContext().getSharedPreferences("wallpaper_prefs", 0).getString("fireworks_custom_background_uri", null) != null) {
                findPreference.setSummary("已设置自定义背景");
            } else {
                findPreference.setSummary("点击选择自定义背景图片");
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
        new AlertDialog.Builder(requireContext(), R.style.ThemeOverlay_WallpaperSettings_AppCompatDialog).setTitle("需要授予权限").setMessage("小米系统需要手动授予\"动态壁纸服务\"权限，否则无法正常打开壁纸预览。\n\n点击确定后，请在权限管理页面找到\"动态壁纸服务\"并开启。").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda0
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FireworksSettingsFragment.this.m288xc1f2648d(dialogInterface, i);
            }
        }).setNeutralButton("继续", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.FireworksSettingsFragment$$ExternalSyntheticLambda1
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                FireworksSettingsFragment.this.m289xc7f62fec(cls, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$7$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ void m288xc1f2648d(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "无法打开设置页面", 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$8$com-reandroid-wallpaper-settings-FireworksSettingsFragment, reason: not valid java name */
    /* synthetic */ void m289xc7f62fec(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }
}
