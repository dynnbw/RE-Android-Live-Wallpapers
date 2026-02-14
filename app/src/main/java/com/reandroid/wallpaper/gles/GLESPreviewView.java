package com.reandroid.wallpaper.gles;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.util.AttributeSet;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/* loaded from: classes.dex */
public class GLESPreviewView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private EGLContext mContext;
    private EGLDisplay mDisplay;
    private final SceneFactory mFactory;
    private boolean mRunning;
    private GLESScene mScene;
    private EGLSurface mSurface;
    private Thread mThread;

    public interface SceneFactory {
        GLESScene create(int i, int i2);
    }

    public GLESPreviewView(Context context, SceneFactory factory) {
        super(context);
        this.mFactory = factory;
        getHolder().addCallback(this);
    }

    public GLESPreviewView(Context context, AttributeSet attrs, SceneFactory factory) {
        super(context, attrs);
        this.mFactory = factory;
        getHolder().addCallback(this);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder holder) {
        startRenderer(holder);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder holder, int format, int width, int height) {
        GLESScene gLESScene = this.mScene;
        if (gLESScene != null) {
            gLESScene.resize(width, height);
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder holder) {
        stopRenderer();
    }

    private void startRenderer(SurfaceHolder holder) {
        if (this.mThread != null) {
            return;
        }
        int width = holder.getSurfaceFrame() != null ? holder.getSurfaceFrame().width() : getWidth();
        int height = holder.getSurfaceFrame() != null ? holder.getSurfaceFrame().height() : getHeight();
        if (width <= 0 || height <= 0) {
            width = Math.max(1, getWidth());
            height = Math.max(1, getHeight());
        }
        GLESScene create = this.mFactory.create(width, height);
        this.mScene = create;
        create.init(holder.getSurface(), getResources(), true);
        this.mScene.setResources(getResources());
        this.mRunning = true;
        Thread thread = new Thread(this, "GLESPreviewThread");
        this.mThread = thread;
        thread.start();
    }

    private void stopRenderer() {
        this.mRunning = false;
        Thread thread = this.mThread;
        if (thread != null) {
            try {
                thread.join(1000L);
            } catch (InterruptedException e) {
            }
            this.mThread = null;
        }
        GLESScene gLESScene = this.mScene;
        if (gLESScene != null) {
            gLESScene.stop();
            this.mScene.release();
            this.mScene = null;
        }
        destroyEgl();
    }

    @Override // java.lang.Runnable
    public void run() {
        Surface surface = getHolder().getSurface();
        if (surface == null || !surface.isValid()) {
            this.mRunning = false;
            return;
        }
        if (!initEgl(surface)) {
            this.mRunning = false;
            return;
        }
        GLESScene gLESScene = this.mScene;
        if (gLESScene != null) {
            gLESScene.start();
        }
        while (this.mRunning) {
            long now = System.currentTimeMillis();
            GLESScene gLESScene2 = this.mScene;
            if (gLESScene2 != null) {
                gLESScene2.drawFrame(now);
            } else {
                GLES20.glClear(16384);
            }
            EGL14.eglSwapBuffers(this.mDisplay, this.mSurface);
            try {
                Thread.sleep(33L);
            } catch (InterruptedException e) {
            }
        }
        GLESScene gLESScene3 = this.mScene;
        if (gLESScene3 != null) {
            gLESScene3.stop();
        }
    }

    private boolean initEgl(Surface surface) {
        EGLDisplay eglGetDisplay = EGL14.eglGetDisplay(0);
        this.mDisplay = eglGetDisplay;
        if (eglGetDisplay == EGL14.EGL_NO_DISPLAY) {
            return false;
        }
        int[] version = new int[2];
        if (!EGL14.eglInitialize(this.mDisplay, version, 0, version, 1)) {
            return false;
        }
        int[] attribList = {12324, 8, 12323, 8, 12322, 8, 12352, 4, 12344};
        EGLConfig[] configs = new EGLConfig[1];
        int[] numConfig = new int[1];
        EGL14.eglChooseConfig(this.mDisplay, attribList, 0, configs, 0, 1, numConfig, 0);
        if (numConfig[0] == 0) {
            return false;
        }
        EGLConfig config = configs[0];
        int[] contextAttribs = {12440, 2, 12344};
        EGLContext eglCreateContext = EGL14.eglCreateContext(this.mDisplay, config, EGL14.EGL_NO_CONTEXT, contextAttribs, 0);
        this.mContext = eglCreateContext;
        if (eglCreateContext == EGL14.EGL_NO_CONTEXT) {
            return false;
        }
        int[] surfaceAttribs = {12344};
        EGLSurface eglCreateWindowSurface = EGL14.eglCreateWindowSurface(this.mDisplay, config, surface, surfaceAttribs, 0);
        this.mSurface = eglCreateWindowSurface;
        if (eglCreateWindowSurface == null || eglCreateWindowSurface == EGL14.EGL_NO_SURFACE) {
            return false;
        }
        EGLDisplay eGLDisplay = this.mDisplay;
        EGLSurface eGLSurface = this.mSurface;
        return EGL14.eglMakeCurrent(eGLDisplay, eGLSurface, eGLSurface, this.mContext);
    }

    private void destroyEgl() {
        EGLDisplay eGLDisplay = this.mDisplay;
        if (eGLDisplay != null && eGLDisplay != EGL14.EGL_NO_DISPLAY) {
            EGL14.eglMakeCurrent(this.mDisplay, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_SURFACE, EGL14.EGL_NO_CONTEXT);
            EGLSurface eGLSurface = this.mSurface;
            if (eGLSurface != null && eGLSurface != EGL14.EGL_NO_SURFACE) {
                EGL14.eglDestroySurface(this.mDisplay, this.mSurface);
            }
            EGLContext eGLContext = this.mContext;
            if (eGLContext != null && eGLContext != EGL14.EGL_NO_CONTEXT) {
                EGL14.eglDestroyContext(this.mDisplay, this.mContext);
            }
            EGL14.eglTerminate(this.mDisplay);
        }
        this.mSurface = null;
        this.mContext = null;
        this.mDisplay = null;
    }
}
