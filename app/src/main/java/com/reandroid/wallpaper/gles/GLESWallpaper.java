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
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;

/* loaded from: classes.dex */
public abstract class GLESWallpaper extends WallpaperService {
    private static Context sAppContext;

    protected abstract GLESScene createScene(int i, int i2);

    public static Context getAppContext() {
        return sAppContext;
    }

    @Override // android.service.wallpaper.WallpaperService
    public WallpaperService.Engine onCreateEngine() {
        if (sAppContext == null) {
            sAppContext = getApplicationContext();
        }
        System.out.println("===== onCreateEngine called =====");
        Log.d("GLESWallpaper", "===== onCreateEngine called =====");
        try {
            GLESEngine engine = new GLESEngine();
            System.out.println("Engine created successfully");
            Log.d("GLESWallpaper", "Engine created successfully");
            return engine;
        } catch (Exception e) {
            System.out.println("ERROR in onCreateEngine: " + e.getMessage());
            Log.e("GLESWallpaper", "ERROR in onCreateEngine: " + e.getMessage(), e);
            throw e;
        }
    }

    private class GLESEngine extends WallpaperService.Engine implements Runnable {
        private SurfaceHolder mHolder;
        private boolean mRunning;
        private GLESScene mScene;
        private Thread mThread;
        private boolean mVisible;

        private GLESEngine() {
            super();
            this.mRunning = false;
            this.mVisible = false;
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            try {
                throw new Exception("DEBUG: onCreate was called!");
            } catch (Exception e) {
                Log.e("GLESWallpaper", "Stack trace", e);
                setTouchEventsEnabled(true);
                surfaceHolder.setSizeFromLayout();
            }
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
                } catch (InterruptedException e) {
                }
                this.mThread = null;
            }
            GLESScene gLESScene = this.mScene;
            if (gLESScene != null) {
                gLESScene.stop();
                this.mScene = null;
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onVisibilityChanged(boolean visible) {
            super.onVisibilityChanged(visible);
            System.out.println("===== onVisibilityChanged: " + visible);
            Log.d("GLESWallpaper", "===== onVisibilityChanged: " + visible + ", mScene=" + (this.mScene != null) + ", mThread=" + (this.mThread != null));
            this.mVisible = visible;
            if (visible) {
                startRenderer();
            } else {
                stopRenderer();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            System.out.println("===== onSurfaceCreated called =====");
            Log.d("GLESWallpaper", "===== onSurfaceCreated called =====");
            this.mHolder = holder;
            Log.d("GLESWallpaper", "mHolder set, trying to get surface frame...");
            Rect frame = holder.getSurfaceFrame();
            if (frame == null || frame.width() <= 0 || frame.height() <= 0) {
                Log.d("GLESWallpaper", "Surface frame not available yet, waiting for onSurfaceChanged");
                return;
            }
            int width = frame.width();
            int height = frame.height();
            Log.d("GLESWallpaper", "Got surface frame: " + width + "x" + height);
            if (this.mScene == null) {
                Log.d("GLESWallpaper", "Creating scene from onSurfaceCreated");
                this.mScene = GLESWallpaper.this.createScene(width, height);
                Resources res = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                this.mScene.init(holder.getSurface(), res, isPreview());
                this.mScene.setResources(res);
                Log.d("GLESWallpaper", "Scene created from onSurfaceCreated");
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            System.out.println("===== onSurfaceDestroyed called =====");
            Log.d("GLESWallpaper", "===== onSurfaceDestroyed called =====");
            stopRenderer();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            System.out.println("===== onSurfaceChanged: " + width + "x" + height);
            Log.d("GLESWallpaper", "===== onSurfaceChanged: width=" + width + " height=" + height + " mScene=" + (this.mScene != null));
            if (this.mScene == null) {
                Log.d("GLESWallpaper", "Creating new scene...");
                this.mScene = GLESWallpaper.this.createScene(width, height);
                Resources res = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                Log.d("GLESWallpaper", "onSurfaceChanged: getResources()=" + (GLESWallpaper.this.getResources() != null) + ", appRes=" + (GLESWallpaper.this.getApplicationContext() != null) + ", isPreview=" + isPreview());
                this.mScene.init(holder.getSurface(), res, isPreview());
                this.mScene.setResources(res);
                Log.d("GLESWallpaper", "Scene initialized: resources=" + (this.mScene.getResources() != null) + " Starting renderer...");
                startRenderer();
                Log.d("GLESWallpaper", "Renderer started");
                return;
            }
            Log.d("GLESWallpaper", "Resizing existing scene...");
            this.mScene.resize(width, height);
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onOffsetsChanged(float xOffset, float yOffset, float xStep, float yStep, int xPixels, int yPixels) {
            GLESScene gLESScene = this.mScene;
            if (gLESScene != null) {
                gLESScene.setOffset(xOffset, yOffset, xPixels, yPixels);
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public Bundle onCommand(String action, int x, int y, int z, Bundle extras, boolean resultRequested) {
            GLESScene gLESScene = this.mScene;
            if (gLESScene != null) {
                gLESScene.onCommand(action, x, y, z);
                return null;
            }
            return null;
        }

        private void startRenderer() {
            if (this.mThread != null) {
                return;
            }
            this.mRunning = true;
            Thread thread = new Thread(this, "GLESWallpaperThread");
            this.mThread = thread;
            thread.start();
        }

        @Override // java.lang.Runnable
        public void run() {
            EGLSurface eglSurface;
            Log.d("GLESWallpaper", "===== GL THREAD STARTED =====");
            Log.d("GLESWallpaper", "mScene=" + (this.mScene != null) + ", mRunning=" + this.mRunning + ", mVisible=" + this.mVisible);
            EGLDisplay display = EGL14.eglGetDisplay(0);
            Log.d("GLESWallpaper", "EGL display obtained: " + (display != EGL14.EGL_NO_DISPLAY));
            int[] version = new int[2];
            EGL14.eglInitialize(display, version, 0, version, 1);
            Log.d("GLESWallpaper", "EGL initialized: version=" + version[0] + "." + version[1]);
            int[] attribList = {12324, 8, 12323, 8, 12322, 8, 12352, 4, 12344};
            EGLConfig[] configs = new EGLConfig[1];
            int[] numConfig = new int[1];
            EGL14.eglChooseConfig(display, attribList, 0, configs, 0, 1, numConfig, 0);
            Log.d("GLESWallpaper", "EGL config chosen: numConfigs=" + numConfig[0]);
            EGLConfig config = configs[0];
            int[] attrib_list = {12440, 2, 12344};
            EGLContext context = EGL14.eglCreateContext(display, config, EGL14.EGL_NO_CONTEXT, attrib_list, 0);
            Log.d("GLESWallpaper", "EGL context created: " + (context != EGL14.EGL_NO_CONTEXT));
            SurfaceHolder surfaceHolder = this.mHolder;
            Surface surface = surfaceHolder == null ? null : surfaceHolder.getSurface();
            Log.d("GLESWallpaper", "Surface: holder=" + (this.mHolder != null) + ", surface=" + (surface != null) + ", isValid=" + (surface != null ? surface.isValid() : false));
            EGLSurface eglSurface2 = EGL14.EGL_NO_SURFACE;
            if (surface != null && surface.isValid()) {
                int[] surfaceAttribs = {12344};
                EGLSurface eglSurface3 = EGL14.eglCreateWindowSurface(display, config, surface, surfaceAttribs, 0);
                eglSurface = eglSurface3;
            } else {
                eglSurface = eglSurface2;
            }
            Log.d("GLESWallpaper", "EGL surface created: " + ((eglSurface == null || eglSurface == EGL14.EGL_NO_SURFACE) ? false : true));
            if (eglSurface == null || eglSurface == EGL14.EGL_NO_SURFACE) {
                Log.e("GLESWallpaper", "ERROR: eglSurface invalid, stopping");
                this.mRunning = false;
            }
            if (this.mRunning) {
                EGL14.eglMakeCurrent(display, eglSurface, eglSurface, context);
                Log.d("GLESWallpaper", "EGL made current");
            }
            GLESScene gLESScene = this.mScene;
            if (gLESScene == null && this.mHolder != null) {
                Log.d("GLESWallpaper", "Scene is null in GL thread, creating now as fallback");
                Log.d("GLESWallpaper", "mHolder != null: " + (this.mHolder != null) + ", holder=" + this.mHolder);
                Rect frame = this.mHolder.getSurfaceFrame();
                Log.d("GLESWallpaper", "Got surface frame: frame=" + frame + ", frame!=null:" + (frame != null) + (frame != null ? " width=" + frame.width() + " height=" + frame.height() : ""));
                if (frame != null && frame.width() > 0 && frame.height() > 0) {
                    int width = frame.width();
                    int height = frame.height();
                    Log.d("GLESWallpaper", "Got surface frame from GL thread: " + width + "x" + height);
                    this.mScene = GLESWallpaper.this.createScene(width, height);
                    Log.d("GLESWallpaper", "Scene created: " + this.mScene.getClass().getName());
                    Resources res = GLESWallpaper.this.getApplicationContext() != null ? GLESWallpaper.this.getApplicationContext().getResources() : GLESWallpaper.this.getResources();
                    this.mScene.init(surface, res, isPreview());
                    this.mScene.setResources(res);
                    Log.d("GLESWallpaper", "Scene created and initialized from GL thread");
                } else {
                    Log.w("GLESWallpaper", "Cannot create scene: surface frame unavailable or invalid, frame=" + frame);
                }
            } else {
                if (gLESScene != null) {
                    Log.d("GLESWallpaper", "Scene already exists in GL thread, mScene=" + this.mScene.getClass().getSimpleName());
                }
                if (this.mHolder == null) {
                    Log.w("GLESWallpaper", "WARNING: mHolder is null in GL thread!");
                }
            }
            Log.d("GLESWallpaper", "About to call mScene.start(), mScene=" + (this.mScene != null));
            GLESScene gLESScene2 = this.mScene;
            if (gLESScene2 != null) {
                gLESScene2.start();
            }
            Log.d("GLESWallpaper", "mScene.start() completed");
            long lastTime = System.currentTimeMillis();
            int frameCount = 0;
            while (true) {
                if (!this.mRunning) {
                    break;
                }
                long lastTime2 = lastTime;
                long now = System.currentTimeMillis();
                GLESScene gLESScene3 = this.mScene;
                if (gLESScene3 != null) {
                    gLESScene3.drawFrame(now);
                }
                if (!EGL14.eglSwapBuffers(display, eglSurface)) {
                    int error = EGL14.eglGetError();
                    Log.e("GLESWallpaper", "eglSwapBuffers failed, error=0x" + Integer.toHexString(error));
                    Log.e("GLESWallpaper", "eglSwapBuffers failed, stopping renderer");
                    this.mRunning = false;
                    break;
                }
                EGLConfig config2 = config;
                int frameCount2 = frameCount + 1;
                if (frameCount2 % 60 == 0) {
                    Log.d("GLESWallpaper", "Frame count: " + frameCount2);
                }
                long frameTime = System.currentTimeMillis() - now;
                int[] attribList2 = attribList;
                long sleep = Math.max(10L, 33 - frameTime);
                try {
                    Thread.sleep(sleep);
                } catch (InterruptedException e) {
                }
                frameCount = frameCount2;
                attribList = attribList2;
                config = config2;
                lastTime = lastTime2;
            }
            Log.d("GLESWallpaper", "===== GL THREAD EXIT LOOP: mRunning=" + this.mRunning + ", mVisible=" + this.mVisible);
            GLESScene gLESScene4 = this.mScene;
            if (gLESScene4 != null) {
                gLESScene4.stop();
            }
            EGL14.eglMakeCurrent(display, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            EGL14.eglDestroySurface(display, eglSurface);
            EGL14.eglDestroyContext(display, context);
            EGL14.eglTerminate(display);
            Log.d("GLESWallpaper", "===== GL THREAD STOPPED =====");
            this.mThread = null;
        }
    }
}
