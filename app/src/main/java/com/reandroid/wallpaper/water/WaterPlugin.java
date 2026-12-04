package com.reandroid.wallpaper.water;

import android.content.Context;

import com.reandroid.plugin.WallpaperEngine;
import com.reandroid.plugin.WallpaperPlugin;
import com.reandroid.plugin.WallpaperPluginHost;

/**
 * 2009 年初版 Water（Basic 壁纸）的独立重制。
 *
 * 和现有的「水面落叶」并存：那一版用的是 2.3 之后的枫叶/清池美术和日夜系统，
 * 这一版只还原 2009 的阔叶、河床与云层。
 */
public class WaterPlugin implements WallpaperPlugin {

    @Override
    public String getId() {
        return "water";
    }

    @Override
    public WallpaperEngine createEngine(Context context, WallpaperPluginHost host) {
        return new WaterEngine(context, host);
    }

    @Override
    public void release() {}
}
