package com.reandroid.wallpaper.phasebeam;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class PhaseBeamGL extends GLESScene implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final int DOT_COUNT = 28;
    public static final String KEY_BRIGHTNESS = "brightness";
    public static final String KEY_ENABLED = "enabled";
    public static final String KEY_HUE = "hue";
    public static final String KEY_SATURATION = "saturation";
    public static final String PREFS_NAME = "phasebeam";
    private static final String TAG = "PhaseBeamGL";
    private static final float YZ_BEAM_SPEED = 8.0E-5f;
    private static final float YZ_PARTICLE_SPEED = 1.1E-4f;
    private static final float ZX_BEAM_SPEED = 5.0E-5f;
    private static final float ZX_PARTICLE_SPEED = 7.8E-5f;
    private final float[] mAdjust;
    private FloatBuffer mBeamAdjustBuffer;
    private final float[] mBeamAdjusts;
    private FloatBuffer mBeamOffsetBuffer;
    private final float[] mBeamOffsets;
    private FloatBuffer mBeamPositionBuffer;
    private final float[] mBeamPositions;
    private FloatBuffer mBgAdjustBuffer;
    private int mBgAdjustLoc;
    private float[] mBgBaseColors;
    private FloatBuffer mBgOffsetBuffer;
    private int mBgOffsetLoc;
    private FloatBuffer mBgPositionBuffer;
    private int mBgPositionLoc;
    private int mBgProgram;
    private float[] mBgRawVertices;
    private FloatBuffer mBgRealColorBuffer;
    private int mBgRealColorLoc;
    private int mBgVertexCount;
    private float mBrightness;
    private boolean mCanScroll;
    private final Context mContext;
    private boolean mDirtyBackground;
    private boolean mDirtyParticles;
    private boolean mDirtyTexture;
    private FloatBuffer mDotAdjustBuffer;
    private int mDotAdjustLoc;
    private final float[] mDotAdjusts;
    private FloatBuffer mDotOffsetBuffer;
    private int mDotOffsetLoc;
    private final float[] mDotOffsets;
    private FloatBuffer mDotPositionBuffer;
    private int mDotPositionLoc;
    private final float[] mDotPositions;
    private int mDotProgram;
    private int mDotScaleLoc;
    private int mDotTexLoc;
    private float mHue;
    private boolean mInitialized;
    private long mLastTimeMs;
    private boolean mNeedViewport;
    private final float[] mOldAdjust;
    private float mOldOffset;
    private SharedPreferences mPrefs;
    private final Random mRandom;
    private boolean mRecolorEnabled;
    private float mSaturation;
    private float mScaleSize;
    private int mTexBeam;
    private int mTexDot;
    private float mXOffset;

    public PhaseBeamGL(int i, int i2, Context context) {
        super(i, i2);
        this.mScaleSize = 1.0f;
        this.mXOffset = 0.5f;
        this.mOldOffset = 0.5f;
        this.mHue = 0.0f;
        this.mSaturation = 1.0f;
        this.mBrightness = 1.0f;
        this.mRecolorEnabled = false;
        this.mCanScroll = true;
        this.mAdjust = new float[]{-1.0f, 1.0f, 1.0f};
        this.mOldAdjust = new float[]{-1.0f, 1.0f, 1.0f};
        this.mDirtyBackground = true;
        this.mDirtyParticles = true;
        this.mDirtyTexture = true;
        this.mNeedViewport = true;
        this.mLastTimeMs = 0L;
        this.mDotPositions = new float[84];
        this.mDotOffsets = new float[28];
        this.mDotAdjusts = new float[84];
        this.mBeamPositions = new float[84];
        this.mBeamOffsets = new float[28];
        this.mBeamAdjusts = new float[84];
        this.mRandom = new Random();
        this.mContext = context;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mResources == null) {
            return;
        }
        ensurePrefs();
        this.mScaleSize = this.mResources.getDisplayMetrics().densityDpi / 240.0f;
        this.mCanScroll = this.mResources.getBoolean(R.bool.scrolling_enabled);
        readPrefs();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        ensurePrefs();
        SharedPreferences sharedPreferences = this.mPrefs;
        if (sharedPreferences != null) {
            sharedPreferences.registerOnSharedPreferenceChangeListener(this);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        SharedPreferences sharedPreferences = this.mPrefs;
        if (sharedPreferences != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(2, new int[]{this.mTexDot, this.mTexBeam}, 0);
        this.mTexDot = 0;
        this.mTexBeam = 0;
        int i = this.mBgProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mBgProgram = 0;
        }
        int i2 = this.mDotProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
            this.mDotProgram = 0;
        }
        this.mInitialized = false;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        this.mNeedViewport = true;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        if (this.mCanScroll) {
            this.mXOffset = f;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mInitialized) {
            if (this.mNeedViewport) {
                GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
                this.mNeedViewport = false;
            }
            if (this.mLastTimeMs == 0) {
                this.mLastTimeMs = j;
            }
            float max = Math.max(1.0f, j - this.mLastTimeMs);
            this.mLastTimeMs = j;
            float f = this.mXOffset * 2.0f;
            float f2 = (max / 66.0f) * (f != this.mOldOffset ? 0.25f : 1.0f);
            if (this.mDirtyTexture) {
                reloadTextures();
            }
            if (this.mDirtyBackground || adjustChanged() || f != this.mOldOffset) {
                updateBackgroundBuffers(f);
                this.mDirtyBackground = false;
            }
            if (this.mDirtyParticles || adjustChanged()) {
                updateParticleAdjusts();
                this.mDirtyParticles = false;
            }
            updateParticles(f2, f);
            GLES20.glClear(16384);
            drawBackground();
            drawParticles();
            this.mOldOffset = f;
            float[] fArr = this.mAdjust;
            System.arraycopy(fArr, 0, this.mOldAdjust, 0, fArr.length);
        }
    }

    private void initGLIfNeeded() {
        if (this.mInitialized || this.mResources == null) {
            return;
        }
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        String readRawText = RawResourceLoader.readRawText(this.mResources, R.raw.phasebeam_bg_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mResources, R.raw.phasebeam_bg_fs);
        String readRawText3 = RawResourceLoader.readRawText(this.mResources, R.raw.phasebeam_dot_vs);
        String readRawText4 = RawResourceLoader.readRawText(this.mResources, R.raw.phasebeam_dot_fs);
        this.mBgProgram = createProgram(readRawText, readRawText2);
        int createProgram = createProgram(readRawText3, readRawText4);
        this.mDotProgram = createProgram;
        int i = this.mBgProgram;
        if (i == 0 || createProgram == 0) {
            Log.e(TAG, "Shader program creation failed");
            return;
        }
        this.mBgPositionLoc = GLES20.glGetAttribLocation(i, "ATTRIB_position");
        this.mBgOffsetLoc = GLES20.glGetAttribLocation(this.mBgProgram, "ATTRIB_offsetX");
        this.mBgRealColorLoc = GLES20.glGetAttribLocation(this.mBgProgram, "ATTRIB_realColor");
        this.mBgAdjustLoc = GLES20.glGetAttribLocation(this.mBgProgram, "ATTRIB_adjust");
        this.mDotPositionLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_position");
        this.mDotOffsetLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_offsetX");
        this.mDotAdjustLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_adjust");
        this.mDotTexLoc = GLES20.glGetUniformLocation(this.mDotProgram, "UNI_Tex0");
        this.mDotScaleLoc = GLES20.glGetUniformLocation(this.mDotProgram, "UNI_scaleSize");
        loadBackgroundMesh();
        positionParticles();
        updateBackgroundBuffers(this.mXOffset * 2.0f);
        updateParticleBuffers();
        reloadTextures();
        this.mInitialized = true;
    }

    private void reloadTextures() {
        GLES20.glDeleteTextures(2, new int[]{this.mTexDot, this.mTexBeam}, 0);
        int i = this.mRecolorEnabled ? R.drawable.phasebeam_dot_grey : R.drawable.phasebeam_dot;
        int i2 = this.mRecolorEnabled ? R.drawable.phasebeam_beam_grey : R.drawable.phasebeam_beam;
        this.mTexDot = loadTexture(i);
        this.mTexBeam = loadTexture(i2);
        this.mDirtyTexture = false;
    }

    private void ensurePrefs() {
        Context context;
        if (this.mPrefs != null || (context = this.mContext) == null) {
            return;
        }
        this.mPrefs = context.getSharedPreferences(PREFS_NAME, 0);
    }

    private void readPrefs() {
        SharedPreferences sharedPreferences;
        if (this.mResources == null || (sharedPreferences = this.mPrefs) == null) {
            return;
        }
        this.mRecolorEnabled = sharedPreferences.getBoolean(KEY_ENABLED, this.mResources.getBoolean(R.bool.recolor_enabled));
        this.mHue = this.mPrefs.getFloat(KEY_HUE, Float.parseFloat(this.mResources.getString(R.string.hue)));
        this.mSaturation = this.mPrefs.getFloat(KEY_SATURATION, Float.parseFloat(this.mResources.getString(R.string.saturation)));
        this.mBrightness = this.mPrefs.getFloat(KEY_BRIGHTNESS, Float.parseFloat(this.mResources.getString(R.string.brightness)));
        updateAdjust();
    }

    public void reloadPreferences() {
        readPrefs();
        this.mDirtyBackground = true;
        this.mDirtyParticles = true;
        this.mDirtyTexture = true;
    }

    private void updateAdjust() {
        if (this.mRecolorEnabled) {
            float[] fArr = this.mAdjust;
            fArr[0] = this.mHue;
            fArr[1] = this.mSaturation;
            fArr[2] = this.mBrightness;
            return;
        }
        float[] fArr2 = this.mAdjust;
        fArr2[0] = -1.0f;
        fArr2[1] = 1.0f;
        fArr2[2] = 1.0f;
    }

    private boolean adjustChanged() {
        float[] fArr = this.mAdjust;
        float f = fArr[0];
        float[] fArr2 = this.mOldAdjust;
        return (f == fArr2[0] && fArr[1] == fArr2[1] && fArr[2] == fArr2[2]) ? false : true;
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        if (KEY_ENABLED.equals(str) || KEY_HUE.equals(str) || KEY_SATURATION.equals(str) || KEY_BRIGHTNESS.equals(str)) {
            readPrefs();
            this.mDirtyBackground = true;
            this.mDirtyParticles = true;
            this.mDirtyTexture = true;
        }
    }

    private void loadBackgroundMesh() {
        if (this.mResources == null) {
            return;
        }
        float[] readRawFloatArray = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.phasebeam_bg_mesh);
        int length = readRawFloatArray.length / 5;
        this.mBgVertexCount = length;
        int i = length * 3;
        this.mBgRawVertices = new float[i];
        this.mBgBaseColors = new float[i];
        for (int i2 = 0; i2 < length; i2++) {
            int i3 = i2 * 5;
            int i4 = i2 * 3;
            float[] fArr = this.mBgRawVertices;
            fArr[i4] = readRawFloatArray[i3];
            int i5 = i4 + 1;
            fArr[i5] = readRawFloatArray[i3 + 1];
            int i6 = i4 + 2;
            fArr[i6] = 0.0f;
            float[] fArr2 = this.mBgBaseColors;
            fArr2[i4] = readRawFloatArray[i3 + 2];
            fArr2[i5] = readRawFloatArray[i3 + 3];
            fArr2[i6] = readRawFloatArray[i3 + 4];
        }
    }

    private void updateBackgroundBuffers(float f) {
        int i = this.mBgVertexCount;
        if (i == 0) {
            return;
        }
        float[] fArr = new float[i * 3];
        float[] fArr2 = new float[i];
        float[] fArr3 = new float[i * 4];
        float[] fArr4 = new float[i * 3];
        for (int i2 = 0; i2 < this.mBgVertexCount; i2++) {
            int i3 = i2 * 3;
            float[] fArr5 = this.mBgRawVertices;
            fArr[i3] = fArr5[i3];
            int i4 = i3 + 1;
            fArr[i4] = fArr5[i4];
            int i5 = i3 + 2;
            fArr[i5] = fArr5[i5];
            fArr2[i2] = (-this.mXOffset) / 2.0f;
            float[] fArr6 = this.mBgBaseColors;
            float f2 = fArr6[i3];
            float f3 = fArr6[i4];
            float f4 = fArr6[i5];
            if (this.mRecolorEnabled) {
                float f5 = (f2 * 0.3f) + (f3 * 0.59f) + (f4 * 0.11f);
                int i6 = i2 * 4;
                fArr3[i6] = f5;
                fArr3[i6 + 1] = f5;
                fArr3[i6 + 2] = f5;
                fArr3[i6 + 3] = 1.0f;
            } else {
                int i7 = i2 * 4;
                fArr3[i7] = f2;
                fArr3[i7 + 1] = f3;
                fArr3[i7 + 2] = f4;
                fArr3[i7 + 3] = 1.0f;
            }
            float[] fArr7 = this.mAdjust;
            fArr4[i3] = fArr7[0];
            fArr4[i4] = fArr7[1];
            fArr4[i5] = fArr7[2];
        }
        this.mBgPositionBuffer = toFloatBuffer(fArr);
        this.mBgOffsetBuffer = toFloatBuffer(fArr2);
        this.mBgRealColorBuffer = toFloatBuffer(fArr3);
        this.mBgAdjustBuffer = toFloatBuffer(fArr4);
    }

    private void positionParticles() {
        float rand;
        for (int i = 0; i < 28; i++) {
            int i2 = i * 3;
            this.mDotPositions[i2] = rand(0.0f, 3.0f);
            this.mDotPositions[i2 + 1] = rand(-1.25f, 1.25f);
            float f = 14.0f;
            if (i >= 3) {
                if (i < 7) {
                    f = 25.0f;
                } else if (i < 4) {
                    f = rand(10.0f, 20.0f);
                } else if (i == 10) {
                    this.mDotPositions[i2] = 1.0f;
                    f = 24.0f;
                } else {
                    f = rand(6.0f, 14.0f);
                }
            }
            this.mDotPositions[i2 + 2] = f;
            this.mDotOffsets[i] = 0.0f;
            setAdjust(this.mDotAdjusts, i, this.mAdjust);
        }
        for (int i3 = 0; i3 < 28; i3++) {
            int i4 = i3 * 3;
            if (i3 < 20) {
                rand = rand(4.0f, 10.0f);
            } else {
                rand = rand(4.0f, 35.0f);
            }
            this.mBeamPositions[i4] = rand(-1.25f, 1.25f);
            this.mBeamPositions[i4 + 1] = rand(-1.05f, 1.205f);
            this.mBeamPositions[i4 + 2] = rand / 2.0f;
            this.mBeamOffsets[i3] = 0.0f;
            setAdjust(this.mBeamAdjusts, i3, this.mAdjust);
        }
    }

    private void updateParticleAdjusts() {
        for (int i = 0; i < 28; i++) {
            setAdjust(this.mDotAdjusts, i, this.mAdjust);
            setAdjust(this.mBeamAdjusts, i, this.mAdjust);
        }
        updateParticleBuffers();
    }

    private void updateParticleBuffers() {
        this.mDotPositionBuffer = toFloatBuffer(this.mDotPositions);
        this.mDotOffsetBuffer = toFloatBuffer(this.mDotOffsets);
        this.mDotAdjustBuffer = toFloatBuffer(this.mDotAdjusts);
        this.mBeamPositionBuffer = toFloatBuffer(this.mBeamPositions);
        this.mBeamOffsetBuffer = toFloatBuffer(this.mBeamOffsets);
        this.mBeamAdjustBuffer = toFloatBuffer(this.mBeamAdjusts);
    }

    private void updateParticles(float f, float f2) {
        float f3;
        float f4;
        int i = 0;
        while (true) {
            if (i >= 28) {
                break;
            }
            int i2 = i * 3;
            float[] fArr = this.mBeamPositions;
            float f5 = fArr[i2];
            int i3 = i2 + 1;
            float f6 = fArr[i3];
            float f7 = fArr[i2 + 2];
            float f8 = f5 / f7 <= 0.5f ? f5 : -1.0f;
            if (f6 > 1.15f) {
                f8 = rand(-1.25f, 1.25f);
                f4 = -1.15f;
            } else {
                f4 = (YZ_BEAM_SPEED * f7 * f) + f6;
            }
            float f9 = f8 + (f7 * ZX_BEAM_SPEED * f);
            float[] fArr2 = this.mBeamPositions;
            fArr2[i2] = f9;
            fArr2[i3] = f4;
            this.mBeamOffsets[i] = f2;
            i++;
        }
        for (int i4 = 0; i4 < 28; i4++) {
            int i5 = i4 * 3;
            float[] fArr3 = this.mDotPositions;
            float f10 = fArr3[i5];
            int i6 = i5 + 1;
            float f11 = fArr3[i6];
            float f12 = fArr3[i5 + 2];
            if (f10 / f12 > 0.5f) {
                f10 = -1.0f;
            }
            if (f11 > 1.25f) {
                f10 = rand(0.0f, 3.0f);
                f3 = -1.25f;
            } else {
                f3 = f11 + (YZ_PARTICLE_SPEED * f12 * f);
            }
            float f13 = f10 + (f12 * ZX_PARTICLE_SPEED * f);
            float[] fArr4 = this.mDotPositions;
            fArr4[i5] = f13;
            fArr4[i6] = f3;
            this.mDotOffsets[i4] = f2;
        }
        this.mBeamPositionBuffer = toFloatBuffer(this.mBeamPositions);
        this.mBeamOffsetBuffer = toFloatBuffer(this.mBeamOffsets);
        this.mDotPositionBuffer = toFloatBuffer(this.mDotPositions);
        this.mDotOffsetBuffer = toFloatBuffer(this.mDotOffsets);
    }

    private void drawBackground() {
        GLES20.glUseProgram(this.mBgProgram);
        GLES20.glEnableVertexAttribArray(this.mBgPositionLoc);
        GLES20.glEnableVertexAttribArray(this.mBgOffsetLoc);
        GLES20.glEnableVertexAttribArray(this.mBgRealColorLoc);
        GLES20.glEnableVertexAttribArray(this.mBgAdjustLoc);
        GLES20.glVertexAttribPointer(this.mBgPositionLoc, 3, 5126, false, 0, (Buffer) this.mBgPositionBuffer);
        GLES20.glVertexAttribPointer(this.mBgOffsetLoc, 1, 5126, false, 0, (Buffer) this.mBgOffsetBuffer);
        GLES20.glVertexAttribPointer(this.mBgRealColorLoc, 4, 5126, false, 0, (Buffer) this.mBgRealColorBuffer);
        GLES20.glVertexAttribPointer(this.mBgAdjustLoc, 3, 5126, false, 0, (Buffer) this.mBgAdjustBuffer);
        GLES20.glDrawArrays(4, 0, this.mBgVertexCount);
        GLES20.glDisableVertexAttribArray(this.mBgPositionLoc);
        GLES20.glDisableVertexAttribArray(this.mBgOffsetLoc);
        GLES20.glDisableVertexAttribArray(this.mBgRealColorLoc);
        GLES20.glDisableVertexAttribArray(this.mBgAdjustLoc);
    }

    private void drawParticles() {
        GLES20.glUseProgram(this.mDotProgram);
        GLES20.glUniform1i(this.mDotTexLoc, 0);
        GLES20.glUniform1f(this.mDotScaleLoc, this.mScaleSize);
        GLES20.glEnableVertexAttribArray(this.mDotPositionLoc);
        GLES20.glEnableVertexAttribArray(this.mDotOffsetLoc);
        GLES20.glEnableVertexAttribArray(this.mDotAdjustLoc);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexBeam);
        GLES20.glVertexAttribPointer(this.mDotPositionLoc, 3, 5126, false, 0, (Buffer) this.mBeamPositionBuffer);
        GLES20.glVertexAttribPointer(this.mDotOffsetLoc, 1, 5126, false, 0, (Buffer) this.mBeamOffsetBuffer);
        GLES20.glVertexAttribPointer(this.mDotAdjustLoc, 3, 5126, false, 0, (Buffer) this.mBeamAdjustBuffer);
        GLES20.glDrawArrays(0, 0, 28);
        GLES20.glBindTexture(3553, this.mTexDot);
        GLES20.glVertexAttribPointer(this.mDotPositionLoc, 3, 5126, false, 0, (Buffer) this.mDotPositionBuffer);
        GLES20.glVertexAttribPointer(this.mDotOffsetLoc, 1, 5126, false, 0, (Buffer) this.mDotOffsetBuffer);
        GLES20.glVertexAttribPointer(this.mDotAdjustLoc, 3, 5126, false, 0, (Buffer) this.mDotAdjustBuffer);
        GLES20.glDrawArrays(0, 0, 28);
        GLES20.glDisableVertexAttribArray(this.mDotPositionLoc);
        GLES20.glDisableVertexAttribArray(this.mDotOffsetLoc);
        GLES20.glDisableVertexAttribArray(this.mDotAdjustLoc);
    }

    private int loadTexture(int i) {
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i);
        if (decodeResource == null) {
            Log.e(TAG, "Failed to decode texture: " + i);
            return 0;
        }
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        int i2 = iArr[0];
        GLES20.glBindTexture(3553, i2);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        decodeResource.recycle();
        return i2;
    }

    private float rand(float f, float f2) {
        return f + (this.mRandom.nextFloat() * (f2 - f));
    }

    private void setAdjust(float[] fArr, int i, float[] fArr2) {
        int i2 = i * 3;
        fArr[i2] = fArr2[0];
        fArr[i2 + 1] = fArr2[1];
        fArr[i2 + 2] = fArr2[2];
    }

    private FloatBuffer toFloatBuffer(float[] fArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        asFloatBuffer.put(fArr);
        asFloatBuffer.position(0);
        return asFloatBuffer;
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
        if (iArr[0] != 0) {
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
        Log.e(TAG, "Shader compile failed: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }
}
