package com.reandroid.settings;

import android.animation.Animator;
import android.animation.AnimatorListenerAdapter;
import android.animation.ValueAnimator;
import android.content.pm.ActivityInfo;
import android.content.res.Configuration;
import android.os.Build;
import android.os.Bundle;
import android.view.MotionEvent;
import android.view.VelocityTracker;
import android.view.View;
import android.view.ViewConfiguration;
import android.view.Window;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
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
 *
 * 左右拖动模拟桌面翻页：手指跟随连续转动，松手后按速度/距离平滑归到整数页。
 * 不额外加任何控件。
 */
public class FullscreenPreviewActivity extends AppCompatActivity {

    public static final String EXTRA_PLUGIN_ID = "plugin_id";
    public static final String EXTRA_ORIENTATION = "orientation";

    /** 预览翻页的模拟页数：6 页对应场景里 6 块面板，每页正好 60°。 */
    private static final int PREVIEW_PAGES = 6;

    private static final long SNAP_DURATION_MS = 180L;
    private static final float FLING_VELOCITY = 700f;

    private WallpaperPreview mPreview;
    private int mPage;

    private float mDownX;
    private float mDownY;
    private float mStartPage;
    private float mDragPage;
    private boolean mTracking;
    private boolean mSwiping;
    private VelocityTracker mVelocityTracker;
    private ValueAnimator mSnapAnimator;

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
    public boolean dispatchTouchEvent(MotionEvent ev) {
        switch (ev.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                cancelSnap();
                mDownX = ev.getX();
                mDownY = ev.getY();
                mStartPage = mPage;
                mDragPage = mPage;
                mTracking = true;
                mSwiping = false;
                if (mVelocityTracker == null) {
                    mVelocityTracker = VelocityTracker.obtain();
                } else {
                    mVelocityTracker.clear();
                }
                mVelocityTracker.addMovement(ev);
                break;
            case MotionEvent.ACTION_MOVE:
                if (mVelocityTracker != null) mVelocityTracker.addMovement(ev);
                if (mTracking) {
                    float dx = ev.getX() - mDownX;
                    float dy = ev.getY() - mDownY;
                    float slop = ViewConfiguration.get(this).getScaledTouchSlop();
                    if (!mSwiping && Math.abs(dx) > slop && Math.abs(dx) > Math.abs(dy) * 1.2f) {
                        mSwiping = true;
                    }
                    if (mSwiping) {
                        int width = Math.max(1, getResources().getDisplayMetrics().widthPixels);
                        mDragPage = clampPage(mStartPage - dx / width);
                        feedPage(mDragPage);
                    }
                }
                break;
            case MotionEvent.ACTION_UP:
                if (mVelocityTracker != null) mVelocityTracker.addMovement(ev);
                if (mTracking && mSwiping) {
                    float vx = mVelocityTracker != null ? mVelocityTracker.getXVelocity() : 0f;
                    snapTo(pickTargetPage(vx));
                }
                endTracking();
                break;
            case MotionEvent.ACTION_CANCEL:
                if (mTracking && mSwiping) {
                    snapTo(Math.round(mDragPage));
                }
                endTracking();
                break;
            default:
                if (mVelocityTracker != null) mVelocityTracker.addMovement(ev);
                break;
        }
        return super.dispatchTouchEvent(ev);
    }

    /** 松手后的目标页：有速度时至少跨一页，否则按拖动距离四舍五入。 */
    private int pickTargetPage(float velocityX) {
        int rounded = Math.round(mDragPage);
        if (Math.abs(velocityX) <= FLING_VELOCITY) {
            return rounded;
        }
        if (velocityX < 0f) {
            // 向左滑 = 下一页
            return Math.max(rounded, (int) Math.floor(mDragPage) + 1);
        }
        return Math.min(rounded, (int) Math.ceil(mDragPage) - 1);
    }

    private void snapTo(int targetPage) {
        int target = Math.max(0, Math.min(PREVIEW_PAGES - 1, targetPage));
        mPage = target;
        if (mDragPage == target) {
            feedPage(target);
            return;
        }
        cancelSnap();
        ValueAnimator animator = ValueAnimator.ofFloat(mDragPage, target);
        animator.setDuration(SNAP_DURATION_MS);
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(a -> feedPage((float) a.getAnimatedValue()));
        animator.addListener(new AnimatorListenerAdapter() {
            @Override
            public void onAnimationEnd(Animator animation) {
                feedPage(target);
            }
        });
        animator.start();
        mSnapAnimator = animator;
    }

    private void cancelSnap() {
        if (mSnapAnimator != null) {
            mSnapAnimator.cancel();
            mSnapAnimator = null;
        }
    }

    private void endTracking() {
        mTracking = false;
        mSwiping = false;
        if (mVelocityTracker != null) {
            mVelocityTracker.recycle();
            mVelocityTracker = null;
        }
    }

    private void feedPage(float page) {
        if (mPreview != null) {
            mPreview.setPreviewScroll(clampPage(page), PREVIEW_PAGES);
        }
    }

    private static float clampPage(float page) {
        return Math.max(0f, Math.min(PREVIEW_PAGES - 1, page));
    }

    @Override
    protected void onResume() {
        super.onResume();
        reapplyPage();
    }

    @Override
    public void onConfigurationChanged(Configuration newConfig) {
        super.onConfigurationChanged(newConfig);
        // 横竖屏切换会重建 surface 和场景，恢复后把当前页重新推给预览。
        reapplyPage();
    }

    private void reapplyPage() {
        if (mPreview == null || mPage == 0) {
            return;
        }
        View decor = getWindow().getDecorView();
        decor.postDelayed(
                () -> {
                    if (mPreview != null) {
                        mPreview.setPreviewScroll(mPage, PREVIEW_PAGES);
                    }
                },
                300L);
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
        cancelSnap();
        endTracking();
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
