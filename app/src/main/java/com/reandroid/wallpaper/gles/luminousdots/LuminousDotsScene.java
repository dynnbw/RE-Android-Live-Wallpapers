package com.reandroid.wallpaper.gles.luminousdots;

import android.content.res.Resources;
import android.view.MotionEvent;
import android.view.Surface;
import com.reandroid.wallpaper.gles.GLESScene;

/**
 * LuminousDotsScene: GLESScene适配器，承载发光点主渲染逻辑（迁移自原LuminousDotsRenderer）
 * 仅框架，后续将逐步迁移渲染、资源、参数、动画等全部细节。
 */
public class LuminousDotsScene extends GLESScene {
    public LuminousDotsScene(int width, int height) {
        super(width, height);
    }

    @Override
    protected void onCreate() {
        // TODO: 初始化OpenGL资源、加载纹理、着色器、参数等
    }

    @Override
    public void drawFrame(long timeMs) {
        // TODO: 迁移LuminousDotsRenderer.onDrawFrame主渲染流程
    }

    @Override
    public void onTouchEvent(MotionEvent event) {
        // TODO: 支持触摸交互（如有）
    }

    @Override
    public void release() {
        // TODO: 释放OpenGL资源
    }
}
