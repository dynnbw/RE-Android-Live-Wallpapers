package com.reandroid.wallpaper.gles;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Rect;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.os.Bundle;
import android.os.Process;
import android.os.SystemClock;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import androidx.preference.PreferenceManager;

/* loaded from: classes.dex */
public abstract class GLESWallpaper extends WallpaperService {
    private static Context sAppContext;
    private static final String TAG = "GLESWallpaper";
    private static final boolean DEBUG = Log.isLoggable(TAG, 3);

    protected abstract GLESScene createScene(int i, int i2);

    public static Context getAppContext() {
        return sAppContext;
    }

    @Override // android.service.wallpaper.WallpaperService
    public WallpaperService.Engine onCreateEngine() {
        if (sAppContext == null) {
            sAppContext = getApplicationContext();
        }
        logD("onCreateEngine");
        try {
            GLESEngine gLESEngine = new GLESEngine();
            logD("Engine created");
            return gLESEngine;
        } catch (Exception e) {
            Log.e(TAG, "onCreateEngine失败", e);
            throw e;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public int getTargetFrameRate() {
        try {
            return Math.max(1, Integer.parseInt(PreferenceManager.getDefaultSharedPreferences(this).getString("global_frame_rate", "60")));
        } catch (Exception unused) {
            Log.w(TAG, "Failed to get frame rate setting, using default 60 FPS");
            return 60;
        }
    }

    private class GLESEngine extends WallpaperService.Engine implements Runnable {
        private SurfaceHolder mHolder;
        private int mLastHeight;
        private long mLastResizeTimeMs;
        private int mLastWidth;
        private volatile boolean mRunning;
        private GLESScene mScene;
        private final Object mSceneLock;
        private Thread mThread;
        private boolean mVisible;

        private GLESEngine() {
            super();
            this.mRunning = false;
            this.mVisible = false;
            this.mSceneLock = new Object();
            this.mLastResizeTimeMs = 0L;
            this.mLastWidth = -1;
            this.mLastHeight = -1;
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            setTouchEventsEnabled(true);
            surfaceHolder.setSizeFromLayout();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onDestroy() {
            super.onDestroy();
            stopRenderer();
        }

        private void stopRenderer() {
            this.mRunning = false;
            Thread thread = this.mThread;
            if (thread != null) {
                try {
                    thread.join(2000L);
                } catch (InterruptedException unused) {
                }
                this.mThread = null;
            }
            synchronized (this.mSceneLock) {
                GLESScene gLESScene = this.mScene;
                if (gLESScene != null) {
                    gLESScene.stop();
                }
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onVisibilityChanged(boolean z) {
            super.onVisibilityChanged(z);
            GLESWallpaper.logD("onVisibilityChanged: " + z);
            this.mVisible = z;
            if (z) {
                startRenderer();
            } else {
                stopRenderer();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceCreated(SurfaceHolder surfaceHolder) {
            super.onSurfaceCreated(surfaceHolder);
            this.mHolder = surfaceHolder;
            GLESWallpaper.logD("onSurfaceCreated: holder准备完成");
            Rect surfaceFrame = surfaceHolder.getSurfaceFrame();
            if (surfaceFrame == null || surfaceFrame.width() <= 0 || surfaceFrame.height() <= 0) {
                GLESWallpaper.logD("surface frame不可用，等待onSurfaceChanged");
            } else {
                int width = surfaceFrame.width();
                int height = surfaceFrame.height();
                GLESWallpaper.logD("surface frame: " + width + "x" + height);
                synchronized (this.mSceneLock) {
                    if (this.mScene == null) {
                        this.mScene = GLESWallpaper.this.createScene(width, height);
                        Resources resources = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                        this.mScene.init(surfaceHolder.getSurface(), resources, isPreview());
                        this.mScene.setResources(resources);
                        this.mScene.resize(width, height);
                    }
                }
            }
            if (this.mVisible) {
                startRenderer();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceDestroyed(SurfaceHolder surfaceHolder) {
            super.onSurfaceDestroyed(surfaceHolder);
            GLESWallpaper.logD("onSurfaceDestroyed");
            this.mHolder = null;
            stopRenderer();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
            super.onSurfaceChanged(surfaceHolder, i, i2, i3);
            this.mHolder = surfaceHolder;
            long uptimeMillis = SystemClock.uptimeMillis();
            if (i2 == this.mLastWidth && i3 == this.mLastHeight && uptimeMillis - this.mLastResizeTimeMs < 100) {
                return;
            }
            this.mLastResizeTimeMs = uptimeMillis;
            this.mLastWidth = i2;
            this.mLastHeight = i3;
            synchronized (this.mSceneLock) {
                GLESScene gLESScene = this.mScene;
                if (gLESScene == null) {
                    this.mScene = GLESWallpaper.this.createScene(i2, i3);
                    Resources resources = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                    this.mScene.init(surfaceHolder.getSurface(), resources, isPreview());
                    this.mScene.setResources(resources);
                    this.mScene.resize(i2, i3);
                } else {
                    gLESScene.resize(i2, i3);
                }
            }
            if (this.mVisible) {
                startRenderer();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onOffsetsChanged(float f, float f2, float f3, float f4, int i, int i2) {
            synchronized (this.mSceneLock) {
                GLESScene gLESScene = this.mScene;
                if (gLESScene != null) {
                    gLESScene.setOffset(f, f2, i, i2);
                }
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public Bundle onCommand(String str, int i, int i2, int i3, Bundle bundle, boolean z) {
            synchronized (this.mSceneLock) {
                GLESScene gLESScene = this.mScene;
                if (gLESScene != null) {
                    gLESScene.onCommand(str, i, i2, i3);
                }
            }
            return null;
        }

        private void startRenderer() {
            if (this.mThread != null) {
                return;
            }
            if (!this.mVisible) {
                GLESWallpaper.logD("startRenderer: 不可见，跳过");
                return;
            }
            SurfaceHolder surfaceHolder = this.mHolder;
            Surface surface = surfaceHolder == null ? null : surfaceHolder.getSurface();
            if (surface == null || !surface.isValid()) {
                GLESWallpaper.logD("startRenderer: Surface未就绪，等待后续回调");
                return;
            }
            this.mRunning = true;
            Thread thread = new Thread(this, "GLESWallpaperThread");
            this.mThread = thread;
            thread.start();
        }

        @Override // java.lang.Runnable
        public void run() {
            GLESScene gLESScene;
            GLESScene gLESScene2;
            SurfaceHolder surfaceHolder;
            Rect surfaceFrame;
            Process.setThreadPriority(10);
            GLESWallpaper.logD("GL线程启动");
            EGLDisplay eglGetDisplay = EGL14.eglGetDisplay(0);
            int[] iArr = new int[2];
            EGL14.eglInitialize(eglGetDisplay, iArr, 0, iArr, 1);
            EGLConfig[] eGLConfigArr = new EGLConfig[1];
            EGL14.eglChooseConfig(eglGetDisplay, new int[]{12324, 8, 12323, 8, 12322, 8, 12352, 4, 12344}, 0, eGLConfigArr, 0, 1, new int[1], 0);
            EGLConfig eGLConfig = eGLConfigArr[0];
            EGLContext eglCreateContext = EGL14.eglCreateContext(eglGetDisplay, eGLConfig, EGL14.EGL_NO_CONTEXT, new int[]{12440, 2, 12344}, 0);
            SurfaceHolder surfaceHolder2 = this.mHolder;
            Surface surface = surfaceHolder2 == null ? null : surfaceHolder2.getSurface();
            EGLSurface eGLSurface = EGL14.EGL_NO_SURFACE;
            if (surface != null && surface.isValid()) {
                eGLSurface = EGL14.eglCreateWindowSurface(eglGetDisplay, eGLConfig, surface, new int[]{12344}, 0);
            }
            if (eGLSurface == null || eGLSurface == EGL14.EGL_NO_SURFACE) {
                Log.e(GLESWallpaper.TAG, "eglSurface无效，停止渲染");
                this.mRunning = false;
            }
            if (this.mRunning) {
                EGL14.eglMakeCurrent(eglGetDisplay, eGLSurface, eGLSurface, eglCreateContext);
            }
            synchronized (this.mSceneLock) {
                if (this.mScene == null && (surfaceHolder = this.mHolder) != null && (surfaceFrame = surfaceHolder.getSurfaceFrame()) != null && surfaceFrame.width() > 0 && surfaceFrame.height() > 0) {
                    int width = surfaceFrame.width();
                    int height = surfaceFrame.height();
                    this.mScene = GLESWallpaper.this.createScene(width, height);
                    Resources resources = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                    this.mScene.init(surface, resources, isPreview());
                    this.mScene.setResources(resources);
                    this.mScene.resize(width, height);
                }
            }
            synchronized (this.mSceneLock) {
                gLESScene = this.mScene;
            }
            if (gLESScene != null) {
                gLESScene.start();
            }
            int targetFrameRate = GLESWallpaper.this.getTargetFrameRate();
            long j = 1000 / targetFrameRate;
            GLESWallpaper.logD("目标FPS: " + targetFrameRate);
            System.currentTimeMillis();
            while (true) {
                if (!this.mRunning) {
                    break;
                }
                long currentTimeMillis = System.currentTimeMillis();
                synchronized (this.mSceneLock) {
                    GLESScene gLESScene3 = this.mScene;
                    if (gLESScene3 != null) {
                        gLESScene3.drawFrame(currentTimeMillis);
                    }
                }
                if (!EGL14.eglSwapBuffers(eglGetDisplay, eGLSurface)) {
                    Log.e(GLESWallpaper.TAG, "eglSwapBuffers失败: 0x" + Integer.toHexString(EGL14.eglGetError()));
                    this.mRunning = false;
                    break;
                }
                try {
                    Thread.sleep(Math.max(1L, j - (System.currentTimeMillis() - currentTimeMillis)));
                } catch (InterruptedException unused) {
                }
            }
            synchronized (this.mSceneLock) {
                gLESScene2 = this.mScene;
                this.mScene = null;
            }
            if (gLESScene2 != null) {
                gLESScene2.stop();
                gLESScene2.release();
            }
            EGL14.eglMakeCurrent(eglGetDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            EGL14.eglDestroySurface(eglGetDisplay, eGLSurface);
            EGL14.eglDestroyContext(eglGetDisplay, eglCreateContext);
            EGL14.eglTerminate(eglGetDisplay);
            this.mThread = null;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void logD(String str) {
        if (DEBUG) {
            Log.d(TAG, str);
        }
    }
}
