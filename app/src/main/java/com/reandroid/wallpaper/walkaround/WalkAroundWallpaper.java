package com.reandroid.wallpaper.walkaround;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;

/* loaded from: classes.dex */
public class WalkAroundWallpaper extends WallpaperService {
    private static final String LOG_TAG = "WalkAround";

    @Override // android.service.wallpaper.WallpaperService
    public WallpaperService.Engine onCreateEngine() {
        return new WalkAroundEngine();
    }

    private class WalkAroundEngine extends WallpaperService.Engine {
        private WalkAroundEngine() {
            super();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onDestroy() {
            super.onDestroy();
        }
    }
}
