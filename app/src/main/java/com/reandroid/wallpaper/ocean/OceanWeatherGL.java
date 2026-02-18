package com.reandroid.wallpaper.ocean;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.reandroid.wallpaper.BuildConfig;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.musicvis.GLTextureUtils;
import com.reandroid.wallpaper.weather.WeatherCondition;
import com.reandroid.wallpaper.weather.WeatherManager;
import com.reandroid.wallpaper.weather.WeatherState;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Calendar;

/* loaded from: classes.dex */
public class OceanWeatherGL extends GLESScene {
    private static final float FOV = 45.0f;
    private static final int MAX_FRAME = 1600;
    private int mCapCover;
    private boolean mClearOn;
    private int mCloudA01;
    private int mCloudA02;
    private int mCloudA03;
    private float mCloudAX1;
    private float mCloudAX2;
    private float mCloudAX3;
    private float mCloudAX4;
    private int mCloudB01;
    private int mCloudB02;
    private int mCloudB03;
    private float mCloudBX1;
    private float mCloudBX2;
    private float mCloudBX3;
    private float mCloudBX4;
    private float mCloudBX5;
    private float mCloudBX6;
    private float mCloudBX7;
    private int mCloudLightA1;
    private int mCloudLightA2;
    private int mCloudLightA3;
    private int mCloudLightB1;
    private int mCloudLightB2;
    private int mCloudLightB3;
    private int[] mCloudLightDuration;
    private int[] mCloudLightNum;
    private int[] mCloudLightPos;
    private int[] mCloudLightStart;
    private int mCloudcover;
    private int mColorHandle;
    private WeatherCondition mCondition;
    private float mFillScaleY;
    private int mFog01;
    private int mFog02;
    private float mFrameAccumulator;
    private int mFrameCnt;
    private int mFrostC;
    private int mFrostE;
    private int mFrostF;
    private boolean mGlReady;
    private int mIce;
    private boolean mIsNight;
    private float mLandscape;
    private WeatherCondition mLastCondition;
    private boolean mLastNight;
    private long mLastTimeMs;
    private int mLightning1;
    private int mLightning2;
    private int mLightning3;
    private final float[] mMVPMatrix;
    private int mMatrixHandle;
    private int mMeteor;
    private float mMeteorAlpha;
    private int mMeteorInitCnt;
    private float mMeteorScale;
    private float mMeteorX;
    private float mMeteorY;
    private final float[] mModelMatrix;
    private int mMoon;
    private int mNightcover;
    private float mOffset;
    private int mPositionHandle;
    private SharedPreferences mPrefs;
    private boolean mPreviewActive;
    private int mPreviewIndex;
    private long mPreviewNextMs;
    private int mProgram;
    private final float[] mProjectionMatrix;
    private int mRain1;
    private int mRain2;
    private int mRain3;
    private int mRain4;
    private boolean mRainOn;
    private int[] mRaindrop1;
    private float[] mRaindrop1Scale;
    private int[] mRaindrop1Start;
    private float[] mRaindrop1X;
    private float[] mRaindrop1Y;
    private int[] mRaindrop2;
    private float[] mRaindrop2Scale;
    private int[] mRaindrop2Start;
    private float[] mRaindrop2X;
    private float[] mRaindrop2Y;
    private FloatBuffer mRectOneToFourBuffer;
    private FloatBuffer mRectOneToTwoBuffer;
    private int mSamplerHandle;
    private int mSkyA;
    private int mSkyB;
    private int mSkyC;
    private int mSkyD;
    private int mSkyFlash;
    private int mSkyG;
    private int mSkyStars;
    private int mSnow1;
    private float[] mSnow1Scale;
    private float[] mSnow1X;
    private float[] mSnow1Y;
    private int mSnow2;
    private float[] mSnow2Scale;
    private float[] mSnow2X;
    private float[] mSnow2Y;
    private int mSnow3;
    private float[] mSnow3Scale;
    private float[] mSnow3X;
    private float[] mSnow3Y;
    private int mSnow4;
    private final int mSnowCount1;
    private final int mSnowCount2;
    private final int mSnowCount3;
    private boolean mSnowOn;
    private int mStar;
    private float[] mStarAlpha;
    private boolean[] mStarDraw;
    private int[] mStarDuration;
    private int[] mStarStart;
    private int mSun1;
    private int mSun2;
    private int mSun3;
    private int mSun4;
    private int mSunInitCnt;
    private FloatBuffer mTexBuffer;
    private int mTexCoordHandle;
    private int[] mThunderDuration;
    private int[] mThunderNum;
    private boolean mThunderOn;
    private float[] mThunderScale;
    private int[] mThunderStart;
    private float[] mThunderX;
    private float[] mThunderY;
    private FloatBuffer mVertexBuffer;
    private int mWatercover1;
    private int mWatercover2;
    private int mWatercover3;
    private int mWatercover4;
    private int mWaterdrop;
    private int[] mWave;
    private int mWaveBack;
    private WeatherManager mWeatherManager;
    private static final float[] STAR_X = {1.0f, -1.7f, 1.2f, -1.5f, -4.5f, -6.1f, -7.5f};
    private static final float[] STAR_Y = {5.4f, 4.5f, 3.2f, 3.0f, 4.7f, 5.2f, 4.8f};
    private static final float[] STAR_SIZE = {0.1f, 0.1f, 0.08f, 0.1f, 0.08f, 0.08f, 0.1f};

    public OceanWeatherGL(int i, int i2) {
        super(i, i2);
        this.mProjectionMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mGlReady = false;
        this.mOffset = 1.25f;
        this.mLandscape = 1.0f;
        this.mFillScaleY = 1.0f;
        this.mFrameCnt = 0;
        this.mFrameAccumulator = 0.0f;
        this.mLastTimeMs = 0L;
        this.mCondition = WeatherCondition.D1_CLEAR;
        this.mIsNight = false;
        this.mLastCondition = WeatherCondition.D1_CLEAR;
        this.mLastNight = false;
        this.mPreviewActive = false;
        this.mPreviewIndex = 0;
        this.mPreviewNextMs = 0L;
        this.mClearOn = false;
        this.mRainOn = false;
        this.mSnowOn = false;
        this.mThunderOn = false;
        this.mMeteorX = 0.0f;
        this.mMeteorY = 0.0f;
        this.mMeteorScale = 0.0f;
        this.mMeteorAlpha = 0.0f;
        this.mMeteorInitCnt = 0;
        this.mSunInitCnt = 0;
        this.mCloudAX1 = 0.0f;
        this.mCloudAX2 = 0.0f;
        this.mCloudAX3 = 0.0f;
        this.mCloudAX4 = 0.0f;
        this.mCloudBX1 = 0.0f;
        this.mCloudBX2 = 0.0f;
        this.mCloudBX3 = 0.0f;
        this.mCloudBX4 = 0.0f;
        this.mCloudBX5 = 0.0f;
        this.mCloudBX6 = 0.0f;
        this.mCloudBX7 = 0.0f;
        this.mSnowCount1 = 10;
        this.mSnowCount2 = 150;
        this.mSnowCount3 = 400;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        initMemory();
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext != null) {
            this.mPrefs = PreferenceManager.getDefaultSharedPreferences(appContext);
            this.mWeatherManager = new WeatherManager(appContext, new WeatherManager.Listener() { // from class: com.reandroid.wallpaper.ocean.OceanWeatherGL$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.weather.WeatherManager.Listener
                public final void onWeatherUpdated(WeatherState weatherState) {
                    OceanWeatherGL.this.onWeatherUpdated(weatherState);
                }
            });
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        WeatherManager weatherManager;
        if (!isPreview() && (weatherManager = this.mWeatherManager) != null) {
            weatherManager.start();
        } else {
            initPreviewCycle();
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        WeatherManager weatherManager = this.mWeatherManager;
        if (weatherManager != null) {
            weatherManager.stop();
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        if (this.mGlReady) {
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            updateProjection();
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mOffset = f * 2.5f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (!this.mGlReady) {
            initGl();
        }
        if (this.mLastTimeMs == 0) {
            this.mLastTimeMs = j;
        }
        long j2 = j - this.mLastTimeMs;
        this.mLastTimeMs = j;
        float f = this.mFrameAccumulator + (j2 / (shouldFastAnimate() ? 16.666f : 40.0f));
        this.mFrameAccumulator = f;
        int i = (int) f;
        if (i > 0) {
            this.mFrameAccumulator = f - i;
            int i2 = this.mFrameCnt + i;
            this.mFrameCnt = i2;
            if (i2 > MAX_FRAME) {
                this.mFrameCnt = 0;
            }
        }
        if (isPreview()) {
            updatePreviewCycle(j);
        }
        updateWeatherFlags();
        GLES20.glClear(16640);
        GLES20.glBlendFunc(1, 771);
        drawObjects();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        if (this.mGlReady) {
            GLES20.glDeleteTextures(52, new int[]{this.mSkyA, this.mSkyB, this.mSkyC, this.mSkyD, this.mSkyG, this.mSkyStars, this.mCloudA01, this.mCloudA02, this.mCloudA03, this.mCloudB01, this.mCloudB02, this.mCloudB03, this.mCloudLightA1, this.mCloudLightA2, this.mCloudLightA3, this.mCloudLightB1, this.mCloudLightB2, this.mCloudLightB3, this.mSun1, this.mSun2, this.mSun3, this.mSun4, this.mStar, this.mMeteor, this.mMoon, this.mWatercover1, this.mWatercover2, this.mWatercover3, this.mWatercover4, this.mNightcover, this.mCapCover, this.mFog01, this.mFog02, this.mIce, this.mRain1, this.mRain2, this.mRain3, this.mRain4, this.mWaterdrop, this.mCloudcover, this.mFrostC, this.mFrostE, this.mFrostF, this.mSnow1, this.mSnow2, this.mSnow3, this.mSnow4, this.mSkyFlash, this.mLightning1, this.mLightning2, this.mLightning3, this.mWaveBack}, 0);
            int[] iArr = this.mWave;
            if (iArr != null) {
                GLES20.glDeleteTextures(iArr.length, iArr, 0);
            }
            int[] iArr2 = this.mRaindrop1;
            if (iArr2 != null) {
                GLES20.glDeleteTextures(iArr2.length, iArr2, 0);
            }
            int[] iArr3 = this.mRaindrop2;
            if (iArr3 != null) {
                GLES20.glDeleteTextures(iArr3.length, iArr3, 0);
            }
        }
    }

    private void initGl() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.ocean_weather_vs), RawResourceLoader.readRawText(this.mResources, R.raw.ocean_weather_fs));
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uTexture");
        float[] readRawFloatArray = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.ocean_quad_vertices);
        float[] readRawFloatArray2 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.ocean_rect_one_to_two_vertices);
        float[] readRawFloatArray3 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.ocean_rect_one_to_four_vertices);
        float[] readRawFloatArray4 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.ocean_quad_tex);
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(readRawFloatArray.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mVertexBuffer = asFloatBuffer;
        asFloatBuffer.put(readRawFloatArray).position(0);
        FloatBuffer asFloatBuffer2 = ByteBuffer.allocateDirect(readRawFloatArray2.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mRectOneToTwoBuffer = asFloatBuffer2;
        asFloatBuffer2.put(readRawFloatArray2).position(0);
        FloatBuffer asFloatBuffer3 = ByteBuffer.allocateDirect(readRawFloatArray3.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mRectOneToFourBuffer = asFloatBuffer3;
        asFloatBuffer3.put(readRawFloatArray3).position(0);
        FloatBuffer asFloatBuffer4 = ByteBuffer.allocateDirect(readRawFloatArray4.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mTexBuffer = asFloatBuffer4;
        asFloatBuffer4.put(readRawFloatArray4).position(0);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        GLES20.glEnable(3042);
        updateProjection();
        loadTextures();
        this.mGlReady = true;
    }

    private void updateProjection() {
        float f;
        this.mLandscape = this.mWidth < this.mHeight ? 1.0f : 2.0f;
        float f2 = this.mWidth / this.mHeight;
        this.mFillScaleY = f2 < 0.5625f ? 0.5625f / f2 : 1.0f;
        if (this.mWidth >= this.mHeight || f2 >= 0.5625f) {
            f = FOV;
        } else {
            double tan = Math.tan(Math.toRadians(45.0d) / 2.0d);
            double d = f2 / 0.5625f;
            Double.isNaN(d);
            f = (float) Math.toDegrees(Math.atan(tan * d) * 2.0d);
        }
        Matrix.perspectiveM(this.mProjectionMatrix, 0, f, f2, 0.1f, 40.0f);
    }

    private void loadTextures() {
        this.mSkyA = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sky);
        this.mSkyB = GLTextureUtils.loadTexture(this.mResources, R.drawable.b_sky);
        this.mSkyC = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_sky);
        this.mSkyD = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_sky);
        this.mSkyG = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_sky);
        this.mSkyStars = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_sky_stars);
        this.mCloudA01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_01);
        this.mCloudA02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_02);
        this.mCloudA03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_03);
        this.mCloudB01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_01);
        this.mCloudB02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_02);
        this.mCloudB03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_03);
        this.mCloudLightA1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_01);
        this.mCloudLightA2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_02);
        this.mCloudLightA3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_03);
        this.mCloudLightB1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_01);
        this.mCloudLightB2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_02);
        this.mCloudLightB3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_03);
        this.mSun1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_01);
        this.mSun2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_02);
        this.mSun3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_03);
        this.mSun4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.ocean_a_sun_04);
        this.mStar = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_star);
        this.mMeteor = GLTextureUtils.loadTexture(this.mResources, R.drawable.ocean_d_meteor);
        this.mMoon = GLTextureUtils.loadTexture(this.mResources, R.drawable.ocean_d_moon);
        this.mWatercover1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_watercover_01);
        this.mWatercover2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_watercover_02);
        this.mWatercover3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_watercover_03);
        this.mWatercover4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_watercover_04);
        this.mNightcover = GLTextureUtils.loadTexture(this.mResources, R.drawable.nightcover_01);
        this.mCapCover = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_cap_01);
        this.mFog01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.fog_01);
        this.mFog02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.fog_02);
        this.mIce = GLTextureUtils.loadTexture(this.mResources, R.drawable.ice);
        this.mRain1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_01);
        this.mRain2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_02);
        this.mRain3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_03);
        this.mRain4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_04);
        this.mWaterdrop = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_waterdrop);
        this.mCloudcover = GLTextureUtils.loadTexture(this.mResources, R.drawable.ocean_c_cloudcover);
        this.mFrostC = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_frost);
        this.mFrostE = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_frost);
        this.mFrostF = GLTextureUtils.loadTexture(this.mResources, R.drawable.f_frost);
        this.mSnow1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_01);
        this.mSnow2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_02);
        this.mSnow3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_03);
        this.mSnow4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_04);
        this.mSkyFlash = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_sky_flash);
        this.mLightning1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_01);
        this.mLightning2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_02);
        this.mLightning3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_03);
        this.mWaveBack = GLTextureUtils.loadTexture(this.mResources, R.drawable.sand);
        this.mWave = new int[32];
        int i = 0;
        while (i < 32) {
            int i2 = i + 1;
            this.mWave[i] = GLTextureUtils.loadTexture(this.mResources, this.mResources.getIdentifier(String.format("sea_a_%02d", Integer.valueOf(i2)), "drawable", BuildConfig.APPLICATION_ID));
            i = i2;
        }
        this.mRaindrop1 = new int[25];
        this.mRaindrop2 = new int[25];
        for (int i3 = 0; i3 < 25; i3++) {
            int identifier = this.mResources.getIdentifier(String.format("waterdrop_a_%d", Integer.valueOf(i3)), "drawable", BuildConfig.APPLICATION_ID);
            int identifier2 = this.mResources.getIdentifier(String.format("waterdrop_b_%d", Integer.valueOf(i3)), "drawable", BuildConfig.APPLICATION_ID);
            this.mRaindrop1[i3] = GLTextureUtils.loadTexture(this.mResources, identifier);
            this.mRaindrop2[i3] = GLTextureUtils.loadTexture(this.mResources, identifier2);
        }
    }

    private void initMemory() {
        this.mStarDraw = new boolean[7];
        this.mStarAlpha = new float[7];
        this.mStarStart = new int[7];
        this.mStarDuration = new int[7];
        this.mThunderStart = new int[40];
        this.mThunderDuration = new int[40];
        this.mThunderNum = new int[40];
        this.mThunderScale = new float[40];
        this.mThunderX = new float[40];
        this.mThunderY = new float[40];
        this.mCloudLightStart = new int[20];
        this.mCloudLightNum = new int[20];
        this.mCloudLightPos = new int[20];
        this.mCloudLightDuration = new int[20];
        this.mRaindrop1Start = new int[8];
        this.mRaindrop1X = new float[8];
        this.mRaindrop1Y = new float[8];
        this.mRaindrop1Scale = new float[8];
        this.mRaindrop2Start = new int[8];
        this.mRaindrop2X = new float[8];
        this.mRaindrop2Y = new float[8];
        this.mRaindrop2Scale = new float[8];
        this.mSnow1X = new float[10];
        this.mSnow1Y = new float[10];
        this.mSnow1Scale = new float[10];
        this.mSnow2X = new float[150];
        this.mSnow2Y = new float[150];
        this.mSnow2Scale = new float[150];
        this.mSnow3X = new float[400];
        this.mSnow3Y = new float[400];
        this.mSnow3Scale = new float[400];
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onWeatherUpdated(WeatherState weatherState) {
        applyWeatherState(weatherState);
    }

    private void applyWeatherState(WeatherState weatherState) {
        if (weatherState == null) {
            return;
        }
        this.mCondition = weatherState.condition;
        this.mIsNight = weatherState.isNight;
    }

    private void updateWeatherFlags() {
        WeatherCondition weatherCondition = this.mCondition;
        if (weatherCondition == this.mLastCondition && this.mIsNight == this.mLastNight) {
            return;
        }
        this.mClearOn = weatherCondition == WeatherCondition.D1_CLEAR;
        this.mRainOn = this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D9_SLEET;
        this.mSnowOn = this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET;
        this.mThunderOn = this.mCondition == WeatherCondition.D6_THUNDERSTORMS;
        this.mLastCondition = this.mCondition;
        this.mLastNight = this.mIsNight;
    }

    private boolean shouldFastAnimate() {
        return this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET;
    }

    private void drawObjects() {
        if (isPreview()) {
            this.mOffset = 1.25f;
        }
        drawSpriteRectOneToTwo(selectSkyTexture(), (-2.0f) + ((1.5f - this.mOffset) * 5.0f), 4.7f, -30.0f, this.mLandscape * 3.8f, this.mFillScaleY * 3.5f, 0.0f, 1.0f);
        if (this.mCondition == WeatherCondition.D1_CLEAR && this.mIsNight) {
            drawSpriteRectOneToFour(this.mSkyStars, 2.2f + ((1.5f - this.mOffset) * 5.0f), 7.0f, -29.9f, this.mLandscape * 2.3f, 2.3f, 0.0f, 1.0f);
        }
        if (this.mCondition == WeatherCondition.D1_CLEAR || this.mCondition == WeatherCondition.D2_CLOUDY || this.mCondition == WeatherCondition.D8_ICE_COLD) {
            if (!this.mIsNight) {
                if (this.mCondition == WeatherCondition.D1_CLEAR) {
                    float f = (((1.5f - this.mOffset) * 5.0f) * 0.2f) - 3.0f;
                    drawSprite(this.mSun1, f, 5.5f, -28.0f, 1.0f, 1.0f, this.mFrameCnt * 0.45f, 1.0f);
                    drawSprite(this.mSun2, f, 5.5f, -28.0f, 1.0f, 1.0f, this.mFrameCnt * 0.225f, 1.0f);
                    drawSprite(this.mSun3, f, 5.5f, -28.0f, 1.0f, 1.0f, this.mFrameCnt * (-0.45f), 1.0f);
                }
            } else {
                if (this.mCondition != WeatherCondition.D2_CLOUDY) {
                    drawSprite(this.mMoon, ((1.5f - this.mOffset) * 5.0f) + 3.2f, 7.0f, -28.5f, this.mLandscape * 0.25f, 0.25f, 0.0f, 1.0f);
                }
                if (this.mCondition != WeatherCondition.D2_CLOUDY) {
                    updateStars();
                    updateMeteor();
                }
            }
        }
        drawClouds();
        drawWaves();
        drawSunlight();
        drawWaterCover();
        drawFogIce();
        drawRain();
        drawFrost();
        drawSnow();
        drawThunder();
    }

    private int selectSkyTexture() {
        if (this.mIsNight) {
            return this.mSkyD;
        }
        switch (AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()]) {
            case 1:
                return this.mSkyA;
            case 2:
            case 3:
            case 4:
                return this.mSkyB;
            case 5:
            case 6:
            case 7:
                return this.mSkyC;
            default:
                return this.mSkyG;
        }
    }

    /* renamed from: com.reandroid.wallpaper.ocean.OceanWeatherGL$1, reason: invalid class name */
    static /* synthetic */ class AnonymousClass1 {
        static final /* synthetic */ int[] $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition;

        static {
            int[] iArr = new int[WeatherCondition.values().length];
            $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition = iArr;
            try {
                iArr[WeatherCondition.D1_CLEAR.ordinal()] = 1;
            } catch (NoSuchFieldError unused) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D2_CLOUDY.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D4_FOG.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D8_ICE_COLD.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D5_RAIN_SHOWERS.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D7_FLURRIES_SNOW.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D9_SLEET.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D3_DREARY.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D6_THUNDERSTORMS.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }

    private int selectCloudATexture() {
        int i = AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()];
        if (i == 1) {
            return this.mCloudA01;
        }
        if (i == 8) {
            return this.mCloudA03;
        }
        return this.mCloudA02;
    }

    private int selectCloudBTexture() {
        int i = AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()];
        if (i == 1) {
            return this.mCloudB01;
        }
        if (i == 8) {
            return this.mCloudB03;
        }
        return this.mCloudB02;
    }

    private void updateStars() {
        int i = 0;
        if (this.mFrameCnt % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION == 0 || this.mClearOn) {
            if (this.mClearOn) {
                while (i < 7) {
                    this.mStarDraw[i] = true;
                    this.mStarStart[i] = this.mFrameCnt % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
                    this.mStarAlpha[i] = 0.0f;
                    this.mStarDuration[i] = (int) ((Math.random() * 20.0d) + 30.0d);
                    i++;
                }
                return;
            }
            for (int i2 = 0; i2 < 7; i2++) {
                this.mStarDraw[i2] = Math.random() > 0.2d;
                this.mStarStart[i2] = (int) (Math.random() * 100.0d);
                this.mStarAlpha[i2] = 0.0f;
                this.mStarDuration[i2] = (int) ((Math.random() * 20.0d) + 30.0d);
            }
            return;
        }
        while (i < 7) {
            if (this.mStarDraw[i]) {
                int i3 = this.mFrameCnt;
                int i4 = i3 % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
                int i5 = this.mStarStart[i];
                if (i4 > i5) {
                    int i6 = i3 % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
                    int i7 = this.mStarDuration[i];
                    if (i6 < i5 + i7) {
                        float[] fArr = this.mStarAlpha;
                        float f = fArr[i];
                        if (f < 1.0f) {
                            double d = f;
                            Double.isNaN(d);
                            fArr[i] = (float) (d + 0.04d);
                        }
                    } else if (i3 % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION < i5 + (i7 * 2)) {
                        float[] fArr2 = this.mStarAlpha;
                        float f2 = fArr2[i];
                        if (f2 > 0.0f) {
                            double d2 = f2;
                            Double.isNaN(d2);
                            fArr2[i] = (float) (d2 - 0.04d);
                        }
                    }
                    int i8 = this.mStar;
                    float f3 = STAR_X[i] + ((1.5f - this.mOffset) * 5.0f);
                    float f4 = STAR_Y[i];
                    float f5 = this.mLandscape;
                    float f6 = STAR_SIZE[i];
                    drawSprite(i8, f3, f4, -28.0f, f5 * f6, f6, 0.0f, this.mStarAlpha[i]);
                }
            }
            i++;
        }
    }

    private void updateMeteor() {
        if (this.mFrameCnt % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION == 0 || this.mClearOn) {
            if (this.mClearOn) {
                this.mMeteorX = 9.0f;
                this.mMeteorY = 10.0f;
                this.mMeteorScale = 0.4f;
                this.mMeteorInitCnt = 0;
                this.mMeteorAlpha = 1.0f;
            } else if (this.mMeteorInitCnt > 199) {
                this.mMeteorX = (float) ((Math.random() * 6.0d) + 5.0d);
                this.mMeteorY = (float) ((Math.random() * 8.0d) + 8.0d);
                this.mMeteorScale = ((float) (Math.random() * 0.2d)) + 0.2f;
                this.mMeteorAlpha = 1.0f;
            }
            this.mClearOn = false;
            return;
        }
        int i = this.mMeteorInitCnt;
        if (i < 200) {
            this.mMeteorInitCnt = i + 1;
        }
        double d = this.mMeteorX;
        Double.isNaN(d);
        float f = (float) (d - 0.45d);
        this.mMeteorX = f;
        double d2 = this.mMeteorY;
        Double.isNaN(d2);
        float f2 = (float) (d2 - 0.3d);
        this.mMeteorY = f2;
        float f3 = this.mMeteorScale * 0.98f;
        this.mMeteorScale = f3;
        this.mMeteorAlpha *= 0.9f;
        drawSprite(this.mMeteor, f + ((1.5f - this.mOffset) * 5.0f), f2, -28.0f, this.mLandscape * f3, f3, 0.0f, 1.0f);
    }

    private void drawClouds() {
        int selectCloudATexture = selectCloudATexture();
        int selectCloudBTexture = selectCloudBTexture();
        if ((this.mCondition == WeatherCondition.D1_CLEAR || this.mCondition == WeatherCondition.D8_ICE_COLD) && !this.mIsNight) {
            int i = this.mFrameCnt;
            if (i < 300) {
                double d = i;
                Double.isNaN(d);
                this.mCloudAX3 = (float) ((d * (-0.025d)) - 13.0d);
            } else {
                double d2 = i;
                Double.isNaN(d2);
                this.mCloudAX3 = (float) ((d2 * (-0.025d)) + 27.0d);
            }
            if (i < 360) {
                double d3 = i;
                Double.isNaN(d3);
                this.mCloudAX1 = (float) ((d3 * (-0.025d)) - 11.0d);
            } else {
                double d4 = i;
                Double.isNaN(d4);
                this.mCloudAX1 = (float) ((d4 * (-0.025d)) + 29.0d);
            }
            if (i < 300) {
                double d5 = i;
                Double.isNaN(d5);
                this.mCloudBX3 = (float) ((d5 * (-0.025d)) - 9.0d);
            } else {
                double d6 = i;
                Double.isNaN(d6);
                this.mCloudBX3 = (float) ((d6 * (-0.025d)) + 31.0d);
            }
            if (i < 900) {
                double d7 = i;
                Double.isNaN(d7);
                this.mCloudBX2 = (float) ((d7 * (-0.025d)) + 2.0d);
            } else {
                double d8 = i;
                Double.isNaN(d8);
                this.mCloudBX2 = (float) ((d8 * (-0.025d)) + 42.0d);
            }
            if (i < 940) {
                double d9 = i;
                Double.isNaN(d9);
                this.mCloudBX1 = (float) ((d9 * (-0.025d)) + 8.0d);
            } else {
                double d10 = i;
                Double.isNaN(d10);
                this.mCloudBX1 = (float) ((d10 * (-0.025d)) + 48.0d);
            }
            if (i < 900) {
                double d11 = i;
                Double.isNaN(d11);
                this.mCloudAX2 = (float) ((d11 * (-0.025d)) + 6.0d);
            } else {
                double d12 = i;
                Double.isNaN(d12);
                this.mCloudAX2 = (float) ((d12 * (-0.025d)) + 46.0d);
            }
            drawSpriteRectOneToTwo(selectCloudATexture, this.mCloudAX3 + ((1.5f - this.mOffset) * 5.0f), 6.0f, -27.0f, this.mLandscape * 1.3f, 1.3f, 0.0f, 0.6f);
            drawSpriteRectOneToTwo(selectCloudATexture, this.mCloudAX1 + ((1.5f - this.mOffset) * 5.0f), 1.0f, -27.0f, this.mLandscape * 2.0f, 2.0f, 0.0f, 0.6f);
            drawSpriteRectOneToTwo(selectCloudBTexture, this.mCloudBX3 + ((1.5f - this.mOffset) * 5.0f), 3.8f, -26.0f, this.mLandscape * 1.3f, 1.3f, 0.0f, 0.7f);
            drawSpriteRectOneToTwo(selectCloudBTexture, this.mCloudBX2 + ((1.5f - this.mOffset) * 5.0f), 3.8f, -26.0f, this.mLandscape * 1.2f, 1.2f, 0.0f, 0.9f);
            drawSpriteRectOneToTwo(selectCloudBTexture, this.mCloudBX1 + ((1.5f - this.mOffset) * 5.0f), -0.2f, -26.0f, this.mLandscape * 1.6f, 1.6f, 0.0f, 0.3f);
            drawSpriteRectOneToTwo(selectCloudATexture, this.mCloudAX2 + ((1.5f - this.mOffset) * 5.0f), 4.7f, -27.0f, this.mLandscape * 1.1f, 1.1f, 0.0f, 0.8f);
            return;
        }
        if (this.mCondition == WeatherCondition.D2_CLOUDY || this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D4_FOG || this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            boolean z = this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET;
            int i2 = this.mFrameCnt;
            if (i2 < 360) {
                double d13 = i2;
                Double.isNaN(d13);
                this.mCloudAX1 = (float) ((d13 * (-0.025d)) - 14.0d);
            } else {
                double d14 = i2;
                Double.isNaN(d14);
                this.mCloudAX1 = (float) ((d14 * (-0.025d)) + 26.0d);
            }
            if (i2 < 1100) {
                double d15 = i2;
                Double.isNaN(d15);
                this.mCloudBX1 = (float) ((d15 * (-0.025d)) + 7.0d);
            } else {
                double d16 = i2;
                Double.isNaN(d16);
                this.mCloudBX1 = (float) ((d16 * (-0.025d)) + 47.0d);
            }
            if (i2 < 400) {
                double d17 = i2;
                Double.isNaN(d17);
                this.mCloudBX2 = (float) ((d17 * (-0.025d)) - 10.0d);
            } else {
                double d18 = i2;
                Double.isNaN(d18);
                this.mCloudBX2 = (float) ((d18 * (-0.025d)) + 30.0d);
            }
            if (i2 < 600) {
                double d19 = i2;
                Double.isNaN(d19);
                this.mCloudAX2 = (float) ((d19 * (-0.025d)) - 3.5d);
            } else {
                double d20 = i2;
                Double.isNaN(d20);
                this.mCloudAX2 = (float) ((d20 * (-0.025d)) + 36.5d);
            }
            if (i2 < 850) {
                double d21 = i2;
                Double.isNaN(d21);
                this.mCloudAX3 = (float) ((d21 * (-0.025d)) + 2.5d);
            } else {
                double d22 = i2;
                Double.isNaN(d22);
                this.mCloudAX3 = (float) ((d22 * (-0.025d)) + 42.5d);
            }
            if (i2 < 650) {
                double d23 = i2;
                Double.isNaN(d23);
                this.mCloudBX3 = (float) ((d23 * (-0.025d)) - 4.0d);
            } else {
                double d24 = i2;
                Double.isNaN(d24);
                this.mCloudBX3 = (float) ((d24 * (-0.025d)) + 36.0d);
            }
            if (i2 < 800) {
                double d25 = i2;
                Double.isNaN(d25);
                this.mCloudBX4 = (float) ((d25 * (-0.025d)) - 5.0d);
            } else {
                double d26 = i2;
                Double.isNaN(d26);
                this.mCloudBX4 = (float) ((d26 * (-0.025d)) + 35.0d);
            }
            if (i2 < 300) {
                double d27 = i2;
                Double.isNaN(d27);
                this.mCloudBX5 = (float) ((d27 * (-0.025d)) - 15.0d);
            } else {
                double d28 = i2;
                Double.isNaN(d28);
                this.mCloudBX5 = (float) ((d28 * (-0.025d)) + 25.0d);
            }
            if (i2 < 110) {
                double d29 = i2;
                Double.isNaN(d29);
                this.mCloudBX6 = (float) ((d29 * (-0.025d)) - 20.0d);
            } else {
                double d30 = i2;
                Double.isNaN(d30);
                this.mCloudBX6 = (float) ((d30 * (-0.025d)) + 20.0d);
            }
            if (i2 < 1000) {
                double d31 = i2;
                Double.isNaN(d31);
                this.mCloudBX7 = (float) ((d31 * (-0.025d)) + 5.0d);
            } else {
                double d32 = i2;
                Double.isNaN(d32);
                this.mCloudBX7 = (float) ((d32 * (-0.025d)) + 45.0d);
            }
            float f = z ? 0.2f : 0.0f;
            float f2 = 0.9f - f;
            drawSpriteColoredRectOneToTwo(selectCloudATexture, this.mCloudAX1 + ((1.5f - this.mOffset) * 5.0f), 5.5f, -27.0f, this.mLandscape * 2.0f, 2.2f, 0.0f, f2, f2, f2, 0.9f);
            float f3 = this.mIsNight ? 0.9f : 0.8f;
            float f4 = f3 - f;
            drawSpriteColoredRectOneToTwo(selectCloudATexture, this.mCloudAX2 + ((1.5f - this.mOffset) * 5.0f), 4.8f, -27.3f, this.mLandscape * 1.8f, 1.8f, 0.0f, f4, f4, f4, f3);
            float f5 = this.mIsNight ? 1.0f : 0.8f;
            float f6 = f5 - f;
            drawSpriteColoredRectOneToTwo(selectCloudATexture, this.mCloudAX3 + ((1.5f - this.mOffset) * 5.0f), 2.0f, -27.5f, this.mLandscape * 1.4f, 1.4f, 0.0f, f6, f6, f6, f5);
            float f7 = this.mIsNight ? 0.9f : 0.7f;
            float f8 = f7 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX3 + ((1.5f - this.mOffset) * 5.0f), 3.2f, -27.4f, this.mLandscape * 1.4f, 1.6f, 0.0f, f8, f8, f8, f7);
            float f9 = this.mIsNight ? 1.0f : 0.9f;
            float f10 = f9 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX1 + ((1.5f - this.mOffset) * 5.0f), 6.2f, -26.9f, this.mLandscape * 2.7f, 2.5f, 0.0f, f10, f10, f10, f9);
            float f11 = 0.9f - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX2 + ((1.5f - this.mOffset) * 5.0f), 7.2f, -27.1f, this.mLandscape * 1.7f, 1.7f, 0.0f, f11, f11, f11, 0.9f);
            float f12 = this.mIsNight ? 0.9f : 0.4f;
            float f13 = f12 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX4 + ((1.5f - this.mOffset) * 5.0f), 0.2f, -27.6f, this.mLandscape * 1.6f, 1.6f, 0.0f, f13, f13, f13, f12);
            float f14 = this.mIsNight ? 0.8f : 0.4f;
            float f15 = f14 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX5 + ((1.5f - this.mOffset) * 5.0f), 0.3f, -27.7f, this.mLandscape * 1.9f, 1.9f, 0.0f, f15, f15, f15, f14);
            float f16 = this.mIsNight ? 0.9f : 0.7f;
            float f17 = f16 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX6 + ((1.5f - this.mOffset) * 5.0f), -0.2f, -27.8f, this.mLandscape * 2.2f, 2.2f, 0.0f, f17, f17, f17, f16);
            float f18 = this.mIsNight ? 0.8f : 0.6f;
            float f19 = f18 - f;
            drawSpriteColoredRectOneToTwo(selectCloudBTexture, this.mCloudBX7 + ((1.5f - this.mOffset) * 5.0f), 0.4f, -27.9f, this.mLandscape * 1.8f, 1.8f, 0.0f, f19, f19, f19, f18);
            if (this.mCondition == WeatherCondition.D6_THUNDERSTORMS) {
                drawCloudLights();
            }
        }
    }

    private void drawCloudLights() {
        float f;
        float f2;
        float f3;
        float random;
        int i;
        if (this.mThunderOn || this.mFrameCnt % 400 == 0) {
            for (int i2 = 0; i2 < 20; i2++) {
                this.mCloudLightStart[i2] = (int) (Math.random() * 390.0d);
                this.mCloudLightDuration[i2] = (int) (Math.random() * 20.0d);
                this.mCloudLightNum[i2] = (int) (Math.random() * 9.0d);
                this.mCloudLightPos[i2] = (int) (Math.random() * 3.0d);
            }
            if (this.mThunderOn) {
                int[] iArr = this.mCloudLightStart;
                iArr[0] = 5;
                int[] iArr2 = this.mCloudLightDuration;
                iArr2[0] = 10;
                int[] iArr3 = this.mCloudLightNum;
                iArr3[0] = 5;
                int[] iArr4 = this.mCloudLightPos;
                iArr4[0] = 2;
                iArr[1] = 15;
                iArr2[1] = 15;
                iArr3[1] = 6;
                iArr4[1] = 1;
                iArr[2] = 20;
                iArr2[2] = 20;
                iArr3[2] = 7;
                iArr4[2] = 3;
            }
            this.mThunderOn = false;
            return;
        }
        for (int i3 = 0; i3 < 20; i3++) {
            int i4 = this.mFrameCnt;
            int i5 = i4 % 400;
            int i6 = this.mCloudLightStart[i3];
            if (i5 > i6) {
                int i7 = i4 % 400;
                int i8 = this.mCloudLightDuration[i3];
                if (i7 < i6 + i8) {
                    float f4 = 1.2f;
                    switch (this.mCloudLightNum[i3]) {
                        case 0:
                            f = this.mCloudAX1;
                            f2 = 5.5f;
                            f4 = 2.2f;
                            break;
                        case 1:
                            f = this.mCloudAX2;
                            f2 = 6.0f;
                            f4 = 1.5f;
                            break;
                        case 2:
                            f = this.mCloudAX3;
                            f2 = 3.5f;
                            break;
                        case 3:
                            f = this.mCloudBX1;
                            f2 = 6.5f;
                            f4 = 2.0f;
                            break;
                        case 4:
                            f = this.mCloudBX2;
                            f2 = 8.0f;
                            break;
                        case 5:
                            f = this.mCloudBX3;
                            f2 = 5.8f;
                            f4 = 1.0f;
                            break;
                        case 6:
                            f = this.mCloudBX4;
                            f2 = 1.8f;
                            f4 = 1.6f;
                            break;
                        case 7:
                            f = this.mCloudBX5;
                            f2 = 0.8f;
                            f4 = 2.2f;
                            break;
                        case 8:
                            f = this.mCloudBX6;
                            f2 = 0.5f;
                            break;
                        default:
                            f = 0.0f;
                            f2 = 0.0f;
                            f4 = 0.0f;
                            break;
                    }
                    if (i4 % 400 < i6 + (i8 * 0.5f)) {
                        f3 = f2;
                        random = (((float) Math.random()) * 0.4f) + 0.6f;
                    } else {
                        f3 = f2;
                        random = (((float) Math.random()) * 0.4f) + 0.0f;
                    }
                    float f5 = random;
                    int i9 = this.mCloudLightPos[i3];
                    if (i9 >= 0 && i9 <= 2) {
                        if (this.mCloudLightNum[i3] < 3) {
                            if (i9 == 0) {
                                i = this.mCloudLightA1;
                            } else if (i9 == 1) {
                                i = this.mCloudLightA2;
                            } else {
                                i = this.mCloudLightA3;
                            }
                        } else if (i9 == 0) {
                            i = this.mCloudLightB1;
                        } else if (i9 == 1) {
                            i = this.mCloudLightB2;
                        } else {
                            i = this.mCloudLightB3;
                        }
                        drawSpriteRectOneToTwo(i, ((1.5f - this.mOffset) * 5.0f) + f, f3, -26.0f, this.mLandscape * f4, f4, 0.0f, f5);
                    }
                }
            }
        }
    }

    private void drawWaves() {
        drawSprite(this.mWaveBack, (1.25f - this.mOffset) * 5.0f, -6.2f, -22.0f, this.mLandscape * 1.6f, 0.6f, 0.0f, 1.0f);
        float f = ((1.25f - (this.mOffset / 5.0f)) * 5.0f) - 5.0f;
        int i = this.mFrameCnt % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
        if (i < 54) {
            drawSprite(this.mWave[(i / 3) + 4], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
            return;
        }
        if (i < 84) {
            int i2 = i - 54;
            drawSprite(this.mWave[(i / 3) + 4], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
            drawSprite(this.mWave[(i2 / 3) + 10], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, i2 / 30.0f);
            return;
        }
        if (i < 108) {
            drawSprite(this.mWave[((i - 54) / 3) + 10], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
            return;
        }
        if (i < 120) {
            int i3 = i - 108;
            drawSprite(this.mWave[((i - 54) / 3) + 10], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
            drawSprite(this.mWave[i3 / 3], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, i3 / 12.0f);
            return;
        }
        if (i < 188) {
            drawSprite(this.mWave[(i - AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR) / 3], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
            return;
        }
        int i4 = i - 188;
        drawSprite(this.mWave[(i - AppCompatDelegate.FEATURE_SUPPORT_ACTION_BAR) / 3], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, 1.0f);
        drawSprite(this.mWave[i4 / 3], f, -4.3f, -21.5f, this.mLandscape * 0.825f, 0.37f, 0.0f, i4 / 12.0f);
    }

    private void drawSunlight() {
        if (this.mCondition == WeatherCondition.D1_CLEAR && !this.mIsNight && this.mClearOn) {
            float f = (this.mFrameCnt + 50) % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
            float f2 = f < 100.0f ? 2.0f - (f / 100.0f) : ((f - 100.0f) / 100.0f) + 1.0f;
            drawSprite(this.mSun4, (((1.5f - this.mOffset) * 5.0f) * 0.15f) - 2.4f, 3.75f, -20.5f, this.mLandscape * f2 * 0.6f, f2 * 0.6f, f * (-1.8f), (float) Math.sqrt(f2 - 1.0f));
            int i = this.mSunInitCnt + 1;
            this.mSunInitCnt = i;
            if (i <= 400 || f != 100.0f) {
                return;
            }
            this.mClearOn = false;
            this.mSunInitCnt = 0;
        }
    }

    private void drawWaterCover() {
        if (this.mCondition == WeatherCondition.D1_CLEAR) {
            if (this.mIsNight) {
                drawSprite(this.mWatercover1, 0.0f + ((1.5f - this.mOffset) * 5.0f), -4.95f, -21.0f, this.mLandscape * 3.2f, 3.6f, 0.0f, 0.8f);
                return;
            }
            return;
        }
        if (this.mCondition == WeatherCondition.D2_CLOUDY || this.mCondition == WeatherCondition.D4_FOG || this.mCondition == WeatherCondition.D8_ICE_COLD) {
            if (!this.mIsNight) {
                drawSprite(this.mWatercover2, ((1.5f - this.mOffset) * 5.0f) - 1.5f, -3.3f, -21.0f, this.mLandscape * 3.0f, 2.75f, 0.0f, 0.8f);
                return;
            } else {
                drawSprite(this.mWatercover1, 0.0f + ((1.5f - this.mOffset) * 5.0f), -4.95f, -21.0f, this.mLandscape * 3.2f, 3.6f, 0.0f, 0.8f);
                drawSprite(this.mCapCover, 0.0f, -0.5f, -20.3f, this.mLandscape * 0.63f, 1.05f, 0.0f, 0.2f);
                return;
            }
        }
        if (this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            if (!this.mIsNight) {
                drawSprite(selectWatercoverStorm(), ((1.5f - this.mOffset) * 5.0f) - 1.5f, -4.95f, -21.0f, this.mLandscape * 3.0f, 3.6f, 0.0f, 0.8f);
            } else {
                drawSprite(this.mWatercover1, 0.0f + ((1.5f - this.mOffset) * 5.0f), -4.95f, -21.0f, this.mLandscape * 3.2f, 3.6f, 0.0f, 0.8f);
                drawSprite((this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D6_THUNDERSTORMS) ? this.mCapCover : this.mNightcover, 0.0f, -0.5f, -20.3f, this.mLandscape * 0.63f, 1.05f, 0.0f, 0.2f);
            }
        }
    }

    private int selectWatercoverStorm() {
        if (this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            return this.mWatercover4;
        }
        return this.mWatercover3;
    }

    private void drawFogIce() {
        if (this.mCondition == WeatherCondition.D4_FOG) {
            drawSprite(this.mIsNight ? this.mFog02 : this.mFog01, 0.0f, -0.5f, -20.0f, this.mLandscape * 0.65f, 1.05f, 0.0f, 1.0f);
        }
        if (this.mCondition == WeatherCondition.D8_ICE_COLD) {
            drawSprite(this.mIce, 0.0f, -0.5f, -20.0f, this.mLandscape * 0.65f, 1.05f, 0.0f, 1.0f);
        }
    }

    private void drawRain() {
        if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D9_SLEET) {
            int i = this.mRain1;
            int i2 = this.mFrameCnt % 4;
            if (i2 == 1) {
                i = this.mRain2;
            } else if (i2 == 2) {
                i = this.mRain3;
            } else if (i2 == 3) {
                i = this.mRain4;
            }
            drawSprite(i, 0.0f, 0.0f, -20.5f, this.mLandscape * 1.5f, 1.5f, 0.0f, 1.0f);
            drawSprite(this.mCloudcover, 0.0f, 7.2f, -25.0f, this.mLandscape * 2.0f, 2.0f, 0.0f, 1.0f);
            if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D9_SLEET) {
                drawSprite(this.mWaterdrop, -0.15f, -0.3f, -20.0f, this.mLandscape * 0.6f, this.mFillScaleY * 1.1f, 0.0f, 1.0f);
                if (this.mRainOn || this.mFrameCnt % 400 == 0) {
                    for (int i3 = 1; i3 < 8; i3++) {
                        this.mRaindrop1Start[i3] = (int) ((Math.random() * 300.0d) + 50.0d);
                        this.mRaindrop2Start[i3] = (int) ((Math.random() * 300.0d) + 50.0d);
                        this.mRaindrop1X[i3] = (float) ((Math.random() * 8.0d) - 4.0d);
                        this.mRaindrop1Y[i3] = (float) (Math.random() * 3.0d);
                        this.mRaindrop2X[i3] = (float) ((Math.random() * 8.0d) - 4.0d);
                        this.mRaindrop2Y[i3] = (float) (Math.random() * 3.0d);
                        this.mRaindrop1Scale[i3] = (float) ((Math.random() * 0.5d) + 0.5d);
                        this.mRaindrop2Scale[i3] = (float) ((Math.random() * 0.5d) + 0.5d);
                    }
                    int[] iArr = this.mRaindrop1Start;
                    int i4 = this.mFrameCnt;
                    iArr[2] = i4 + 20;
                    this.mRaindrop2Start[2] = i4 + 55;
                    this.mRaindrop1X[2] = -1.5f;
                    this.mRaindrop1Y[2] = -1.0f;
                    this.mRaindrop2X[2] = 3.0f;
                    this.mRaindrop2Y[2] = -0.5f;
                    this.mRaindrop1Scale[2] = 1.0f;
                    this.mRaindrop2Scale[2] = 1.0f;
                    this.mRainOn = false;
                }
                for (int i5 = 0; i5 < 8; i5++) {
                    int i6 = this.mFrameCnt;
                    int i7 = i6 % 400;
                    int i8 = this.mRaindrop1Start[i5];
                    if (i7 > i8 && i6 % 400 < i8 + 100) {
                        int i9 = this.mRaindrop1[((i6 % 400) - i8) / 4];
                        float f = this.mRaindrop1X[i5];
                        float f2 = this.mRaindrop1Y[i5];
                        float f3 = this.mRaindrop1Scale[i5];
                        drawSprite(i9, f, f2, -19.5f, f3 * 0.11f * this.mLandscape, 0.45f * f3, 0.0f, 1.0f);
                    }
                    int i10 = this.mFrameCnt;
                    int i11 = i10 % 400;
                    int i12 = this.mRaindrop2Start[i5];
                    if (i11 > i12 && i10 % 400 < i12 + 100) {
                        int i13 = this.mRaindrop2[((i10 % 400) - i12) / 4];
                        float f4 = this.mRaindrop2X[i5];
                        float f5 = this.mRaindrop2Y[i5];
                        float f6 = this.mRaindrop2Scale[i5];
                        drawSprite(i13, f4, f5, -19.5f, this.mLandscape * 0.11f * f6, 0.9f * f6, 0.0f, 1.0f);
                    }
                }
            }
        }
    }

    private void drawFrost() {
        if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            if (this.mCondition == WeatherCondition.D9_SLEET) {
                drawSprite(this.mFrostF, -0.1f, -0.5f, -20.3f, this.mLandscape * 0.65f, 1.05f, 0.0f, 1.0f);
            } else if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS) {
                drawSprite(this.mFrostC, 0.0f, -0.5f, -20.3f, this.mLandscape * 0.63f, 1.05f, 0.0f, 1.0f);
            } else {
                drawSprite(this.mFrostE, 0.0f, -0.5f, -20.3f, this.mLandscape * 0.63f, 1.05f, 0.0f, 1.0f);
            }
        }
    }

    private void drawSnow() {
        if (this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            if (this.mSnowOn) {
                for (int i = 0; i < 10; i++) {
                    this.mSnow1X[i] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow1Y[i] = ((float) (Math.random() * 16.0d)) - 8.0f;
                    this.mSnow1Scale[i] = ((int) (Math.random() * 100.0d)) % 2 == 0 ? 1.0f : 0.5f;
                }
                for (int i2 = 0; i2 < 150; i2++) {
                    this.mSnow2X[i2] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow2Y[i2] = ((float) (Math.random() * 16.0d)) - 8.0f;
                    int random = ((int) (Math.random() * 100.0d)) % 3;
                    if (random == 0) {
                        this.mSnow2Scale[i2] = 1.0f;
                    } else if (random == 1) {
                        this.mSnow2Scale[i2] = 0.7f;
                    } else {
                        this.mSnow2Scale[i2] = 0.5f;
                    }
                }
                for (int i3 = 0; i3 < 400; i3++) {
                    this.mSnow3X[i3] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow3Y[i3] = ((float) (Math.random() * 16.0d)) - 8.0f;
                    int random2 = ((int) (Math.random() * 100.0d)) % 4;
                    if (random2 == 0) {
                        this.mSnow3Scale[i3] = 1.0f;
                    } else if (random2 == 1) {
                        this.mSnow3Scale[i3] = 0.5f;
                    } else if (random2 == 2) {
                        this.mSnow3Scale[i3] = 0.3f;
                    } else {
                        this.mSnow3Scale[i3] = 0.2f;
                    }
                }
                this.mSnowOn = false;
                return;
            }
            int i4 = 0;
            for (int i5 = 10; i4 < i5; i5 = 10) {
                float[] fArr = this.mSnow1Y;
                float f = fArr[i4];
                if (f < -8.0f) {
                    this.mSnow1X[i4] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow1Y[i4] = 9.0f;
                    this.mSnow1Scale[i4] = ((int) (Math.random() * 100.0d)) % 2 == 0 ? 1.0f : 0.5f;
                } else {
                    fArr[i4] = f - 0.04f;
                }
                float f2 = this.mCondition == WeatherCondition.D9_SLEET ? -22.0f : -20.0f;
                float f3 = this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow1Scale[i4] / 2.0f : this.mSnow1Scale[i4];
                int i6 = this.mSnow1;
                float f4 = (this.mSnow1X[i4] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f5 = this.mSnow1Y[i4];
                float f6 = this.mSnow1Scale[i4];
                drawSprite(i6, f4, f5, f2, 0.1f * f6 * this.mLandscape, 0.1f * f6, 0.225f * this.mFrameCnt, f3);
                i4++;
            }
            int i7 = 0;
            for (int i8 = 150; i7 < i8; i8 = 150) {
                float[] fArr2 = this.mSnow2Y;
                float f7 = fArr2[i7];
                if (f7 < -8.0f) {
                    this.mSnow2X[i7] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow2Y[i7] = 9.0f;
                    int random3 = ((int) (Math.random() * 100.0d)) % 3;
                    if (random3 == 0) {
                        this.mSnow2Scale[i7] = 1.0f;
                    } else if (random3 == 1) {
                        this.mSnow2Scale[i7] = 0.7f;
                    } else {
                        this.mSnow2Scale[i7] = 0.5f;
                    }
                } else {
                    fArr2[i7] = f7 - 0.02f;
                }
                float f8 = this.mCondition == WeatherCondition.D9_SLEET ? -22.5f : -20.0f;
                float f9 = this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow2Scale[i7] / 2.0f : this.mSnow2Scale[i7];
                int i9 = this.mSnow2;
                float f10 = (this.mSnow2X[i7] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f11 = this.mSnow2Y[i7];
                float f12 = this.mSnow2Scale[i7];
                int i10 = i7;
                drawSprite(i9, f10, f11, f8, f12 * 0.02f * this.mLandscape, f12 * 0.02f, 0.0f, f9);
                if ((i10 & 273) == 1 && this.mCondition != WeatherCondition.D9_SLEET) {
                    drawSprite(this.mSnow4, (this.mSnow2X[i10] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f, this.mSnow2Y[i10] + 1.0f, -21.0f, 0.35f, 0.35f, 0.0f, 0.8f);
                }
                i7 = i10 + 1;
            }
            for (int i11 = 0; i11 < 400; i11++) {
                float[] fArr3 = this.mSnow3Y;
                float f13 = fArr3[i11];
                if (f13 < -8.0f) {
                    this.mSnow3X[i11] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow3Y[i11] = 9.0f;
                    int random4 = ((int) (Math.random() * 100.0d)) % 4;
                    if (random4 == 0) {
                        this.mSnow3Scale[i11] = 1.0f;
                    } else if (random4 == 1) {
                        this.mSnow3Scale[i11] = 0.5f;
                    } else if (random4 == 2) {
                        this.mSnow3Scale[i11] = 0.3f;
                    } else {
                        this.mSnow3Scale[i11] = 0.2f;
                    }
                } else {
                    fArr3[i11] = f13 - 0.01f;
                }
                float f14 = this.mCondition == WeatherCondition.D9_SLEET ? -23.0f : -20.0f;
                float f15 = this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow3Scale[i11] / 2.0f : this.mSnow3Scale[i11];
                int i12 = this.mSnow3;
                float f16 = (this.mSnow3X[i11] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f17 = this.mSnow3Y[i11];
                float f18 = this.mSnow3Scale[i11];
                drawSprite(i12, f16, f17, f14, f18 * 0.01f * this.mLandscape, f18 * 0.01f, 0.0f, f15);
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:35:0x00df  */
    /* JADX WARN: Removed duplicated region for block: B:38:0x00ff A[SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void drawThunder() {
        /*
            Method dump skipped, instructions count: 489
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.ocean.OceanWeatherGL.drawThunder():void");
    }

    private void drawSprite(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColored(i, f, f2, f3, f4, f5, f6, f7, f7, f7, f7);
    }

    private void drawSpriteRectOneToTwo(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f7, f7, f7, this.mRectOneToTwoBuffer);
    }

    private void drawSpriteColoredRectOneToTwo(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, this.mRectOneToTwoBuffer);
    }

    private void drawSpriteRectOneToFour(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f7, f7, f7, this.mRectOneToFourBuffer);
    }

    private void drawSpriteColored(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, this.mVertexBuffer);
    }

    private void drawSpriteColoredWithBuffer(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, FloatBuffer floatBuffer) {
        if (i == 0) {
            return;
        }
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, f, f2, f3);
        Matrix.rotateM(this.mModelMatrix, 0, f6, 0.0f, 0.0f, 1.0f);
        Matrix.scaleM(this.mModelMatrix, 0, f4, f5, 1.0f);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, this.mModelMatrix, 0);
        GLES20.glUseProgram(this.mProgram);
        floatBuffer.position(0);
        this.mTexBuffer.position(0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 0, (Buffer) floatBuffer);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glUniform4f(this.mColorHandle, f7, f8, f9, f10);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    private void initPreviewCycle() {
        this.mPreviewActive = true;
        this.mPreviewIndex = 0;
        this.mPreviewNextMs = 0L;
        this.mIsNight = computePreviewIsNight();
        applyWeatherState(new WeatherState(WeatherCondition.D1_CLEAR, this.mIsNight, 0.0f, 0.0f, 0L, 0L, 0L));
    }

    private void updatePreviewCycle(long j) {
        if (this.mPreviewActive) {
            long j2 = this.mPreviewNextMs;
            if (j2 == 0) {
                this.mPreviewNextMs = j + 3000;
                return;
            }
            if (j < j2) {
                return;
            }
            WeatherCondition[] weatherConditionArr = {WeatherCondition.D1_CLEAR, WeatherCondition.D2_CLOUDY, WeatherCondition.D3_DREARY, WeatherCondition.D4_FOG, WeatherCondition.D5_RAIN_SHOWERS, WeatherCondition.D6_THUNDERSTORMS, WeatherCondition.D7_FLURRIES_SNOW, WeatherCondition.D8_ICE_COLD, WeatherCondition.D9_SLEET};
            int i = this.mPreviewIndex;
            if (i >= 8) {
                this.mPreviewIndex = 0;
                this.mPreviewActive = false;
                applyWeatherState(new WeatherState(weatherConditionArr[0], this.mIsNight, 0.0f, 0.0f, 0L, 0L, 0L));
            } else {
                this.mPreviewIndex = i + 1;
                applyWeatherState(new WeatherState(weatherConditionArr[this.mPreviewIndex], this.mIsNight, 0.0f, 0.0f, 0L, 0L, 0L));
                this.mPreviewNextMs = j + 3000;
            }
        }
    }

    private boolean computePreviewIsNight() {
        long currentTimeMillis = System.currentTimeMillis();
        SharedPreferences sharedPreferences = this.mPrefs;
        long j = sharedPreferences != null ? sharedPreferences.getLong("last_sunrise", 0L) : 0L;
        SharedPreferences sharedPreferences2 = this.mPrefs;
        long j2 = sharedPreferences2 != null ? sharedPreferences2.getLong("last_sunset", 0L) : 0L;
        if (j > 0 && j2 > 0) {
            long j3 = currentTimeMillis / 1000;
            return j3 < j || j3 >= j2;
        }
        Calendar calendar = Calendar.getInstance();
        int i = (calendar.get(11) * 100) + calendar.get(12);
        return i < 600 || i > 1800;
    }

    private int createShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        return glCreateShader;
    }

    private int createProgram(String str, String str2) {
        int createShader = createShader(35633, str);
        int createShader2 = createShader(35632, str2);
        int glCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(glCreateProgram, createShader);
        GLES20.glAttachShader(glCreateProgram, createShader2);
        GLES20.glLinkProgram(glCreateProgram);
        return glCreateProgram;
    }
}
