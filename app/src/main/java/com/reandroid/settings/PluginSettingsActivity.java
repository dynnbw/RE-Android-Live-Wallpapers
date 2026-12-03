package com.reandroid.settings;

import android.content.Intent;
import android.content.pm.ActivityInfo;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.reandroid.gles.GLESScene;
import com.reandroid.plugin.PluginResources;
import com.reandroid.plugin.PluginSettingsFragment;
import com.reandroid.plugin.ProxyWallpaperService;
import com.reandroid.wallpaper.R;

import org.json.JSONObject;

/**
 * 全屏壁纸预览 + 底部抽屉设置。
 * 入口：应用内磁贴点按（extra EXTRA_PLUGIN_ID）或系统壁纸预览设置齿轮（读取当前激活插件）。
 */
public class PluginSettingsActivity extends AppCompatActivity
        implements PluginSettingsFragment.PreviewHost {

    public static final String EXTRA_PLUGIN_ID = "plugin_id";

    private String mPluginId;
    private FrameLayout mPreviewContainer;
    /** 容器里那块视图；渲染控制走 {@link #mPreview}。 */
    private android.view.View mPreviewView;

    /** 与之配套的渲染控制（GL 与 VK 两种实现）。 */
    private com.reandroid.plugin.WallpaperPreview mPreview;

    /** 预览的构建器；设置页与全屏预览页共用同一套规则。 */
    private PluginPreviewFactory mPreviewFactory;

    private boolean mPreviewStopped;
    private SettingsToolbarHelper mToolbarHelper;

    /** 标题栏里的壁纸名，长按时用来拼「全屏预览（壁纸名）」。 */
    private String mWallpaperTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wallpaper_preview);
        SystemBars.applyLightStatusBar(this);

        // 与主设置页一致：挂接支持 ActionBar，返回箭头 + 标题（setTitle 经此渲染）
        androidx.appcompat.widget.Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        // 天气按钮 + 溢出菜单（全局帧率/重置所有/关于）+ 调试入口，与主设置页共用控制器
        mToolbarHelper = new SettingsToolbarHelper(this, toolbar);
        mToolbarHelper.setup();

        mPluginId = getIntent().getStringExtra(EXTRA_PLUGIN_ID);
        if (mPluginId == null) {
            mPluginId = ProxyWallpaperService.getActivePlugin(this);
        }
        if (mPluginId == null) {
            finish();
            return;
        }

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        mPreviewFactory = PluginPreviewFactory.create(this, mPluginId);
        JSONObject info = PluginResources.loadInfo(this, mPluginId);
        mWallpaperTitle = PluginResources.resolveLabel(this, mPluginId, info);
        setTitle(mWallpaperTitle);
        if (!attachTitleLongPress(toolbar)) {
            // 标题 View 由 Toolbar 在 setTitle 时创建，个别版本要等一次布局才挂得上。
            toolbar.post(() -> attachTitleLongPress(toolbar));
        }

        // 抽屉顶部的壁纸描述（来自该壁纸 language/<locale>.json 的 desc）
        TextView description = findViewById(R.id.sheet_description);
        if (description != null) {
            JSONObject language = PluginResources.loadLanguageForLocale(this, mPluginId);
            String text = language != null ? language.optString("desc", "") : "";
            description.setText(text);
            description.setVisibility(
                    text.isEmpty() ? android.view.View.GONE : android.view.View.VISIBLE);
        }

        mPreviewContainer = findViewById(R.id.preview_container);
        createPreviewView();

        PluginSettingsFragment fragment = (PluginSettingsFragment)
                getSupportFragmentManager().findFragmentById(R.id.settings_container);
        if (fragment == null) {
            fragment = PluginSettingsFragment.newInstance(mPluginId);
            getSupportFragmentManager()
                    .beginTransaction()
                    .add(R.id.settings_container, fragment)
                    .commit();
        }
        fragment.setPreviewHost(this);
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (mToolbarHelper != null) mToolbarHelper.onStart();
        if (mPreviewStopped) {
            createPreviewView(); // 重新挂载视图，surfaceCreated 触发渲染线程重启
        }
    }

    @Override
    protected void onStop() {
        if (mToolbarHelper != null) mToolbarHelper.onStop();
        if (mPreview != null) {
            mPreview.stopRenderer();
            mPreviewStopped = true;
        }
        super.onStop();
    }

    @Override
    protected void onDestroy() {
        if (mToolbarHelper != null) mToolbarHelper.onDestroy();
        if (mPreview != null) {
            mPreview.stopRenderer();
            mPreviewView = null;
            mPreview = null;
        }
        super.onDestroy();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        if (mToolbarHelper != null) {
            mToolbarHelper.onCreateOptionsMenu(menu);
            return true;
        }
        return super.onCreateOptionsMenu(menu);
    }

    @Override
    public boolean onPrepareOptionsMenu(Menu menu) {
        if (mToolbarHelper != null) mToolbarHelper.onPrepareOptionsMenu(menu);
        return super.onPrepareOptionsMenu(menu);
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (mToolbarHelper != null && mToolbarHelper.onOptionsItemSelected(item)) {
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    public boolean onSupportNavigateUp() {
        finish();
        return true;
    }

    @Override
    public void onBackPressed() {
        BottomSheetPanel sheet = findViewById(R.id.bottom_sheet);
        if (sheet != null && sheet.collapseToPeek()) {
            return; // 抽屉展开时返回键先收起
        }
        super.onBackPressed();
    }

    // ==================== 标题长按：全屏预览 ====================

    /**
     * 给工具栏标题挂长按。AppCompat 的 Toolbar 不暴露标题 View，只能按文本找它。
     *
     * @return 找到并挂上返回 true；标题还没建出来时返回 false，由调用方 post 重试一次
     */
    private boolean attachTitleLongPress(Toolbar toolbar) {
        if (mWallpaperTitle == null || mWallpaperTitle.isEmpty()) {
            return true;
        }
        for (int i = 0; i < toolbar.getChildCount(); i++) {
            View child = toolbar.getChildAt(i);
            if (child instanceof TextView) {
                TextView text = (TextView) child;
                if (mWallpaperTitle.contentEquals(text.getText())) {
                    text.setOnLongClickListener(v -> {
                        showFullscreenPreviewDialog();
                        return true;
                    });
                    return true;
                }
            }
        }
        return false;
    }

    /** 长按壁纸名：选横屏或竖屏，交给独立的全屏预览页。 */
    private void showFullscreenPreviewDialog() {
        if (isFinishing()) {
            return;
        }
        String[] items = {
            getString(R.string.preview_fullscreen_landscape),
            getString(R.string.preview_fullscreen_portrait),
        };
        new AlertDialog.Builder(this, R.style.ThemeOverlay_WallpaperSettings_AppCompatDialog)
                .setTitle(getString(R.string.preview_fullscreen_title, mWallpaperTitle))
                .setItems(
                        items,
                        (dialog, which) -> openFullscreenPreview(
                                which == 0
                                        ? ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
                                        : ActivityInfo.SCREEN_ORIENTATION_PORTRAIT))
                .show();
    }

    private void openFullscreenPreview(int orientation) {
        startActivity(new Intent(this, FullscreenPreviewActivity.class)
                .putExtra(FullscreenPreviewActivity.EXTRA_PLUGIN_ID, mPluginId)
                .putExtra(FullscreenPreviewActivity.EXTRA_ORIENTATION, orientation));
    }

    // ==================== PreviewHost ====================

    @Override
    public GLESScene createScene(int width, int height) {
        return mPreviewFactory != null ? mPreviewFactory.createScene(width, height) : null;
    }

    @Override
    public Object getScene() {
        return mPreview != null ? mPreview.getScene() : null;
    }

    @Override
    public void refreshPreview() {
        runOnUiThread(this::createPreviewView);
    }

    /** 建预览。绑定哪套渲染器、场景怎么造，统一交给 {@link PluginPreviewFactory}。 */
    private void createPreviewView() {
        if (mPreviewContainer == null) return;
        if (mPreviewView != null) {
            mPreviewContainer.removeView(mPreviewView);
            if (mPreview != null) mPreview.stopRenderer();
            mPreviewView = null;
            mPreview = null;
        }

        if (mPreviewFactory == null) return;
        mPreview = mPreviewFactory.attach(mPreviewContainer);
        mPreviewView = mPreview != null ? (android.view.View) mPreview : null;
        mPreviewStopped = false;
    }
}
