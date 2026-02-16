package com.reandroid.wallpaper.luminousdots;

import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.reandroid.wallpaper.R;

public class LuminousDotsSettingsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getSupportFragmentManager().beginTransaction()
                .replace(android.R.id.content, new LuminousDotsSettingsFragment())
                .commit();
    }
}
