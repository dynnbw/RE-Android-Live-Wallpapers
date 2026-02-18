package com.reandroid.wallpaper.settings;

import android.app.AlertDialog;
import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.Toast;
import androidx.activity.result.ActivityResult;
import androidx.activity.result.ActivityResultCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.PreferenceManager;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.nexus.NexusGL;
import com.reandroid.wallpaper.nexus.NexusWallpaper;

/* loaded from: classes.dex */
public class NexusSettingsFragment extends PreferenceFragmentCompat {
    private ActivityResultLauncher<Intent> imagePickerLauncher;
    private PreviewPreference previewPreference;

    @Override // androidx.preference.PreferenceFragmentCompat, androidx.fragment.app.Fragment
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        this.imagePickerLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), new ActivityResultCallback() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda6
            @Override // androidx.activity.result.ActivityResultCallback
            public final void onActivityResult(Object obj) {
                NexusSettingsFragment.this.m318x97ce332f((ActivityResult) obj);
            }
        });
    }

    /* renamed from: lambda$onCreate$1$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ void m318x97ce332f(ActivityResult activityResult) {
        Uri data;
        if (activityResult.getResultCode() != -1 || activityResult.getData() == null || (data = activityResult.getData().getData()) == null) {
            return;
        }
        requireContext().getSharedPreferences("wallpaper_prefs", 0).edit().putString("nexus_custom_background_uri", data.toString()).apply();
        try {
            requireContext().getContentResolver().takePersistableUriPermission(data, 1);
        } catch (Exception e) {
            e.printStackTrace();
        }
        Toast.makeText(requireContext(), getString(R.string.nexus_custom_background_set_toast), 1).show();
        updateCustomBackgroundSummary();
        new AlertDialog.Builder(requireContext()).setTitle(R.string.nexus_background_changed_title).setMessage(R.string.nexus_background_changed_message).setPositiveButton(R.string.action_apply_now, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda4
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                NexusSettingsFragment.this.m317x9697e050(dialogInterface, i);
            }
        }).setNegativeButton(R.string.action_later, (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$onCreate$0$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ void m317x9697e050(DialogInterface dialogInterface, int i) {
        launchLivePreview(NexusWallpaper.class);
    }

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        migrateOldPreferences();
        setPreferencesFromResource(R.xml.prefs_nexus, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        this.previewPreference = previewPreference;
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return NexusSettingsFragment.lambda$onCreatePreferences$2(i, i2);
                }
            });
        }
        ListPreference listPreference = (ListPreference) findPreference("nexus_background_preset");
        if (listPreference != null) {
            listPreference.setSummaryProvider(ListPreference.SimpleSummaryProvider.getInstance());
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NexusSettingsFragment.this.m319xcbb0f205(preference);
                }
            });
        }
        Preference findPreference2 = findPreference("pref_nexus_custom_background");
        if (findPreference2 != null) {
            findPreference2.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda2
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NexusSettingsFragment.this.m320xcce744e4(preference);
                }
            });
        }
        Preference findPreference3 = findPreference("pref_nexus_reset_background");
        if (findPreference3 != null) {
            findPreference3.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda3
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return NexusSettingsFragment.this.m322xcf53eaa2(preference);
                }
            });
        }
        updateCustomBackgroundSummary();
    }

    static /* synthetic */ GLESScene lambda$onCreatePreferences$2(int i, int i2) {
        return new NexusGL(i, i2);
    }

    /* renamed from: lambda$onCreatePreferences$3$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m319xcbb0f205(Preference preference) {
        launchLivePreview(NexusWallpaper.class);
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$4$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m320xcce744e4(Preference preference) {
        openImagePicker();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$6$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m322xcf53eaa2(Preference preference) {
        requireContext().getSharedPreferences("wallpaper_prefs", 0).edit().remove("nexus_custom_background_uri").apply();
        Toast.makeText(requireContext(), getString(R.string.nexus_background_reset_toast), 0).show();
        updateCustomBackgroundSummary();
        new AlertDialog.Builder(requireContext()).setTitle(R.string.nexus_background_reset_title).setMessage(R.string.nexus_background_reset_message).setPositiveButton(R.string.action_apply_now, new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda5
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                NexusSettingsFragment.this.m321xce1d97c3(dialogInterface, i);
            }
        }).setNegativeButton(R.string.action_later, (DialogInterface.OnClickListener) null).show();
        return true;
    }

    /* renamed from: lambda$onCreatePreferences$5$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ void m321xce1d97c3(DialogInterface dialogInterface, int i) {
        launchLivePreview(NexusWallpaper.class);
    }

    private void openImagePicker() {
        Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
        intent.addCategory("android.intent.category.OPENABLE");
        intent.setType("image/*");
        this.imagePickerLauncher.launch(intent);
    }

    private void updateCustomBackgroundSummary() {
        Preference findPreference = findPreference("pref_nexus_custom_background");
        if (findPreference != null) {
            if (requireContext().getSharedPreferences("wallpaper_prefs", 0).getString("nexus_custom_background_uri", null) != null) {
                findPreference.setSummary(R.string.pref_nexus_custom_background_set_summary);
            } else {
                findPreference.setSummary(R.string.pref_nexus_custom_background_summary);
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
        new AlertDialog.Builder(requireContext()).setTitle("需要授予权限").setMessage("小米系统需要手动授予\"动态壁纸服务\"权限，否则无法正常打开壁纸预览。\n\n点击确定后，请在权限管理页面找到\"动态壁纸服务\"并开启。").setPositiveButton("去设置", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda7
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                NexusSettingsFragment.this.m323x24a27280(dialogInterface, i);
            }
        }).setNeutralButton("继续", new DialogInterface.OnClickListener() { // from class: com.reandroid.wallpaper.settings.NexusSettingsFragment$$ExternalSyntheticLambda8
            @Override // android.content.DialogInterface.OnClickListener
            public final void onClick(DialogInterface dialogInterface, int i) {
                NexusSettingsFragment.this.m324x25d8c55f(cls, dialogInterface, i);
            }
        }).setNegativeButton("取消", (DialogInterface.OnClickListener) null).show();
    }

    /* renamed from: lambda$showMIUIPermissionDialog$7$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ void m323x24a27280(DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        try {
            Intent intent = new Intent("android.settings.APPLICATION_DETAILS_SETTINGS");
            intent.setData(Uri.parse("package:" + requireContext().getPackageName()));
            startActivity(intent);
        } catch (Exception unused) {
            Toast.makeText(requireContext(), "无法打开设置页面", 0).show();
        }
    }

    /* renamed from: lambda$showMIUIPermissionDialog$8$com-reandroid-wallpaper-settings-NexusSettingsFragment, reason: not valid java name */
    /* synthetic */ void m324x25d8c55f(Class cls, DialogInterface dialogInterface, int i) {
        setMIUIPermissionDialogShown();
        launchLivePreview(cls);
    }

    private void migrateOldPreferences() {
        boolean z;
        if (getContext() == null) {
            return;
        }
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(getContext());
        SharedPreferences.Editor edit = defaultSharedPreferences.edit();
        String[] strArr = {"nexus_max_pulses", "nexus_max_extras", "nexus_pulse_size", "nexus_glow_size", "nexus_trail_size"};
        int i = 0;
        boolean z2 = false;
        while (true) {
            z = true;
            if (i >= 5) {
                break;
            }
            String str = strArr[i];
            if (defaultSharedPreferences.contains(str)) {
                try {
                    String string = defaultSharedPreferences.getString(str, null);
                    if (string != null) {
                        edit.putInt(str, Integer.parseInt(string));
                        z2 = true;
                    }
                } catch (ClassCastException unused) {
                }
            }
            i++;
        }
        if (defaultSharedPreferences.contains("nexus_speed")) {
            try {
                String string2 = defaultSharedPreferences.getString("nexus_speed", null);
                if (string2 != null) {
                    edit.putInt("nexus_speed", (int) (Float.parseFloat(string2) * 100.0f));
                    z2 = true;
                }
            } catch (ClassCastException unused2) {
            }
        }
        if (defaultSharedPreferences.contains("nexus_speed_delta_min")) {
            try {
                String string3 = defaultSharedPreferences.getString("nexus_speed_delta_min", null);
                if (string3 != null) {
                    edit.putInt("nexus_speed_delta_min", (int) (Float.parseFloat(string3) * 100.0f));
                    z2 = true;
                }
            } catch (ClassCastException unused3) {
            }
        }
        if (defaultSharedPreferences.contains("nexus_speed_delta_max")) {
            try {
                String string4 = defaultSharedPreferences.getString("nexus_speed_delta_max", null);
                if (string4 != null) {
                    edit.putInt("nexus_speed_delta_max", (int) (Float.parseFloat(string4) * 100.0f));
                } else {
                    z = z2;
                }
                z2 = z;
            } catch (ClassCastException unused4) {
            }
        }
        if (z2) {
            edit.apply();
        }
    }
}
