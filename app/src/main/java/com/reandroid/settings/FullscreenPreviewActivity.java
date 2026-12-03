package com.reandroid.settings;

import android.content.pm.ActivityInfo;
import android.os.Build;
import android.os.Bundle;
import android.view.Window;
import android.view.WindowManager;
import android.widget.FrameLayout;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

import com.reandroid.plugin.ProxyWallpaperService;
import com.reandroid.plugin.WallpaperPreview;
import com.reandroid.wallpaper.R;

/**
 * 纯壁纸全屏预览：没有工具栏、抽屉和系统栏，画面铺满整块屏幕。
 *
 * 从设置页长按壁纸名进入，横向/纵向由调用方指定。只预览、不设置壁纸，
 * 返回键退出。方向变化由 Manifest 的 configChanges 吃掉，surface 原地 resize。
 */
public class FullscreenPreviewActivity extends AppCompatActivity {

    public static final String EXTRA_PLUGIN_ID = "plugin_id";
    public static final String EXTRA_ORIENTATION = "orientation";

    private WallpaperPreview mPreview;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        String pluginId = getIntent().getStringExtra(EXTRA_PLUGIN_ID);
        if (pluginId == null) {
            pluginId = ProxyWallpaperService.getActivePlugin(this);
        }
        PluginPreviewFactory factory = PluginPreviewFactory.create(this, pluginId);
        if (factory == null) {
            finish();
            return;
        }

        setContentView(R.layout.activity_fullscreen_preview);
        int orientation = getIntent()
                .getIntExtra(EXTRA_ORIENTATION, ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED);
        if (orientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
            setRequestedOrientation(orientation);
        }
        enterFullscreen();

        FrameLayout container = findViewById(R.id.fullscreen_container);
        mPreview = factory.attach(container);
        if (mPreview == null) {
            finish();
        }
    }

    @Override
    protected void onStop() {
        if (mPreview != null) {
            mPreview.stopRenderer();
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mPreview != null) {
            mPreview.stopRenderer();
            mPreview = null;
        }
        super.onDestroy();
    }

    private void enterFullscreen() {
        Window window = getWindow();
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            WindowManager.LayoutParams attrs = window.getAttributes();
            attrs.layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES;
            window.setAttributes(attrs);
        }
        // 内容画到状态栏/导航栏下面，再把系统栏藏起来：三大金刚键的位置也被壁纸盖住。
        WindowCompat.setDecorFitsSystemWindows(window, false);
        WindowInsetsControllerCompat controller =
                WindowCompat.getInsetsController(window, window.getDecorView());
        controller.setSystemBarsBehavior(
                WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        controller.hide(WindowInsetsCompat.Type.systemBars());
    }
}
