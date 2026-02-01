package com.android.wallpaper.grass;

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
import com.android.wallpaper.R;
import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.gles.GLESWallpaper;
import com.android.wallpaper.settings.WallpaperSettings;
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
public class GrassGLRS extends GLESScene {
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
    private static final String TAG = "GrassGLRS";
    private static final float TESSELATION = 0.5f;
    private static final float TINT_STRENGTH = 0.85f;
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
    private float mGrassTintR;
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
    private float mMorning;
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

    public GrassGLRS(int width, int height) {
        super(width, height);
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
        this.mUseAccurateSun = false;
        this.mSunEnabled = false;
        this.mGrassHeightScale = 1.0f;
        this.mGrassWidthScale = 1.0f;
        this.mUseGrassTint = false;
        this.mGrassTintR = 1.0f;
        this.mGrassTintG = 1.0f;
        this.mGrassTintB = 1.0f;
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
        this.mDandelionEnabled = true;
        this.mFireflyEnabled = true;
        location.setLatitude(37.774898529052734d);
        location.setLongitude(-122.41940307617188d);
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setResources(Resources resources) {
        this.mResources = resources;
    }

    @Override // com.android.wallpaper.gles.GLESScene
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

    @Override // com.android.wallpaper.gles.GLESScene
    public void resize(int width, int height) {
        super.resize(width, height);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, width, height, 0.0f, -1.0f, 1.0f);
        updateBlades();
        initDandelions();
        initFireflies();
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        this.mXOffset = xOffset;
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
        loadTextures();
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
    }

    private void createBackgroundProgram() {
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec2 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uSampler;\nuniform float uAlpha;\nvarying vec2 vTexCoord;\nvoid main() {\n  vec4 c = texture2D(uSampler, vTexCoord);\n  gl_FragColor = vec4(c.rgb, c.a * uAlpha);\n}\n");
        this.mBackgroundProgram = createProgram;
        this.mBgPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mBgTexHandle = GLES20.glGetAttribLocation(this.mBackgroundProgram, "aTexCoord");
        this.mBgMatrixHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uMVPMatrix");
        this.mBgAlphaHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uAlpha");
        this.mBgSamplerHandle = GLES20.glGetUniformLocation(this.mBackgroundProgram, "uSampler");
    }

    private void createSkyProgram() {
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec2 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uTexNight;\nuniform sampler2D uTexSunrise;\nuniform sampler2D uTexSunset;\nuniform sampler2D uTexSky;\nuniform float uWeightNight;\nuniform float uWeightSunrise;\nuniform float uWeightSunset;\nuniform float uWeightSky;\nuniform float uNightInvert;\nvarying vec2 vTexCoord;\nvoid main() {\n  vec2 nightUV = mix(vTexCoord, vec2(vTexCoord.x, 1.0 - vTexCoord.y), uNightInvert);\n  vec4 night = texture2D(uTexNight, nightUV);\n  vec4 sunrise = texture2D(uTexSunrise, vTexCoord);\n  vec4 sunset = texture2D(uTexSunset, vTexCoord);\n  vec4 sky = texture2D(uTexSky, vTexCoord);\n  vec3 rgb = night.rgb * uWeightNight + sunrise.rgb * uWeightSunrise +\n             sunset.rgb * uWeightSunset + sky.rgb * uWeightSky;\n  float a = max(max(night.a, sunrise.a), max(sunset.a, sky.a));\n  gl_FragColor = vec4(rgb, a);\n}\n");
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
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec2 aPosition;\nattribute vec4 aColor;\nattribute vec2 aTexCoord;\nvarying vec4 vColor;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);\n  vColor = aColor;\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uSampler;\nvarying vec4 vColor;\nvarying vec2 vTexCoord;\nvoid main() {\n  float a = texture2D(uSampler, vTexCoord).a;\n  gl_FragColor = vec4(vColor.rgb, vColor.a * a);\n}\n");
        this.mGrassProgram = createProgram;
        this.mGrassPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mGrassColorHandle = GLES20.glGetAttribLocation(this.mGrassProgram, "aColor");
        this.mGrassTexHandle = GLES20.glGetAttribLocation(this.mGrassProgram, "aTexCoord");
        this.mGrassMatrixHandle = GLES20.glGetUniformLocation(this.mGrassProgram, "uMVPMatrix");
        this.mGrassSamplerHandle = GLES20.glGetUniformLocation(this.mGrassProgram, "uSampler");
    }

    private int createProgram(String vertexSource, String fragmentSource) {
        int vs = loadShader(35633, vertexSource);
        int fs = loadShader(35632, fragmentSource);
        if (vs == 0 || fs == 0) {
            return 0;
        }
        int program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, vs);
        GLES20.glAttachShader(program, fs);
        GLES20.glLinkProgram(program);
        int[] link = new int[1];
        GLES20.glGetProgramiv(program, 35714, link, 0);
        if (link[0] != 1) {
            Log.e(TAG, "Program link failed: " + GLES20.glGetProgramInfoLog(program));
            GLES20.glDeleteProgram(program);
            return 0;
        }
        return program;
    }

    private int loadShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compiled = new int[1];
        GLES20.glGetShaderiv(shader, 35713, compiled, 0);
        if (compiled[0] == 0) {
            Log.e(TAG, "Could not compile shader: " + GLES20.glGetShaderInfoLog(shader));
            GLES20.glDeleteShader(shader);
            return 0;
        }
        return shader;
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

    private int loadTexture(int resId, boolean repeat, boolean mipmap) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap bitmap = BitmapFactory.decodeResource(this.mResources, resId, options);
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(3553, tex[0]);
        GLES20.glTexParameteri(3553, 10241, mipmap ? 9984 : 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, repeat ? 10497 : 33071);
        GLES20.glTexParameteri(3553, 10243, repeat ? 10497 : 33071);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        if (mipmap) {
            GLES20.glGenerateMipmap(3553);
        }
        bitmap.recycle();
        return tex[0];
    }

    private int createAlphaTexture() {
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(3553, tex[0]);
        GLES20.glTexParameteri(3553, 10241, 9984);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, 10497);
        GLES20.glTexParameteri(3553, 10243, 10497);
        byte[] mip0 = {0, -1, -1, 0};
        byte[] mip1 = {64, 64};
        byte[] mip2 = {0};
        ByteBuffer b0 = ByteBuffer.allocateDirect(mip0.length).order(ByteOrder.nativeOrder());
        b0.put(mip0).position(0);
        GLES20.glTexImage2D(3553, 0, 6406, 4, 1, 0, 6406, 5121, b0);
        ByteBuffer b1 = ByteBuffer.allocateDirect(mip1.length).order(ByteOrder.nativeOrder());
        b1.put(mip1).position(0);
        GLES20.glTexImage2D(3553, 1, 6406, 2, 1, 0, 6406, 5121, b1);
        ByteBuffer b2 = ByteBuffer.allocateDirect(mip2.length).order(ByteOrder.nativeOrder());
        b2.put(mip2).position(0);
        GLES20.glTexImage2D(3553, 2, 6406, 1, 1, 0, 6406, 5121, b2);
        return tex[0];
    }

    private void initNoise() {
        for (int i = 0; i < 256; i++) {
            this.p[i] = i;
            this.g2[i][0] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            this.g2[i][1] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            float[] fArr = this.g2[i];
            float f = fArr[0];
            float f2 = fArr[1];
            float len = (float) Math.sqrt((f * f) + (f2 * f2));
            float[] fArr2 = this.g2[i];
            fArr2[0] = fArr2[0] / len;
            fArr2[1] = fArr2[1] / len;
        }
        for (int i2 = 255; i2 >= 0; i2--) {
            int j = this.mRandom.nextInt(256);
            int[] iArr = this.p;
            int temp = iArr[i2];
            iArr[i2] = iArr[j];
            iArr[j] = temp;
        }
        for (int i3 = 0; i3 < 258; i3++) {
            int[] iArr2 = this.p;
            iArr2[i3 + 256] = iArr2[i3];
            float[][] fArr3 = this.g2;
            float[] fArr4 = fArr3[i3 + 256];
            float[] fArr5 = fArr3[i3];
            fArr4[0] = fArr5[0];
            fArr3[i3 + 256][1] = fArr5[1];
        }
    }

    private float turbulencef2(float x, float y, float octaves) {
        float t = 0.0f;
        for (float f = 1.0f; f <= octaves; f *= 2.0f) {
            t += Math.abs(noisef2(f * x, f * y)) / f;
        }
        return t;
    }

    private float noisef2(float x, float y) {
        float t = x + 4096.0f;
        int bx0 = ((int) t) & 255;
        int bx1 = (bx0 + 1) & 255;
        float rx0 = t - ((int) t);
        float rx1 = rx0 - 1.0f;
        float t2 = y + 4096.0f;
        int by0 = ((int) t2) & 255;
        int by1 = (by0 + 1) & 255;
        float ry0 = t2 - ((int) t2);
        float ry1 = ry0 - 1.0f;
        int[] iArr = this.p;
        int i = iArr[bx0];
        int j = iArr[bx1];
        int b00 = iArr[i + by0];
        int b10 = iArr[j + by0];
        int b01 = iArr[i + by1];
        int b11 = iArr[j + by1];
        float sx = noiseSCurve(rx0);
        float sy = noiseSCurve(ry0);
        float[][] fArr = this.g2;
        float[] fArr2 = fArr[b00];
        float u = (fArr2[0] * rx0) + (fArr2[1] * ry0);
        float[] fArr3 = fArr[b10];
        float v = (fArr3[0] * rx1) + (fArr3[1] * ry0);
        float a = mix(u, v, sx);
        float[][] fArr4 = this.g2;
        float[] fArr5 = fArr4[b01];
        float u2 = (fArr5[0] * rx0) + (fArr5[1] * ry1);
        float[] fArr6 = fArr4[b11];
        float v2 = (fArr6[0] * rx1) + (fArr6[1] * ry1);
        float b = mix(u2, v2, sx);
        return mix(a, b, sy) * 1.5f;
    }

    private float noiseSCurve(float t) {
        return t * t * (3.0f - (2.0f * t));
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
            float xpos = random(-this.mWidth, this.mWidth);
            blade.xPos = xpos;
            blade.turbulencex = 0.006f * xpos;
            blade.yPos = this.mHeight;
        }
    }

    private void updateSettingsFromPrefs() {
        WallpaperSettings.GrassTint grassTint = WallpaperSettings.getGrassTint();
        int grassBladeCount = WallpaperSettings.getGrassBladeCount(200);
        boolean isGrassEnabled = WallpaperSettings.isGrassEnabled(true);
        boolean isNightInvert = WallpaperSettings.isNightInvert(false);
        boolean isAccurateSunEnabled = WallpaperSettings.isAccurateSunEnabled(false);
        boolean isSunEnabled = WallpaperSettings.isSunEnabled(true);
        float grassHeightScale = WallpaperSettings.getGrassHeightScale(1.0f);
        float grassWidthScale = WallpaperSettings.getGrassWidthScale(1.0f);
        boolean isDandelionEnabled = WallpaperSettings.isDandelionEnabled(true);
        boolean isFireflyEnabled = WallpaperSettings.isFireflyEnabled(true);
        int dandelionCount = WallpaperSettings.getDandelionCount(10);
        int fireflyCount = WallpaperSettings.getFireflyCount(16);
        float dandelionSpeedScale = WallpaperSettings.getDandelionSpeedScale(2.0f);
        int floatToIntBits = (((((((((((((((((((((((((((17 * 31) + grassBladeCount) * 31) + (isGrassEnabled ? 1 : 0)) * 31) + (isNightInvert ? 1 : 0)) * 31) + (isAccurateSunEnabled ? 1 : 0)) * 31) + (isSunEnabled ? 1 : 0)) * 31) + Float.floatToIntBits(grassHeightScale)) * 31) + Float.floatToIntBits(grassWidthScale)) * 31) + (isDandelionEnabled ? 1 : 0)) * 31) + (isFireflyEnabled ? 1 : 0)) * 31) + dandelionCount) * 31) + fireflyCount) * 31) + Float.floatToIntBits(dandelionSpeedScale)) * 31) + (grassTint.enabled ? 1 : 0)) * 31) + grassTint.color;
        if (floatToIntBits == this.mSettingsHash) {
            return;
        }
        this.mSettingsHash = floatToIntBits;
        this.mGrassEnabled = isGrassEnabled;
        this.mNightInvert = isNightInvert;
        this.mUseAccurateSun = isAccurateSunEnabled;
        this.mSunEnabled = isSunEnabled && isAccurateSunEnabled;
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
        this.mGrassTintB = (grassTint.color & 255) / 255.0f;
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
            Dandelion d = new Dandelion();
            resetDandelion(d, true);
            this.mDandelions[i] = d;
        }
    }

    private void resetDandelion(Dandelion d, boolean randomX) {
        float size = random(32.0f, 72.0f) * DANDELION_SIZE_SCALE;
        d.size = size;
        d.y = random(this.mHeight * 0.1f, this.mHeight * 0.9f);
        d.speed = random(20.0f, 60.0f);
        d.swayPhase = random(0.0f, 6.28318f);
        d.swaySpeed = random(0.6f, 1.4f);
        d.rotationDeg = random(-15.0f, 15.0f);
        if (randomX) {
            d.x = random(-this.mWidth, 0.0f) - size;
        } else {
            d.x = (-size) - random(0.0f, this.mWidth * 0.2f);
        }
    }

    private void initFireflies() {
        this.mFireflies = new Firefly[this.mFireflyCount];
        for (int i = 0; i < this.mFireflyCount; i++) {
            Firefly f = new Firefly();
            f.x = random(0.0f, this.mWidth);
            f.y = random(0.0f, this.mHeight);
            f.vx = random(-10.0f, 10.0f);
            f.vy = random(-8.0f, 8.0f);
            f.size = random(FIREFLY_SIZE_SCALE, 12.0f) * FIREFLY_SIZE_SCALE;
            f.phase = random(0.0f, 6.28318f);
            f.flickerSpeed = random(0.8f, DANDELION_SPEED_SCALE);
            this.mFireflies[i] = f;
        }
    }

    private void createBlade(Blade blade) {
        float size = random(4.0f) + 4.0f;
        float xpos = random(-this.mWidth, this.mWidth);
        blade.angle = 0.0f;
        blade.size = (int) (size / 0.5f);
        blade.xPos = xpos;
        blade.yPos = this.mHeight;
        blade.offset = random(0.2f) - 0.1f;
        blade.scale = (4.0f / (size / 0.5f)) + ((random(0.6f) + 0.2f) * 0.5f);
        blade.lengthX = (random(4.5f) + 3.0f) * 0.5f * size;
        blade.lengthY = (random(5.5f) + 2.0f) * 0.5f * size;
        blade.hardness = (random(1.0f) + 0.2f) * 0.5f;
        blade.h = random(0.02f) + 0.2f;
        blade.s = random(0.22f) + 0.78f;
        blade.b = random(0.65f) + 0.35f;
        blade.turbulencex = 0.006f * xpos;
    }

    private void buildBladeIndexBuffer() {
        this.mVertexCount = 0;
        this.mIndexCount = 0;
        for (int size : this.mBladeSizes) {
            this.mIndexCount += size * 2 * 3;
            this.mVertexCount += size + 2;
        }
        int vertexTotal = this.mVertexCount * 2;
        this.mGrassVertexBuffer = ByteBuffer.allocateDirect(vertexTotal * 8 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        short[] idx = new short[this.mIndexCount];
        int idxIdx = 0;
        int vtxIdx = 0;
        for (int size2 : this.mBladeSizes) {
            for (int ct = 0; ct < size2; ct++) {
                idx[idxIdx + 0] = (short) (vtxIdx + 0);
                idx[idxIdx + 1] = (short) (vtxIdx + 1);
                idx[idxIdx + 2] = (short) (vtxIdx + 2);
                idx[idxIdx + 3] = (short) (vtxIdx + 1);
                idx[idxIdx + 4] = (short) (vtxIdx + 3);
                idx[idxIdx + 5] = (short) (vtxIdx + 2);
                idxIdx += 6;
                vtxIdx += 2;
            }
            vtxIdx += 2;
        }
        ShortBuffer asShortBuffer = ByteBuffer.allocateDirect(idx.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        this.mGrassIndexBuffer = asShortBuffer;
        asShortBuffer.put(idx).position(0);
    }

    private float random(float range) {
        return this.mRandom.nextFloat() * range;
    }

    private float random(float min, float max) {
        return (this.mRandom.nextFloat() * (max - min)) + min;
    }

    private float timeFraction() {
        if (!isPreview()) {
            Calendar now = Calendar.getInstance(this.mTimeZone);
            return (((now.get(11) * 3600.0f) + (now.get(12) * 60.0f)) + now.get(13)) / SECONDS_IN_DAY;
        }
        float t = (System.currentTimeMillis() % 30000) / 30000.0f;
        return t - ((int) t);
    }

    private void updateSunTimes() {
        float dawn = 0.3f;
        float dusk = 0.75f;
        if (this.mSunCalculator != null) {
            this.mTimeZone = TimeZone.getDefault();
            this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
            Calendar now = Calendar.getInstance(this.mTimeZone);
            double sunrise = this.mSunCalculator.computeSunriseTime(96.0d, now);
            double sunset = this.mSunCalculator.computeSunsetTime(96.0d, now);
            if (!Double.isNaN(sunrise) && !Double.isNaN(sunset) && sunrise > 0.0d && sunrise < 24.0d && sunset > 0.0d && sunset < 24.0d && sunrise < sunset) {
                dawn = SunCalculator.timeToDayFraction(sunrise);
                dusk = SunCalculator.timeToDayFraction(sunset);
            }
        }
        this.mDawn = clamp(dawn, 0.0f, 1.0f);
        float clamp = clamp(dusk, 0.0f, 1.0f);
        this.mDusk = clamp;
        this.mMorning = this.mDawn + 0.083333336f;
        this.mAfternoon = clamp - 0.083333336f;
        this.mLastSunUpdateMs = System.currentTimeMillis();
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        float newB;
        boolean isNight;
        if (!this.mInitialized) {
            return;
        }
        if (!this.mGLInitialized) {
            if (this.mResources == null) {
                return;
            } else {
                initGL();
            }
        }
        updateSettingsFromPrefs();
        long animNow = SystemClock.uptimeMillis();
        float dt = 0.016f;
        if (this.mLastAnimTimeMs > 0) {
            float dt2 = (animNow - this.mLastAnimTimeMs) / 1000.0f;
            dt = clamp(dt2, 0.0f, 0.05f);
        }
        this.mLastAnimTimeMs = animNow;
        if (this.mLastSunUpdateMs == 0 || System.currentTimeMillis() - this.mLastSunUpdateMs > 3600000) {
            updateSunTimes();
        }
        GLES20.glClear(16384);
        float x = mix(this.mWidth, 0.0f, this.mXOffset);
        float now = timeFraction();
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
            newB = clamp(fArr[3] + ((fArr[1] + fArr[2]) * 0.6f), 0.0f, 1.0f);
            isNight = this.mLastSunAltitude < 0.0d;
        } else {
            GLES20.glUseProgram(this.mBackgroundProgram);
            GLES20.glBlendFunc(770, 771);
            GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
            newB = drawBackground(now);
            isNight = now < this.mDawn || now > this.mDusk;
        }
        GLES20.glUseProgram(this.mGrassProgram);
        GLES20.glBlendFunc(770, 771);
        GLES20.glUniformMatrix4fv(this.mGrassMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        drawBlades(newB, x);
        drawSprites(dt, animNow, isNight);
    }

    private void drawSprites(float dt, long animNowMs, boolean isNight) {
        Firefly[] fireflyArr;
        Dandelion[] dandelionArr;
        if (this.mSpriteBuffer == null) {
            this.mSpriteBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        GLES20.glUseProgram(this.mBackgroundProgram);
        GLES20.glBlendFunc(770, 771);
        GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        if (!isNight && this.mDandelionEnabled && this.mTexDandelion != 0 && (dandelionArr = this.mDandelions) != null) {
            for (Dandelion d : dandelionArr) {
                d.x += d.speed * DANDELION_SPEED_SCALE * this.mDandelionSpeedScale * dt;
                float sway = ((float) Math.sin(d.swayPhase + (animNowMs * 0.001f * d.swaySpeed))) * FIREFLY_SIZE_SCALE;
                float drawX = d.x;
                float drawY = d.y + sway;
                if (drawX > this.mWidth + d.size) {
                    resetDandelion(d, false);
                    drawX = d.x;
                }
                drawSprite(this.mTexDandelion, drawX, drawY, d.size, 0.9f, true, d.rotationDeg);
            }
        }
        if (isNight && this.mFireflyEnabled && this.mTexFirefly != 0 && (fireflyArr = this.mFireflies) != null) {
            float time = 0.001f * animNowMs;
            for (Firefly f : fireflyArr) {
                f.x += f.vx * dt;
                f.y += f.vy * dt;
                if (f.x < 0.0f) {
                    f.x = this.mWidth;
                }
                if (f.x > this.mWidth) {
                    f.x = 0.0f;
                }
                if (f.y < 0.0f) {
                    f.y = this.mHeight;
                }
                if (f.y > this.mHeight) {
                    f.y = 0.0f;
                }
                float flicker = (((float) Math.sin(f.phase + (f.flickerSpeed * time))) * 0.5f) + 0.5f;
                float alpha = (flicker * 0.8f) + 0.2f;
                float size = f.size * ((0.4f * flicker) + 0.8f);
                drawSprite(this.mTexFirefly, f.x, f.y, size, alpha, false, 0.0f);
            }
        }
    }

    private void drawSprite(int texture, float cx, float cy, float size, float alpha, boolean flipV, float rotationDeg) {
        float half = 0.5f * size;
        float rad = (float) Math.toRadians(rotationDeg);
        float cos = (float) Math.cos(rad);
        float sin = (float) Math.sin(rad);
        float x0 = (((-half) * cos) - ((-half) * sin)) + cx;
        float y0 = ((-half) * sin) + ((-half) * cos) + cy;
        float x1 = (((-half) * cos) - (half * sin)) + cx;
        float y1 = ((-half) * sin) + (half * cos) + cy;
        float x2 = ((half * cos) - (half * sin)) + cx;
        float y2 = (half * sin) + (half * cos) + cy;
        float x3 = ((half * cos) - ((-half) * sin)) + cx;
        float y3 = (half * sin) + ((-half) * cos) + cy;
        float v0 = flipV ? 0.0f : 1.0f;
        float v1 = flipV ? 1.0f : 0.0f;
        float[] verts = {x0, y0, 0.0f, v0, x1, y1, 0.0f, v1, x2, y2, 1.0f, v1, x3, y3, 1.0f, v0};
        this.mSpriteBuffer.clear();
        this.mSpriteBuffer.put(verts).position(0);
        GLES20.glEnableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glVertexAttribPointer(this.mBgPositionHandle, 2, 5126, false, 16, (Buffer) this.mSpriteBuffer);
        this.mSpriteBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mBgTexHandle);
        GLES20.glVertexAttribPointer(this.mBgTexHandle, 2, 5126, false, 16, (Buffer) this.mSpriteBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, texture);
        GLES20.glUniform1i(this.mBgSamplerHandle, 0);
        GLES20.glUniform1f(this.mBgAlphaHandle, alpha);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mBgTexHandle);
    }

    private float drawBackground(float now) {
        if (now >= 0.0f && now < this.mDawn) {
            setAlpha(1.0f);
            drawNight();
            return 0.0f;
        }
        float f = this.mDawn;
        if (now >= f) {
            float f2 = this.mMorning;
            if (now <= f2) {
                float half = f + ((f2 - f) * 0.5f);
                if (now <= half) {
                    setAlpha(1.0f);
                    drawNight();
                    float newB = normf(this.mDawn, half, now);
                    setAlpha(newB);
                    drawSunrise();
                    return newB;
                }
                setAlpha(1.0f);
                drawSunrise();
                setAlpha(normf(half, this.mMorning, now));
                drawNoon();
                return 1.0f;
            }
        }
        if (now > this.mMorning && now < this.mAfternoon) {
            setAlpha(1.0f);
            drawNoon();
            return 1.0f;
        }
        float f3 = this.mAfternoon;
        if (now >= f3) {
            float f4 = this.mDusk;
            if (now <= f4) {
                float half2 = f3 + ((f4 - f3) * 0.5f);
                if (now <= half2) {
                    setAlpha(1.0f);
                    drawNoon();
                    float newB2 = normf(this.mAfternoon, half2, now);
                    setAlpha(newB2);
                    float newB3 = 1.0f - newB2;
                    drawSunset();
                    return newB3;
                }
                setAlpha(1.0f);
                drawSunset();
                setAlpha(normf(half2, this.mDusk, now));
                drawNight();
                return 0.0f;
            }
        }
        if (now <= this.mDusk) {
            return 1.0f;
        }
        setAlpha(1.0f);
        drawNight();
        return 0.0f;
    }

    private void setAlpha(float a) {
        GLES20.glUniform1f(this.mBgAlphaHandle, a);
    }

    private void drawNight() {
        if (this.mNightInvert) {
            drawBackgroundQuad(this.mTexNight, 0.0f, -32.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 2.0f, 1.0f, this.mWidth, -32.0f, 2.0f, 0.0f);
        } else {
            drawBackgroundQuad(this.mTexNight, 0.0f, -32.0f, 0.0f, 1.0f, 0.0f, this.mHeight, 0.0f, 0.0f, this.mWidth, this.mHeight, 2.0f, 0.0f, this.mWidth, -32.0f, 2.0f, 1.0f);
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

    private void drawRect(int texture) {
        drawBackgroundQuad(texture, 0.0f, 0.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 1.0f, 1.0f, this.mWidth, 0.0f, 1.0f, 0.0f);
    }

    private void drawBackgroundQuad(int texture, float x0, float y0, float u0, float v0, float x1, float y1, float u1, float v1, float x2, float y2, float u2, float v2, float x3, float y3, float u3, float v3) {
        float[] verts = {x0, y0, u0, v0, x1, y1, u1, v1, x2, y2, u2, v2, x3, y3, u3, v3};
        FloatBuffer buf = ByteBuffer.allocateDirect(verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        buf.put(verts).position(0);
        GLES20.glEnableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glVertexAttribPointer(this.mBgPositionHandle, 2, 5126, false, 16, (Buffer) buf);
        buf.position(2);
        GLES20.glEnableVertexAttribArray(this.mBgTexHandle);
        GLES20.glVertexAttribPointer(this.mBgTexHandle, 2, 5126, false, 16, (Buffer) buf);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, texture);
        GLES20.glUniform1i(this.mBgSamplerHandle, 0);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mBgPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mBgTexHandle);
    }

    private void updateAccurateWeights() {
        float duskToNightStart;
        float duskEnd;
        long nowMs = System.currentTimeMillis();
        updateLocationFromSystem(nowMs);
        TimeZone tz = TimeZone.getDefault();
        Calendar now = Calendar.getInstance(tz);
        SunCalculator calc = this.mSunCalculator;
        if (calc == null || !tz.getID().equals(this.mTimeZone.getID())) {
            calc = new SunCalculator(this.mLocation, tz.getID());
        }
        double sunrise = calc.computeSunriseTime(96.0d, now);
        double sunset = calc.computeSunsetTime(96.0d, now);
        double sunriseOfficial = calc.computeSunriseTime(90.83d, now);
        double sunsetOfficial = calc.computeSunsetTime(90.83d, now);
        this.mLastSunriseHour = sunrise;
        this.mLastSunsetHour = sunset;
        this.mLastSunriseOfficialHour = sunriseOfficial;
        this.mLastSunsetOfficialHour = sunsetOfficial;
        Calendar noon = (Calendar) now.clone();
        noon.set(11, 12);
        noon.set(12, 0);
        noon.set(13, 0);
        noon.set(14, 0);
        Calendar midnight = (Calendar) now.clone();
        midnight.set(11, 0);
        midnight.set(12, 0);
        midnight.set(13, 0);
        midnight.set(14, 0);
        double noonAlt = calc.computeSunAltitude(noon);
        double midnightAlt = calc.computeSunAltitude(midnight);
        if (noonAlt < 0.0d && midnightAlt < 0.0d) {
            float[] fArr = this.mAccurateWeights;
            fArr[0] = 1.0f;
            fArr[1] = 0.0f;
            fArr[2] = 0.0f;
            fArr[3] = 0.0f;
            this.mLastWeightUpdateMs = nowMs;
            this.mLastSunAltitude = noonAlt;
            return;
        }
        if (noonAlt > 0.0d && midnightAlt > 0.0d) {
            float[] fArr2 = this.mAccurateWeights;
            fArr2[0] = 0.0f;
            fArr2[1] = 0.0f;
            fArr2[2] = 0.0f;
            fArr2[3] = 1.0f;
            this.mLastWeightUpdateMs = nowMs;
            this.mLastSunAltitude = noonAlt;
            return;
        }
        if (sunrise <= 0.0d && sunset <= 0.0d) {
            float[] fArr3 = this.mAccurateWeights;
            fArr3[0] = 1.0f;
            fArr3[1] = 0.0f;
            fArr3[2] = 0.0f;
            fArr3[3] = 0.0f;
            this.mLastWeightUpdateMs = nowMs;
            this.mLastSunAltitude = -90.0d;
            return;
        }
        if (sunrise >= 24.0d && sunset >= 24.0d) {
            float[] fArr4 = this.mAccurateWeights;
            fArr4[0] = 0.0f;
            fArr4[1] = 0.0f;
            fArr4[2] = 0.0f;
            fArr4[3] = 1.0f;
            this.mLastWeightUpdateMs = nowMs;
            this.mLastSunAltitude = 90.0d;
            return;
        }
        double altitude = calc.computeSunAltitude(now);
        boolean rising = calc.isSunRising(now);
        long intervalMs = (altitude < -6.0d || altitude > 5.0d) ? 60000L : 30000L;
        long j = this.mLastWeightUpdateMs;
        if (j != 0 && nowMs - j < intervalMs) {
            return;
        }
        float wSunset = 0.0f;
        float wSky = 0.0f;
        float nowMinutes = (now.get(11) * 60.0f) + now.get(12) + (now.get(13) / 60.0f);
        float sunriseMin = (float) (sunrise * 60.0d);
        float sunsetMin = (float) (sunset * 60.0d);
        if (sunriseMin >= 0.0f && sunriseMin < 1440.0f && sunsetMin > 0.0f && sunsetMin <= 1440.0f && sunsetMin > sunriseMin) {
            float sunriseMin2 = sunriseMin + 20.0f;
            float dawnHoldEnd = sunriseMin + 40.0f;
            float dawnToDayEnd = sunriseMin + 60.0f;
            float duskStart = sunsetMin - 80.0f;
            float sunsetMin2 = duskStart + 40.0f;
            float wNight = sunsetMin2 + 20.0f;
            float wSunrise = wNight + 50.0f;
            if (!isBetweenClock(nowMinutes, sunriseMin, sunriseMin2)) {
                if (isBetweenClock(nowMinutes, sunriseMin2, dawnHoldEnd)) {
                    duskEnd = 1.0f;
                    duskToNightStart = 0.0f;
                } else if (!isBetweenClock(nowMinutes, dawnHoldEnd, dawnToDayEnd)) {
                    if (!isBetweenClock(nowMinutes, duskStart, sunsetMin2)) {
                        if (isBetweenClock(nowMinutes, sunsetMin2, wNight)) {
                            wSunset = 1.0f;
                            duskToNightStart = 0.0f;
                            duskEnd = 0.0f;
                        } else if (!isBetweenClock(nowMinutes, wNight, wSunrise)) {
                            if (isBetweenClock(nowMinutes, dawnToDayEnd, duskStart)) {
                                wSky = 1.0f;
                                duskToNightStart = 0.0f;
                                duskEnd = 0.0f;
                            } else {
                                duskToNightStart = 1.0f;
                                duskEnd = 0.0f;
                            }
                        } else {
                            float t = clockProgress(nowMinutes, wNight, wSunrise);
                            duskToNightStart = t;
                            wSunset = 1.0f - t;
                            duskEnd = 0.0f;
                        }
                    } else {
                        float t2 = clockProgress(nowMinutes, duskStart, sunsetMin2);
                        wSunset = t2;
                        wSky = 1.0f - t2;
                        duskToNightStart = 0.0f;
                        duskEnd = 0.0f;
                    }
                } else {
                    float t3 = clockProgress(nowMinutes, dawnHoldEnd, dawnToDayEnd);
                    wSky = t3;
                    duskEnd = 1.0f - t3;
                    duskToNightStart = 0.0f;
                }
            } else {
                float t4 = clockProgress(nowMinutes, sunriseMin, sunriseMin2);
                duskEnd = t4;
                duskToNightStart = 1.0f - t4;
            }
        } else if (rising) {
            if (altitude <= -6.0d) {
                duskToNightStart = 1.0f;
                duskEnd = 0.0f;
            } else if (altitude <= 0.0d) {
                duskToNightStart = 1.0f - ((float) ((altitude + 6.0d) / 6.0d));
                duskEnd = 1.0f - duskToNightStart;
            } else if (altitude <= 5.0d) {
                duskEnd = (float) ((5.0d - altitude) / 5.0d);
                wSky = 1.0f - duskEnd;
                duskToNightStart = 0.0f;
            } else {
                wSky = 1.0f;
                duskToNightStart = 0.0f;
                duskEnd = 0.0f;
            }
        } else if (altitude >= 5.0d) {
            wSky = 1.0f;
            duskToNightStart = 0.0f;
            duskEnd = 0.0f;
        } else if (altitude >= 0.0d) {
            float wSky2 = (float) (altitude / 5.0d);
            wSunset = 1.0f - wSky2;
            wSky = wSky2;
            duskToNightStart = 0.0f;
            duskEnd = 0.0f;
        } else if (altitude >= -6.0d) {
            float wSunset2 = (float) ((altitude + 6.0d) / 6.0d);
            duskToNightStart = 1.0f - wSunset2;
            wSunset = wSunset2;
            duskEnd = 0.0f;
        } else {
            duskToNightStart = 1.0f;
            duskEnd = 0.0f;
        }
        float[] fArr5 = this.mAccurateWeights;
        fArr5[0] = duskToNightStart;
        fArr5[1] = duskEnd;
        fArr5[2] = wSunset;
        fArr5[3] = wSky;
        this.mLastWeightUpdateMs = nowMs;
        this.mLastSunAltitude = altitude;
    }

    private boolean isBetweenClock(float now, float start, float end) {
        return start <= end ? now >= start && now < end : now >= start || now < end;
    }

    private float clockProgress(float now, float start, float end) {
        float duration;
        float duration2;
        if (start <= end) {
            duration2 = end - start;
            duration = now - start;
        } else {
            float duration3 = (1440.0f - start) + end;
            duration = now >= start ? now - start : (1440.0f - start) + now;
            duration2 = duration3;
        }
        if (duration2 <= 0.0f) {
            return 0.0f;
        }
        return clamp(duration / duration2, 0.0f, 1.0f);
    }

    private void updateLocationFromSystem(long nowMs) {
        Context ctx;
        LocationManager lm;
        Location gps = null;
        if (this.mUseAccurateSun) {
            long j = this.mLastLocationUpdateMs;
            if ((j == 0 || nowMs - j >= 300000) && (ctx = GLESWallpaper.getAppContext()) != null) {
                boolean hasFine = ContextCompat.checkSelfPermission(ctx, "android.permission.ACCESS_FINE_LOCATION") == 0;
                boolean hasCoarse = ContextCompat.checkSelfPermission(ctx, "android.permission.ACCESS_COARSE_LOCATION") == 0;
                if ((hasFine || hasCoarse) && (lm = (LocationManager) ctx.getSystemService("location")) != null) {
                    Location best = null;
                    if (hasFine) {
                        try {
                            gps = lm.getLastKnownLocation("gps");
                        } catch (SecurityException e) {
                        }
                    } else {
                        gps = null;
                    }
                    Location net = lm.getLastKnownLocation("network");
                    Location passive = lm.getLastKnownLocation("passive");
                    best = pickBestLocation(gps, net);
                    best = pickBestLocation(best, passive);
                    if (best != null) {
                        this.mLocation.setLatitude(best.getLatitude());
                        this.mLocation.setLongitude(best.getLongitude());
                        this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
                        this.mLastLocationUpdateMs = nowMs;
                    }
                }
            }
        }
    }

    private Location pickBestLocation(Location a, Location b) {
        if (a == null) {
            return b;
        }
        if (b != null && a.getTime() < b.getTime()) {
            return b;
        }
        return a;
    }

    private void drawAccurateBackground() {
        if (this.mSkyQuadBuffer == null) {
            this.mSkyQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        float[] verts = {0.0f, 0.0f, 0.0f, 0.0f, 0.0f, this.mHeight, 0.0f, 1.0f, this.mWidth, this.mHeight, 1.0f, 1.0f, this.mWidth, 0.0f, 1.0f, 0.0f};
        this.mSkyQuadBuffer.clear();
        this.mSkyQuadBuffer.put(verts).position(0);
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
        float sunX;
        if (this.mSunCalculator == null) {
            return;
        }
        if (this.mSpriteBuffer == null) {
            this.mSpriteBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        }
        Calendar now = Calendar.getInstance(this.mTimeZone);
        double sunrise = this.mLastSunriseOfficialHour;
        double sunset = this.mLastSunsetOfficialHour;
        if (sunrise >= 0.0d && sunrise < 24.0d && sunset > 0.0d && sunset <= 24.0d && sunset > sunrise) {
            float nowHours = now.get(11) + (now.get(12) / 60.0f) + (now.get(13) / 3600.0f);
            float ratio = clamp((nowHours - ((float) sunrise)) / ((float) (sunset - sunrise)), -0.1f, 1.1f);
            float ratioX = (1.4f * ratio) - 0.1f;
            float sunX2 = this.mWidth * clamp(ratioX, -0.1f, 1.1f);
            sunX = sunX2;
        } else {
            double hourAngleDeg = this.mSunCalculator.computeHourAngle(now);
            float ratioX2 = clamp((float) ((180.0d + hourAngleDeg) / 360.0d), -0.1f, 1.1f);
            float ratioExtended = (1.4f * ratioX2) - 0.1f;
            sunX = this.mWidth * clamp(ratioExtended, -0.1f, 1.1f);
        }
        float clampedAlt = clamp((float) this.mLastSunAltitude, 0.0f, 90.0f);
        float sunY = this.mHeight * (1.0f - (clampedAlt / 90.0f));
        float size = this.mWidth * 0.32f;
        float alpha = clamp((float) ((this.mLastSunAltitude + 6.0d) / 12.0d), 0.0f, 1.0f);
        GLES20.glUseProgram(this.mBackgroundProgram);
        GLES20.glBlendFunc(770, 771);
        GLES20.glUniformMatrix4fv(this.mBgMatrixHandle, 1, false, this.mProjectionMatrix, 0);
        drawSprite(this.mTexSun, sunX, sunY, size, alpha, false, 0.0f);
    }

    private void drawBlades(float brightness, float xOffset) {
        FloatBuffer floatBuffer;
        if (!this.mGrassEnabled || (floatBuffer = this.mGrassVertexBuffer) == null || this.mGrassIndexBuffer == null) {
            return;
        }
        floatBuffer.clear();
        float now = SystemClock.uptimeMillis() * 4.0E-5f;
        for (Blade blade : this.mBlades) {
            appendBladeVertices(blade, brightness, xOffset, now, this.mGrassVertexBuffer);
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

    private void appendBladeVertices(Blade blade, float brightness, float xOffset, float now, FloatBuffer out) {
        float r;
        float g;
        float b;
        float scale = blade.scale * this.mGrassWidthScale;
        float angle = blade.angle;
        float xpos = blade.xPos + xOffset;
        int size = blade.size;
        int color = hsbToRgb(blade.h, blade.s, mix(0.0f, blade.b, brightness));
        float r2 = Color.red(color) / 255.0f;
        float g2 = Color.green(color) / 255.0f;
        float b2 = Color.blue(color) / 255.0f;
        if (this.mUseGrassTint) {
            float tintBrightness = clamp(brightness, 0.0f, 1.0f);
            float tr = this.mGrassTintR * tintBrightness;
            float tg = this.mGrassTintG * tintBrightness;
            float tb = this.mGrassTintB * tintBrightness;
            r = mix(r2, tr, TINT_STRENGTH);
            g = mix(g2, tg, TINT_STRENGTH);
            b = mix(b2, tb, TINT_STRENGTH);
        } else {
            r = r2;
            g = g2;
            b = b2;
        }
        float newAngle = (turbulencef2(blade.turbulencex, now, 4.0f) - 0.5f) * 0.5f;
        float angle2 = clamp((((newAngle + blade.offset) - angle) * 0.15f) + angle, -0.09f, MAX_BEND);
        float bottomX = xpos;
        float bottomY = blade.yPos;
        float d = angle2 * blade.hardness;
        float si = size * scale;
        float bottomLeft = bottomX - si;
        float bottomRight = bottomX + si;
        float bottom = bottomY + HALF_TESSELATION;
        float f = r;
        float f2 = g;
        float f3 = b;
        float bottomY2 = bottomY;
        putVertex(out, bottomLeft, bottom, f, f2, f3, 1.0f, 0.0f, 0.0f);
        putVertex(out, bottomRight, bottom, f, f2, f3, 1.0f, 1.0f, 0.0f);
        float currentAngle = 1.5707964f;
        while (size > 0) {
            float lengthX = blade.lengthX * this.mGrassHeightScale;
            float lengthY = blade.lengthY * this.mGrassHeightScale;
            float topX = bottomX - (((float) Math.cos(currentAngle)) * lengthX);
            float topY = bottomY2 - (((float) Math.sin(currentAngle)) * lengthY);
            float spi = (size * scale) - scale;
            float topLeft = topX - spi;
            float topRight = topX + spi;
            float f4 = r;
            float f5 = g;
            float f6 = b;
            putVertex(out, topLeft, topY, f4, f5, f6, 1.0f, 0.0f, 0.0f);
            putVertex(out, topRight, topY, f4, f5, f6, 1.0f, 1.0f, 0.0f);
            bottomX = topX;
            bottomY2 = topY;
            currentAngle += d;
            size--;
        }
        blade.angle = angle2;
    }

    private void putVertex(FloatBuffer out, float x, float y, float r, float g, float b, float a, float s, float t) {
        out.put(x);
        out.put(y);
        out.put(r);
        out.put(g);
        out.put(b);
        out.put(a);
        out.put(s);
        out.put(t);
    }

    private float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    private float mix(float a, float b, float t) {
        return ((1.0f - t) * a) + (b * t);
    }

    private float normf(float start, float stop, float value) {
        return (value - start) / (stop - start);
    }

    private int hsbToRgb(float h, float s, float b) {
        float red = 0.0f;
        float green = 0.0f;
        float blue = 0.0f;
        float hf = (h - ((int) h)) * FIREFLY_SIZE_SCALE;
        int ihf = (int) hf;
        float f = hf - ihf;
        float pv = (1.0f - s) * b;
        float qv = (1.0f - (s * f)) * b;
        float tv = (1.0f - ((1.0f - f) * s)) * b;
        switch (ihf) {
            case 0:
                red = b;
                green = tv;
                blue = pv;
                break;
            case 1:
                red = qv;
                green = b;
                blue = pv;
                break;
            case 2:
                red = pv;
                green = b;
                blue = tv;
                break;
            case 3:
                red = pv;
                green = qv;
                blue = b;
                break;
            case 4:
                red = tv;
                green = pv;
                blue = b;
                break;
            case 5:
                red = b;
                green = pv;
                blue = qv;
                break;
        }
        return Color.argb(255, (int) (red * 255.0f), (int) (green * 255.0f), (int) (255.0f * blue));
    }
}
