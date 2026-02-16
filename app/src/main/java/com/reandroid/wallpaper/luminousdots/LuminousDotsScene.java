package com.reandroid.wallpaper.luminousdots;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.util.DisplayMetrics;
import android.util.Log;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.luminousdots.LuminousDotsRenderer;
import com.reandroid.wallpaper.luminousdots.classes.Const;

public class LuminousDotsScene extends GLESScene {
    private final Context mContext;
    private LuminousDotsRenderer mRenderer;
    private BroadcastReceiver mBatteryReceiver;
    private BroadcastReceiver mScreenOffReceiver;
    private boolean mSurfaceCreated;
    private boolean mPendingResize = true;
    private int mPendingWidth;
    private int mPendingHeight;

    public LuminousDotsScene(int width, int height, Context context) {
        super(width, height);
        mContext = context;
        if (width <= 0 || height <= 0) {
            DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
            mPendingWidth = dm.widthPixels;
            mPendingHeight = dm.heightPixels;
        } else {
            mPendingWidth = width;
            mPendingHeight = height;
        }
    }

    @Override
    protected void onCreate() {
        if (mRenderer == null) {
            mRenderer = new LuminousDotsRenderer(mContext);
            mRenderer.isSurfaceSettingOver = false;
        }
        mRenderer.isPreview = isPreview();
    }

    @Override
    public void start() {
        Log.d("LuminousDotsScene", "start() called, isPreview=" + isPreview());
        if (mRenderer == null) {
            Log.w("LuminousDotsScene", "Renderer is null, cannot start");
            return;
        }
        registerReceivers();
        mRenderer.isPreview = isPreview();
        mRenderer.isVisible = true;
        mRenderer.isSurfaceSettingOver = false;
        if (!mSurfaceCreated) {
            Log.d("LuminousDotsScene", "Surface not created yet, calling onSurfaceCreated");
            mRenderer.onSurfaceCreated(null, null);
            mSurfaceCreated = true;
            mPendingResize = true;
        } else {
            Log.d("LuminousDotsScene", "Surface already created");
        }
    }

    @Override
    public void stop() {
        unregisterReceivers();
        if (mRenderer != null) {
            mRenderer.isVisible = false;
            mRenderer.invisible(false);
        }
    }

    @Override
    public void release() {
        unregisterReceivers();
        if (mRenderer != null) {
            mRenderer.release();
        }
        mSurfaceCreated = false;
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (width <= 0 || height <= 0) {
            DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
            mPendingWidth = dm.widthPixels;
            mPendingHeight = dm.heightPixels;
        } else {
            mPendingWidth = width;
            mPendingHeight = height;
        }
        mPendingResize = true;
    }

    @Override
    public void drawFrame(long timeMs) {
        Log.d("LuminousDotsScene", "drawFrame called, timeMs=" + timeMs + ", mRenderer=" + (mRenderer != null));
        if (mRenderer == null) {
            Log.w("LuminousDotsScene", "Renderer is null, skipping drawFrame");
            return;
        }

        if (mPendingWidth <= 0 || mPendingHeight <= 0) {
            Log.d("LuminousDotsScene", "Pending size invalid, getting display metrics");
            DisplayMetrics dm = mContext.getResources().getDisplayMetrics();
            mPendingWidth = dm.widthPixels;
            mPendingHeight = dm.heightPixels;
            if (mPendingWidth <= 0 || mPendingHeight <= 0) {
                Log.w("LuminousDotsScene", "Display metrics also invalid, skipping");
                return;
            }
            mPendingResize = true;
        }

        if (mPendingResize) {
            Log.d("LuminousDotsScene", "Pending resize, calling onSurfaceChanged: " + mPendingWidth + "x" + mPendingHeight);
            mRenderer.onSurfaceChanged(null, mPendingWidth, mPendingHeight);
            mPendingResize = false;
        }
        Log.d("LuminousDotsScene", "Calling onDrawFrame");
        mRenderer.onDrawFrame(null);
    }

    private void registerReceivers() {
        if (mBatteryReceiver == null) {
            mBatteryReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (Intent.ACTION_BATTERY_CHANGED.equals(intent.getAction())) {
                        Const.batteryLevel = intent.getIntExtra("level", 0);
                    }
                }
            };
            IntentFilter batteryFilter = new IntentFilter();
            batteryFilter.addAction(Intent.ACTION_BATTERY_CHANGED);
            batteryFilter.addAction(Intent.ACTION_BATTERY_LOW);
            mContext.registerReceiver(mBatteryReceiver, batteryFilter);
        }

        if (mScreenOffReceiver == null) {
            mScreenOffReceiver = new BroadcastReceiver() {
                @Override
                public void onReceive(Context context, Intent intent) {
                    if (Intent.ACTION_SCREEN_OFF.equals(intent.getAction())
                            && mRenderer != null
                            && !isPreview()) {
                        mRenderer.onScreenOffEvent();
                    }
                }
            };
            mContext.registerReceiver(mScreenOffReceiver, new IntentFilter(Intent.ACTION_SCREEN_OFF));
        }
    }

    private void unregisterReceivers() {
        if (mBatteryReceiver != null) {
            try {
                mContext.unregisterReceiver(mBatteryReceiver);
            } catch (IllegalArgumentException ignored) {
            }
            mBatteryReceiver = null;
        }

        if (mScreenOffReceiver != null) {
            try {
                mContext.unregisterReceiver(mScreenOffReceiver);
            } catch (IllegalArgumentException ignored) {
            }
            mScreenOffReceiver = null;
        }
    }
}

