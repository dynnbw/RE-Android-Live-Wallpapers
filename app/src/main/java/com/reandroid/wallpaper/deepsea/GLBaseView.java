package com.reandroid.wallpaper.deepsea;

import android.content.Context;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class GLBaseView {
    private Context mContext;
    private boolean mIsInitShader = false;

    public void draw() {
    }

    public void initByteBuffer() {
    }

    public void setForDrawing() {
    }

    public void update(float[] fArr) {
    }

    public GLBaseView() {
    }

    public GLBaseView(Context context) {
        this.mContext = context;
    }

    public void remove() {
        this.mContext = null;
    }

    public void initShader() {
        this.mIsInitShader = true;
    }

    public boolean isInitShader() {
        return this.mIsInitShader;
    }

    public Context getContext() {
        return this.mContext;
    }
}
