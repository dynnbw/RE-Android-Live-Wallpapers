package com.reandroid.wallpaper;

import android.app.Activity;
import android.content.ComponentName;
import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import com.reandroid.wallpaper.fall.FallWallpaper;
import com.reandroid.wallpaper.fireworks.FireworksWallpaper;
import com.reandroid.wallpaper.galaxy.GalaxyWallpaper;
import com.reandroid.wallpaper.grass.GrassWallpaper;
import com.reandroid.wallpaper.nexus.NexusWallpaper;
import com.reandroid.wallpaper.polarclock.PolarClockWallpaper;
import com.reandroid.wallpaper.wildworld.WildWorldWallpaper;

/* loaded from: classes.dex */
public class SetWallpaperActivity extends Activity {
    private static final String TAG = "SetWallpaperActivity";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        Class cls;
        super.onCreate(bundle);
        logD("onCreate开始");
        String stringExtra = getIntent().getStringExtra("wallpaper");
        if (stringExtra == null) {
            stringExtra = "fall";
        }
        logD("设置壁纸类型: " + stringExtra);
        String lowerCase = stringExtra.toLowerCase();
        lowerCase.hashCode();
        switch (lowerCase) {
            case "wildworld":
                cls = WildWorldWallpaper.class;
                break;
            case "galaxy":
                cls = GalaxyWallpaper.class;
                break;
            case "fireworks":
                cls = FireworksWallpaper.class;
                break;
            case "clock":
                cls = PolarClockWallpaper.class;
                break;
            case "grass":
                cls = GrassWallpaper.class;
                break;
            case "nexus":
                cls = NexusWallpaper.class;
                break;
            default:
                cls = FallWallpaper.class;
                break;
        }
        try {
            logD("准备设置壁纸: " + cls.getName());
            ComponentName componentName = new ComponentName(this, (Class<?>) cls);
            logD("组件: " + componentName);
            Intent intent = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", componentName);
            logD("发送CHANGE_LIVE_WALLPAPER");
            startActivity(intent);
            logD("壁纸设置完成");
        } catch (Exception e) {
            Log.e(TAG, "ERROR setting wallpaper: " + e.getMessage(), e);
        }
        logD("onCreate结束");
        finish();
    }

    private static void logD(String str) {
        if (DEBUG) {
            Log.d(TAG, str);
        }
    }
}
