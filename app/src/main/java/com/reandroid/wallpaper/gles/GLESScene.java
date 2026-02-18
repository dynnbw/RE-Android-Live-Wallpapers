package com.reandroid.wallpaper.gles;

import android.content.res.Resources;
import android.view.MotionEvent;
import android.view.Surface;

/* loaded from: classes.dex */
public abstract class GLESScene {
    protected int mHeight;
    protected boolean mPreview;
    protected Resources mResources;
    protected Surface mSurface;
    protected int mWidth;

    public abstract void drawFrame(long j);

    public void onCommand(String str, int i, int i2, int i3) {
    }

    protected abstract void onCreate();

    public void onTouchEvent(MotionEvent motionEvent) {
    }

    public void release() {
    }

    public void setOffset(float f, float f2, int i, int i2) {
    }

    public void start() {
    }

    public void stop() {
    }

    public GLESScene(int i, int i2) {
        this.mWidth = i;
        this.mHeight = i2;
    }

    public void init(Surface surface, Resources resources, boolean z) {
        this.mSurface = surface;
        this.mResources = resources;
        this.mPreview = z;
        onCreate();
    }

    public void setResources(Resources resources) {
        this.mResources = resources;
        onCreate();
    }

    public boolean isPreview() {
        return this.mPreview;
    }

    public int getWidth() {
        return this.mWidth;
    }

    public int getHeight() {
        return this.mHeight;
    }

    public Resources getResources() {
        return this.mResources;
    }

    public void resize(int i, int i2) {
        this.mWidth = i;
        this.mHeight = i2;
    }
}
