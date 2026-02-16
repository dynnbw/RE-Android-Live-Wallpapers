package com.reandroid.wallpaper.LuminousDots;

import android.content.Context;
import android.opengl.GLSurfaceView;
import com.reandroid.wallpaper.gles.GLESScene;

public class LuminousDotsScene extends GLESScene {
    private LuminousDotsRenderer renderer;

    public LuminousDotsScene(Context context) {
        super(context);
        renderer = new LuminousDotsRenderer();
        // TODO: 初始化参数与资源
    }

    @Override
    public void onDrawFrame(GLSurfaceView glSurfaceView) {
        super.onDrawFrame(glSurfaceView);
        // 调用发光点渲染器进行绘制
        // renderer.draw(...); // 具体参数待迁移
    }
}

