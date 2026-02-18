package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;
import androidx.core.content.ContextCompat;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESPreviewView;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.walkaround.WalkAroundGL;
import com.reandroid.wallpaper.walkaround.WalkAroundWallpaper;

/* loaded from: classes.dex */
public class WalkAroundSettingsFragment extends PreferenceFragmentCompat {
    private static final int REQ_CAMERA = 2001;

    @Override // androidx.preference.PreferenceFragmentCompat
    public void onCreatePreferences(Bundle bundle, String str) {
        setPreferencesFromResource(R.xml.prefs_walkaround, str);
        PreviewPreference previewPreference = (PreviewPreference) findPreference("pref_preview");
        if (previewPreference != null) {
            previewPreference.setSceneFactory(new GLESPreviewView.SceneFactory() { // from class: com.reandroid.wallpaper.settings.WalkAroundSettingsFragment$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.gles.GLESPreviewView.SceneFactory
                public final GLESScene create(int i, int i2) {
                    return WalkAroundSettingsFragment.this.m341x2dd4a2b3(i, i2);
                }
            });
        }
        Preference findPreference = findPreference("pref_open_wallpaper_picker");
        if (findPreference != null) {
            findPreference.setOnPreferenceClickListener(new Preference.OnPreferenceClickListener() { // from class: com.reandroid.wallpaper.settings.WalkAroundSettingsFragment$$ExternalSyntheticLambda1
                @Override // androidx.preference.Preference.OnPreferenceClickListener
                public final boolean onPreferenceClick(Preference preference) {
                    return WalkAroundSettingsFragment.this.m342xe84a4334(preference);
                }
            });
        }
        ensureCameraPermission();
    }

    /* renamed from: lambda$onCreatePreferences$0$com-reandroid-wallpaper-settings-WalkAroundSettingsFragment, reason: not valid java name */
    /* synthetic */ GLESScene m341x2dd4a2b3(int i, int i2) {
        return new WalkAroundGL(i, i2, requireContext());
    }

    /* renamed from: lambda$onCreatePreferences$1$com-reandroid-wallpaper-settings-WalkAroundSettingsFragment, reason: not valid java name */
    /* synthetic */ boolean m342xe84a4334(Preference preference) {
        if (!ensureCameraPermission()) {
            return true;
        }
        launchLivePreview(WalkAroundWallpaper.class);
        return true;
    }

    private boolean ensureCameraPermission() {
        if (ContextCompat.checkSelfPermission(requireContext(), "android.permission.CAMERA") == 0) {
            return true;
        }
        requestPermissions(new String[]{"android.permission.CAMERA"}, REQ_CAMERA);
        return false;
    }

    @Override // androidx.fragment.app.Fragment
    public void onRequestPermissionsResult(int i, String[] strArr, int[] iArr) {
        super.onRequestPermissionsResult(i, strArr, iArr);
        if (i == REQ_CAMERA) {
            if (iArr.length > 0 && iArr[0] == 0) {
                Toast.makeText(requireContext(), R.string.walkaround_permission_granted, 0).show();
            } else {
                Toast.makeText(requireContext(), R.string.walkaround_permission_denied, 0).show();
            }
        }
    }

    private void launchLivePreview(Class<?> cls) {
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
}
