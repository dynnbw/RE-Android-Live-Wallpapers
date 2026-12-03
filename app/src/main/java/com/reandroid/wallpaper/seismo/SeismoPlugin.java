package com.reandroid.wallpaper.seismo;

import android.content.Context;

import com.reandroid.plugin.WallpaperEngine;
import com.reandroid.plugin.WallpaperPlugin;
import com.reandroid.plugin.WallpaperPluginHost;

public class SeismoPlugin implements WallpaperPlugin {

    @Override
    public String getId() {
        return "seismo";
    }

    @Override
    public WallpaperEngine createEngine(Context context, WallpaperPluginHost host) {
        return new SeismoEngine(context, host);
    }

    @Override
    public void release() {}
}
