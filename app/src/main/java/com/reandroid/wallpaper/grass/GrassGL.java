package com.reandroid.wallpaper.grass;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.location.LocationManager;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.util.Log;
import androidx.core.content.ContextCompat;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.grass.MoonCalculator;
import com.reandroid.wallpaper.settings.WallpaperSettings;
import java.lang.reflect.Array;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Calendar;
import java.util.Random;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class GrassGL extends GLESScene {
    private static final int B = 256;
    private static final int BM = 255;
    private static final float DANDELION_SIZE_SCALE = 2.2f;
    private static final float DANDELION_SPEED_SCALE = 1.6f;
    private static final int DEFAULT_BLADE_COUNT = 200;
    private static final int DEFAULT_DANDELION_COUNT = 10;
    private static final int DEFAULT_FIREFLY_COUNT = 16;
    private static final float FIREFLY_SIZE_SCALE = 6.0f;
    private static final float HALF_PI = 1.5707964f;
    private static final float HALF_TESSELATION = 0.25f;
    private static final float MAX_BEND = 0.09f;
    private static final int N = 4096;
    private static final float SECONDS_IN_DAY = 86400.0f;
    private static final String TAG = "GrassGL";
    private static final float TESSELATION = 0.5f;
    private static final float TINT_STRENGTH = 0.6f;
    private final float[][] g2;
    private final float[] mAccurateWeights;
    private float mAfternoon;
    private int mBackgroundProgram;
    private int mBgAlphaHandle;
    private int mBgMatrixHandle;
    private int mBgPositionHandle;
    private int mBgSamplerHandle;
    private int mBgTexHandle;
    private int mBladeCount;
    private int[] mBladeSizes;
    private Blade[] mBlades;
    private int mDandelionCount;
    private boolean mDandelionEnabled;
    private float mDandelionSpeedScale;
    private Dandelion[] mDandelions;
    private float mDawn;
    private float mDusk;
    private Firefly[] mFireflies;
    private int mFireflyCount;
    private boolean mFireflyEnabled;
    private boolean mGLInitialized;
    private int mGrassColorHandle;
    private boolean mGrassEnabled;
    private float mGrassHeightScale;
    private ShortBuffer mGrassIndexBuffer;
    private int mGrassMatrixHandle;
    private int mGrassPositionHandle;
    private int mGrassProgram;
    private int mGrassSamplerHandle;
    private int mGrassTexHandle;
    private float mGrassTintB;
    private float mGrassTintG;
    private float mGrassTintH;
    private float mGrassTintR;
    private float mGrassTintS;
    private float mGrassTintV;
    private FloatBuffer mGrassVertexBuffer;
    private float mGrassWidthScale;
    private int mIndexCount;
    private boolean mInitialized;
    private long mLastAnimTimeMs;
    private long mLastLocationUpdateMs;
    private double mLastSunAltitude;
    private long mLastSunUpdateMs;
    private double mLastSunriseHour;
    private double mLastSunriseOfficialHour;
    private double mLastSunsetHour;
    private double mLastSunsetOfficialHour;
    private long mLastWeightUpdateMs;
    private final Location mLocation;
    private final float[] mMVPMatrix;
    private int mMoonAlphaHandle;
    private int mMoonBlueTintHandle;
    private int mMoonBrightnessHandle;
    private FloatBuffer mMoonBuffer;
    private int mMoonContrastHandle;
    private int mMoonEclipseFractionHandle;
    private int mMoonEclipsePhaseHandle;
    private int mMoonEclipseTypeHandle;
    private boolean mMoonEnabled;
    private int mMoonIsDaytimeHandle;
    private int mMoonMatrixHandle;
    private int mMoonPenumbraColorHandle;
    private int mMoonPhaseHandle;
    private int mMoonPositionHandle;
    private int mMoonProgram;
    private int mMoonSamplerBaseHandle;
    private int mMoonSamplerMaskHandle;
    private int mMoonSaturationHandle;
    private int mMoonShadowColorHandle;
    private int mMoonShadowOffsetHandle;
    private int mMoonTexHandle;
    private float mMorning;
    private boolean mNightDesaturateGrass;
    private boolean mNightInvert;
    private final float[] mProjectionMatrix;
    private final Random mRandom;
    private Resources mResources;
    private int mSettingsHash;
    private int mSkyMatrixHandle;
    private int mSkyNightInvertHandle;
    private int mSkyPositionHandle;
    private int mSkyProgram;
    private FloatBuffer mSkyQuadBuffer;
    private int mSkySamplerNightHandle;
    private int mSkySamplerSkyHandle;
    private int mSkySamplerSunriseHandle;
    private int mSkySamplerSunsetHandle;
    private int mSkyTexHandle;
    private int mSkyWeightNightHandle;
    private int mSkyWeightSkyHandle;
    private int mSkyWeightSunriseHandle;
    private int mSkyWeightSunsetHandle;
    private FloatBuffer mSpriteBuffer;
    private SunCalculator mSunCalculator;
    private boolean mSunEnabled;
    private int mTexAA;
    private int mTexDandelion;
    private int mTexFirefly;
    private int mTexMoonBase;
    private int mTexMoonMask;
    private int mTexNight;
    private int mTexSky;
    private int mTexSun;
    private int mTexSunrise;
    private int mTexSunset;
    private TimeZone mTimeZone;
    private boolean mUseAccurateSun;
    private boolean mUseGrassTint;
    private int mVertexCount;
    private float mXOffset;
    private final int[] p;

    private boolean isBetweenClock(float f, float f2, float f3) {
        return f2 <= f3 ? f >= f2 && f < f3 : f >= f2 || f < f3;
    }

    private float mix(float f, float f2, float f3) {
        return (f * (1.0f - f3)) + (f2 * f3);
    }

    private float noiseSCurve(float f) {
        return f * f * (3.0f - (f * 2.0f));
    }

    private float normf(float f, float f2, float f3) {
        return (f3 - f) / (f2 - f);
    }

    private static class Blade {
        float angle;
        float b;
        float h;
        float hardness;
        float lengthX;
        float lengthY;
        float offset;
        float s;
        float scale;
        int size;
        float turbulencex;
        float xPos;
        float yPos;

        private Blade() {
        }
    }

    private static class Dandelion {
        float rotationDeg;
        float size;
        float speed;
        float swayPhase;
        float swaySpeed;
        float x;
        float y;

        private Dandelion() {
        }
    }

    private static class Firefly {
        float flickerSpeed;
        float phase;
        float size;
        float vx;
        float vy;
        float x;
        float y;

        private Firefly() {
        }
    }

    public GrassGL(int i, int i2) {
        super(i, i2);
        this.p = new int[514];
        this.g2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 514, 2);
        this.mRandom = new Random(System.currentTimeMillis());
        Location location = new Location("grass_wallpaper");
        this.mLocation = location;
        this.mTimeZone = TimeZone.getDefault();
        this.mXOffset = 0.0f;
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mBladeCount = 200;
        this.mProjectionMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mLastSunUpdateMs = 0L;
        this.mGrassEnabled = true;
        this.mNightInvert = false;
        this.mNightDesaturateGrass = false;
        this.mUseAccurateSun = false;
        this.mSunEnabled = false;
        this.mMoonEnabled = false;
        this.mGrassHeightScale = 1.0f;
        this.mGrassWidthScale = 1.0f;
        this.mUseGrassTint = false;
        this.mGrassTintR = 1.0f;
        this.mGrassTintG = 1.0f;
        this.mGrassTintB = 1.0f;
        this.mGrassTintH = 0.0f;
        this.mGrassTintS = 0.0f;
        this.mGrassTintV = 1.0f;
        this.mSettingsHash = 0;
        this.mAccurateWeights = new float[]{1.0f, 0.0f, 0.0f, 0.0f};
        this.mLastWeightUpdateMs = 0L;
        this.mLastSunAltitude = 0.0d;
        this.mLastSunriseHour = -1.0d;
        this.mLastSunsetHour = -1.0d;
        this.mLastSunriseOfficialHour = -1.0d;
        this.mLastSunsetOfficialHour = -1.0d;
        this.mLastLocationUpdateMs = 0L;
        this.mDandelionCount = 10;
        this.mFireflyCount = 16;
        this.mDandelionSpeedScale = 1.0f;
        this.mLastAnimTimeMs = 0L;
        this.mDandelionEnabled = false;
        this.mFireflyEnabled = false;
        location.setLatitude(37.774898529052734d);
        location.setLongitude(-122.41940307617188d);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setResources(Resources resources) {
        this.mResources = resources;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        initNoise();
        updateSettingsFromPrefs();
        initBlades();
        buildBladeIndexBuffer();
        initDandelions();
        initFireflies();
        this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
        updateSunTimes();
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        this.mXOffset = isPreview() ? 0.5f : 0.0f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(10, new int[]{this.mTexNight, this.mTexSunrise, this.mTexSunset, this.mTexSky, this.mTexSun, this.mTexAA, this.mTexDandelion, this.mTexFirefly, this.mTexMoonBase, this.mTexMoonMask}, 0);
        this.mTexNight = 0;
        this.mTexSunrise = 0;
        this.mTexSunset = 0;
        this.mTexSky = 0;
        this.mTexSun = 0;
        this.mTexAA = 0;
        this.mTexDandelion = 0;
        this.mTexFirefly = 0;
        this.mTexMoonBase = 0;
        this.mTexMoonMask = 0;
        int i = this.mBackgroundProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mBackgroundProgram = 0;
        }
        int i2 = this.mSkyProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
            this.mSkyProgram = 0;
        }
        int i3 = this.mGrassProgram;
        if (i3 != 0) {
            GLES20.glDeleteProgram(i3);
            this.mGrassProgram = 0;
        }
        int i4 = this.mMoonProgram;
        if (i4 != 0) {
            GLES20.glDeleteProgram(i4);
            this.mMoonProgram = 0;
        }
        this.mGLInitialized = false;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, i, i2, 0.0f, -1.0f, 1.0f);
        updateBlades();
        initDandelions();
        initFireflies();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffset = f;
    }

    private void initGL() {
        if (this.mGLInitialized) {
            return;
        }
        this.mGLInitialized = true;
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        createBackgroundProgram();
        createSkyProgram();
        createGrassProgram();
        createMoonProgram();
        loadTextures();
        loadMoonTextures();
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
    }

    private void createBackgroundProgram() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.grass_bg_vs), RawResourceLoader.readRawText(this.mResources, R.raw.grass_bg_fs));
        this.mBackgroundProgram = createProgram;
        this.mBgPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mBgTexHandle = GLES20.glGetAttribLocation(this.mBackgroundProgram, "aTexCoord");
        this.mBgMatrixHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uMVPMatrix");
        this.mBgAlphaHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uAlpha");
        this.mBgSamplerHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uSampler");
    }

    private void createSkyProgram() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.grass_sky_vs), RawResourceLoader.readRawText(this.mResources, R.raw.grass_sky_fs));
        this.mSkyProgram = createProgram;
        this.mSkyPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mSkyTexHandle = GLES20.glGetAttribLocation(this.mSkyProgram, "aTexCoord");
        this.mSkyMatrixHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uMVPMatrix");
        this.mSkySamplerNightHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uTexNight");
        this.mSkySamplerSunriseHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uTexSunrise");
        this.mSkySamplerSunsetHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uTexSunset");
        this.mSkySamplerSkyHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uTexSky");
        this.mSkyWeightNightHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uWeightNight");
        this.mSkyWeightSunriseHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uWeightSunrise");
        this.mSkyWeightSunsetHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uWeightSunset");
        this.mSkyWeightSkyHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uWeightSky");
        this.mSkyNightInvertHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uNightInvert");
    }

    private void createGrassProgram() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.grass_grass_vs), RawResourceLoader.readRawText(this.mResources, R.raw.grass_grass_fs));
        this.mGrassProgram = createProgram;
        this.mGrassPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mGrassColorHandle = GLES20.glGetAttribLocation(this.mGrassProgram, "aColor");
        this.mGrassTexHandle = GLES20.glGetAttribLocation(this.mGrassProgram, "aTexCoord");
        this.mGrassMatrixHandle = GLES20.glGetUniformLocation(this.mGrassProgram, "uMVPMatrix");
        this.mGrassSamplerHandle = GLES20.glGetUniformLocation(this.mGrassProgram, "uSampler");
    }

    private void createMoonProgram() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.grass_moon_vs), RawResourceLoader.readRawText(this.mResources, R.raw.grass_moon_fs));
        this.mMoonProgram = createProgram;
        this.mMoonPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mMoonTexHandle = GLES20.glGetAttribLocation(this.mMoonProgram, "aTexCoord");
        this.mMoonMatrixHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uMVPMatrix");
        this.mMoonSamplerBaseHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uMoonBase");
        this.mMoonSamplerMaskHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uMoonMask");
        this.mMoonPhaseHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uPhaseAngle");
        this.mMoonBrightnessHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uBrightness");
        this.mMoonAlphaHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uMoonAlpha");
        this.mMoonIsDaytimeHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uIsDaytime");
        this.mMoonContrastHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uContrast");
        this.mMoonSaturationHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uSaturation");
        this.mMoonBlueTintHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uBlueTint");
        this.mMoonEclipseTypeHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uEclipseType");
        this.mMoonEclipseFractionHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uEclipseFraction");
        this.mMoonEclipsePhaseHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uEclipsePhase");
        this.mMoonShadowOffsetHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uShadowOffset");
        this.mMoonShadowColorHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uShadowColor");
        this.mMoonPenumbraColorHandle = GLES20.glGetUniformLocation(this.mMoonProgram, "uPenumbraColor");
    }

    private int createProgram(String str, String str2) {
        int loadShader = loadShader(35633, str);
        int loadShader2 = loadShader(35632, str2);
        if (loadShader == 0 || loadShader2 == 0) {
            return 0;
        }
        int glCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(glCreateProgram, loadShader2);
        GLES20.glLinkProgram(glCreateProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(glCreateProgram, 35714, iArr, 0);
        if (iArr[0] == 1) {
            return glCreateProgram;
        }
        Log.e(TAG, "Program link failed: " + GLES20.glGetProgramInfoLog(glCreateProgram));
        GLES20.glDeleteProgram(glCreateProgram);
        return 0;
    }

    private int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateShader;
        }
        Log.e(TAG, "Could not compile shader: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private void loadTextures() {
        this.mTexNight = loadTexture(R.drawable.night, true, false);
        this.mTexSunrise = loadTexture(R.drawable.sunrise, true, false);
        this.mTexSunset = loadTexture(R.drawable.sunset, true, false);
        this.mTexSky = loadTexture(R.drawable.sky, true, false);
        this.mTexSun = loadTexture(R.drawable.sun, false, false);
        this.mTexAA = createAlphaTexture();
        this.mTexDandelion = loadTexture(R.drawable.dandelion, false, false);
        this.mTexFirefly = loadTexture(R.drawable.firefly, false, false);
    }

    private void loadMoonTextures() {
        this.mTexMoonBase = loadTexture(R.drawable.grass_moon, false, false);
        this.mTexMoonMask = createMoonMaskTexture(512);
        GLES20.glBindTexture(3553, this.mTexMoonBase);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glBindTexture(3553, this.mTexMoonMask);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
    }

    private int createMoonMaskTexture(int i) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        int i2 = i * i;
        byte[] bArr = new byte[i2];
        float f = (i - 1) * 0.5f;
        float f2 = (i * 0.5f) - 1.0f;
        float f3 = 0.08f * f2;
        for (int i3 = 0; i3 < i; i3++) {
            for (int i4 = 0; i4 < i; i4++) {
                float f4 = i4 - f;
                float f5 = i3 - f;
                bArr[(i3 * i) + i4] = (byte) Math.round((1.0f - clamp(((((float) Math.sqrt((f4 * f4) + (f5 * f5))) - f2) + f3) / f3, 0.0f, 1.0f)) * 255.0f);
            }
        }
        ByteBuffer order = ByteBuffer.allocateDirect(i2).order(ByteOrder.nativeOrder());
        order.put(bArr).position(0);
        GLES20.glTexImage2D(3553, 0, 6406, i, i, 0, 6406, 5121, order);
        return iArr[0];
    }

    private int loadTexture(int i, boolean z, boolean z2) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i, options);
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, z2 ? 9984 : 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, z ? 10497 : 33071);
        GLES20.glTexParameteri(3553, 10243, z ? 10497 : 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        if (z2) {
            GLES20.glGenerateMipmap(3553);
        }
        decodeResource.recycle();
        return iArr[0];
    }

    private int createAlphaTexture() {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9984);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, 10497);
        GLES20.glTexParameteri(3553, 10243, 10497);
        ByteBuffer order = ByteBuffer.allocateDirect(4).order(ByteOrder.nativeOrder());
        order.put(new byte[]{0, -1, -1, 0}).position(0);
        GLES20.glTexImage2D(3553, 0, 6406, 4, 1, 0, 6406, 5121, order);
        ByteBuffer order2 = ByteBuffer.allocateDirect(2).order(ByteOrder.nativeOrder());
        order2.put(new byte[]{64, 64}).position(0);
        GLES20.glTexImage2D(3553, 1, 6406, 2, 1, 0, 6406, 5121, order2);
        ByteBuffer order3 = ByteBuffer.allocateDirect(1).order(ByteOrder.nativeOrder());
        order3.put(new byte[]{0}).position(0);
        GLES20.glTexImage2D(3553, 2, 6406, 1, 1, 0, 6406, 5121, order3);
        return iArr[0];
    }

    private void initNoise() {
        for (int i = 0; i < 256; i++) {
            this.p[i] = i;
            this.g2[i][0] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            this.g2[i][1] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            float[] fArr = this.g2[i];
            float f = fArr[0];
            float f2 = fArr[1];
            float sqrt = (float) Math.sqrt((f * f) + (f2 * f2));
            float[] fArr2 = this.g2[i];
            fArr2[0] = fArr2[0] / sqrt;
            fArr2[1] = fArr2[1] / sqrt;
        }
        for (int i2 = 255; i2 >= 0; i2--) {
            int nextInt = this.mRandom.nextInt(256);
            int[] iArr = this.p;
            int i3 = iArr[i2];
            iArr[i2] = iArr[nextInt];
            iArr[nextInt] = i3;
        }
        for (int i4 = 0; i4 < 258; i4++) {
            int[] iArr2 = this.p;
            int i5 = i4 + 256;
            iArr2[i5] = iArr2[i4];
            float[][] fArr3 = this.g2;
            float[] fArr4 = fArr3[i5];
            float[] fArr5 = fArr3[i4];
            fArr4[0] = fArr5[0];
            fArr4[1] = fArr5[1];
        }
    }

    private float turbulencef2(float f, float f2, float f3) {
        float f4 = 0.0f;
        for (float f5 = 1.0f; f5 <= f3; f5 *= 2.0f) {
            f4 += Math.abs(noisef2(f5 * f, f5 * f2)) / f5;
        }
        return f4;
    }

    private float noisef2(float f, float f2) {
        float f3 = f + 4096.0f;
        int i = (int) f3;
        int i2 = i & 255;
        int i3 = (i2 + 1) & 255;
        float f4 = f3 - i;
        float f5 = f4 - 1.0f;
        float f6 = f2 + 4096.0f;
        int i4 = (int) f6;
        int i5 = i4 & 255;
        int i6 = (i5 + 1) & 255;
        float f7 = f6 - i4;
        float f8 = f7 - 1.0f;
        int[] iArr = this.p;
        int i7 = iArr[i2];
        int i8 = iArr[i3];
        int i9 = iArr[i7 + i5];
        int i10 = iArr[i5 + i8];
        int i11 = iArr[i7 + i6];
        int i12 = iArr[i8 + i6];
        float noiseSCurve = noiseSCurve(f4);
        float noiseSCurve2 = noiseSCurve(f7);
        float[][] fArr = this.g2;
        float[] fArr2 = fArr[i9];
        float f9 = (fArr2[0] * f4) + (fArr2[1] * f7);
        float[] fArr3 = fArr[i10];
        float mix = mix(f9, (fArr3[0] * f5) + (f7 * fArr3[1]), noiseSCurve);
        float[][] fArr4 = this.g2;
        float[] fArr5 = fArr4[i11];
        float f10 = (f4 * fArr5[0]) + (fArr5[1] * f8);
        float[] fArr6 = fArr4[i12];
        return mix(mix, mix(f10, (f5 * fArr6[0]) + (f8 * fArr6[1]), noiseSCurve), noiseSCurve2) * 1.5f;
    }

    private void initBlades() {
        int i = this.mBladeCount;
        this.mBlades = new Blade[i];
        this.mBladeSizes = new int[i];
        for (int i2 = 0; i2 < this.mBladeCount; i2++) {
            Blade blade = new Blade();
            createBlade(blade);
            this.mBlades[i2] = blade;
            this.mBladeSizes[i2] = blade.size;
        }
    }

    private void updateBlades() {
        for (Blade blade : this.mBlades) {
            float random = random(-this.mWidth, this.mWidth);
            blade.xPos = random;
            blade.turbulencex = random * 0.006f;
            blade.yPos = this.mHeight;
        }
    }

    private void updateSettingsFromPrefs() {
        WallpaperSettings.GrassTint grassTint = WallpaperSettings.getGrassTint();
        int grassBladeCount = WallpaperSettings.getGrassBladeCount(200);
        boolean isGrassEnabled = WallpaperSettings.isGrassEnabled(true);
        boolean isNightInvert = WallpaperSettings.isNightInvert(false);
        boolean isGrassNightDesaturateEnabled = WallpaperSettings.isGrassNightDesaturateEnabled(false);
        boolean isAccurateSunEnabled = WallpaperSettings.isAccurateSunEnabled(false);
        boolean isSunEnabled = WallpaperSettings.isSunEnabled(true);
        boolean isMoonEnabled = WallpaperSettings.isMoonEnabled(true);
        float grassHeightScale = WallpaperSettings.getGrassHeightScale(1.0f);
        float grassWidthScale = WallpaperSettings.getGrassWidthScale(1.0f);
        boolean isDandelionEnabled = WallpaperSettings.isDandelionEnabled(false);
        boolean isFireflyEnabled = WallpaperSettings.isFireflyEnabled(false);
        int dandelionCount = WallpaperSettings.getDandelionCount(10);
        int fireflyCount = WallpaperSettings.getFireflyCount(16);
        float dandelionSpeedScale = WallpaperSettings.getDandelionSpeedScale(2.0f);
        int floatToIntBits = ((((((((((((((((((((((((((((((527 + grassBladeCount) * 31) + (isGrassEnabled ? 1 : 0)) * 31) + (isNightInvert ? 1 : 0)) * 31) + (isGrassNightDesaturateEnabled ? 1 : 0)) * 31) + (isAccurateSunEnabled ? 1 : 0)) * 31) + (isSunEnabled ? 1 : 0)) * 31) + (isMoonEnabled ? 1 : 0)) * 31) + Float.floatToIntBits(grassHeightScale)) * 31) + Float.floatToIntBits(grassWidthScale)) * 31) + (isDandelionEnabled ? 1 : 0)) * 31) + (isFireflyEnabled ? 1 : 0)) * 31) + dandelionCount) * 31) + fireflyCount) * 31) + Float.floatToIntBits(dandelionSpeedScale)) * 31) + (grassTint.enabled ? 1 : 0)) * 31) + grassTint.color;
        if (floatToIntBits == this.mSettingsHash) {
            return;
        }
        this.mSettingsHash = floatToIntBits;
        this.mGrassEnabled = isGrassEnabled;
        this.mNightInvert = isNightInvert;
        this.mNightDesaturateGrass = isGrassNightDesaturateEnabled;
        this.mUseAccurateSun = isAccurateSunEnabled;
        this.mSunEnabled = isSunEnabled;
        this.mMoonEnabled = isMoonEnabled;
        this.mGrassHeightScale = grassHeightScale;
        this.mGrassWidthScale = grassWidthScale;
        this.mDandelionEnabled = isDandelionEnabled;
        this.mFireflyEnabled = isFireflyEnabled;
        this.mDandelionCount = Math.max(1, dandelionCount);
        this.mFireflyCount = Math.max(1, fireflyCount);
        this.mDandelionSpeedScale = dandelionSpeedScale;
        this.mUseGrassTint = grassTint.enabled;
        this.mGrassTintR = ((grassTint.color >> 16) & 255) / 255.0f;
        this.mGrassTintG = ((grassTint.color >> 8) & 255) / 255.0f;
        float f = (grassTint.color & 255) / 255.0f;
        this.mGrassTintB = f;
        float[] rgbToHsb = rgbToHsb(this.mGrassTintR, this.mGrassTintG, f);
        this.mGrassTintH = rgbToHsb[0];
        this.mGrassTintS = rgbToHsb[1];
        this.mGrassTintV = rgbToHsb[2];
        if (grassBladeCount > 0 && grassBladeCount != this.mBladeCount) {
            this.mBladeCount = grassBladeCount;
            initBlades();
            buildBladeIndexBuffer();
        }
        Dandelion[] dandelionArr = this.mDandelions;
        if (dandelionArr == null || dandelionArr.length != this.mDandelionCount) {
            initDandelions();
        }
        Firefly[] fireflyArr = this.mFireflies;
        if (fireflyArr == null || fireflyArr.length != this.mFireflyCount) {
            initFireflies();
        }
    }

    private void initDandelions() {
        this.mDandelions = new Dandelion[this.mDandelionCount];
        for (int i = 0; i < this.mDandelionCount; i++) {
            Dandelion dandelion = new Dandelion();
            resetDandelion(dandelion, true);
            this.mDandelions[i] = dandelion;
        }
    }

    private void resetDandelion(Dandelion dandelion, boolean z) {
        float random = random(32.0f, 72.0f) * DANDELION_SIZE_SCALE;
        dandelion.size = random;
        dandelion.y = random(this.mHeight * 0.1f, this.mHeight * 0.9f);
        dandelion.speed = random(20.0f, 60.0f);
        dandelion.swayPhase = random(0.0f, 6.28318f);
        dandelion.swaySpeed = random(TINT_STRENGTH, 1.4f);
        dandelion.rotationDeg = random(-15.0f, 15.0f);
        if (z) {
            dandelion.x = random(-this.mWidth, 0.0f) - random;
        } else {
            dandelion.x = (-random) - random(0.0f, this.mWidth * 0.2f);
        }
    }

    private void initFireflies() {
        this.mFireflies = new Firefly[this.mFireflyCount];
        for (int i = 0; i < this.mFireflyCount; i++) {
            Firefly firefly = new Firefly();
            firefly.x = random(0.0f, this.mWidth);
            firefly.y = random(0.0f, this.mHeight);
            firefly.vx = random(-10.0f, 10.0f);
            firefly.vy = random(-8.0f, 8.0f);
            firefly.size = random(FIREFLY_SIZE_SCALE, 12.0f) * FIREFLY_SIZE_SCALE;
            firefly.phase = random(0.0f, 6.28318f);
            firefly.flickerSpeed = random(0.8f, DANDELION_SPEED_SCALE);
            this.mFireflies[i] = firefly;
        }
    }

    private void createBlade(Blade blade) {
        float random = random(4.0f) + 4.0f;
        float random2 = random(-this.mWidth, this.mWidth);
        blade.angle = 0.0f;
        float f = random / 0.5f;
        blade.size = (int) f;
        blade.xPos = random2;
        blade.yPos = this.mHeight;
        blade.offset = random(0.2f) - 0.1f;
        blade.scale = (4.0f / f) + ((random(TINT_STRENGTH) + 0.2f) * 0.5f);
        blade.lengthX = (random(4.5f) + 3.0f) * 0.5f * random;
        blade.lengthY = (random(5.5f) + 2.0f) * 0.5f * random;
        blade.hardness = (random(1.0f) + 0.2f) * 0.5f;
        blade.h = random(0.02f) + 0.2f;
        blade.s = random(0.22f) + 0.78f;
        blade.b = random(0.65f) + 0.35f;
        blade.turbulencex = random2 * 0.006f;
    }

    private void buildBladeIndexBuffer() {
        this.mVertexCount = 0;
        this.mIndexCount = 0;
        for (int i : this.mBladeSizes) {
            this.mIndexCount += i * 2 * 3;
            this.mVertexCount += i + 2;
        }
        this.mGrassVertexBuffer = ByteBuffer.allocateDirect(this.mVertexCount * 2 * 8 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        int i2 = this.mIndexCount;
        short[] sArr = new short[i2];
        int i3 = 0;
        int i4 = 0;
        for (int i5 : this.mBladeSizes) {
            int i6 = 0;
            while (i6 < i5) {
                sArr[i3 + 0] = (short) (i4 + 0);
                short s = (short) (i4 + 1);
                sArr[i3 + 1] = s;
                int i7 = i4 + 2;
                short s2 = (short) i7;
                sArr[i3 + 2] = s2;
                sArr[i3 + 3] = s;
                sArr[i3 + 4] = (short) (i4 + 3);
                sArr[i3 + 5] = s2;
                i3 += 6;
                i6++;
                i4 = i7;
            }
            i4 += 2;
        }
        ShortBuffer asShortBuffer = ByteBuffer.allocateDirect(i2 * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        this.mGrassIndexBuffer = asShortBuffer;
        asShortBuffer.put(sArr).position(0);
    }

    private float random(float f) {
        return this.mRandom.nextFloat() * f;
    }

    private float random(float f, float f2) {
        return f + (this.mRandom.nextFloat() * (f2 - f));
    }

    private float timeFraction() {
        if (!isPreview()) {
            Calendar calendar = Calendar.getInstance(this.mTimeZone);
            return (((calendar.get(11) * 3600.0f) + (calendar.get(12) * 60.0f)) + calendar.get(13)) / SECONDS_IN_DAY;
        }
        return ((System.currentTimeMillis() % 30000) / 30000.0f) - 0;
    }

    private void updateSunTimes() {
        float f;
        float f2;
        if (this.mSunCalculator != null) {
            this.mTimeZone = TimeZone.getDefault();
            this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
            Calendar calendar = Calendar.getInstance(this.mTimeZone);
            double computeSunriseTime = this.mSunCalculator.computeSunriseTime(96.0d, calendar);
            double computeSunsetTime = this.mSunCalculator.computeSunsetTime(96.0d, calendar);
            if (!Double.isNaN(computeSunriseTime) && !Double.isNaN(computeSunsetTime) && computeSunriseTime > 0.0d && computeSunriseTime < 24.0d && computeSunsetTime > 0.0d && computeSunsetTime < 24.0d && computeSunriseTime < computeSunsetTime) {
                f = SunCalculator.timeToDayFraction(computeSunriseTime);
                f2 = SunCalculator.timeToDayFraction(computeSunsetTime);
                this.mDawn = clamp(f, 0.0f, 1.0f);
                float clamp = clamp(f2, 0.0f, 1.0f);
                this.mDusk = clamp;
                this.mMorning = this.mDawn + 0.083333336f;
                this.mAfternoon = clamp - 0.083333336f;
                this.mLastSunUpdateMs = System.currentTimeMillis();
            }
        }
        f = 0.3f;
        f2 = 0.75f;
        this.mDawn = clamp(f, 0.0f, 1.0f);
        float clamp2 = clamp(f2, 0.0f, 1.0f);
        this.mDusk = clamp2;
        this.mMorning = this.mDawn + 0.083333336f;
        this.mAfternoon = clamp2 - 0.083333336f;
        this.mLastSunUpdateMs = System.currentTimeMillis();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        boolean z;
        float f;
        if (this.mInitialized) {
            if (!this.mGLInitialized) {
                if (this.mResources == null) {
                    return;
                } else {
                    initGL();
                }
            }
            updateSettingsFromPrefs();
            long uptimeMillis = SystemClock.uptimeMillis();
            float f2 = 0.0f;
            float clamp = this.mLastAnimTimeMs > 0 ? clamp((uptimeMillis - this.mLastAnimTimeMs) / 1000.0f, 0.0f, 0.05f) : 0.016f;
            this.mLastAnimTimeMs = uptimeMillis;
            if (this.mLastSunUpdateMs == 0 || System.currentTimeMillis() - this.mLastSunUpdateMs > 3600000) {
                updateSunTimes();
            }
            GLES20.glClear(16384);
            float mix = mix(this.mWidth, 0.0f, this.mXOffset);
            float timeFraction = timeFraction();
            float f3 = 1.0f;
            if (this.mUseAccurateSun && this.mSunCalculator != null) {
                updateAccurateWeights();
                GLES20.glUseProgram(this.mSkyProgram);
                GLES20.glBlendFunc(770, 771);
                GLES20.glUniformMatrix4fv(this.mSkyMatrixHandle, 1, false, this.mProjectionMatrix, 0);
                drawAccurateBackground();
                if (this.mSunEnabled && this.mTexSun != 0) {
                    drawSun();
                }
                float[] fArr = this.mAccurateWeights;
                f = clamp(fArr[3] + ((fArr[1] + fArr[2]) * TINT_STRENGTH), 0.0f, 1.0f);
                z = this.mLastSunAltitude < 0.0d;
            } else {
                GLES20.glUseProgram(this.mBackgroundProgram);
                GLES20.glBlendFunc(770, 771);
                GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
                float drawBackground = drawBackground(timeFraction);
                z = timeFraction < this.mDawn || timeFraction > this.mDusk;
                f = drawBackground;
            }
            drawMoon();
            GLES20.glUseProgram(this.mGrassProgram);
            GLES20.glBlendFunc(770, 771);
            GLES20.glUniformMatrix4fv(this.mGrassMatrixHandle, 1, false, this.mProjectionMatrix, 0);
            if (this.mNightDesaturateGrass) {
                f2 = this.mUseAccurateSun ? this.mAccurateWeights[0] : clamp(1.0f - f, 0.0f, 1.0f);
            } else {
                f3 = f;
            }
            drawBlades(f3, mix, f2);
            drawSprites(clamp, uptimeMillis, z);
        }
    }

    private void drawSprites(float f, long j, boolean z) {
        Firefly[] fireflyArr;
        Dandelion[] dandelionArr;
        if (this.mSpriteBuffer == null) {
            this.mSpriteBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        GLES20.glUseProgram(this.mBackgroundProgram);
        GLES20.glBlendFunc(770, 771);
        GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        if (!z && this.mDandelionEnabled && this.mTexDandelion != 0 && (dandelionArr = this.mDandelions) != null) {
            for (Dandelion dandelion : dandelionArr) {
                dandelion.x += dandelion.speed * DANDELION_SPEED_SCALE * this.mDandelionSpeedScale * f;
                float sin = ((float) Math.sin(dandelion.swayPhase + (j * 0.001f * dandelion.swaySpeed))) * FIREFLY_SIZE_SCALE;
                float f2 = dandelion.x;
                float f3 = dandelion.y + sin;
                if (f2 > this.mWidth + dandelion.size) {
                    resetDandelion(dandelion, false);
                    f2 = dandelion.x;
                }
                drawSprite(this.mTexDandelion, f2, f3, dandelion.size, 0.9f, true, dandelion.rotationDeg);
            }
        }
        if (!z || !this.mFireflyEnabled || this.mTexFirefly == 0 || (fireflyArr = this.mFireflies) == null) {
            return;
        }
        float f4 = j * 0.001f;
        for (Firefly firefly : fireflyArr) {
            firefly.x += firefly.vx * f;
            firefly.y += firefly.vy * f;
            if (firefly.x < 0.0f) {
                firefly.x = this.mWidth;
            }
            if (firefly.x > this.mWidth) {
                firefly.x = 0.0f;
            }
            if (firefly.y < 0.0f) {
                firefly.y = this.mHeight;
            }
            if (firefly.y > this.mHeight) {
                firefly.y = 0.0f;
            }
            float sin2 = (((float) Math.sin(firefly.phase + (firefly.flickerSpeed * f4))) * 0.5f) + 0.5f;
            drawSprite(this.mTexFirefly, firefly.x, firefly.y, firefly.size * ((sin2 * 0.4f) + 0.8f), (sin2 * 0.8f) + 0.2f, false, 0.0f);
        }
    }

    private void drawSprite(int i, float f, float f2, float f3, float f4, boolean z, float f5) {
        float f6 = 0.5f * f3;
        double radians = (float) Math.toRadians(f5);
        float cos = (float) Math.cos(radians);
        float sin = (float) Math.sin(radians);
        float f7 = -f6;
        float f8 = f7 * cos;
        float f9 = f7 * sin;
        float f10 = (f8 - f9) + f;
        float f11 = f9 + f8 + f2;
        float f12 = sin * f6;
        float f13 = (f8 - f12) + f;
        float f14 = f6 * cos;
        float f15 = f9 + f14 + f2;
        float f16 = (f14 - f12) + f;
        float f17 = f12 + f14 + f2;
        float f18 = (f14 - f9) + f;
        float f19 = f12 + f8 + f2;
        float f20 = z ? 0.0f : 1.0f;
        float f21 = z ? 1.0f : 0.0f;
        this.mSpriteBuffer.clear();
        this.mSpriteBuffer.put(new float[]{f10, f11, 0.0f, f20, f13, f15, 0.0f, f21, f16, f17, 1.0f, f21, f18, f19, 1.0f, f20}).position(0);
        GLES20.glEnableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glVertexAttribPointer(this.mBgPositionHandle, 2, 5126, false, 16, (Buffer) this.mSpriteBuffer);
        this.mSpriteBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mBgTexHandle);
        GLES20.glVertexAttribPointer(this.mBgTexHandle, 2, 5126, false, 16, (Buffer) this.mSpriteBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.mBgSamplerHandle, 0);
        GLES20.glUniform1f(this.mBgAlphaHandle, f4);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mBgTexHandle);
    }

    private float drawBackground(float f) {
        if (f >= 0.0f && f < this.mDawn) {
            setAlpha(1.0f);
            drawNight();
        } else {
            float f2 = this.mDawn;
            if (f >= f2) {
                float f3 = this.mMorning;
                if (f <= f3) {
                    float f4 = f2 + ((f3 - f2) * 0.5f);
                    if (f <= f4) {
                        setAlpha(1.0f);
                        drawNight();
                        float normf = normf(this.mDawn, f4, f);
                        setAlpha(normf);
                        drawSunrise();
                        return normf;
                    }
                    setAlpha(1.0f);
                    drawSunrise();
                    setAlpha(normf(f4, this.mMorning, f));
                    drawNoon();
                    return 1.0f;
                }
            }
            if (f > this.mMorning && f < this.mAfternoon) {
                setAlpha(1.0f);
                drawNoon();
                return 1.0f;
            }
            float f5 = this.mAfternoon;
            if (f >= f5) {
                float f6 = this.mDusk;
                if (f <= f6) {
                    float f7 = f5 + ((f6 - f5) * 0.5f);
                    if (f <= f7) {
                        setAlpha(1.0f);
                        drawNoon();
                        float normf2 = normf(this.mAfternoon, f7, f);
                        setAlpha(normf2);
                        float f8 = 1.0f - normf2;
                        drawSunset();
                        return f8;
                    }
                    setAlpha(1.0f);
                    drawSunset();
                    setAlpha(normf(f7, this.mDusk, f));
                    drawNight();
                }
            }
            if (f <= this.mDusk) {
                return 1.0f;
            }
            setAlpha(1.0f);
            drawNight();
        }
        return 0.0f;
    }

    private void setAlpha(float f) {
        GLES20.glUniform1f(this.mBgAlphaHandle, f);
    }

    private void drawNight() {
        if (this.mNightInvert) {
            drawBackgroundQuad(this.mTexNight, 0.0f, -32.0f, 0.0f, 1.0f, 0.0f, this.mHeight, 0.0f, 0.0f, this.mWidth, this.mHeight, 2.0f, 0.0f, this.mWidth, -32.0f, 2.0f, 1.0f);
        } else {
            drawBackgroundQuad(this.mTexNight, 0.0f, -32.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 2.0f, 1.0f, this.mWidth, -32.0f, 2.0f, 0.0f);
        }
    }

    private void drawSunrise() {
        drawRect(this.mTexSunrise);
    }

    private void drawNoon() {
        drawRect(this.mTexSky);
    }

    private void drawSunset() {
        drawRect(this.mTexSunset);
    }

    private void drawRect(int i) {
        drawBackgroundQuad(i, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 1.0f, 1.0f, this.mWidth, 0.0f, 1.0f, 0.0f);
    }

    private void drawBackgroundQuad(int i, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10, float f11, float f12, float f13, float f14, float f15, float f16) {
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        asFloatBuffer.put(new float[]{f, f2, f3, f4, f5, f6, f7, f8, f9, f10, f11, f12, f13, f14, f15, f16}).position(0);
        GLES20.glEnableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glVertexAttribPointer(this.mBgPositionHandle, 2, 5126, false, 16, (Buffer) asFloatBuffer);
        asFloatBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mBgTexHandle);
        GLES20.glVertexAttribPointer(this.mBgTexHandle, 2, 5126, false, 16, (Buffer) asFloatBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.mBgSamplerHandle, 0);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mBgTexHandle);
    }

    /* JADX WARN: Code restructure failed: missing block: B:74:0x01c5, code lost:
    
        if (isBetweenClock(r10, r12, r6) != false) goto L89;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateAccurateWeights() {
        /*
            Method dump skipped, instructions count: 556
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.grass.GrassGL.updateAccurateWeights():void");
    }

    /* JADX WARN: Removed duplicated region for block: B:7:0x0017 A[RETURN] */
    /* JADX WARN: Removed duplicated region for block: B:9:0x0018  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private float clockProgress(float r3, float r4, float r5) {
        /*
            r2 = this;
            int r0 = (r4 > r5 ? 1 : (r4 == r5 ? 0 : -1))
            if (r0 > 0) goto L7
            float r5 = r5 - r4
        L5:
            float r3 = r3 - r4
            goto L12
        L7:
            r0 = 1152647168(0x44b40000, float:1440.0)
            float r0 = r0 - r4
            float r5 = r5 + r0
            int r1 = (r3 > r4 ? 1 : (r3 == r4 ? 0 : -1))
            if (r1 < 0) goto L10
            goto L5
        L10:
            float r0 = r0 + r3
            r3 = r0
        L12:
            r4 = 0
            int r0 = (r5 > r4 ? 1 : (r5 == r4 ? 0 : -1))
            if (r0 > 0) goto L18
            return r4
        L18:
            float r3 = r3 / r5
            r5 = 1065353216(0x3f800000, float:1.0)
            float r3 = r2.clamp(r3, r4, r5)
            return r3
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.grass.GrassGL.clockProgress(float, float, float):float");
    }

    private void updateLocationFromSystem(long j) {
        Context appContext;
        LocationManager locationManager;
        Location lastKnownLocation = null;
        Location location;
        if (this.mUseAccurateSun) {
            long j2 = this.mLastLocationUpdateMs;
            if ((j2 == 0 || j - j2 >= 300000) && (appContext = GLESWallpaper.getAppContext()) != null) {
                boolean z = ContextCompat.checkSelfPermission(appContext, "android.permission.ACCESS_FINE_LOCATION") == 0;
                boolean z2 = ContextCompat.checkSelfPermission(appContext, "android.permission.ACCESS_COARSE_LOCATION") == 0;
                if ((z || z2) && (locationManager = (LocationManager) appContext.getSystemService("location")) != null) {
                    Location location2 = null;
                    if (z) {
                        try {
                            lastKnownLocation = locationManager.getLastKnownLocation("gps");
                        } catch (SecurityException unused) {
                            location = location2;
                        }
                    } else {
                        lastKnownLocation = null;
                    }
                    Location lastKnownLocation2 = locationManager.getLastKnownLocation("network");
                    Location lastKnownLocation3 = locationManager.getLastKnownLocation("passive");
                    location2 = pickBestLocation(lastKnownLocation, lastKnownLocation2);
                    location = pickBestLocation(location2, lastKnownLocation3);
                    if (location != null) {
                        this.mLocation.setLatitude(location.getLatitude());
                        this.mLocation.setLongitude(location.getLongitude());
                        this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
                        this.mLastLocationUpdateMs = j;
                    }
                }
            }
        }
    }

    private Location pickBestLocation(Location location, Location location2) {
        return location == null ? location2 : (location2 != null && location.getTime() < location2.getTime()) ? location2 : location;
    }

    private void drawAccurateBackground() {
        if (this.mSkyQuadBuffer == null) {
            this.mSkyQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        this.mSkyQuadBuffer.clear();
        this.mSkyQuadBuffer.put(new float[]{0.0f, 0.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 1.0f, 1.0f, this.mWidth, 0.0f, 1.0f, 0.0f}).position(0);
        GLES20.glEnableVertexAttribArray(this.mSkyPositionHandle);
        GLES20.glVertexAttribPointer(this.mSkyPositionHandle, 2, 5126, false, 16, (Buffer) this.mSkyQuadBuffer);
        this.mSkyQuadBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mSkyTexHandle);
        GLES20.glVertexAttribPointer(this.mSkyTexHandle, 2, 5126, false, 16, (Buffer) this.mSkyQuadBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexNight);
        GLES20.glUniform1i(this.mSkySamplerNightHandle, 0);
        GLES20.glActiveTexture(33985);
        GLES20.glBindTexture(3553, this.mTexSunrise);
        GLES20.glUniform1i(this.mSkySamplerSunriseHandle, 1);
        GLES20.glActiveTexture(33986);
        GLES20.glBindTexture(3553, this.mTexSunset);
        GLES20.glUniform1i(this.mSkySamplerSunsetHandle, 2);
        GLES20.glActiveTexture(33987);
        GLES20.glBindTexture(3553, this.mTexSky);
        GLES20.glUniform1i(this.mSkySamplerSkyHandle, 3);
        GLES20.glUniform1f(this.mSkyWeightNightHandle, this.mAccurateWeights[0]);
        GLES20.glUniform1f(this.mSkyWeightSunriseHandle, this.mAccurateWeights[1]);
        GLES20.glUniform1f(this.mSkyWeightSunsetHandle, this.mAccurateWeights[2]);
        GLES20.glUniform1f(this.mSkyWeightSkyHandle, this.mAccurateWeights[3]);
        GLES20.glUniform1f(this.mSkyNightInvertHandle, this.mNightInvert ? 1.0f : 0.0f);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mSkyPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mSkyTexHandle);
    }

    private void drawSun() {
        float f;
        float clamp;
        if (this.mSunCalculator == null) {
            return;
        }
        if (this.mSpriteBuffer == null) {
            this.mSpriteBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        Calendar calendar = Calendar.getInstance(this.mTimeZone);
        double d = this.mLastSunriseOfficialHour;
        double d2 = this.mLastSunsetOfficialHour;
        if (d >= 0.0d && d < 24.0d && d2 > 0.0d && d2 <= 24.0d && d2 > d) {
            float clamp2 = (clamp((((calendar.get(11) + (calendar.get(12) / 60.0f)) + (calendar.get(13) / 3600.0f)) - ((float) d)) / ((float) (d2 - d)), -0.1f, 1.1f) * 1.4f) - 0.1f;
            f = this.mWidth;
            clamp = clamp(clamp2, -0.1f, 1.1f);
        } else {
            float clamp3 = (clamp((float) ((this.mSunCalculator.computeHourAngle(calendar) + 180.0d) / 360.0d), -0.1f, 1.1f) * 1.4f) - 0.1f;
            f = this.mWidth;
            clamp = clamp(clamp3, -0.1f, 1.1f);
        }
        float clamp4 = clamp((float) ((this.mLastSunAltitude + 6.0d) / 12.0d), 0.0f, 1.0f);
        GLES20.glUseProgram(this.mBackgroundProgram);
        GLES20.glBlendFunc(770, 771);
        GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        drawSprite(this.mTexSun, f * clamp, this.mHeight * (1.0f - (clamp((float) this.mLastSunAltitude, 0.0f, 90.0f) / 90.0f)), this.mWidth * 0.32f, clamp4, false, 0.0f);
    }

    private void drawMoon() {
        MoonCalculator.MoonData compute;
        if (!this.mUseAccurateSun || !this.mMoonEnabled || this.mMoonProgram == 0 || this.mTexMoonBase == 0 || this.mTexMoonMask == 0 || (compute = MoonCalculator.compute(Calendar.getInstance(this.mTimeZone), this.mLocation.getLatitude(), this.mLocation.getLongitude())) == null || compute.moonAltitudeDeg <= -2.0d) {
            return;
        }
        int i = (this.mUseAccurateSun ? this.mLastSunAltitude : compute.sunAltitudeDeg) > 0.0d ? 1 : 0;
        float clamp = clamp((float) ((compute.moonAltitudeDeg + 2.0d) / 30.0d), 0.0f, 1.0f);
        MoonEclipse computeMoonEclipse = computeMoonEclipse(compute);
        float clamp2 = this.mWidth * clamp((float) ((compute.moonHourAngleDeg + 180.0d) / 360.0d), -0.1f, 1.1f);
        float clamp3 = this.mHeight * (1.0f - (clamp((float) compute.moonAltitudeDeg, 0.0f, 90.0f) / 90.0f));
        float f = this.mWidth * 0.24f;
        GLES20.glUseProgram(this.mMoonProgram);
        if (i != 0) {
            GLES20.glBlendFunc(1, 769);
        } else {
            GLES20.glBlendFunc(770, 771);
        }
        GLES20.glUniformMatrix4fv(this.mMoonMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        GLES20.glUniform1f(this.mMoonPhaseHandle, (float) compute.phaseAngleUtcDeg);
        GLES20.glUniform1f(this.mMoonBrightnessHandle, clamp);
        GLES20.glUniform1f(this.mMoonAlphaHandle, 1.0f);
        GLES20.glUniform1i(this.mMoonIsDaytimeHandle, i);
        GLES20.glUniform1f(this.mMoonContrastHandle, 1.0f);
        GLES20.glUniform1f(this.mMoonSaturationHandle, 1.0f);
        GLES20.glUniform1f(this.mMoonBlueTintHandle, 0.0f);
        GLES20.glUniform1i(this.mMoonEclipseTypeHandle, computeMoonEclipse.type);
        GLES20.glUniform1f(this.mMoonEclipseFractionHandle, computeMoonEclipse.fraction);
        GLES20.glUniform1f(this.mMoonEclipsePhaseHandle, computeMoonEclipse.phase);
        GLES20.glUniform2f(this.mMoonShadowOffsetHandle, computeMoonEclipse.shadowOffsetX, computeMoonEclipse.shadowOffsetY);
        GLES20.glUniform3f(this.mMoonShadowColorHandle, TINT_STRENGTH, 0.2f, 0.1f);
        GLES20.glUniform3f(this.mMoonPenumbraColorHandle, 0.2f, 0.2f, 0.2f);
        drawMoonSprite(clamp2, clamp3, f);
    }

    private void drawMoonSprite(float f, float f2, float f3) {
        if (this.mMoonBuffer == null) {
            this.mMoonBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        float f4 = 0.5f * f3;
        float f5 = f - f4;
        float f6 = f2 - f4;
        float f7 = f + f4;
        float f8 = f2 + f4;
        this.mMoonBuffer.clear();
        this.mMoonBuffer.put(new float[]{f5, f6, 0.0f, 0.0f, f5, f8, 0.0f, 1.0f, f7, f8, 1.0f, 1.0f, f7, f6, 1.0f, 0.0f}).position(0);
        GLES20.glEnableVertexAttribArray(this.mMoonPositionHandle);
        GLES20.glVertexAttribPointer(this.mMoonPositionHandle, 2, 5126, false, 16, (Buffer) this.mMoonBuffer);
        this.mMoonBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mMoonTexHandle);
        GLES20.glVertexAttribPointer(this.mMoonTexHandle, 2, 5126, false, 16, (Buffer) this.mMoonBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexMoonBase);
        GLES20.glUniform1i(this.mMoonSamplerBaseHandle, 0);
        GLES20.glActiveTexture(33985);
        GLES20.glBindTexture(3553, this.mTexMoonMask);
        GLES20.glUniform1i(this.mMoonSamplerMaskHandle, 1);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mMoonPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mMoonTexHandle);
    }

    private double computeDaytimeContrast(MoonCalculator.MoonData moonData, double d) {
        if (d <= 0.0d) {
            return 1.0d;
        }
        return Math.max(0.0d, ((Math.log10(Math.pow(10.0d, 10.68d) * Math.max(1.0E-4d, 1.0d - Math.cos(Math.toRadians(d)))) * (-2.5d)) - (((((1.0d - Math.cos(Math.toRadians(moonData.phaseAngleUtcDeg))) * 12.5d) / 2.0d) + 0.23d) - (moonData.moonAltitudeDeg * 0.02d))) / 10.0d);
    }

    private static class MoonEclipse {
        final float fraction;
        final float phase;
        final float shadowOffsetX;
        final float shadowOffsetY;
        final int type;

        MoonEclipse(int i, float f, float f2, float f3, float f4) {
            this.type = i;
            this.fraction = f;
            this.phase = f2;
            this.shadowOffsetX = f3;
            this.shadowOffsetY = f4;
        }
    }

    private MoonEclipse computeMoonEclipse(MoonCalculator.MoonData moonData) {
        if (Math.abs(moonData.phaseAngleUtcDeg - 180.0d) > 10.0d) {
            return new MoonEclipse(0, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        double abs = Math.abs(moonData.moonLatitudeUtcDeg);
        if (abs > 10.2d) {
            return new MoonEclipse(0, 0.0f, 0.0f, 0.0f, 0.0f);
        }
        double d = (1.0d - abs) / 0.27d;
        double d2 = (1.5d - abs) / 0.27d;
        float f = (float) d2;
        float clamp = clamp(f, 0.0f, 1.0f);
        float f2 = (float) d;
        float clamp2 = clamp(f2, 0.0f, 1.0f);
        float clamp3 = clamp((float) (d - 1.0d), 0.0f, 1.0f);
        double radians = Math.toRadians(moonData.phaseAngleUtcDeg);
        float f3 = d <= 0.0d ? clamp * HALF_TESSELATION : d < 1.0d ? (clamp2 * 0.35f) + HALF_TESSELATION : (clamp3 * 0.2f) + TINT_STRENGTH;
        float mix = (Math.sin(radians) >= 0.0d ? 1.0f : -1.0f) * mix(DANDELION_SPEED_SCALE, -1.6f, smoothstep(0.0f, 1.0f, f3));
        if (d > 1.0d) {
            return new MoonEclipse(3, f2, f3, mix, 0.0f);
        }
        if (d > 0.0d) {
            return new MoonEclipse(2, f2, f3, mix, 0.0f);
        }
        if (d2 > 0.0d) {
            return new MoonEclipse(1, clamp(f, 0.0f, 1.0f), f3, mix, 0.0f);
        }
        return new MoonEclipse(0, 0.0f, 0.0f, 0.0f, 0.0f);
    }

    private float smoothstep(float f, float f2, float f3) {
        float clamp = clamp((f3 - f) / (f2 - f), 0.0f, 1.0f);
        return clamp * clamp * (3.0f - (clamp * 2.0f));
    }

    private void drawBlades(float f, float f2, float f3) {
        FloatBuffer floatBuffer;
        if (!this.mGrassEnabled || (floatBuffer = this.mGrassVertexBuffer) == null || this.mGrassIndexBuffer == null) {
            return;
        }
        floatBuffer.clear();
        float uptimeMillis = SystemClock.uptimeMillis() * 4.0E-5f;
        for (Blade blade : this.mBlades) {
            appendBladeVertices(blade, f, f2, uptimeMillis, f3, this.mGrassVertexBuffer);
        }
        this.mGrassVertexBuffer.position(0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexAA);
        GLES20.glUniform1i(this.mGrassSamplerHandle, 0);
        GLES20.glEnableVertexAttribArray(this.mGrassPositionHandle);
        GLES20.glVertexAttribPointer(this.mGrassPositionHandle, 2, 5126, false, 32, (Buffer) this.mGrassVertexBuffer);
        this.mGrassVertexBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mGrassColorHandle);
        GLES20.glVertexAttribPointer(this.mGrassColorHandle, 4, 5126, false, 32, (Buffer) this.mGrassVertexBuffer);
        this.mGrassVertexBuffer.position(6);
        GLES20.glEnableVertexAttribArray(this.mGrassTexHandle);
        GLES20.glVertexAttribPointer(this.mGrassTexHandle, 2, 5126, false, 32, (Buffer) this.mGrassVertexBuffer);
        this.mGrassIndexBuffer.position(0);
        GLES20.glDrawElements(4, this.mIndexCount, 5123, this.mGrassIndexBuffer);
        GLES20.glDisableVertexAttribArray(this.mGrassPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mGrassColorHandle);
        GLES20.glDisableVertexAttribArray(this.mGrassTexHandle);
    }

    private void appendBladeVertices(Blade blade, float f, float f2, float f3, float f4, FloatBuffer floatBuffer) {
        float f5 = blade.scale * this.mGrassWidthScale;
        float f6 = blade.angle;
        float f7 = blade.xPos + f2;
        int i = blade.size;
        float f8 = blade.h;
        float f9 = blade.s;
        float mix = mix(0.0f, blade.b, f);
        if (this.mUseGrassTint) {
            f8 = this.mGrassTintH;
            f9 = this.mGrassTintS;
            mix = clamp(mix * this.mGrassTintV, 0.0f, 1.0f);
        }
        if (this.mNightDesaturateGrass && f4 > 0.0f) {
            f9 = mix(f9, 0.0f, clamp(f4, 0.0f, 1.0f));
        }
        int hsbToRgb = hsbToRgb(f8, f9, mix);
        float red = Color.red(hsbToRgb) / 255.0f;
        float green = Color.green(hsbToRgb) / 255.0f;
        float blue = Color.blue(hsbToRgb) / 255.0f;
        float clamp = clamp(f6 + (((((turbulencef2(blade.turbulencex, f3, 4.0f) - 0.5f) * 0.5f) + blade.offset) - f6) * 0.15f), -0.09f, MAX_BEND);
        float f10 = blade.yPos;
        float f11 = clamp * blade.hardness;
        float f12 = i * f5;
        float f13 = f10 + HALF_TESSELATION;
        putVertex(floatBuffer, f7 - f12, f13, red, green, blue, 1.0f, 0.0f, 0.0f);
        putVertex(floatBuffer, f7 + f12, f13, red, green, blue, 1.0f, 1.0f, 0.0f);
        float f14 = f7;
        int i2 = i;
        float f15 = f10;
        float f16 = HALF_PI;
        while (i2 > 0) {
            float f17 = blade.lengthX * this.mGrassHeightScale;
            float f18 = blade.lengthY * this.mGrassHeightScale;
            double d = f16;
            float cos = f14 - (((float) Math.cos(d)) * f17);
            float sin = f15 - (((float) Math.sin(d)) * f18);
            float f19 = (i2 * f5) - f5;
            putVertex(floatBuffer, cos - f19, sin, red, green, blue, 1.0f, 0.0f, 0.0f);
            putVertex(floatBuffer, cos + f19, sin, red, green, blue, 1.0f, 1.0f, 0.0f);
            f16 += f11;
            i2--;
            f14 = cos;
            f15 = sin;
        }
        blade.angle = clamp;
    }

    private void putVertex(FloatBuffer floatBuffer, float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8) {
        floatBuffer.put(f);
        floatBuffer.put(f2);
        floatBuffer.put(f3);
        floatBuffer.put(f4);
        floatBuffer.put(f5);
        floatBuffer.put(f6);
        floatBuffer.put(f7);
        floatBuffer.put(f8);
    }

    private float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }

    private int hsbToRgb(float f, float f2, float f3) {
        float f4 = 0.0f;
        float f5 = (f - ((int) f)) * FIREFLY_SIZE_SCALE;
        int i = (int) f5;
        float f6 = f5 - i;
        float f7 = (1.0f - f2) * f3;
        float f8 = (1.0f - (f2 * f6)) * f3;
        float f9 = (1.0f - (f2 * (1.0f - f6))) * f3;
        if (i == 0) {
            f7 = f9;
            f9 = f7;
        } else if (i != 1) {
            if (i == 2) {
                f4 = f7;
                f7 = f3;
            } else if (i == 3) {
                f9 = f3;
                f3 = f7;
                f7 = f8;
            } else if (i == 4) {
                f4 = f9;
                f9 = f3;
            } else if (i != 5) {
                f3 = 0.0f;
                f9 = 0.0f;
                f7 = 0.0f;
            } else {
                f9 = f8;
            }
            f3 = f4;
        } else {
            f9 = f7;
            f7 = f3;
            f3 = f8;
        }
        return Color.argb(255, (int) (f3 * 255.0f), (int) (f7 * 255.0f), (int) (f9 * 255.0f));
    }

    private float[] rgbToHsb(float f, float f2, float f3) {
        float max = Math.max(f, Math.max(f2, f3));
        float min = max - Math.min(f, Math.min(f2, f3));
        float f4 = (min == 0.0f ? 0.0f : max == f ? ((f2 - f3) / min) % FIREFLY_SIZE_SCALE : max == f2 ? ((f3 - f) / min) + 2.0f : 4.0f + ((f - f2) / min)) / FIREFLY_SIZE_SCALE;
        if (f4 < 0.0f) {
            f4 += 1.0f;
        }
        return new float[]{f4, max != 0.0f ? min / max : 0.0f, max};
    }
}
