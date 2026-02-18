package com.reandroid.wallpaper.grass;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.view.MotionEvent;
import com.reandroid.wallpaper.gles.GLESScene;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class GrassView extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final String TAG = "GrassView";
    private GLESScene mGrassGL;
    private long mLastFrameTime;

    public GrassView(Context context) {
        super(context);
        init();
    }

    public GrassView(Context context, AttributeSet attributeSet) {
        super(context, attributeSet);
        init();
    }

    private void init() {
        setEGLContextClientVersion(2);
        setRenderer(this);
        setRenderMode(1);
        setPreserveEGLContextOnPause(true);
    }

    public void resume() {
        onResume();
    }

    public void pause() {
        onPause();
    }

    public void setGrassResources(GLESScene gLESScene) {
        this.mGrassGL = gLESScene;
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.setResources(getResources());
            this.mGrassGL.start();
        }
        this.mLastFrameTime = System.currentTimeMillis();
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.resize(i, i2);
        }
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onDrawFrame(GL10 gl10) {
        long currentTimeMillis = System.currentTimeMillis();
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.drawFrame(currentTimeMillis);
        }
        this.mLastFrameTime = currentTimeMillis;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        return super.onTouchEvent(motionEvent);
    }

    @Override // android.opengl.GLSurfaceView
    public void onPause() {
        super.onPause();
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.stop();
        }
    }
}
