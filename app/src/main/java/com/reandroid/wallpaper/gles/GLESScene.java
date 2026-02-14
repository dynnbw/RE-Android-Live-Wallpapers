package com.reandroid.wallpaper.gles;

import android.content.res.Resources;
import android.view.Surface;

/* loaded from: classes.dex */
public abstract class GLESScene {
    protected int mHeight;
    protected boolean mPreview;
    protected Resources mResources;
    protected Surface mSurface;
    protected int mWidth;

    public abstract void drawFrame(long j);

    protected abstract void onCreate();

    public GLESScene(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
    }

    public void init(Surface surface, Resources res, boolean isPreview) {
        this.mSurface = surface;
        this.mResources = res;
        this.mPreview = isPreview;
        onCreate();
    }

    public void setResources(Resources res) {
        this.mResources = res;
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

    public void start() {
    }

    public void stop() {
    }

    public void release() {
    }

    public void resize(int width, int height) {
        this.mWidth = width;
        this.mHeight = height;
    }

    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
    }

    public void onCommand(String action, int x, int y, int z) {
    }
}
