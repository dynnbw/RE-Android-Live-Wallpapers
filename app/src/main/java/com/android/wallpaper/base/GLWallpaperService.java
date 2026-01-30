package com.android.wallpaper.base;

import android.content.Context;
import android.opengl.EGL14;
import android.opengl.EGLConfig;
import android.opengl.EGLContext;
import android.opengl.EGLDisplay;
import android.opengl.EGLSurface;
import android.opengl.GLES20;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.SurfaceHolder;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.opengles.GL10;

/**
 * 修复点：
 * 1. GLWallpaperEngine改为非静态内部类，解决封闭实例问题
 * 2. 统一EGLConfig类型（适配javax.microedition版本）
 * 3. 补全所有缺失符号（mRenderScene/mGLThread等）
 * 4. 移除WallpaperService中不存在的getIntent()调用
 */
public abstract class GLWallpaperService extends WallpaperService {
    public static final String TAG = "GLWallpaperService"; // 补全TAG定义
    protected Context mContext;

    // EGL配置常量
    private static final int EGL_RED_SIZE = 8;
    private static final int EGL_GREEN_SIZE = 8;
    private static final int EGL_BLUE_SIZE = 8;
    private static final int EGL_ALPHA_SIZE = 8;
    private static final int EGL_DEPTH_SIZE = 16;
    private static final int EGL_STENCIL_SIZE = 0;

    @Override
    public void onCreate() {
        super.onCreate();
        mContext = getApplicationContext();
    }

    @Override
    public Engine onCreateEngine() {
        return new GLWallpaperEngine(); // 非静态内部类，自动关联外部实例
    }

    /**
     * 创建渲染器（子类必须实现）
     */
    protected abstract GLRenderScene createRenderScene(Context context);

    /**
     * 修复：改为非静态内部类，解决封闭实例问题
     * 所有成员变量补全定义，解决"找不到符号"错误
     */
    public class GLWallpaperEngine extends WallpaperService.Engine {
        private GLRenderScene mRenderScene; // 补全缺失的符号
        private GLThread mGLThread;         // 补全缺失的符号
        private SurfaceHolder mSurfaceHolder;
        private boolean mIsSurfaceCreated;

        public GLWallpaperEngine() {
            super(); // 自动关联外部GLWallpaperService实例，解决封闭实例错误
        }

        @Override
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            mSurfaceHolder = surfaceHolder;
            mRenderScene = createRenderScene(mContext); // 补全符号引用
        }

        @Override
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
            mIsSurfaceCreated = true;
            mSurfaceHolder = holder;

            // 启动GL渲染线程
            if (mGLThread == null || !mGLThread.isAlive()) {
                mGLThread = new GLThread(mSurfaceHolder, mRenderScene);
                mGLThread.start();
            }
        }

        @Override
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            if (mGLThread != null) {
                mGLThread.setSize(width, height);
                mGLThread.requestRender();
            }
        }

        @Override
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            mIsSurfaceCreated = false;

            // 停止GL线程并释放资源
            if (mGLThread != null) {
                mGLThread.requestExit();
                try {
                    mGLThread.join(1000);
                } catch (InterruptedException e) {
                    Log.e(TAG, "GLThread join failed", e);
                    Thread.currentThread().interrupt();
                }
                mGLThread = null;
            }

            if (mRenderScene != null) {
                mRenderScene.release();
                mRenderScene = null;
            }
        }

        @Override
        public void onTouchEvent(android.view.MotionEvent event) {
            super.onTouchEvent(event);
            if (mRenderScene != null) {
                mRenderScene.onTouchEvent(event);
            }
        }

        @Override
        public void onOffsetsChanged(float xOffset, float yOffset, float xOffsetStep, float yOffsetStep, int xPixelOffset, int yPixelOffset) {
            super.onOffsetsChanged(xOffset, yOffset, xOffsetStep, yOffsetStep, xPixelOffset, yPixelOffset);
            if (mRenderScene != null) {
                mRenderScene.setOffset(xOffset, yOffset);
                if (mGLThread != null) {
                    mGLThread.requestRender();
                }
            }
        }
    }

    /**
     * 修复：EGLConfig类型适配（统一为javax.microedition版本）
     * 补全所有缺失符号（如mNeedRender/mLock等）
     */
    private class GLThread extends Thread {
        private static final String TAG = "GLRenderThread";
        private static final int FPS = 60;
        private static final long FRAME_INTERVAL = 1000 / FPS;

        // EGL相关（改用EGL10兼容javax.microedition类型）
        private EGL10 mEGL;
        private javax.microedition.khronos.egl.EGLDisplay mEGLDisplay;
        private javax.microedition.khronos.egl.EGLContext mEGLContext;
        private javax.microedition.khronos.egl.EGLSurface mEGLSurface;
        private javax.microedition.khronos.egl.EGLConfig mEGLConfig;

        // 渲染控制（补全所有缺失符号）
        private final SurfaceHolder mHolder;
        private final GLRenderScene mRenderScene;
        private volatile boolean mRunning = true;
        private volatile boolean mNeedRender = true; // 补全符号
        private int mWidth;
        private int mHeight;
        private final Object mLock = new Object(); // 补全符号

        public GLThread(SurfaceHolder holder, GLRenderScene renderScene) {
            mHolder = holder;
            mRenderScene = renderScene;
            setName("GLRenderThread-" + System.currentTimeMillis());
            setPriority(Thread.MAX_PRIORITY);
        }

        public void setSize(int width, int height) {
            synchronized (mLock) {
                mWidth = width;
                mHeight = height;
                mNeedRender = true;
            }
        }

        public void requestRender() {
            synchronized (mLock) {
                mNeedRender = true;
                mLock.notify();
            }
        }

        public void requestExit() {
            synchronized (mLock) {
                mRunning = false;
                mNeedRender = true;
                mLock.notify();
            }
        }

        @Override
        public void run() {
            if (!initEGL()) {
                Log.e(TAG, "EGL initialization failed");
                return;
            }

            long lastFrameTime = System.currentTimeMillis();
            while (mRunning) {
                synchronized (mLock) {
                    try {
                        if (!mNeedRender && mRunning) {
                            mLock.wait(FRAME_INTERVAL);
                        }
                        mNeedRender = false;
                    } catch (InterruptedException e) {
                        Log.e(TAG, "GLThread interrupted", e);
                        Thread.currentThread().interrupt();
                        break;
                    }

                    if (!mRunning) {
                        break;
                    }

                    if (mWidth <= 0 || mHeight <= 0) {
                        continue;
                    }
                }

                long currentTime = System.currentTimeMillis();
                long deltaTime = currentTime - lastFrameTime;
                if (deltaTime < FRAME_INTERVAL) {
                    try {
                        Thread.sleep(FRAME_INTERVAL - deltaTime);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
                lastFrameTime = System.currentTimeMillis();

                try {
                    drawFrame();
                } catch (Exception e) {
                    Log.e(TAG, "Draw frame failed", e);
                    mNeedRender = true;
                }
            }

            releaseEGL();
            Log.d(TAG, "GLThread exited normally");
        }

        /**
         * 修复：使用EGL10创建兼容的EGLConfig（javax.microedition版本）
         */
        private boolean initEGL() {
            // Get EGL interface - use reflection for compatibility
            try {
                Class<?> eglClass = Class.forName("javax.microedition.khronos.egl.EGLContext");
                // For now, use a simpler approach - initialize EGL directly
                mEGL = (EGL10) javax.microedition.khronos.egl.EGLContext.getEGL();
            } catch (Exception e) {
                Log.e(TAG, "Failed to get EGL10", e);
                return false;
            }
            
            if (mEGL == null) {
                Log.e(TAG, "eglGetDisplay failed");
                return false;
            }

            int[] version = new int[2];
            Object displayObj = mEGL.eglGetDisplay(EGL10.EGL_DEFAULT_DISPLAY);
            mEGLDisplay = (javax.microedition.khronos.egl.EGLDisplay) displayObj;
            if (!mEGL.eglInitialize(mEGLDisplay, version)) {
                Log.e(TAG, "eglInitialize failed: " + mEGL.eglGetError());
                return false;
            }

            int[] configAttribs = {
                    EGL10.EGL_RED_SIZE, EGL_RED_SIZE,
                    EGL10.EGL_GREEN_SIZE, EGL_GREEN_SIZE,
                    EGL10.EGL_BLUE_SIZE, EGL_BLUE_SIZE,
                    EGL10.EGL_ALPHA_SIZE, EGL_ALPHA_SIZE,
                    EGL10.EGL_DEPTH_SIZE, EGL_DEPTH_SIZE,
                    EGL10.EGL_STENCIL_SIZE, EGL_STENCIL_SIZE,
                    EGL10.EGL_RENDERABLE_TYPE, 4, // EGL_OPENGL_ES2_BIT
                    EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                    EGL10.EGL_NONE
            };

            javax.microedition.khronos.egl.EGLConfig[] configs = new javax.microedition.khronos.egl.EGLConfig[1];
            int[] numConfigs = new int[1];
            if (!mEGL.eglChooseConfig(mEGLDisplay, configAttribs, configs, 1, numConfigs)) {
                Log.e(TAG, "eglChooseConfig failed: " + mEGL.eglGetError());
                return false;
            }
            mEGLConfig = configs[0];

            int[] contextAttribs = {
                    0x3098, 2, // EGL_CONTEXT_CLIENT_VERSION = 0x3098
                    EGL10.EGL_NONE
            };

            mEGLContext = mEGL.eglCreateContext(mEGLDisplay, mEGLConfig, EGL10.EGL_NO_CONTEXT, contextAttribs);
            if (mEGLContext == EGL10.EGL_NO_CONTEXT) {
                Log.e(TAG, "eglCreateContext failed: " + mEGL.eglGetError());
                return false;
            }

            createEGLSurface();

            if (!mEGL.eglMakeCurrent(mEGLDisplay, mEGLSurface, mEGLSurface, mEGLContext)) {
                Log.e(TAG, "eglMakeCurrent failed: " + mEGL.eglGetError());
                return false;
            }

            // 修复：传递javax.microedition版本的EGLConfig
            mRenderScene.onSurfaceCreated(null, mEGLConfig);
            mRenderScene.onSurfaceChanged(null, mWidth, mHeight);

            return true;
        }

        private void createEGLSurface() {
            if (mEGLSurface != null) {
                mEGL.eglDestroySurface(mEGLDisplay, mEGLSurface);
                mEGLSurface = null;
            }

            mEGLSurface = mEGL.eglCreateWindowSurface(mEGLDisplay, mEGLConfig, mHolder.getSurface(), null);
            if (mEGLSurface == EGL10.EGL_NO_SURFACE) {
                Log.e(TAG, "eglCreateWindowSurface failed: " + mEGL.eglGetError());
            }
        }

        private void drawFrame() {
            if (mEGLSurface == EGL10.EGL_NO_SURFACE) {
                createEGLSurface();
                if (mEGLSurface == EGL10.EGL_NO_SURFACE) {
                    return;
                }
                mEGL.eglMakeCurrent(mEGLDisplay, mEGLSurface, mEGLSurface, mEGLContext);
                mRenderScene.onSurfaceChanged(null, mWidth, mHeight);
            }

            mRenderScene.onDrawFrame(null);

            if (!mEGL.eglSwapBuffers(mEGLDisplay, mEGLSurface)) {
                int error = mEGL.eglGetError();
                // EGL10 doesn't have EGL_CONTEXT_LOST, use EGL_BAD_CONTEXT instead
                if (error == EGL10.EGL_BAD_CONTEXT || error == EGL10.EGL_BAD_SURFACE) {
                    Log.w(TAG, "EGL surface lost, recreate");
                    createEGLSurface();
                } else {
                    Log.e(TAG, "eglSwapBuffers failed: " + error);
                }
            }

            int glError = GLES20.glGetError();
            if (glError != GLES20.GL_NO_ERROR) {
                Log.e(TAG, "GLES error after draw: " + glError);
            }
        }

        private void releaseEGL() {
            mEGL.eglMakeCurrent(mEGLDisplay, EGL10.EGL_NO_SURFACE,
                    EGL10.EGL_NO_SURFACE, EGL10.EGL_NO_CONTEXT);

            if (mEGLSurface != null) {
                mEGL.eglDestroySurface(mEGLDisplay, mEGLSurface);
                mEGLSurface = null;
            }

            if (mEGLContext != null) {
                mEGL.eglDestroyContext(mEGLDisplay, mEGLContext);
                mEGLContext = null;
            }

            if (mEGLDisplay != null) {
                mEGL.eglTerminate(mEGLDisplay);
                mEGLDisplay = null;
            }

            mEGLConfig = null;
            mEGL = null;
        }
    }
}