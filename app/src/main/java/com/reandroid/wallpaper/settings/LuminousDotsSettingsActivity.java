package com.reandroid.wallpaper.settings;

import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.luminousdots.LuminousDotsWallpaper;

/**
 * 发光点动态壁纸设置Activity
 */
public class LuminousDotsSettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);
        
        if (savedInstanceState == null) {
            getSupportFragmentManager()
                    .beginTransaction()
                    .replace(R.id.settings_container, new LuminousDotsSettingsFragment())
                    .commit();
        }
        
        // 设置ActionBar
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.wallpaper_luminousdots);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
    }
    
    @Override
    public boolean onSupportNavigateUp() {
        onBackPressed();
        return true;
    }
}