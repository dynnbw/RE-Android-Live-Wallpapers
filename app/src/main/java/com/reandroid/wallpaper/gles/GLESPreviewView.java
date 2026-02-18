package com.reandroid.wallpaper.gles;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.os.Process;
import android.util.AttributeSet;
import android.util.Log;
import android.view.MotionEvent;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.SurfaceView;

/* loaded from: classes.dex */
public class GLESPreviewView extends SurfaceView implements SurfaceHolder.Callback, Runnable {
    private static final boolean DEBUG = Log.isLoggable("GLESPreviewView", 3);
    private EGLContext mContext;
    private EGLDisplay mDisplay;
    private final SceneFactory mFactory;
    private int mPendingHeight;
    private int mPendingWidth;
    private boolean mRunning;
    private GLESScene mScene;
    private EGLSurface mSurface;
    private Thread mThread;

    public interface SceneFactory {
        GLESScene create(int i, int i2);
    }

    public GLESPreviewView(Context context, SceneFactory sceneFactory) {
        super(context);
        this.mFactory = sceneFactory;
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        getHolder().addCallback(this);
    }

    public GLESPreviewView(Context context, AttributeSet attributeSet, SceneFactory sceneFactory) {
        super(context, attributeSet);
        this.mFactory = sceneFactory;
        setFocusable(true);
        setFocusableInTouchMode(true);
        setClickable(true);
        getHolder().addCallback(this);
    }

    public GLESScene getScene() {
        return this.mScene;
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceCreated(SurfaceHolder surfaceHolder) {
        startRenderer(surfaceHolder);
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceChanged(SurfaceHolder surfaceHolder, int i, int i2, int i3) {
        GLESScene gLESScene = this.mScene;
        if (gLESScene != null) {
            gLESScene.resize(i2, i3);
        } else {
            this.mPendingWidth = i2;
            this.mPendingHeight = i3;
        }
    }

    @Override // android.view.SurfaceHolder.Callback
    public void surfaceDestroyed(SurfaceHolder surfaceHolder) {
        stopRenderer();
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        GLESScene gLESScene = this.mScene;
        if (gLESScene != null) {
            gLESScene.onTouchEvent(motionEvent);
            return true;
        }
        return super.onTouchEvent(motionEvent);
    }

    private void startRenderer(SurfaceHolder surfaceHolder) {
        if (this.mThread != null) {
            return;
        }
        int width = surfaceHolder.getSurfaceFrame() != null ? surfaceHolder.getSurfaceFrame().width() : 0;
        int height = surfaceHolder.getSurfaceFrame() != null ? surfaceHolder.getSurfaceFrame().height() : 0;
        if (width <= 0 || height <= 0) {
            width = getWidth();
            height = getHeight();
        }
        if (width <= 0) {
            width = 256;
        }
        if (height <= 0) {
            height = 256;
        }
        this.mPendingWidth = width;
        this.mPendingHeight = height;
        if (DEBUG) {
            Log.d("GLESPreviewView", "startRenderer: width=" + width + ", height=" + height);
        }
        this.mScene = this.mFactory.create(width, height);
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
            } catch (InterruptedException unused) {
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
        Process.setThreadPriority(10);
        Surface surface = getHolder().getSurface();
        if (surface == null || !surface.isValid()) {
            this.mRunning = false;
            return;
        }
        if (!initEgl(surface)) {
            this.mRunning = false;
            return;
        }
        if (this.mScene != null) {
            int i = this.mPendingWidth;
            if (i <= 0) {
                i = getWidth();
            }
            int i2 = this.mPendingHeight;
            if (i2 <= 0) {
                i2 = getHeight();
            }
            if (i <= 0) {
                i = 256;
            }
            if (i2 <= 0) {
                i2 = 256;
            }
            this.mScene.init(surface, getResources(), true);
            this.mScene.setResources(getResources());
            this.mScene.resize(i, i2);
            this.mScene.start();
        }
        while (this.mRunning) {
            long currentTimeMillis = System.currentTimeMillis();
            GLESScene gLESScene = this.mScene;
            if (gLESScene != null) {
                gLESScene.drawFrame(currentTimeMillis);
            } else {
                GLES20.glClear(16384);
            }
            EGL14.eglSwapBuffers(this.mDisplay, this.mSurface);
            try {
                Thread.sleep(33L);
            } catch (InterruptedException unused) {
            }
        }
        GLESScene gLESScene2 = this.mScene;
        if (gLESScene2 != null) {
            gLESScene2.stop();
        }
    }

    private boolean initEgl(Surface surface) {
        EGLDisplay eglGetDisplay = EGL14.eglGetDisplay(0);
        this.mDisplay = eglGetDisplay;
        if (eglGetDisplay == EGL14.EGL_NO_DISPLAY) {
            return false;
        }
        int[] iArr = new int[2];
        if (!EGL14.eglInitialize(this.mDisplay, iArr, 0, iArr, 1)) {
            return false;
        }
        EGLConfig[] eGLConfigArr = new EGLConfig[1];
        int[] iArr2 = new int[1];
        EGL14.eglChooseConfig(this.mDisplay, new int[]{12324, 8, 12323, 8, 12322, 8, 12352, 4, 12344}, 0, eGLConfigArr, 0, 1, iArr2, 0);
        if (iArr2[0] == 0) {
            return false;
        }
        EGLConfig eGLConfig = eGLConfigArr[0];
        EGLContext eglCreateContext = EGL14.eglCreateContext(this.mDisplay, eGLConfig, EGL14.EGL_NO_CONTEXT, new int[]{12440, 2, 12344}, 0);
        this.mContext = eglCreateContext;
        if (eglCreateContext == EGL14.EGL_NO_CONTEXT) {
            return false;
        }
        EGLSurface eglCreateWindowSurface = EGL14.eglCreateWindowSurface(this.mDisplay, eGLConfig, surface, new int[]{12344}, 0);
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
