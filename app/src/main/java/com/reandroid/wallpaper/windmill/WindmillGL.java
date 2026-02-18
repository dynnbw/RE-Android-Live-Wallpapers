package com.reandroid.wallpaper.windmill;

import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.ItemTouchHelper;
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
public class WindmillGL extends GLESScene {
    private static final float FOV = 45.0f;
    private static final int MAX_FRAME = 2000;
    private static final String TAG = "WindmillGL";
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
    private int mColorHandle;
    private WeatherCondition mCondition;
    private float mFillScaleY;
    private int mFog02;
    private float mFrameAccumulator;
    private int mFrameCnt;
    private int mFrostC;
    private int mFrostE;
    private int mFrostF;
    private boolean mGlReady;
    private int mIce;
    private boolean mIsNight;
    private int mLand01;
    private int mLand02;
    private int mLand03;
    private int mLand04;
    private int mLand05;
    private int mLand06;
    private int mLand07;
    private int mLand08;
    private int mLand09;
    private float mLandscape;
    private WeatherCondition mLastCondition;
    private boolean mLastNight;
    private long mLastTimeMs;
    private int mLawn01;
    private int mLawn02;
    private int mLawn03;
    private int mLawn04;
    private int mLawn05;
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
    private FloatBuffer mRectOneToTwoBuffer;
    private FloatBuffer mRectVertexBuffer;
    private int mSamplerHandle;
    private int mSky01;
    private int mSky02;
    private int mSky03;
    private int mSky04;
    private int mSkyFlash;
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
    private boolean mSnowOn;
    private int mStar;
    private float[] mStarAlpha;
    private boolean[] mStarDraw;
    private int[] mStarDuration;
    private final float[] mStarSize;
    private int[] mStarStart;
    private final float[] mStarX;
    private final float[] mStarY;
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
    private int mWaterdrop;
    private WeatherManager mWeatherManager;
    private int mWindmillCenter1;
    private int mWindmillCenter2;
    private int mWindmillPillar1;
    private int mWindmillPillar2;
    private int mWindmillPillarFlip1;
    private int mWindmillPillarFlip2;
    private int mWindmillWing;
    private int mWindmillWingBlur;
    private WindMill[] mWindmills;

    public WindmillGL(int i, int i2) {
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
        this.mStarX = new float[]{1.0f, -1.7f, 1.2f, -1.5f, -4.5f, -6.1f, -7.5f};
        this.mStarY = new float[]{5.4f, 4.5f, 3.2f, 3.0f, 4.7f, 5.2f, 4.8f};
        this.mStarSize = new float[]{0.1f, 0.1f, 0.08f, 0.1f, 0.08f, 0.08f, 0.1f};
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
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        initMemory();
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext != null) {
            this.mPrefs = PreferenceManager.getDefaultSharedPreferences(appContext);
            this.mWeatherManager = new WeatherManager(appContext, new WeatherManager.Listener() { // from class: com.reandroid.wallpaper.windmill.WindmillGL$$ExternalSyntheticLambda0
                @Override // com.reandroid.wallpaper.weather.WeatherManager.Listener
                public final void onWeatherUpdated(WeatherState weatherState) {
                    WindmillGL.this.onWeatherUpdated(weatherState);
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
    public void release() {
        deleteTextures();
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        this.mGlReady = false;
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
        float f = this.mFrameAccumulator + (j2 / (shouldFastAnimate() ? 16.666f : 20.0f));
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

    private void initGl() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.windmill_vs), RawResourceLoader.readRawText(this.mResources, R.raw.windmill_fs));
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uTexture");
        float[] readRawFloatArray = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.windmill_quad_vertices);
        float[] readRawFloatArray2 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.windmill_rect_one_to_two_vertices);
        float[] readRawFloatArray3 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.windmill_rect_one_to_four_vertices);
        float[] readRawFloatArray4 = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.windmill_quad_tex);
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(readRawFloatArray.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mVertexBuffer = asFloatBuffer;
        asFloatBuffer.put(readRawFloatArray).position(0);
        FloatBuffer asFloatBuffer2 = ByteBuffer.allocateDirect(readRawFloatArray2.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mRectOneToTwoBuffer = asFloatBuffer2;
        asFloatBuffer2.put(readRawFloatArray2).position(0);
        FloatBuffer asFloatBuffer3 = ByteBuffer.allocateDirect(readRawFloatArray3.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mRectVertexBuffer = asFloatBuffer3;
        asFloatBuffer3.put(readRawFloatArray3).position(0);
        FloatBuffer asFloatBuffer4 = ByteBuffer.allocateDirect(readRawFloatArray4.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mTexBuffer = asFloatBuffer4;
        asFloatBuffer4.put(readRawFloatArray4).position(0);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.0f);
        GLES20.glEnable(3042);
        GLES20.glEnable(2929);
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
        this.mSky01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.sky_01);
        this.mSky02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.sky_02);
        this.mSky03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.sky_03);
        this.mSky04 = GLTextureUtils.loadTexture(this.mResources, R.drawable.sky_04);
        this.mSkyStars = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_sky_stars);
        this.mCloudA01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_01);
        this.mCloudA02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_02);
        this.mCloudA03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_03);
        this.mCloudB01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_01);
        this.mCloudB02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_02);
        this.mCloudB03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_03);
        this.mSun1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_01);
        this.mSun2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_02);
        this.mSun3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_03);
        this.mSun4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_sun_04);
        this.mStar = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_star);
        this.mMeteor = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_meteor);
        this.mMoon = GLTextureUtils.loadTexture(this.mResources, R.drawable.d_moon);
        this.mRain1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_01);
        this.mRain2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_02);
        this.mRain3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_03);
        this.mRain4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_rain_04);
        this.mFog02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.fog_02);
        this.mIce = GLTextureUtils.loadTexture(this.mResources, R.drawable.ice);
        this.mWaterdrop = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_waterdrop);
        this.mFrostC = GLTextureUtils.loadTexture(this.mResources, R.drawable.c_frost);
        this.mFrostE = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_frost);
        this.mFrostF = GLTextureUtils.loadTexture(this.mResources, R.drawable.f_frost);
        this.mSnow1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_01);
        this.mSnow2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_02);
        this.mSnow3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_03);
        this.mSnow4 = GLTextureUtils.loadTexture(this.mResources, R.drawable.e_snow_04);
        this.mNightcover = GLTextureUtils.loadTexture(this.mResources, R.drawable.nightcover_01);
        this.mSkyFlash = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_sky_flash);
        this.mLightning1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_01);
        this.mLightning2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_02);
        this.mLightning3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.g_lightning_03);
        this.mCloudLightA1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_01);
        this.mCloudLightA2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_02);
        this.mCloudLightA3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_a_light_03);
        this.mCloudLightB1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_01);
        this.mCloudLightB2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_02);
        this.mCloudLightB3 = GLTextureUtils.loadTexture(this.mResources, R.drawable.cloud_b_light_03);
        this.mWindmillWing = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_wing);
        this.mWindmillWingBlur = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_wing_blur2);
        this.mWindmillCenter1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_center_01);
        this.mWindmillCenter2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_center_02);
        this.mWindmillPillar1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_pillar_01);
        this.mWindmillPillar2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_pillar_02);
        this.mWindmillPillarFlip1 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_pillar_flip_01);
        this.mWindmillPillarFlip2 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_windmill_pillar_flip_blur2_02);
        this.mLand01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_01);
        this.mLand02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_02);
        this.mLand03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_03);
        this.mLand04 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_04);
        this.mLand05 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_05);
        this.mLand06 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_06);
        this.mLand07 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_07);
        this.mLand08 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_08);
        this.mLand09 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_land_09);
        this.mLawn01 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_lawn_01);
        this.mLawn02 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_lawn_02);
        this.mLawn03 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_lawn_03);
        this.mLawn04 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_lawn_04);
        this.mLawn05 = GLTextureUtils.loadTexture(this.mResources, R.drawable.a_lawn_05);
        this.mRaindrop1 = new int[25];
        this.mRaindrop2 = new int[25];
        int[] iArr = {R.drawable.waterdrop_a_0, R.drawable.waterdrop_a_1, R.drawable.waterdrop_a_2, R.drawable.waterdrop_a_3, R.drawable.waterdrop_a_4, R.drawable.waterdrop_a_5, R.drawable.waterdrop_a_6, R.drawable.waterdrop_a_7, R.drawable.waterdrop_a_8, R.drawable.waterdrop_a_9, R.drawable.waterdrop_a_10, R.drawable.waterdrop_a_11, R.drawable.waterdrop_a_12, R.drawable.waterdrop_a_13, R.drawable.waterdrop_a_14, R.drawable.waterdrop_a_15, R.drawable.waterdrop_a_16, R.drawable.waterdrop_a_17, R.drawable.waterdrop_a_18, R.drawable.waterdrop_a_19, R.drawable.waterdrop_a_20, R.drawable.waterdrop_a_21, R.drawable.waterdrop_a_22, R.drawable.waterdrop_a_23, R.drawable.waterdrop_a_24};
        int[] iArr2 = {R.drawable.waterdrop_b_0, R.drawable.waterdrop_b_1, R.drawable.waterdrop_b_2, R.drawable.waterdrop_b_3, R.drawable.waterdrop_b_4, R.drawable.waterdrop_b_5, R.drawable.waterdrop_b_6, R.drawable.waterdrop_b_7, R.drawable.waterdrop_b_8, R.drawable.waterdrop_b_9, R.drawable.waterdrop_b_10, R.drawable.waterdrop_b_11, R.drawable.waterdrop_b_12, R.drawable.waterdrop_b_13, R.drawable.waterdrop_b_14, R.drawable.waterdrop_b_15, R.drawable.waterdrop_b_16, R.drawable.waterdrop_b_17, R.drawable.waterdrop_b_18, R.drawable.waterdrop_b_19, R.drawable.waterdrop_b_20, R.drawable.waterdrop_b_21, R.drawable.waterdrop_b_22, R.drawable.waterdrop_b_23, R.drawable.waterdrop_b_24};
        for (int i = 0; i < 25; i++) {
            this.mRaindrop1[i] = GLTextureUtils.loadTexture(this.mResources, iArr[i]);
            this.mRaindrop2[i] = GLTextureUtils.loadTexture(this.mResources, iArr2[i]);
        }
    }

    private void deleteTextures() {
        GLES20.glDeleteTextures(65, new int[]{this.mSky01, this.mSky02, this.mSky03, this.mSky04, this.mSkyStars, this.mCloudA01, this.mCloudA02, this.mCloudA03, this.mCloudB01, this.mCloudB02, this.mCloudB03, this.mSun1, this.mSun2, this.mSun3, this.mSun4, this.mStar, this.mMeteor, this.mMoon, this.mRain1, this.mRain2, this.mRain3, this.mRain4, this.mFog02, this.mIce, this.mWaterdrop, this.mFrostC, this.mFrostE, this.mFrostF, this.mSnow1, this.mSnow2, this.mSnow3, this.mSnow4, this.mNightcover, this.mSkyFlash, this.mLightning1, this.mLightning2, this.mLightning3, this.mCloudLightA1, this.mCloudLightA2, this.mCloudLightA3, this.mCloudLightB1, this.mCloudLightB2, this.mCloudLightB3, this.mWindmillWing, this.mWindmillWingBlur, this.mWindmillCenter1, this.mWindmillCenter2, this.mWindmillPillar1, this.mWindmillPillar2, this.mWindmillPillarFlip1, this.mWindmillPillarFlip2, this.mLand01, this.mLand02, this.mLand03, this.mLand04, this.mLand05, this.mLand06, this.mLand07, this.mLand08, this.mLand09, this.mLawn01, this.mLawn02, this.mLawn03, this.mLawn04, this.mLawn05}, 0);
        int[] iArr = this.mRaindrop1;
        if (iArr != null) {
            GLES20.glDeleteTextures(iArr.length, iArr, 0);
        }
        int[] iArr2 = this.mRaindrop2;
        if (iArr2 != null) {
            GLES20.glDeleteTextures(iArr2.length, iArr2, 0);
        }
    }

    private void drawObjects() {
        if (isPreview()) {
            this.mOffset = 1.25f;
        }
        int selectSkyTexture = selectSkyTexture();
        int selectLand1Texture = selectLand1Texture();
        int selectLand2Texture = selectLand2Texture();
        int selectLawnTexture = selectLawnTexture();
        drawSprite(selectSkyTexture, ((1.5f - this.mOffset) * 5.0f) - 1.5f, -2.3f, -30.0f, this.mLandscape * 2.0f, this.mFillScaleY * 2.0f, 0.0f, 1.0f);
        if (this.mIsNight && (this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D4_FOG || this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D9_SLEET)) {
            drawSprite(this.mNightcover, ((1.5f - this.mOffset) * 5.0f) - 1.5f, -2.3f, -29.9f, this.mLandscape * 2.0f, this.mFillScaleY * 2.0f, 0.0f, 1.0f);
        }
        if (this.mCondition == WeatherCondition.D1_CLEAR && this.mIsNight) {
            drawSprite(this.mSkyStars, 1.3f + ((1.5f - this.mOffset) * 5.0f), 7.0f, -29.9f, this.mLandscape * 1.8f, 0.45f, 0.0f, 1.0f);
        }
        if (this.mCondition == WeatherCondition.D1_CLEAR || this.mCondition == WeatherCondition.D8_ICE_COLD) {
            if (!this.mIsNight) {
                if (this.mCondition == WeatherCondition.D1_CLEAR) {
                    drawSprite(this.mSun1, ((1.5f - this.mOffset) * 5.0f * 0.2f) + 3.0f, 6.0f, -28.0f, 1.0f, 1.0f, 0.54f * this.mFrameCnt, 1.0f);
                    drawSprite(this.mSun2, ((1.5f - this.mOffset) * 5.0f * 0.2f) + 3.0f, 6.0f, -28.0f, 1.0f, 1.0f, 0.36f * this.mFrameCnt, 1.0f);
                    drawSprite(this.mSun3, ((1.5f - this.mOffset) * 5.0f * 0.2f) + 3.0f, 6.0f, -28.0f, 1.0f, 1.0f, (-0.54f) * this.mFrameCnt, 1.0f);
                }
            } else {
                drawSprite(this.mMoon, 3.2f + ((1.5f - this.mOffset) * 5.0f), 7.0f, -28.5f, this.mLandscape * 0.25f, 0.25f, 0.0f, 1.0f);
                updateStars();
                updateMeteor();
            }
        }
        drawClouds();
        drawWindmills();
        drawSpriteRectOneToFour(selectLand2Texture, ((1.5f - (this.mOffset * 0.5f)) * 5.0f) - 1.5f, -5.2f, -24.0f, this.mLandscape * 3.6f, 1.8f, 0.0f, 1.0f);
        drawWindmillsByDistance(1);
        drawSpriteRectOneToFour(selectLand1Texture, (1.5f - (this.mOffset * 1.2f)) * 5.0f, -6.4f, -23.0f, this.mLandscape * 3.5f, 3.2f, 0.0f, 1.0f);
        drawWindmillsByDistance(0);
        drawSpriteRectOneToFour(selectLawnTexture, (1.5f - (this.mOffset * 1.2f)) * 5.0f, -4.3f, -23.0f, this.mLandscape * 3.5f, 1.0f, 0.0f, 1.0f);
        drawSunlight();
        drawFogIce();
        drawRain();
        drawSnow();
        drawThunder();
    }

    private int selectSkyTexture() {
        if (this.mIsNight) {
            return this.mSky02;
        }
        switch (AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()]) {
            case 1:
            case 2:
                return this.mSky01;
            case 3:
            case 4:
            case 5:
            case 6:
                return this.mSky03;
            default:
                return this.mSky04;
        }
    }

    /* renamed from: com.reandroid.wallpaper.windmill.WindmillGL$1, reason: invalid class name */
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
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D8_ICE_COLD.ordinal()] = 2;
            } catch (NoSuchFieldError unused2) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D2_CLOUDY.ordinal()] = 3;
            } catch (NoSuchFieldError unused3) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D4_FOG.ordinal()] = 4;
            } catch (NoSuchFieldError unused4) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D7_FLURRIES_SNOW.ordinal()] = 5;
            } catch (NoSuchFieldError unused5) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D9_SLEET.ordinal()] = 6;
            } catch (NoSuchFieldError unused6) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D3_DREARY.ordinal()] = 7;
            } catch (NoSuchFieldError unused7) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D5_RAIN_SHOWERS.ordinal()] = 8;
            } catch (NoSuchFieldError unused8) {
            }
            try {
                $SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[WeatherCondition.D6_THUNDERSTORMS.ordinal()] = 9;
            } catch (NoSuchFieldError unused9) {
            }
        }
    }

    private int selectLand1Texture() {
        int i = AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()];
        return (i == 1 || i == 8) ? this.mIsNight ? this.mLand03 : this.mLand01 : (i == 5 || i == 6) ? this.mIsNight ? this.mLand08 : this.mLand06 : this.mIsNight ? this.mLand03 : this.mLand05;
    }

    private int selectLand2Texture() {
        int i = AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()];
        return (i == 5 || i == 6) ? this.mIsNight ? this.mLand09 : this.mLand07 : this.mIsNight ? this.mLand04 : this.mLand02;
    }

    private int selectLawnTexture() {
        int i = AnonymousClass1.$SwitchMap$com$reandroid$wallpaper$weather$WeatherCondition[this.mCondition.ordinal()];
        return (i == 1 || i == 8) ? this.mIsNight ? this.mLawn02 : this.mLawn01 : (i == 5 || i == 6) ? this.mIsNight ? this.mLawn05 : this.mLawn04 : this.mIsNight ? this.mLawn02 : this.mLawn03;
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
                    float f3 = this.mStarX[i] + ((1.5f - this.mOffset) * 5.0f);
                    float f4 = this.mStarY[i];
                    float f5 = this.mLandscape;
                    float f6 = this.mStarSize[i];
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
        boolean z;
        if ((this.mCondition == WeatherCondition.D1_CLEAR || this.mCondition == WeatherCondition.D8_ICE_COLD) && !(z = this.mIsNight)) {
            int i = this.mFrameCnt;
            if (i < 100) {
                double d = i;
                Double.isNaN(d);
                this.mCloudAX3 = (float) ((d * (-0.025d)) - 18.0d);
            } else {
                double d2 = i;
                Double.isNaN(d2);
                this.mCloudAX3 = (float) ((d2 * (-0.025d)) + 32.0d);
            }
            if (i < 530) {
                double d3 = i;
                Double.isNaN(d3);
                this.mCloudAX1 = (float) ((d3 * (-0.025d)) - 11.0d);
            } else {
                double d4 = i;
                Double.isNaN(d4);
                this.mCloudAX1 = (float) ((d4 * (-0.025d)) + 39.0d);
            }
            if (i < 400) {
                double d5 = i;
                Double.isNaN(d5);
                this.mCloudBX3 = (float) ((d5 * (-0.025d)) - 9.0d);
            } else {
                double d6 = i;
                Double.isNaN(d6);
                this.mCloudBX3 = (float) ((d6 * (-0.025d)) + 41.0d);
            }
            if (i < 850) {
                double d7 = i;
                Double.isNaN(d7);
                this.mCloudBX2 = (float) ((d7 * (-0.025d)) + 2.0d);
            } else {
                double d8 = i;
                Double.isNaN(d8);
                this.mCloudBX2 = (float) ((d8 * (-0.025d)) + 52.0d);
            }
            if (i < 1000) {
                double d9 = i;
                Double.isNaN(d9);
                this.mCloudBX1 = (float) ((d9 * (-0.025d)) + 5.0d);
            } else {
                double d10 = i;
                Double.isNaN(d10);
                this.mCloudBX1 = (float) ((d10 * (-0.025d)) + 55.0d);
            }
            if (i < 1080) {
                double d11 = i;
                Double.isNaN(d11);
                this.mCloudAX2 = (float) ((d11 * (-0.025d)) + 8.0d);
            } else {
                double d12 = i;
                Double.isNaN(d12);
                this.mCloudAX2 = (float) ((d12 * (-0.025d)) + 58.0d);
            }
            if (i < 1450) {
                double d13 = i;
                Double.isNaN(d13);
                this.mCloudAX4 = (float) ((d13 * (-0.025d)) + 13.0d);
            } else {
                double d14 = i;
                Double.isNaN(d14);
                this.mCloudAX4 = (float) ((d14 * (-0.025d)) + 63.0d);
            }
            int i2 = this.mCloudA01;
            int i3 = this.mCloudB01;
            float f = z ? 1.0f : 0.7f;
            float f2 = 0.4f * f;
            float max = Math.max(0.0f, f2 - 0.05f);
            drawSpriteColoredRectOneToTwo(i2, this.mCloudAX3 + ((1.5f - this.mOffset) * 5.0f), 4.5f, -27.0f, this.mLandscape * 3.0f, 3.0f, 0.0f, max, max, max, f2);
            float f3 = 0.9f * f;
            float f4 = f3 - 0.05f;
            float max2 = Math.max(0.0f, f4);
            drawSpriteColoredRectOneToTwo(i2, this.mCloudAX1 + ((1.5f - this.mOffset) * 5.0f), -3.0f, -27.0f, this.mLandscape * 4.3f, 4.3f, 0.0f, max2, max2, max2, f3);
            float f5 = f * 0.3f;
            float max3 = Math.max(0.0f, f5 - 0.05f);
            drawSpriteColoredRectOneToTwo(i3, this.mCloudBX3 + ((1.5f - this.mOffset) * 5.0f), 3.8f, -26.0f, this.mLandscape * 2.7f, 2.7f, 0.0f, max3, max3, max3, f5);
            float f6 = f * 0.75f;
            float max4 = Math.max(0.0f, f6 - 0.05f);
            drawSpriteColoredRectOneToTwo(i3, this.mCloudBX1 + ((1.5f - this.mOffset) * 5.0f), -3.2f, -26.0f, this.mLandscape * 3.0f, 3.0f, 0.0f, max4, max4, max4, f6);
            float f7 = f * 0.95f;
            float max5 = Math.max(0.0f, f7 - 0.05f);
            drawSpriteColoredRectOneToTwo(i2, this.mCloudAX4 + ((1.5f - this.mOffset) * 5.0f), 4.0f, -27.0f, this.mLandscape * 4.3f, 4.3f, 0.0f, max5, max5, max5, f7);
            float f8 = f * 0.8f;
            float max6 = Math.max(0.0f, f8 - 0.05f);
            drawSpriteColoredRectOneToTwo(i2, this.mCloudAX2 + ((1.5f - this.mOffset) * 5.0f), 4.0f, -27.0f, this.mLandscape * 2.4f, 2.4f, 0.0f, max6, max6, max6, f8);
            float max7 = Math.max(0.0f, f4);
            drawSpriteColoredRectOneToTwo(i3, this.mCloudBX2 + ((1.5f - this.mOffset) * 5.0f), 3.8f, -26.0f, this.mLandscape * 2.5f, 2.5f, 0.0f, max7, max7, max7, f3);
            return;
        }
        if (this.mCondition == WeatherCondition.D2_CLOUDY || this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D4_FOG || this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D8_ICE_COLD || this.mCondition == WeatherCondition.D9_SLEET) {
            int i4 = this.mFrameCnt;
            if (i4 < 360) {
                double d15 = i4;
                Double.isNaN(d15);
                this.mCloudAX1 = (float) ((d15 * (-0.025d)) - 14.0d);
            } else {
                double d16 = i4;
                Double.isNaN(d16);
                this.mCloudAX1 = (float) ((d16 * (-0.025d)) + 26.0d);
            }
            if (i4 < 1100) {
                double d17 = i4;
                Double.isNaN(d17);
                this.mCloudBX1 = (float) ((d17 * (-0.025d)) + 7.0d);
            } else {
                double d18 = i4;
                Double.isNaN(d18);
                this.mCloudBX1 = (float) ((d18 * (-0.025d)) + 47.0d);
            }
            if (i4 < 400) {
                double d19 = i4;
                Double.isNaN(d19);
                this.mCloudBX2 = (float) ((d19 * (-0.025d)) - 10.0d);
            } else {
                double d20 = i4;
                Double.isNaN(d20);
                this.mCloudBX2 = (float) ((d20 * (-0.025d)) + 30.0d);
            }
            if (i4 < 600) {
                double d21 = i4;
                Double.isNaN(d21);
                this.mCloudAX2 = (float) ((d21 * (-0.025d)) - 3.5d);
            } else {
                double d22 = i4;
                Double.isNaN(d22);
                this.mCloudAX2 = (float) ((d22 * (-0.025d)) + 36.5d);
            }
            if (i4 < 850) {
                double d23 = i4;
                Double.isNaN(d23);
                this.mCloudAX3 = (float) ((d23 * (-0.025d)) + 2.5d);
            } else {
                double d24 = i4;
                Double.isNaN(d24);
                this.mCloudAX3 = (float) ((d24 * (-0.025d)) + 42.5d);
            }
            if (i4 < 650) {
                double d25 = i4;
                Double.isNaN(d25);
                this.mCloudBX3 = (float) ((d25 * (-0.025d)) - 4.0d);
            } else {
                double d26 = i4;
                Double.isNaN(d26);
                this.mCloudBX3 = (float) ((d26 * (-0.025d)) + 36.0d);
            }
            if (i4 < 800) {
                double d27 = i4;
                Double.isNaN(d27);
                this.mCloudBX4 = (float) ((d27 * (-0.025d)) - 5.0d);
            } else {
                double d28 = i4;
                Double.isNaN(d28);
                this.mCloudBX4 = (float) ((d28 * (-0.025d)) + 35.0d);
            }
            if (i4 < 300) {
                double d29 = i4;
                Double.isNaN(d29);
                this.mCloudBX5 = (float) ((d29 * (-0.025d)) - 15.0d);
            } else {
                double d30 = i4;
                Double.isNaN(d30);
                this.mCloudBX5 = (float) ((d30 * (-0.025d)) + 25.0d);
            }
            if (i4 < 110) {
                double d31 = i4;
                Double.isNaN(d31);
                this.mCloudBX6 = (float) ((d31 * (-0.025d)) - 20.0d);
            } else {
                double d32 = i4;
                Double.isNaN(d32);
                this.mCloudBX6 = (float) ((d32 * (-0.025d)) + 20.0d);
            }
            if (i4 < 1000) {
                double d33 = i4;
                Double.isNaN(d33);
                this.mCloudBX7 = (float) ((d33 * (-0.025d)) + 5.0d);
            } else {
                double d34 = i4;
                Double.isNaN(d34);
                this.mCloudBX7 = (float) ((d34 * (-0.025d)) + 45.0d);
            }
            boolean z2 = this.mCondition == WeatherCondition.D3_DREARY || this.mCondition == WeatherCondition.D4_FOG;
            int i5 = z2 ? this.mCloudA03 : this.mCloudA02;
            int i6 = z2 ? this.mCloudB03 : this.mCloudB02;
            boolean z3 = this.mIsNight;
            float f9 = z3 ? 1.0f : 0.8f;
            float f10 = z2 ? 0.1f : 0.0f;
            float f11 = (z3 ? 0.25f : 0.9f) * f9;
            float max8 = Math.max(0.0f, f11 - f10);
            drawSpriteColoredRectOneToTwo(i5, this.mCloudAX1 + ((1.5f - this.mOffset) * 5.0f), 5.5f, -27.0f, this.mLandscape * 4.0f, 4.4f, 0.0f, max8, max8, max8, f11);
            float f12 = f9 * 0.2f;
            float f13 = f12 - f10;
            float max9 = Math.max(0.0f, f13);
            drawSpriteColoredRectOneToTwo(i5, this.mCloudAX2 + ((1.5f - this.mOffset) * 5.0f), 4.8f, -27.3f, this.mLandscape * 3.6f, 3.6f, 0.0f, max9, max9, max9, f12);
            float max10 = Math.max(0.0f, f13);
            drawSpriteColoredRectOneToTwo(i5, this.mCloudAX3 + ((1.5f - this.mOffset) * 5.0f), 2.0f, -27.5f, this.mLandscape * 2.8f, 2.8f, 0.0f, max10, max10, max10, f12);
            float f14 = (this.mIsNight ? 0.25f : 0.5f) * f9;
            float max11 = Math.max(0.0f, f14 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX3 + ((1.5f - this.mOffset) * 5.0f), 3.2f, -27.4f, this.mLandscape * 2.8f, 3.2f, 0.0f, max11, max11, max11, f14);
            float f15 = (this.mIsNight ? 0.25f : 0.9f) * f9;
            float max12 = Math.max(0.0f, f15 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX1 + ((1.5f - this.mOffset) * 5.0f), 6.2f, -26.9f, this.mLandscape * 4.4f, 5.0f, 0.0f, max12, max12, max12, f15);
            float f16 = (this.mIsNight ? 0.25f : 0.3f) * f9;
            float max13 = Math.max(0.0f, f16 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX2 + ((1.5f - this.mOffset) * 5.0f), 7.2f, -27.1f, this.mLandscape * 3.4f, 3.4f, 0.0f, max13, max13, max13, f16);
            float f17 = (this.mIsNight ? 0.2f : 0.4f) * f9;
            float max14 = Math.max(0.0f, f17 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX4 + ((1.5f - this.mOffset) * 5.0f), 0.2f, -27.6f, this.mLandscape * 3.2f, 3.2f, 0.0f, max14, max14, max14, f17);
            float f18 = (this.mIsNight ? 0.25f : 0.4f) * f9;
            float max15 = Math.max(0.0f, f18 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX5 + ((1.5f - this.mOffset) * 5.0f), 0.3f, -27.7f, this.mLandscape * 3.8f, 3.8f, 0.0f, max15, max15, max15, f18);
            float f19 = 0.2f * f9;
            float max16 = Math.max(0.0f, f19 - f10);
            drawSpriteColoredRectOneToTwo(i6, this.mCloudBX6 + ((1.5f - this.mOffset) * 5.0f), -0.2f, -27.8f, this.mLandscape * 4.4f, 4.4f, 0.0f, max16, max16, max16, f19);
            float f20 = (this.mIsNight ? 0.15f : 0.47f) * f9;
            float max17 = Math.max(0.0f, f20 - f10);
            drawSpriteColoredRectOneToTwo(i6, 0.0f, 0.0f, -27.6f, this.mLandscape * 8.0f, 8.0f, 0.0f, max17, max17, max17, f20);
            if (this.mCondition == WeatherCondition.D6_THUNDERSTORMS) {
                updateCloudLights();
            }
        }
    }

    private void updateCloudLights() {
        float f;
        float f2;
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
                return;
            }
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
                    float f3 = 1.2f;
                    switch (this.mCloudLightNum[i3]) {
                        case 0:
                            f = this.mCloudAX1;
                            f2 = 5.5f;
                            f3 = 2.2f;
                            break;
                        case 1:
                            f = this.mCloudAX2;
                            f2 = 6.0f;
                            f3 = 1.5f;
                            break;
                        case 2:
                            f = this.mCloudAX3;
                            f2 = 3.5f;
                            break;
                        case 3:
                            f = this.mCloudBX1;
                            f2 = 6.5f;
                            f3 = 2.0f;
                            break;
                        case 4:
                            f = this.mCloudBX2;
                            f2 = 8.0f;
                            break;
                        case 5:
                            f = this.mCloudBX3;
                            f2 = 5.8f;
                            f3 = 1.0f;
                            break;
                        case 6:
                            f = this.mCloudBX4;
                            f2 = 1.8f;
                            f3 = 1.6f;
                            break;
                        case 7:
                            f = this.mCloudBX5;
                            f2 = 0.8f;
                            f3 = 2.2f;
                            break;
                        case 8:
                            f = this.mCloudBX6;
                            f2 = 0.5f;
                            break;
                        default:
                            f = 0.0f;
                            f2 = 0.0f;
                            f3 = 0.0f;
                            break;
                    }
                    double d = i4 % 400;
                    double d2 = i6;
                    double d3 = i8;
                    Double.isNaN(d3);
                    Double.isNaN(d2);
                    if (d < d2 + (d3 * 0.5d)) {
                        random = (((float) Math.random()) * 0.4f) + 0.6f;
                    } else {
                        random = ((float) Math.random()) * 0.4f;
                    }
                    float f4 = random;
                    if (this.mCloudLightNum[i3] < 3) {
                        int i9 = this.mCloudLightPos[i3];
                        i = i9 == 0 ? this.mCloudLightA1 : i9 == 1 ? this.mCloudLightA2 : this.mCloudLightA3;
                    } else {
                        int i10 = this.mCloudLightPos[i3];
                        i = i10 == 0 ? this.mCloudLightB1 : i10 == 1 ? this.mCloudLightB2 : this.mCloudLightB3;
                    }
                    drawSpriteRectOneToTwo(i, ((1.5f - this.mOffset) * 5.0f) + f, f2, -26.0f, this.mLandscape * f3, f3, 0.0f, f4);
                }
            }
        }
    }

    private void drawWindmills() {
        drawWindmillsByDistance(2);
    }

    private void drawWindmillsByDistance(int i) {
        if (this.mWindmills == null) {
            return;
        }
        int i2 = 0;
        while (true) {
            WindMill[] windMillArr = this.mWindmills;
            if (i2 >= windMillArr.length) {
                return;
            }
            WindMill windMill = windMillArr[i2];
            if (windMill != null && windMill.distance == i) {
                windMill.fanAngle = (this.mFrameCnt * (-1.8f)) + windMill.wingOffset;
                windMill.draw();
            }
            i2++;
        }
    }

    private void drawSunlight() {
        if (this.mCondition == WeatherCondition.D1_CLEAR && !this.mIsNight && this.mClearOn) {
            float f = (this.mFrameCnt + 125) % ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
            float f2 = f < 100.0f ? 2.0f - (f / 100.0f) : ((f - 100.0f) / 100.0f) + 1.0f;
            drawSprite(this.mSun4, ((1.5f - this.mOffset) * 5.0f * 0.15f) + 2.6f, 5.0f, -23.5f, this.mLandscape * f2 * 0.8f, f2 * 0.8f, f * (-1.8f), (float) Math.sqrt(f2 - 1.0f));
            int i = this.mSunInitCnt + 1;
            this.mSunInitCnt = i;
            if (i <= 800 || f != 100.0f) {
                return;
            }
            this.mClearOn = false;
            this.mSunInitCnt = 0;
        }
    }

    private void drawFogIce() {
        if (this.mCondition == WeatherCondition.D4_FOG) {
            drawSprite(this.mFog02, 0.0f, -0.5f, -20.0f, this.mLandscape * 0.65f, 1.05f, 0.0f, this.mIsNight ? 0.4f : 1.0f);
        }
        if (this.mCondition == WeatherCondition.D8_ICE_COLD) {
            drawSprite(this.mIce, 0.0f, -0.5f, -20.0f, this.mLandscape * 0.65f, 1.05f, 0.0f, 1.0f);
        }
    }

    private void drawRain() {
        int i;
        int i2;
        int i3;
        if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D6_THUNDERSTORMS || this.mCondition == WeatherCondition.D9_SLEET) {
            int i4 = this.mFrameCnt;
            if (i4 % 4 == 0) {
                i = this.mRain1;
            } else if (i4 % 4 == 1) {
                i = this.mRain2;
            } else {
                i = i4 % 4 == 2 ? this.mRain3 : this.mRain4;
            }
            drawSprite(i, 0.0f, 0.0f, -20.5f, this.mLandscape * 0.75f, 1.5f, 0.0f, 1.0f);
            if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D9_SLEET) {
                drawSprite(this.mWaterdrop, -0.15f, -0.3f, -20.0f, this.mLandscape * 0.6f, this.mFillScaleY * 1.1f, 0.0f, 1.0f);
                if (this.mRainOn || this.mFrameCnt % 400 == 0) {
                    for (int i5 = 1; i5 < 8; i5++) {
                        this.mRaindrop1Start[i5] = (int) ((Math.random() * 300.0d) + 50.0d);
                        this.mRaindrop2Start[i5] = (int) ((Math.random() * 300.0d) + 50.0d);
                        this.mRaindrop1X[i5] = (float) ((Math.random() * 8.0d) - 4.0d);
                        this.mRaindrop1Y[i5] = (float) (Math.random() * 3.0d);
                        this.mRaindrop2X[i5] = (float) ((Math.random() * 8.0d) - 4.0d);
                        this.mRaindrop2Y[i5] = (float) (Math.random() * 3.0d);
                        this.mRaindrop1Scale[i5] = (float) ((Math.random() * 0.5d) + 0.5d);
                        this.mRaindrop2Scale[i5] = (float) ((Math.random() * 0.5d) + 0.5d);
                    }
                    int[] iArr = this.mRaindrop1Start;
                    int i6 = this.mFrameCnt;
                    iArr[2] = i6 + 20;
                    this.mRaindrop2Start[2] = i6 + 55;
                    this.mRaindrop1X[2] = -1.5f;
                    this.mRaindrop1Y[2] = -1.0f;
                    this.mRaindrop2X[2] = 3.0f;
                    this.mRaindrop2Y[2] = -0.5f;
                    this.mRaindrop1Scale[2] = 1.0f;
                    this.mRaindrop2Scale[2] = 1.0f;
                    this.mRainOn = false;
                }
                for (int i7 = 0; i7 < 8; i7++) {
                    int i8 = this.mFrameCnt;
                    int i9 = i8 % 400;
                    int i10 = this.mRaindrop1Start[i7];
                    if (i9 > i10 && i8 % 400 < i10 + 100 && (i3 = ((i8 % 400) - i10) / 4) >= 0) {
                        int[] iArr2 = this.mRaindrop1;
                        if (i3 < iArr2.length) {
                            int i11 = iArr2[i3];
                            float f = this.mRaindrop1X[i7];
                            float f2 = this.mRaindrop1Y[i7];
                            float f3 = this.mRaindrop1Scale[i7];
                            drawSprite(i11, f, f2, -19.5f, f3 * 0.11f * this.mLandscape, f3 * 0.45f, 0.0f, 1.0f);
                        }
                    }
                    int i12 = this.mFrameCnt;
                    int i13 = i12 % 400;
                    int i14 = this.mRaindrop2Start[i7];
                    if (i13 > i14 && i12 % 400 < i14 + 100 && (i2 = ((i12 % 400) - i14) / 4) >= 0) {
                        int[] iArr3 = this.mRaindrop2;
                        if (i2 < iArr3.length) {
                            int i15 = iArr3[i2];
                            float f4 = this.mRaindrop2X[i7];
                            float f5 = this.mRaindrop2Y[i7];
                            float f6 = this.mRaindrop2Scale[i7];
                            drawSprite(i15, f4, f5, -19.5f, 0.11f * f6 * this.mLandscape, f6 * 0.9f, 0.0f, 1.0f);
                        }
                    }
                }
            }
        }
    }

    private void drawSnow() {
        if (this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            int i = this.mCondition == WeatherCondition.D9_SLEET ? this.mFrostF : this.mFrostE;
            if (this.mCondition == WeatherCondition.D9_SLEET) {
                drawSprite(i, -0.1f, -0.5f, -20.3f, this.mLandscape * 0.65f, 1.05f, 0.0f, 1.0f);
            } else {
                drawSprite(i, 0.0f, -0.5f, -20.3f, this.mLandscape * 0.63f, 1.05f, 0.0f, 1.0f);
            }
        }
        if (this.mCondition != WeatherCondition.D7_FLURRIES_SNOW && this.mCondition != WeatherCondition.D9_SLEET) {
            return;
        }
        if (this.mSnowOn) {
            int i2 = 0;
            while (true) {
                float[] fArr = this.mSnow1X;
                if (i2 >= fArr.length) {
                    break;
                }
                fArr[i2] = ((float) (Math.random() * 20.0d)) - 10.0f;
                this.mSnow1Y[i2] = ((float) (Math.random() * 16.0d)) - 8.0f;
                this.mSnow1Scale[i2] = ((int) (Math.random() * 100.0d)) % 2 == 0 ? 1.0f : 0.5f;
                i2++;
            }
            int i3 = 0;
            while (true) {
                float[] fArr2 = this.mSnow2X;
                if (i3 >= fArr2.length) {
                    break;
                }
                fArr2[i3] = ((float) (Math.random() * 20.0d)) - 10.0f;
                this.mSnow2Y[i3] = ((float) (Math.random() * 16.0d)) - 8.0f;
                int random = ((int) (Math.random() * 100.0d)) % 3;
                this.mSnow2Scale[i3] = random == 0 ? 1.0f : random == 1 ? 0.7f : 0.5f;
                i3++;
            }
            int i4 = 0;
            while (true) {
                float[] fArr3 = this.mSnow3X;
                if (i4 < fArr3.length) {
                    fArr3[i4] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow3Y[i4] = ((float) (Math.random() * 16.0d)) - 8.0f;
                    int random2 = ((int) (Math.random() * 100.0d)) % 4;
                    this.mSnow3Scale[i4] = random2 == 0 ? 1.0f : random2 == 1 ? 0.5f : random2 == 2 ? 0.3f : 0.2f;
                    i4++;
                } else {
                    this.mSnowOn = false;
                    return;
                }
            }
        } else {
            int i5 = 0;
            while (true) {
                float[] fArr4 = this.mSnow1X;
                if (i5 >= fArr4.length) {
                    break;
                }
                float[] fArr5 = this.mSnow1Y;
                float f = fArr5[i5];
                if (f < -8.0f) {
                    fArr4[i5] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow1Y[i5] = 9.0f;
                    this.mSnow1Scale[i5] = ((int) (Math.random() * 100.0d)) % 2 == 0 ? 1.0f : 0.5f;
                } else {
                    fArr5[i5] = f - 0.04f;
                }
                int i6 = this.mSnow1;
                float f2 = (this.mSnow1X[i5] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f3 = this.mSnow1Y[i5];
                float f4 = this.mSnow1Scale[i5];
                drawSprite(i6, f2, f3, -20.0f, f4 * 0.1f * this.mLandscape, f4 * 0.1f, this.mFrameCnt * 0.225f, this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow1Scale[i5] / 2.0f : this.mSnow1Scale[i5]);
                i5++;
            }
            int i7 = 0;
            while (true) {
                float[] fArr6 = this.mSnow2X;
                if (i7 >= fArr6.length) {
                    break;
                }
                float[] fArr7 = this.mSnow2Y;
                float f5 = fArr7[i7];
                if (f5 < -8.0f) {
                    fArr6[i7] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow2Y[i7] = 9.0f;
                    int random3 = ((int) (Math.random() * 100.0d)) % 3;
                    this.mSnow2Scale[i7] = random3 == 0 ? 1.0f : random3 == 1 ? 0.7f : 0.5f;
                } else {
                    fArr7[i7] = f5 - 0.02f;
                }
                int i8 = this.mSnow2;
                float f6 = (this.mSnow2X[i7] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f7 = this.mSnow2Y[i7];
                float f8 = this.mSnow2Scale[i7];
                drawSprite(i8, f6, f7, -20.0f, f8 * 0.02f * this.mLandscape, f8 * 0.02f, 0.0f, this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow2Scale[i7] / 2.0f : this.mSnow2Scale[i7]);
                if ((i7 & 273) == 1) {
                    drawSprite(this.mSnow4, (this.mSnow2X[i7] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f, this.mSnow2Y[i7] + 1.0f, -21.0f, 0.35f, 0.35f, 0.0f, 0.8f);
                }
                i7++;
            }
            int i9 = 0;
            while (true) {
                float[] fArr8 = this.mSnow3X;
                if (i9 >= fArr8.length) {
                    return;
                }
                float[] fArr9 = this.mSnow3Y;
                float f9 = fArr9[i9];
                if (f9 < -8.0f) {
                    fArr8[i9] = ((float) (Math.random() * 20.0d)) - 10.0f;
                    this.mSnow3Y[i9] = 9.0f;
                    int random4 = ((int) (Math.random() * 100.0d)) % 4;
                    this.mSnow3Scale[i9] = random4 == 0 ? 1.0f : random4 == 1 ? 0.5f : random4 == 2 ? 0.3f : 0.2f;
                } else {
                    fArr9[i9] = f9 - 0.01f;
                }
                int i10 = this.mSnow3;
                float f10 = (this.mSnow3X[i9] + ((1.5f - this.mOffset) * 5.0f)) - 1.0f;
                float f11 = this.mSnow3Y[i9];
                float f12 = this.mSnow3Scale[i9];
                drawSprite(i10, f10, f11, -20.0f, f12 * 0.01f * this.mLandscape, f12 * 0.01f, 0.0f, this.mCondition == WeatherCondition.D9_SLEET ? this.mSnow3Scale[i9] / 2.0f : this.mSnow3Scale[i9]);
                i9++;
            }
        }
    }

    /* JADX WARN: Removed duplicated region for block: B:30:0x00de  */
    /* JADX WARN: Removed duplicated region for block: B:35:0x00e2  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void drawThunder() {
        /*
            Method dump skipped, instructions count: 539
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.windmill.WindmillGL.drawThunder():void");
    }

    private void drawSprite(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColored(i, f, f2, f3, f4, f5, f6, f7, f7, f7, f7);
    }

    private void drawSpriteRectOneToTwo(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, 1.0f, 1.0f, 1.0f, f7, this.mRectOneToTwoBuffer);
    }

    private void drawSpriteColoredRectOneToTwo(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, this.mRectOneToTwoBuffer);
    }

    private void drawSpriteRectOneToFour(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, 1.0f, 1.0f, 1.0f, f7, this.mRectVertexBuffer);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void drawSpriteColored(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        drawSpriteColoredWithBuffer(i, f, f2, f3, f4, f5, f6, f7, f8, f9, f10, this.mVertexBuffer);
    }

    private void drawSpriteColoredWithBuffer(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, FloatBuffer floatBuffer) {
        if (i == 0) {
            return;
        }
        GLES20.glUseProgram(this.mProgram);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glUniform4f(this.mColorHandle, f7, f8, f9, f10);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, f, f2, f3);
        if (f6 != 0.0f) {
            Matrix.rotateM(this.mModelMatrix, 0, f6, 0.0f, 0.0f, 1.0f);
        }
        Matrix.scaleM(this.mModelMatrix, 0, f4, f5, 1.0f);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, this.mModelMatrix, 0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        floatBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 12, (Buffer) floatBuffer);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        this.mTexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 8, (Buffer) this.mTexBuffer);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    private void updateWeatherFlags() {
        WeatherCondition weatherCondition = this.mCondition;
        if (weatherCondition == this.mLastCondition && this.mIsNight == this.mLastNight) {
            return;
        }
        if (weatherCondition == WeatherCondition.D1_CLEAR) {
            this.mClearOn = true;
        }
        if (this.mCondition == WeatherCondition.D5_RAIN_SHOWERS || this.mCondition == WeatherCondition.D9_SLEET) {
            this.mRainOn = true;
        }
        if (this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET) {
            this.mSnowOn = true;
        }
        if (this.mCondition == WeatherCondition.D6_THUNDERSTORMS) {
            this.mThunderOn = true;
        }
        this.mLastCondition = this.mCondition;
        this.mLastNight = this.mIsNight;
    }

    private boolean shouldFastAnimate() {
        return this.mCondition == WeatherCondition.D7_FLURRIES_SNOW || this.mCondition == WeatherCondition.D9_SLEET;
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void onWeatherUpdated(WeatherState weatherState) {
        if (weatherState == null) {
            return;
        }
        applyWeatherState(weatherState);
    }

    private void applyWeatherState(WeatherState weatherState) {
        this.mCondition = weatherState.condition;
        this.mIsNight = weatherState.isNight;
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
                int i2 = i + 1;
                this.mPreviewIndex = i2;
                applyWeatherState(new WeatherState(weatherConditionArr[i2], this.mIsNight, 0.0f, 0.0f, 0L, 0L, 0L));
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

    private void initMemory() {
        WindmillGL windmillGL = this;
        windmillGL.mWindmills = new WindMill[13];
        float[] fArr = {-6.5f, -3.5f, -0.8f, 8.5f, 10.4f, -7.9f, -4.4f, -0.2f, 11.5f, 12.0f, -11.5f, -6.0f, -3.0f};
        float[] fArr2 = {-2.8f, -1.3f, 2.2f, 0.3f, -1.1f, -2.7f, -2.75f, -2.75f, -2.5f, -2.8f, -3.5f, -3.3f, -3.2f};
        float[] fArr3 = {-23.0f, -23.0f, -23.0f, -23.0f, -23.0f, -24.05f, -24.05f, -24.05f, -23.95f, -23.95f, -25.0f, -25.0f, -25.0f};
        float[] fArr4 = {0.2f, 0.35f, 0.75f, 0.5f, 0.3f, 0.15f, 0.12f, 0.12f, 0.15f, 0.09f, 0.08f, 0.08f, 0.08f};
        float[] fArr5 = {0.2f, 0.35f, 0.75f, 0.5f, 0.3f, 0.15f, 0.12f, 0.12f, 0.15f, 0.09f, 0.08f, 0.08f, 0.08f};
        int[] iArr = {0, 0, 0, 0, 0, 1, 1, 1, 0, 0, 2, 2, 2};
        boolean[] zArr = {true, true, true, true, true, false, false, false, false, false, false, false, false};
        boolean[] zArr2 = {false, false, false, true, true, false, false, false, true, true, false, false, false};
        float[] fArr6 = {-0.05f, -0.1f, -0.15f, 0.1f, 0.05f, -0.05f, -0.05f, -0.05f, 0.05f, 0.05f, -0.05f, -0.05f, -0.05f};
        float[] fArr7 = {-1.55f, -2.7f, -5.9f, -3.9f, -2.32f, -1.2f, -0.9f, -0.9f, -1.1f, -0.7f, -0.6f, -0.6f, -0.6f};
        float[] fArr8 = {0.0f, 20.0f, 40.0f, 60.0f, 80.0f, 20.0f, 40.0f, 60.0f, 80.0f, 100.0f, 40.0f, 60.0f, 80.0f};
        float[] fArr9 = {0.8f, 0.9f, 1.0f, 0.9f, 0.8f, 0.7f, 0.7f, 0.7f, 0.7f, 0.7f, 0.5f, 0.5f, 0.5f};
        int i = 0;
        while (i < windmillGL.mWindmills.length) {
            WindMill windMill = new WindMill(windmillGL, null);
            int i2 = i;
            float[] fArr10 = fArr9;
            float[] fArr11 = fArr8;
            float[] fArr12 = fArr7;
            float[] fArr13 = fArr6;
            windMill.center = new DrawingAttribute(fArr[i], fArr2[i], fArr3[i] - 0.1f, fArr4[i] * 0.04f, 0.04f * fArr5[i]);
            boolean[] zArr3 = zArr2;
            windMill.pillar = new DrawingAttribute(fArr[i2] + fArr13[i2], fArr2[i2] + fArr12[i2], fArr3[i2] + 0.1f, fArr4[i2] * 0.08f, fArr5[i2]);
            windMill.wing = new DrawingAttribute(fArr[i2], fArr2[i2], fArr3[i2], fArr4[i2], fArr5[i2]);
            windMill.distance = iArr[i2];
            windMill.isTypeA = zArr[i2];
            windMill.alpha = fArr10[i2];
            windMill.flip = zArr3[i2];
            windMill.wingOffset = fArr11[i2];
            this.mWindmills[i2] = windMill;
            i = i2 + 1;
            windmillGL = this;
            fArr9 = fArr10;
            fArr8 = fArr11;
            fArr7 = fArr12;
            fArr6 = fArr13;
            zArr2 = zArr3;
        }
        WindmillGL windmillGL2 = windmillGL;
        windmillGL2.mStarDraw = new boolean[7];
        windmillGL2.mStarAlpha = new float[7];
        windmillGL2.mStarStart = new int[7];
        windmillGL2.mStarDuration = new int[7];
        windmillGL2.mSnow1X = new float[5];
        windmillGL2.mSnow1Y = new float[5];
        windmillGL2.mSnow1Scale = new float[5];
        windmillGL2.mSnow2X = new float[100];
        windmillGL2.mSnow2Y = new float[100];
        windmillGL2.mSnow2Scale = new float[100];
        windmillGL2.mSnow3X = new float[ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION];
        windmillGL2.mSnow3Y = new float[ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION];
        windmillGL2.mSnow3Scale = new float[ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION];
        windmillGL2.mThunderStart = new int[40];
        windmillGL2.mThunderDuration = new int[40];
        windmillGL2.mThunderNum = new int[40];
        windmillGL2.mThunderScale = new float[40];
        windmillGL2.mThunderX = new float[40];
        windmillGL2.mThunderY = new float[40];
        windmillGL2.mCloudLightStart = new int[20];
        windmillGL2.mCloudLightNum = new int[20];
        windmillGL2.mCloudLightPos = new int[20];
        windmillGL2.mCloudLightDuration = new int[20];
        windmillGL2.mRaindrop1Start = new int[8];
        windmillGL2.mRaindrop1X = new float[8];
        windmillGL2.mRaindrop1Y = new float[8];
        windmillGL2.mRaindrop1Scale = new float[8];
        windmillGL2.mRaindrop2Start = new int[8];
        windmillGL2.mRaindrop2X = new float[8];
        windmillGL2.mRaindrop2Y = new float[8];
        windmillGL2.mRaindrop2Scale = new float[8];
    }

    private class DrawingAttribute {
        float scaleX;
        float scaleY;
        float x;
        float y;
        float z;

        DrawingAttribute(float f, float f2, float f3, float f4, float f5) {
            this.x = f;
            this.y = f2;
            this.z = f3;
            this.scaleX = f4;
            this.scaleY = f5;
        }

        float calcX(float f) {
            return (this.x - 1.5f) + ((1.5f - (WindmillGL.this.mOffset * f)) * 5.0f);
        }
    }

    private class WindMill {
        float alpha;
        DrawingAttribute center;
        int distance;
        float fanAngle;
        boolean flip;
        boolean isTypeA;
        DrawingAttribute pillar;
        DrawingAttribute wing;
        float wingOffset;

        private WindMill() {
        }

        /* synthetic */ WindMill(WindmillGL windmillGL, AnonymousClass1 anonymousClass1) {
            this();
        }

        void draw() {
            float f = WindmillGL.this.mIsNight ? 0.0f : 1.0f;
            int i = this.distance;
            float f2 = i == 0 ? 1.2f : i == 1 ? 0.5f : 0.2f;
            if (this.isTypeA) {
                WindmillGL.this.drawSpriteColored(this.flip ? WindmillGL.this.mWindmillPillarFlip1 : WindmillGL.this.mWindmillPillar1, this.pillar.calcX(f2), this.pillar.y, this.pillar.z, this.pillar.scaleX * WindmillGL.this.mLandscape, this.pillar.scaleY, 0.0f, f, f, f, this.alpha);
            } else {
                WindmillGL.this.drawSpriteColored(this.flip ? WindmillGL.this.mWindmillPillarFlip2 : WindmillGL.this.mWindmillPillar2, this.pillar.calcX(f2), this.pillar.y, this.pillar.z, this.pillar.scaleX * WindmillGL.this.mLandscape, this.pillar.scaleY, 0.0f, f, f, f, this.alpha);
            }
            WindmillGL.this.drawSpriteColored(this.distance == 0 ? WindmillGL.this.mWindmillWing : WindmillGL.this.mWindmillWingBlur, this.wing.calcX(f2), this.wing.y, this.wing.z, this.wing.scaleX * WindmillGL.this.mLandscape, this.wing.scaleY, this.fanAngle, f, f, f, this.alpha);
            WindmillGL.this.drawSpriteColored(this.isTypeA ? WindmillGL.this.mWindmillCenter1 : WindmillGL.this.mWindmillCenter2, this.center.calcX(f2), this.center.y, this.center.z, this.center.scaleX * WindmillGL.this.mLandscape, this.center.scaleY, 0.0f, f, f, f, this.alpha);
        }
    }

    private static int createProgram(String str, String str2) {
        int loadShader = loadShader(35633, str);
        int loadShader2 = loadShader(35632, str2);
        int glCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(glCreateProgram, loadShader2);
        GLES20.glLinkProgram(glCreateProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(glCreateProgram, 35714, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateProgram;
        }
        Log.e(TAG, "Program link failed: " + GLES20.glGetProgramInfoLog(glCreateProgram));
        GLES20.glDeleteProgram(glCreateProgram);
        return 0;
    }

    private static int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateShader;
        }
        Log.e(TAG, "Shader compile failed: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }
}
