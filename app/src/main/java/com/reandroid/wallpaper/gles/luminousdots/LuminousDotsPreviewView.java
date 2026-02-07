package com.reandroid.wallpaper.gles.luminousdots;

import android.content.Context;
import com.reandroid.wallpaper.gles.GLESPreviewView;

public class LuminousDotsPreviewView extends GLESPreviewView {
    public LuminousDotsPreviewView(Context context) {
        super(context, (width, height) -> new LuminousDotsScene(width, height));
    }
}
