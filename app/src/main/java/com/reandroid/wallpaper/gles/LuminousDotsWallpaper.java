package com.reandroid.wallpaper.gles;

import android.content.Context;

public class LuminousDotsWallpaper extends GLESWallpaper {
    public LuminousDotsWallpaper(Context context) {
        super(context);
        setScene(new LuminousDotsScene(context));
        // TODO: 注册壁纸、设置资源、初始化参数
    }

    // 可扩展更多自定义方法
}
