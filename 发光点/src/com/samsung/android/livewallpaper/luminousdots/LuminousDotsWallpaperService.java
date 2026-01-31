package com.samsung.android.livewallpaper.luminousdots;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.opengl.GLSurfaceView;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.SurfaceHolder;
import com.samsung.android.livewallpaper.luminousdots.classes.Const;
import com.samsung.android.livewallpaper.luminousdots.classes.SaveState;
import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import net.rbgrn.opengl.GLWallpaperService;

public class LuminousDotsWallpaperService extends GLWallpaperService {
    private static String TAG = "BlurredLinesLive";

    /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
    private static class ContextFactory implements GLSurfaceView.EGLContextFactory {
        private static int EGL_CONTEXT_CLIENT_VERSION = 12440;

        private ContextFactory() {
        }

        @Override // android.opengl.GLSurfaceView.EGLContextFactory
        public EGLContext createContext(EGL10 egl10, EGLDisplay eGLDisplay, EGLConfig eGLConfig) {
            Log.w(LuminousDotsWallpaperService.TAG, "creating OpenGL ES 2.0 context");
            LuminousDotsWallpaperService.checkEglError("Before eglCreateContext", egl10);
            EGLContext eglCreateContext = egl10.eglCreateContext(eGLDisplay, eGLConfig, EGL10.EGL_NO_CONTEXT, new int[]{EGL_CONTEXT_CLIENT_VERSION, 2, 12344});
            LuminousDotsWallpaperService.checkEglError("After eglCreateContext", egl10);
            return eglCreateContext;
        }

        @Override // android.opengl.GLSurfaceView.EGLContextFactory
        public void destroyContext(EGL10 egl10, EGLDisplay eGLDisplay, EGLContext eGLContext) {
            egl10.eglDestroyContext(eGLDisplay, eGLContext);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    public static void checkEglError(String str, EGL10 egl10) {
        while (true) {
            int eglGetError = egl10.eglGetError();
            if (eglGetError != 12288) {
                Log.e(TAG, String.format("%s: EGL error: 0x%x", str, Integer.valueOf(eglGetError)));
            } else {
                return;
            }
        }
    }

    /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
    private static class ConfigChooser implements GLSurfaceView.EGLConfigChooser {
        private static int EGL_OPENGL_ES2_BIT = 4;
        private static int[] s_configAttribs2 = {12324, 4, 12323, 4, 12322, 4, 12352, EGL_OPENGL_ES2_BIT, 12344};
        protected int mAlphaSize;
        protected int mBlueSize;
        protected int mDepthSize;
        protected int mGreenSize;
        protected int mRedSize;
        protected int mStencilSize;
        private int[] mValue = new int[1];

        public ConfigChooser(int i, int i2, int i3, int i4, int i5, int i6) {
            this.mRedSize = i;
            this.mGreenSize = i2;
            this.mBlueSize = i3;
            this.mAlphaSize = i4;
            this.mDepthSize = i5;
            this.mStencilSize = i6;
        }

        @Override // android.opengl.GLSurfaceView.EGLConfigChooser
        public EGLConfig chooseConfig(EGL10 egl10, EGLDisplay eGLDisplay) {
            int[] iArr = new int[1];
            egl10.eglChooseConfig(eGLDisplay, s_configAttribs2, null, 0, iArr);
            int i = iArr[0];
            if (i <= 0) {
                throw new IllegalArgumentException("No configs match configSpec");
            }
            EGLConfig[] eGLConfigArr = new EGLConfig[i];
            egl10.eglChooseConfig(eGLDisplay, s_configAttribs2, eGLConfigArr, i, iArr);
            return chooseConfig(egl10, eGLDisplay, eGLConfigArr);
        }

        public EGLConfig chooseConfig(EGL10 egl10, EGLDisplay eGLDisplay, EGLConfig[] eGLConfigArr) {
            for (EGLConfig eGLConfig : eGLConfigArr) {
                int findConfigAttrib = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12325, 0);
                int findConfigAttrib2 = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12326, 0);
                if (findConfigAttrib >= this.mDepthSize && findConfigAttrib2 >= this.mStencilSize) {
                    int findConfigAttrib3 = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12324, 0);
                    int findConfigAttrib4 = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12323, 0);
                    int findConfigAttrib5 = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12322, 0);
                    int findConfigAttrib6 = findConfigAttrib(egl10, eGLDisplay, eGLConfig, 12321, 0);
                    if (findConfigAttrib3 == this.mRedSize && findConfigAttrib4 == this.mGreenSize && findConfigAttrib5 == this.mBlueSize && findConfigAttrib6 == this.mAlphaSize) {
                        return eGLConfig;
                    }
                }
            }
            return null;
        }

        private int findConfigAttrib(EGL10 egl10, EGLDisplay eGLDisplay, EGLConfig eGLConfig, int i, int i2) {
            if (egl10.eglGetConfigAttrib(eGLDisplay, eGLConfig, i, this.mValue)) {
                return this.mValue[0];
            }
            return i2;
        }
    }

    /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
    class WallpaperEngine extends GLWallpaperService.GLEngine implements SharedPreferences.OnSharedPreferenceChangeListener {
        private BroadcastReceiver mBatteryBroadcastReceiver;
        private SharedPreferences mPreferences;
        private SaveState preSavedState;
        private LuminousDotsRenderer renderer;
        private SaveState savedState;
        private BroadcastReceiver screenoff;
        final LuminousDotsWallpaperService this$0;

        boolean initBroadcastReceiver(Context context) {
            this.mBatteryBroadcastReceiver = new BroadcastReceiver(this) { // from class: com.samsung.android.livewallpaper.luminousdots.LuminousDotsWallpaperService.WallpaperEngine.2
                final WallpaperEngine this$1;

                {
                    this.this$1 = this;
                }

                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context2, Intent intent) {
                    if ("android.intent.action.BATTERY_CHANGED".equals(intent.getAction())) {
                        Const.batteryLevel = intent.getIntExtra("level", 0);
                    }
                }
            };
            return true;
        }

        boolean registerBatteryReceiver(Context context) {
            IntentFilter intentFilter = new IntentFilter();
            intentFilter.addAction("android.intent.action.BATTERY_CHANGED");
            intentFilter.addAction("android.intent.action.BATTERY_LOW");
            this.this$0.registerReceiver(this.mBatteryBroadcastReceiver, intentFilter);
            return true;
        }

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public WallpaperEngine(LuminousDotsWallpaperService luminousDotsWallpaperService) {
            super(luminousDotsWallpaperService);
            this.this$0 = luminousDotsWallpaperService;
            this.screenoff = new BroadcastReceiver(this) { // from class: com.samsung.android.livewallpaper.luminousdots.LuminousDotsWallpaperService.WallpaperEngine.1
                final WallpaperEngine this$1;

                {
                    this.this$1 = this;
                }

                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    if (intent.getAction().equals("android.intent.action.SCREEN_OFF") && !this.this$1.isPreview()) {
                        this.this$1.renderer.onScreenOffEvent();
                    }
                }
            };
            this.savedState = new SaveState();
            this.preSavedState = new SaveState();
            setEGLContextFactory(new ContextFactory());
            setEGLConfigChooser(new ConfigChooser(5, 6, 5, 0, 16, 0));
            this.renderer = new LuminousDotsRenderer(luminousDotsWallpaperService);
            setRenderer(this.renderer);
            setRenderMode(1);
            this.mPreferences = luminousDotsWallpaperService.getSharedPreferences("luminousdots", 0);
            this.mPreferences.registerOnSharedPreferenceChangeListener(this);
            onSharedPreferenceChanged(this.mPreferences, null);
        }

        @Override // net.rbgrn.opengl.GLWallpaperService.GLEngine
        public void onPause() {
            try {
                this.this$0.unregisterReceiver(this.screenoff);
                this.screenoff = null;
            } catch (IllegalArgumentException e) {
            }
            super.onPause();
        }

        @Override // net.rbgrn.opengl.GLWallpaperService.GLEngine
        public void onResume() {
            this.this$0.getApplicationContext().registerReceiver(this.screenoff, new IntentFilter("android.intent.action.SCREEN_OFF"));
            super.onResume();
        }

        @Override // net.rbgrn.opengl.GLWallpaperService.GLEngine, android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceCreated(SurfaceHolder surfaceHolder) {
            initBroadcastReceiver(this.this$0.getBaseContext());
            registerBatteryReceiver(this.this$0.getBaseContext());
            super.onSurfaceCreated(surfaceHolder);
        }

        @Override // net.rbgrn.opengl.GLWallpaperService.GLEngine, android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceDestroyed(SurfaceHolder surfaceHolder) {
            setRenderMode(0);
            super.onSurfaceDestroyed(surfaceHolder);
            if (!Const.usedPreview && isPreview()) {
                Const.usedPreview = false;
            }
            this.renderer.release();
            this.this$0.unregisterReceiver(this.mBatteryBroadcastReceiver);
        }

        @Override // net.rbgrn.opengl.GLWallpaperService.GLEngine, android.service.wallpaper.WallpaperService.Engine
        public void onVisibilityChanged(boolean z) {
            this.renderer.isPreview = isPreview();
            this.renderer.isVisible = isVisible();
            if (!Const.usedPreview && this.renderer.isPreview) {
                Const.usedPreview = true;
            }
            if (!z) {
                if (this.renderer.isSurfaceSettingOver && Const.resourceDeleted) {
                    Const.resourceDeleted = false;
                    Const.isSurfaceClear = true;
                    this.renderer.invisible(true);
                } else {
                    this.renderer.invisible(false);
                }
                setRenderMode(0);
            } else if (z) {
                setRenderMode(1);
            }
            if (!this.renderer.isScreenOff || isPreview()) {
                if (z) {
                    if (!isPreview()) {
                        this.renderer = this.savedState.savedOut(this.renderer);
                    } else {
                        this.renderer = this.preSavedState.savedOut(this.renderer);
                    }
                } else if (!isPreview()) {
                    this.savedState.savedIn(this.renderer);
                } else {
                    this.preSavedState.savedIn(this.renderer);
                }
            }
            super.onVisibilityChanged(z);
        }

        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
            this.renderer.isSurfaceSettingOver = false;
        }
    }

    @Override // net.rbgrn.opengl.GLWallpaperService, android.service.wallpaper.WallpaperService
    public WallpaperService.Engine onCreateEngine() {
        return new WallpaperEngine(this);
    }
}