package com.android.wallpaper;

import android.service.wallpaper.WallpaperService;
import android.view.SurfaceHolder;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.Handler;

public class SimpleLiveWallpaperService extends WallpaperService {
    @Override
    public Engine onCreateEngine() {
        return new SimpleEngine();
    }

    private class SimpleEngine extends Engine {
        private final Paint paint = new Paint();
        private final Handler handler = new Handler();
        private float x = 0;
        private final Runnable drawRunner = new Runnable() {
            @Override
            public void run() {
                drawFrame();
            }
        };

        SimpleEngine() {
            paint.setColor(0xffff6600);
        }

        @Override
        public void onVisibilityChanged(boolean visible) {
            if (visible) {
                handler.post(drawRunner);
            } else {
                handler.removeCallbacks(drawRunner);
            }
        }

        void drawFrame() {
            SurfaceHolder holder = getSurfaceHolder();
            Canvas c = null;
            try {
                c = holder.lockCanvas();
                if (c != null) {
                    c.drawColor(0xff000000);
                    float cx = (x % (c.getWidth() + 200)) - 100;
                    c.drawCircle(cx, c.getHeight() / 2f, 80, paint);
                    x += 6;
                }
            } finally {
                if (c != null) holder.unlockCanvasAndPost(c);
            }
            handler.removeCallbacks(drawRunner);
            handler.postDelayed(drawRunner, 33);
        }
    }
}
