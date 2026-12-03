package com.reandroid.settings;

import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.util.Log;
import android.view.View;
import android.widget.FrameLayout;

import com.reandroid.gles.GLESPreviewView;
import com.reandroid.gles.GLESScene;
import com.reandroid.plugin.PluginPrefsInjector;
import com.reandroid.plugin.PluginResources;
import com.reandroid.plugin.WallpaperPlugin;
import com.reandroid.plugin.WallpaperPreview;

import org.json.JSONObject;

/**
 * 按插件 id 建一块可渲染的壁纸预览（GLES 或 Vulkan）。
 *
 * 设置页与全屏预览页共用。渲染器跟随「使用 Vulkan」开关、GLES 场景的构造器
 * 签名要逐个尝试、插件设置按插件作用域注入 —— 这些规则只在这里维护一份，
 * 两页看到的画面才不会走样。
 */
final class PluginPreviewFactory {

    private static final String TAG = "PluginPreviewFactory";

    private final Activity mActivity;
    private final String mPluginId;
    private final String mPreviewClass;
    private final String mPluginVkClass;

    private PluginPreviewFactory(
            Activity activity, String pluginId, String previewClass, String pluginVkClass) {
        mActivity = activity;
        mPluginId = pluginId;
        mPreviewClass = previewClass;
        mPluginVkClass = pluginVkClass;
    }

    /** 读插件 info；没有可用的预览实现时返回 null。 */
    static PluginPreviewFactory create(Activity activity, String pluginId) {
        if (pluginId == null) {
            return null;
        }
        JSONObject info = PluginResources.loadInfo(activity, pluginId);
        String previewClass = info != null ? info.optString("previewClass", null) : null;
        String pluginVkClass = info != null ? info.optString("pluginVk", null) : null;
        if (previewClass == null && pluginVkClass == null) {
            return null;
        }
        return new PluginPreviewFactory(activity, pluginId, previewClass, pluginVkClass);
    }

    /** 新建预览视图并塞进容器；建不起来返回 null。 */
    WallpaperPreview attach(FrameLayout container) {
        WallpaperPreview preview = createVulkanPreview();
        View view;
        if (preview != null) {
            view = (View) preview;
        } else {
            if (mPreviewClass == null) {
                return null;
            }
            GLESPreviewView gl = new GLESPreviewView(mActivity, this::createScene);
            view = gl;
            preview = gl;
        }
        view.setLayoutParams(new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.MATCH_PARENT, FrameLayout.LayoutParams.MATCH_PARENT));
        container.addView(view);
        return preview;
    }

    /**
     * GLES 场景工厂。插件构造器有三种写法（带 Context 的两种、不带的老写法），
     * 按顺序找到哪个用哪个。
     */
    GLESScene createScene(int width, int height) {
        if (mPreviewClass == null) {
            return null;
        }
        try {
            Class<?> clz = Class.forName(mPreviewClass);
            GLESScene scene;
            try {
                scene = (GLESScene) clz.getConstructor(int.class, int.class, Context.class)
                        .newInstance(width, height, mActivity);
            } catch (NoSuchMethodException e1) {
                try {
                    scene = (GLESScene) clz.getConstructor(Context.class, int.class, int.class)
                            .newInstance(mActivity, width, height);
                } catch (NoSuchMethodException e2) {
                    scene = (GLESScene)
                            clz.getConstructor(int.class, int.class).newInstance(width, height);
                }
            }
            injectPluginPrefs(scene);
            return scene;
        } catch (Exception e) {
            Log.w(TAG, "Failed to create preview scene", e);
            return null;
        }
    }

    /**
     * 开关打开时让插件交出它的 VK 预览；否则返回 null。
     *
     * 「能不能用 Vulkan」由插件自己判断 —— 预览视图与那个壁纸的
     * {@code nIsVulkanSupported()} 同一个包，只有它够得着。这里只负责读开关、实例化插件类。
     */
    private WallpaperPreview createVulkanPreview() {
        if (mPluginVkClass == null) {
            return null;
        }
        // 与 ProxyWallpaperService.loadPlugin 读的是同一份偏好（插件作用域）
        SharedPreferences prefs =
                mActivity.getSharedPreferences("plugin_" + mPluginId, Context.MODE_PRIVATE);
        if (!prefs.getBoolean("use_vulkan", false)) {
            return null;
        }
        try {
            WallpaperPlugin plugin = (WallpaperPlugin)
                    Class.forName(mPluginVkClass).getDeclaredConstructor().newInstance();
            View view = plugin.createVulkanPreview(mActivity, prefs);
            if (view instanceof WallpaperPreview) {
                return (WallpaperPreview) view;
            }
            if (view != null) {
                Log.w(TAG, "VK 预览视图没有实现 WallpaperPreview，忽略");
            }
        } catch (Exception e) {
            Log.w(TAG, "VK 预览建不起来，退回 OpenGL ES", e);
        }
        return null;
    }

    private void injectPluginPrefs(GLESScene scene) {
        PluginPrefsInjector.inject(
                scene,
                mActivity.getSharedPreferences("plugin_" + mPluginId, Context.MODE_PRIVATE),
                pluginId ->
                        mActivity.getSharedPreferences("plugin_" + pluginId, Context.MODE_PRIVATE));
    }
}
