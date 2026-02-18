package com.reandroid.wallpaper.deepsea;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;

/* loaded from: classes.dex */
public class DeepSeaGL extends GLESScene implements SharedPreferences.OnSharedPreferenceChangeListener, SensorEventListener {
    public static final String KEY_BACKGROUND_IMAGE_TYPE = "backgroundimagetype";
    public static final String KEY_BACKGROUND_UPDATED = "deepsea_background_updated";
    public static final String PREFS_NAME = "deepsea";
    private BroadcastReceiver mBatteryReceiver;
    private Bitmap mCachedBackground;
    private DeepSeaContainer mContainer;
    private Sensor mGyro;
    private SharedPreferences mPrefs;
    private boolean mReceiversRegistered;
    private BroadcastReceiver mScreenReceiver;
    private SensorManager mSensorManager;

    @Override // android.hardware.SensorEventListener
    public void onAccuracyChanged(Sensor sensor, int i) {
    }

    public DeepSeaGL(int i, int i2) {
        super(i, i2);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext == null) {
            return;
        }
        if (this.mContainer == null) {
            DeepSeaContainer deepSeaContainer = new DeepSeaContainer(appContext);
            this.mContainer = deepSeaContainer;
            deepSeaContainer.initByteBuffer();
            this.mContainer.setViewMatrix();
            this.mContainer.setBackgroundImagePath(getCachePath(appContext));
        }
        if (this.mPrefs == null) {
            SharedPreferences sharedPreferences = appContext.getSharedPreferences(PREFS_NAME, 0);
            this.mPrefs = sharedPreferences;
            sharedPreferences.registerOnSharedPreferenceChangeListener(this);
        }
        if ("0".equals(this.mPrefs.getString(KEY_BACKGROUND_IMAGE_TYPE, "0"))) {
            this.mContainer.setCheckBitmap(null);
        } else {
            this.mContainer.setCheckBitmap(DeepSeaSettings.loadBitmap(getCachePath(appContext)));
        }
        onSharedPreferenceChanged(this.mPrefs, null);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        registerReceivers();
        DeepSeaContainer deepSeaContainer = this.mContainer;
        if (deepSeaContainer != null) {
            deepSeaContainer.screenOn();
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        unregisterReceivers();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        DeepSeaContainer deepSeaContainer = this.mContainer;
        if (deepSeaContainer != null) {
            deepSeaContainer.remove();
            this.mContainer = null;
        }
        SharedPreferences sharedPreferences = this.mPrefs;
        if (sharedPreferences != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
            this.mPrefs = null;
        }
        Bitmap bitmap = this.mCachedBackground;
        if (bitmap != null) {
            bitmap.recycle();
            this.mCachedBackground = null;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        DeepSeaContainer deepSeaContainer = this.mContainer;
        if (deepSeaContainer != null) {
            deepSeaContainer.setProjectionMatrix(i, i2);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        DeepSeaContainer deepSeaContainer = this.mContainer;
        if (deepSeaContainer == null) {
            return;
        }
        if (!deepSeaContainer.isInitShader()) {
            this.mContainer.initShader();
        }
        this.mContainer.draw();
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        if (this.mContainer == null || sharedPreferences == null) {
            return;
        }
        if (str == null || KEY_BACKGROUND_IMAGE_TYPE.equals(str) || KEY_BACKGROUND_UPDATED.equals(str)) {
            updateCachedBackground(sharedPreferences);
        }
        if (KEY_BACKGROUND_UPDATED.equals(str)) {
            this.mContainer.onSharedPreferenceChanged(sharedPreferences, KEY_BACKGROUND_IMAGE_TYPE);
        } else {
            this.mContainer.onSharedPreferenceChanged(sharedPreferences, str);
        }
    }

    @Override // android.hardware.SensorEventListener
    public void onSensorChanged(SensorEvent sensorEvent) {
        if (this.mContainer == null || sensorEvent == null || sensorEvent.values == null || sensorEvent.values.length < 3) {
            return;
        }
        float f = sensorEvent.values[2];
        if (f > 2.5f || f < -2.5f) {
            if (f > 0.0f) {
                f += 10.0f;
            }
            if (f < 0.0f) {
                f -= 10.0f;
            }
            this.mContainer.setByShake(-f);
        }
    }

    private void updateCachedBackground(SharedPreferences sharedPreferences) {
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext == null) {
            return;
        }
        if ("0".equals(sharedPreferences.getString(KEY_BACKGROUND_IMAGE_TYPE, "0"))) {
            Bitmap bitmap = this.mCachedBackground;
            if (bitmap != null) {
                bitmap.recycle();
                this.mCachedBackground = null;
            }
            this.mContainer.setCheckBitmap(null);
            return;
        }
        Bitmap bitmap2 = this.mCachedBackground;
        if (bitmap2 != null) {
            bitmap2.recycle();
            this.mCachedBackground = null;
        }
        Bitmap loadBitmap = DeepSeaSettings.loadBitmap(getCachePath(appContext));
        this.mCachedBackground = loadBitmap;
        this.mContainer.setCheckBitmap(loadBitmap);
    }

    private void registerReceivers() {
        Context appContext;
        Sensor sensor;
        if (this.mReceiversRegistered || (appContext = GLESWallpaper.getAppContext()) == null) {
            return;
        }
        if (this.mSensorManager == null) {
            SensorManager sensorManager = (SensorManager) appContext.getSystemService("sensor");
            this.mSensorManager = sensorManager;
            if (sensorManager != null) {
                this.mGyro = sensorManager.getDefaultSensor(4);
            }
        }
        SensorManager sensorManager2 = this.mSensorManager;
        if (sensorManager2 != null && (sensor = this.mGyro) != null) {
            sensorManager2.registerListener(this, sensor, 1);
        }
        this.mBatteryReceiver = new BroadcastReceiver() { // from class: com.reandroid.wallpaper.deepsea.DeepSeaGL.1
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (DeepSeaGL.this.mContainer == null || intent == null) {
                    return;
                }
                int i = 0;
                int intExtra = intent.getIntExtra("plugged", 0);
                int intExtra2 = intent.getIntExtra("level", 0);
                if (intExtra <= 0 && intExtra2 <= 30) {
                    i = intExtra2 > 15 ? 1 : 2;
                }
                DeepSeaGL.this.mContainer.setStateByBattery(i);
            }
        };
        this.mScreenReceiver = new BroadcastReceiver() { // from class: com.reandroid.wallpaper.deepsea.DeepSeaGL.2
            @Override // android.content.BroadcastReceiver
            public void onReceive(Context context, Intent intent) {
                if (DeepSeaGL.this.mContainer == null || intent == null) {
                    return;
                }
                String action = intent.getAction();
                if ("android.intent.action.SCREEN_OFF".equals(action)) {
                    DeepSeaGL.this.mContainer.screenOff();
                } else if ("android.intent.action.SCREEN_ON".equals(action)) {
                    DeepSeaGL.this.mContainer.screenOn();
                }
            }
        };
        appContext.registerReceiver(this.mBatteryReceiver, new IntentFilter("android.intent.action.BATTERY_CHANGED"));
        IntentFilter intentFilter = new IntentFilter();
        intentFilter.addAction("android.intent.action.SCREEN_OFF");
        intentFilter.addAction("android.intent.action.SCREEN_ON");
        appContext.registerReceiver(this.mScreenReceiver, intentFilter);
        this.mReceiversRegistered = true;
    }

    private void unregisterReceivers() {
        Context appContext;
        if (this.mReceiversRegistered && (appContext = GLESWallpaper.getAppContext()) != null) {
            SensorManager sensorManager = this.mSensorManager;
            if (sensorManager != null) {
                sensorManager.unregisterListener(this);
            }
            BroadcastReceiver broadcastReceiver = this.mBatteryReceiver;
            if (broadcastReceiver != null) {
                appContext.unregisterReceiver(broadcastReceiver);
                this.mBatteryReceiver = null;
            }
            BroadcastReceiver broadcastReceiver2 = this.mScreenReceiver;
            if (broadcastReceiver2 != null) {
                appContext.unregisterReceiver(broadcastReceiver2);
                this.mScreenReceiver = null;
            }
            this.mReceiversRegistered = false;
        }
    }

    private static String getCachePath(Context context) {
        if (context.getExternalCacheDir() != null) {
            return context.getExternalCacheDir().getAbsolutePath();
        }
        return context.getCacheDir().getAbsolutePath();
    }
}
