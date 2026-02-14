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

    public GrassView(Context context, AttributeSet attrs) {
        super(context, attrs);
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

    public void setGrassResources(GLESScene grassGL) {
        this.mGrassGL = grassGL;
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.setResources(getResources());
            this.mGrassGL.start();
        }
        this.mLastFrameTime = System.currentTimeMillis();
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.resize(width, height);
        }
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onDrawFrame(GL10 gl) {
        long now = System.currentTimeMillis();
        GLESScene gLESScene = this.mGrassGL;
        if (gLESScene != null) {
            gLESScene.drawFrame(now);
        }
        this.mLastFrameTime = now;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        return super.onTouchEvent(event);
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
