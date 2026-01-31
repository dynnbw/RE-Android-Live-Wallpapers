package com.android.wallpaper.grass;

import android.content.Context;
import android.opengl.GLSurfaceView;
import android.util.AttributeSet;
import android.view.MotionEvent;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

/* loaded from: classes.dex */
public class GrassView extends GLSurfaceView implements GLSurfaceView.Renderer {
    private static final String TAG = "GrassView";
    private GrassGL mGrassGL;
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

    public void setGrassResources(GrassGL grassGL) {
        this.mGrassGL = grassGL;
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        GrassGL grassGL = this.mGrassGL;
        if (grassGL != null) {
            grassGL.setResources(getResources());
            this.mGrassGL.start();
        }
        this.mLastFrameTime = System.currentTimeMillis();
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        GrassGL grassGL = this.mGrassGL;
        if (grassGL != null) {
            grassGL.resize(width, height);
        }
    }

    @Override // android.opengl.GLSurfaceView.Renderer
    public void onDrawFrame(GL10 gl) {
        long now = System.currentTimeMillis();
        GrassGL grassGL = this.mGrassGL;
        if (grassGL != null) {
            grassGL.drawFrame(now);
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
        GrassGL grassGL = this.mGrassGL;
        if (grassGL != null) {
            grassGL.stop();
        }
    }
}
