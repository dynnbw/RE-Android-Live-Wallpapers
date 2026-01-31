package com.reandroid.wallpaper.settings;

import android.content.ActivityNotFoundException;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.preference.ListPreference;
import androidx.preference.Preference;
import androidx.preference.PreferenceFragmentCompat;
import androidx.preference.SeekBarPreference;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.luminousdots.LuminousDotsGL;
import com.reandroid.wallpaper.luminousdots.LuminousDotsWallpaper;

public class LuminousDotsSettingsFragment extends PreferenceFragmentCompat {
    private static final String KEY_LUMINOUSDOTS_SHAPE = "luminousdots_shape";
    private static final String KEY_LUMINOUSDOTS_COLOR = "luminousdots_color";
    private static final String KEY_LUMINOUSDOTS_SCALE = "luminousdots_scale";
    private static final String KEY_LUMINOUSDOTS_SPEED = "luminousdots_speed";
    private static final String KEY_LUMINOUSDOTS_PATTERN = "luminousdots_pattern";
    private static final String KEY_LUMINOUSDOTS_ACTIVE_DOTS = "luminousdots_active_dots";

    @Override
    public void onCreatePreferences(@Nullable Bundle savedInstanceState, @Nullable String rootKey) {
        setPreferencesFromResource(R.xml.prefs_luminousdots, rootKey);

        PreviewPreference preview = findPreference("pref_preview");
        if (preview != null) {
            preview.setSceneFactory((width, height) -> new LuminousDotsGL(width, height));
        }

        Preference openPicker = findPreference("pref_open_wallpaper_picker");
        if (openPicker != null) {
            openPicker.setOnPreferenceClickListener(pref -> {
                launchLivePreview();
                return true;
            });
        }

        // 初始化偏好设置
        initPreferences();
    }

    private void initPreferences() {
        // 设置形状偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_SHAPE);
        
        // 设置颜色偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_COLOR);
        
        // 设置缩放偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_SCALE);
        
        // 设置速度偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_SPEED);
        
        // 设置模式偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_PATTERN);
        
        // 设置活跃点数偏好摘要
        updatePreferenceSummary(KEY_LUMINOUSDOTS_ACTIVE_DOTS);
    }

    private void updatePreferenceSummary(String key) {
        Preference preference = findPreference(key);
        if (preference == null) return;

        if (preference instanceof ListPreference) {
            ListPreference listPreference = (ListPreference) preference;
            int index = listPreference.findIndexOfValue(listPreference.getValue());
            CharSequence summary = index >= 0 ? listPreference.getEntries()[index] : null;
            preference.setSummary(summary);
        } else if (preference instanceof SeekBarPreference) {
            SeekBarPreference seekBarPreference = (SeekBarPreference) preference;
            int progress = seekBarPreference.getValue();
            
            // 根据不同的偏好设置显示不同的摘要
            String summary = String.valueOf(progress);
            switch (key) {
                case KEY_LUMINOUSDOTS_SCALE:
                    // 将进度值转换为实际比例 (例如，进度50-150对应比例0.5-1.5)
                    float scale = 0.5f + (progress - 50) * 0.01f;
                    summary = progress + " (" + String.format("%.2f", scale) + ")";
                    break;
                case KEY_LUMINOUSDOTS_SPEED:
                    // 将进度值转换为实际速度
                    float speed = 0.5f + (progress - 50) * 0.01f;
                    summary = progress + " (" + String.format("%.2f", speed) + ")";
                    break;
                case KEY_LUMINOUSDOTS_ACTIVE_DOTS:
                    summary = progress + " dots";
                    break;
            }
            
            preference.setSummary(summary);
        }
    }

    private void launchLivePreview() {
        try {
            ComponentName componentName = new ComponentName(requireContext(), LuminousDotsWallpaper.class);
            Intent intent = new Intent(android.app.WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER);
            intent.putExtra(android.app.WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT, componentName);
            startActivity(intent);
        } catch (ActivityNotFoundException e) {
            Toast.makeText(requireContext(), R.string.no_live_wallpaper_support, Toast.LENGTH_SHORT).show();
        }
    }
}