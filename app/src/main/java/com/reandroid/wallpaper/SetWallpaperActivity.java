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
import com.reandroid.wallpaper.wildworld.WildWorldWallpaper;

/* loaded from: classes.dex */
public class SetWallpaperActivity extends Activity {
    private static final String TAG = "SetWallpaperActivity";

    /* JADX WARN: Can't fix incorrect switch cases order, some code will duplicate */
    @Override // android.app.Activity
    protected void onCreate(Bundle savedInstanceState) {
        char c;
        Class<?> wallpaperClass;
        super.onCreate(savedInstanceState);
        System.out.println("===== SetWallpaperActivity.onCreate() called =====");
        Log.d(TAG, "===== SetWallpaperActivity.onCreate() called =====");
        String wallpaper = getIntent().getStringExtra("wallpaper");
        if (wallpaper == null) {
            wallpaper = "fall";
        }
        System.out.println("Setting wallpaper: " + wallpaper);
        Log.d(TAG, "Setting wallpaper: " + wallpaper);
        String lowerCase = wallpaper.toLowerCase();
        switch (lowerCase.hashCode()) {
            case -1984841208:
                if (lowerCase.equals("wildworld")) {
                    c = 3;
                    break;
                }
                c = 65535;
                break;
            case -1253268720:
                if (lowerCase.equals("galaxy")) {
                    c = 1;
                    break;
                }
                c = 65535;
                break;
            case -264202484:
                if (lowerCase.equals("fireworks")) {
                    c = 4;
                    break;
                }
                c = 65535;
                break;
            case 98615734:
                if (lowerCase.equals("grass")) {
                    c = 0;
                    break;
                }
                c = 65535;
                break;
            case 104715263:
                if (lowerCase.equals("nexus")) {
                    c = 2;
                    break;
                }
                c = 65535;
                break;
            default:
                c = 65535;
                break;
        }
        switch (c) {
            case 0:
                wallpaperClass = GrassWallpaper.class;
                break;
            case 1:
                wallpaperClass = GalaxyWallpaper.class;
                break;
            case 2:
                wallpaperClass = NexusWallpaper.class;
                break;
            case 3:
                wallpaperClass = WildWorldWallpaper.class;
                break;
            case 4:
                wallpaperClass = FireworksWallpaper.class;
                break;
            default:
                wallpaperClass = FallWallpaper.class;
                break;
        }
        try {
            System.out.println("Attempting to set wallpaper component: " + wallpaperClass.getName());
            Log.d(TAG, "Attempting to set wallpaper component: " + wallpaperClass.getName());
            ComponentName component = new ComponentName(this, wallpaperClass);
            System.out.println("Component created: " + component);
            Log.d(TAG, "Component created: " + component);
            Intent intent = new Intent("android.service.wallpaper.CHANGE_LIVE_WALLPAPER");
            intent.putExtra("android.service.wallpaper.extra.LIVE_WALLPAPER_COMPONENT", component);
            System.out.println("Sending CHANGE_LIVE_WALLPAPER intent");
            Log.d(TAG, "Sending CHANGE_LIVE_WALLPAPER intent");
            startActivity(intent);
            System.out.println("Wallpaper setting completed successfully");
            Log.d(TAG, "Wallpaper setting completed successfully");
        } catch (Exception e) {
            System.out.println("ERROR setting wallpaper: " + e.getMessage());
            Log.e(TAG, "ERROR setting wallpaper: " + e.getMessage(), e);
            e.printStackTrace();
        }
        System.out.println("SetWallpaperActivity.onCreate() finished, calling finish()");
        Log.d(TAG, "SetWallpaperActivity.onCreate() finished, calling finish()");
        finish();
    }
}
