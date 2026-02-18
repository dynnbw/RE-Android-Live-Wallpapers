package com.reandroid.wallpaper.musicvis;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.preference.PreferenceManager;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* loaded from: classes.dex */
public class MusicVisManyScene extends GLESScene {
    private static final int LINE_COUNT = 256;
    private int fadeincounter;
    private int fadeoutcounter;
    private final float[] idleWave;
    private int lastWaveCounter;
    private float mAngle;
    private AudioCapture mAudioCapture;
    private float mAutoRotation;
    private final Context mContext;
    private boolean mHasPrefInit;
    private int mIdle;
    private long mLastTimeMs;
    private int mLineMvpLoc;
    private FloatBuffer mLinePosBuffer;
    private int mLinePosLoc;
    private final float[] mLinePositions;
    private int mLineProgram;
    private int mLineSamplerLoc;
    private FloatBuffer mLineTexBuffer;
    private final float[] mLineTexCoords;
    private int mLineTexLoc;
    private final float[] mMvp;
    private int mNeedleMass;
    private int mNeedlePos;
    private int mNeedleSpeed;
    private int mPeak;
    private final float[] mPointData;
    private FloatBuffer mPosBuffer;
    private final float[] mProj;
    private int mQuadMvpLoc;
    private int mQuadPosLoc;
    private int mQuadProgram;
    private int mQuadSamplerLoc;
    private int mQuadTexLoc;
    private float[] mQuadUvs;
    private float mRotate;
    private int mSpringForceAtOrigin;
    private int mTexAlbum;
    private int mTexBackground;
    private int mTexBlack;
    private FloatBuffer mTexBuffer;
    private int mTexFrame;
    private int mTexLine;
    private int mTexNeedle;
    private int mTexPeakOff;
    private int mTexPeakOn;
    private float mTilt;
    private final float[] mTmp;
    private boolean mUseTriangleStrip;
    private int[] mVizData;
    private int mWaveCounter;
    private int wave1amp;
    private int wave1pos;
    private int wave2amp;
    private int wave2pos;
    private int wave3amp;
    private int wave3pos;
    private int wave4amp;
    private int wave4pos;

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
    }

    public MusicVisManyScene(int i, int i2, Context context) {
        super(i, i2);
        this.mProj = new float[16];
        this.mMvp = new float[16];
        this.mTmp = new float[16];
        this.mPointData = new float[2048];
        this.mLinePositions = new float[1024];
        this.mLineTexCoords = new float[1024];
        this.mVizData = new int[1024];
        this.mNeedlePos = 0;
        this.mNeedleSpeed = 0;
        this.mNeedleMass = 10;
        this.mSpringForceAtOrigin = ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
        this.mAngle = 0.0f;
        this.mPeak = 0;
        this.mRotate = 0.0f;
        this.mTilt = -20.0f;
        this.mIdle = 0;
        this.mWaveCounter = 0;
        this.fadeoutcounter = 0;
        this.fadeincounter = 0;
        this.wave1pos = 0;
        this.wave1amp = 0;
        this.wave2pos = 0;
        this.wave2amp = 0;
        this.wave3pos = 0;
        this.wave3amp = 0;
        this.wave4pos = 0;
        this.wave4amp = 0;
        this.idleWave = new float[2048];
        this.lastWaveCounter = 0;
        this.mAutoRotation = 0.0f;
        this.mLastTimeMs = 0L;
        this.mUseTriangleStrip = true;
        this.mHasPrefInit = false;
        this.mContext = context;
        initPointData();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        updateProjection();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        if (this.mAudioCapture == null) {
            this.mAudioCapture = new AudioCapture(0, 1024);
        }
        this.mAudioCapture.start();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        AudioCapture audioCapture = this.mAudioCapture;
        if (audioCapture != null) {
            audioCapture.stop();
            this.mAudioCapture.release();
            this.mAudioCapture = null;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mRotate = (f - 0.5f) * 90.0f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mQuadProgram == 0 || this.mLineProgram == 0) {
            return;
        }
        updateRenderMode();
        updateAutoRotation(j);
        updateNeedle();
        updateWaveData();
        applyIdleAndFade();
        updateLineBuffers();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(16384);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(1, 771);
        float[] fArr = new float[16];
        Matrix.setIdentityM(fArr, 0);
        Matrix.rotateM(fArr, 0, this.mTilt, 1.0f, 0.0f, 0.0f);
        Matrix.rotateM(fArr, 0, this.mRotate + this.mAutoRotation, 0.0f, 1.0f, 0.0f);
        float[] fArr2 = (float[]) fArr.clone();
        Matrix.translateM(fArr2, 0, 0.0f, -1.0f, 0.0f);
        Matrix.scaleM(fArr2, 0, 1.0f, -1.0f, 1.0f);
        drawVizLayer(fArr2);
        drawReflectPlane(fArr2);
        drawVizLayer((float[]) fArr.clone());
        this.wave1pos++;
        this.wave1amp++;
        this.wave2pos--;
        this.wave2amp++;
        this.wave3pos++;
        this.wave3amp++;
        this.wave4pos++;
        this.wave4amp++;
    }

    private void initGLIfNeeded() {
        if (this.mQuadProgram != 0 || this.mResources == null) {
            return;
        }
        String readRawText = RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_many_quad_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_many_quad_fs);
        String readRawText3 = RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_many_line_vs);
        String readRawText4 = RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_many_line_fs);
        this.mQuadProgram = createProgram(readRawText, readRawText2);
        int createProgram = createProgram(readRawText3, readRawText4);
        this.mLineProgram = createProgram;
        int i = this.mQuadProgram;
        if (i == 0 || createProgram == 0) {
            return;
        }
        this.mQuadPosLoc = GLES20.glGetAttribLocation(i, "aPosition");
        this.mQuadTexLoc = GLES20.glGetAttribLocation(this.mQuadProgram, "aTexCoord");
        this.mQuadMvpLoc = GLES20.glGetUniformLocation(this.mQuadProgram, "uMVP");
        this.mQuadSamplerLoc = GLES20.glGetUniformLocation(this.mQuadProgram, "uTex");
        this.mLinePosLoc = GLES20.glGetAttribLocation(this.mLineProgram, "aPosition");
        this.mLineTexLoc = GLES20.glGetAttribLocation(this.mLineProgram, "aTexCoord");
        this.mLineMvpLoc = GLES20.glGetUniformLocation(this.mLineProgram, "uMVP");
        this.mLineSamplerLoc = GLES20.glGetUniformLocation(this.mLineProgram, "uTex");
        this.mTexBackground = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_background);
        this.mTexFrame = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_frame);
        this.mTexNeedle = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_needle);
        this.mTexPeakOn = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_peak_on);
        this.mTexPeakOff = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_peak_off);
        this.mTexBlack = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_black);
        this.mTexAlbum = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_albumart);
        this.mTexLine = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_fire);
        this.mQuadUvs = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.musicvis_quad_uv);
        updateProjection();
    }

    private void updateProjection() {
        float f = this.mWidth / this.mHeight;
        Matrix.frustumM(this.mProj, 0, -f, f, -1.0f, 1.0f, 1.0f, 6000.0f);
    }

    private void updateRenderMode() {
        boolean z = PreferenceManager.getDefaultSharedPreferences(this.mContext).getBoolean("musicvis_use_triangle_strip", true);
        if (this.mHasPrefInit && z == this.mUseTriangleStrip) {
            return;
        }
        this.mUseTriangleStrip = z;
        this.mHasPrefInit = true;
    }

    private void drawVizLayer(float[] fArr) {
        float[] fArr2 = (float[]) fArr.clone();
        for (int i = 0; i < 6; i++) {
            if ((i & 1) == 1) {
                drawVU(fArr2);
            } else {
                drawWave(fArr2);
            }
            Matrix.rotateM(fArr2, 0, 60.0f, 0.0f, 1.0f, 0.0f);
        }
    }

    private void drawVU(float[] fArr) {
        float[] fArr2 = (float[]) fArr.clone();
        Matrix.scaleM(fArr2, 0, 0.0041f, 0.0041f, 0.0041f);
        setMvp(fArr2);
        drawQuad(this.mTexBackground, -208.0f, -33.0f, 600.0f, 208.0f, 200.0f, 600.0f);
        drawQuad(this.mPeak > 0 ? this.mTexPeakOn : this.mTexPeakOff, 140.0f, 70.0f, 600.0f, 196.0f, 128.0f, 600.0f);
        float[] fArr3 = (float[]) fArr.clone();
        Matrix.translateM(fArr3, 0, 0.0f, -0.2337f, 0.0f);
        Matrix.rotateM(fArr3, 0, this.mAngle - 90.0f, 0.0f, 0.0f, 1.0f);
        Matrix.scaleM(fArr3, 0, 0.0041f, 0.0041f, 0.0041f);
        setMvp(fArr3);
        drawQuad(this.mTexNeedle, -44.0f, -45.0f, 600.0f, 44.0f, 217.0f, 600.0f);
        float[] fArr4 = (float[]) fArr.clone();
        Matrix.scaleM(fArr4, 0, 0.0041f, 0.0041f, 0.0041f);
        setMvp(fArr4);
        drawQuad(this.mTexBlack, -100.0f, -105.0f, 600.0f, 100.0f, -55.0f, 600.0f);
        setMvp(fArr2);
        drawQuad(this.mTexFrame, -236.0f, -60.0f, 600.0f, 236.0f, 230.0f, 600.0f);
    }

    private void drawWave(float[] fArr) {
        float[] fArr2 = (float[]) fArr.clone();
        Matrix.scaleM(fArr2, 0, 0.008f, 3.90625E-6f, 0.008f);
        Matrix.translateM(fArr2, 0, 0.0f, 81920.0f, 350.0f);
        setLineMvp(fArr2);
        GLES20.glUseProgram(this.mLineProgram);
        GLES20.glUniform1i(this.mLineSamplerLoc, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexLine);
        GLES20.glEnableVertexAttribArray(this.mLinePosLoc);
        GLES20.glEnableVertexAttribArray(this.mLineTexLoc);
        GLES20.glVertexAttribPointer(this.mLinePosLoc, 2, 5126, false, 0, (Buffer) this.mLinePosBuffer);
        GLES20.glVertexAttribPointer(this.mLineTexLoc, 2, 5126, false, 0, (Buffer) this.mLineTexBuffer);
        GLES20.glDrawArrays(this.mUseTriangleStrip ? 5 : 1, 0, 512);
        GLES20.glDisableVertexAttribArray(this.mLinePosLoc);
        GLES20.glDisableVertexAttribArray(this.mLineTexLoc);
    }

    private void drawReflectPlane(float[] fArr) {
        setMvp((float[]) fArr.clone());
        drawQuadXZ(this.mTexAlbum, -1500.0f, 1500.0f, -60.0f, -1500.0f, 1500.0f);
    }

    private void setMvp(float[] fArr) {
        Matrix.multiplyMM(this.mMvp, 0, this.mProj, 0, fArr, 0);
        GLES20.glUseProgram(this.mQuadProgram);
        GLES20.glUniformMatrix4fv(this.mQuadMvpLoc, 1, false, this.mMvp, 0);
        GLES20.glUniform1i(this.mQuadSamplerLoc, 0);
    }

    private void setLineMvp(float[] fArr) {
        Matrix.multiplyMM(this.mMvp, 0, this.mProj, 0, fArr, 0);
        GLES20.glUseProgram(this.mLineProgram);
        GLES20.glUniformMatrix4fv(this.mLineMvpLoc, 1, false, this.mMvp, 0);
    }

    private void drawQuad(int i, float f, float f2, float f3, float f4, float f5, float f6) {
        float[] fArr = this.mQuadUvs;
        this.mPosBuffer = toFloatBuffer(new float[]{f, f2, f3, f4, f2, f3, f, f5, f6, f4, f5, f6});
        this.mTexBuffer = toFloatBuffer(fArr);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glEnableVertexAttribArray(this.mQuadPosLoc);
        GLES20.glEnableVertexAttribArray(this.mQuadTexLoc);
        GLES20.glVertexAttribPointer(this.mQuadPosLoc, 3, 5126, false, 0, (Buffer) this.mPosBuffer);
        GLES20.glVertexAttribPointer(this.mQuadTexLoc, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mQuadPosLoc);
        GLES20.glDisableVertexAttribArray(this.mQuadTexLoc);
    }

    private void drawQuadXZ(int i, float f, float f2, float f3, float f4, float f5) {
        float[] fArr = this.mQuadUvs;
        this.mPosBuffer = toFloatBuffer(new float[]{f, f3, f4, f2, f3, f4, f, f3, f5, f2, f3, f5});
        this.mTexBuffer = toFloatBuffer(fArr);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glEnableVertexAttribArray(this.mQuadPosLoc);
        GLES20.glEnableVertexAttribArray(this.mQuadTexLoc);
        GLES20.glVertexAttribPointer(this.mQuadPosLoc, 3, 5126, false, 0, (Buffer) this.mPosBuffer);
        GLES20.glVertexAttribPointer(this.mQuadTexLoc, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mQuadPosLoc);
        GLES20.glDisableVertexAttribArray(this.mQuadTexLoc);
    }

    private void updateAutoRotation(long j) {
        long j2 = this.mLastTimeMs;
        if (j2 == 0) {
            this.mLastTimeMs = j;
            return;
        }
        long j3 = j - j2;
        if (j3 > 80) {
            j3 = 80;
        }
        this.mAutoRotation += (j3 * 0.3f) / 35.0f;
        while (true) {
            float f = this.mAutoRotation;
            if (f <= 360.0f) {
                this.mLastTimeMs = j;
                return;
            }
            this.mAutoRotation = f - 360.0f;
        }
    }

    private void updateNeedle() {
        int i;
        int i2;
        AudioCapture audioCapture = this.mAudioCapture;
        if (audioCapture != null) {
            int[] formattedData = audioCapture.getFormattedData(512, 1);
            this.mVizData = formattedData;
            i = formattedData.length;
        } else {
            i = 0;
        }
        if (i > 0) {
            int i3 = 0;
            for (int i4 = 0; i4 < i; i4++) {
                int i5 = this.mVizData[i4];
                if (i5 < 0) {
                    i5 = -i5;
                }
                i3 += i5;
            }
            i2 = i3 / i;
        } else {
            i2 = 0;
        }
        int i6 = this.mNeedleSpeed;
        int i7 = this.mNeedlePos;
        int i8 = i6 + (((i2 - (i6 * 3)) - (this.mSpringForceAtOrigin + i7)) / this.mNeedleMass);
        this.mNeedleSpeed = i8;
        int i9 = i7 + i8;
        this.mNeedlePos = i9;
        if (i9 < 0) {
            this.mNeedlePos = 0;
            this.mNeedleSpeed = 0;
        } else if (i9 > 32767) {
            if (i9 > 33333) {
                this.mPeak = 10;
            }
            this.mNeedlePos = 32767;
            this.mNeedleSpeed = 0;
        }
        int i10 = this.mPeak;
        if (i10 > 0) {
            this.mPeak = i10 - 1;
        }
        this.mAngle = 131.0f - (this.mNeedlePos / 410.0f);
    }

    private void initPointData() {
        int length = this.mPointData.length / 8;
        int i = length / 2;
        for (int i2 = 0; i2 < length; i2++) {
            float[] fArr = this.mPointData;
            int i3 = i2 * 8;
            float f = i2 - i;
            fArr[i3] = f;
            fArr[i3 + 2] = 0.0f;
            fArr[i3 + 3] = 0.0f;
            fArr[i3 + 4] = f;
            fArr[i3 + 6] = 1.0f;
            fArr[i3 + 7] = 0.0f;
        }
    }

    private void updateWaveData() {
        int i;
        AudioCapture audioCapture = this.mAudioCapture;
        if (audioCapture != null) {
            int[] formattedData = audioCapture.getFormattedData(512, 1);
            this.mVizData = formattedData;
            i = formattedData.length;
        } else {
            i = 0;
        }
        if (i == 0) {
            if (this.mIdle == 0) {
                this.mIdle = 1;
                return;
            }
            return;
        }
        if (this.mIdle != 0) {
            this.mIdle = 0;
        }
        int i2 = i / 4;
        if (i2 > 256) {
            i2 = 256;
        }
        for (int i3 = 0; i3 < i2; i3++) {
            int[] iArr = this.mVizData;
            int i4 = i3 * 4;
            int i5 = iArr[i4] + iArr[i4 + 1] + iArr[i4 + 2] + iArr[i4 + 3];
            float[] fArr = this.mPointData;
            int i6 = i3 * 8;
            fArr[i6 + 1] = i5;
            fArr[i6 + 5] = -i5;
        }
        this.mWaveCounter++;
    }

    private void applyIdleAndFade() {
        if (this.mIdle != 0) {
            if (this.fadeoutcounter > 0) {
                for (int i = 0; i < 256; i++) {
                    int i2 = i * 8;
                    int i3 = i2 + 1;
                    float abs = Math.abs(this.mPointData[i3]) * 0.95f;
                    if (abs < 2.0f) {
                        abs = 2.0f;
                    }
                    float[] fArr = this.mPointData;
                    fArr[i3] = abs;
                    fArr[i2 + 5] = -abs;
                }
                int i4 = this.fadeoutcounter - 1;
                this.fadeoutcounter = i4;
                if (i4 == 0) {
                    this.wave1amp = 0;
                    this.wave2amp = 0;
                    this.wave3amp = 0;
                    this.wave4amp = 0;
                }
            } else {
                makeIdleWave(this.mPointData);
            }
            this.fadeincounter = 15;
            return;
        }
        if (this.fadeincounter > 0 && this.fadeoutcounter == 0) {
            makeIdleWave(this.idleWave);
            int i5 = this.lastWaveCounter;
            int i6 = this.mWaveCounter;
            if (i5 != i6) {
                this.lastWaveCounter = i6;
                for (int i7 = 0; i7 < 256; i7++) {
                    int i8 = i7 * 8;
                    int i9 = i8 + 1;
                    float abs2 = Math.abs(this.mPointData[i9]);
                    float[] fArr2 = this.mPointData;
                    int i10 = this.fadeincounter;
                    float[] fArr3 = this.idleWave;
                    fArr2[i9] = (((15 - i10) * abs2) + (fArr3[i9] * i10)) / 15.0f;
                    int i11 = i8 + 5;
                    fArr2[i11] = (((-abs2) * (15 - i10)) + (fArr3[i11] * i10)) / 15.0f;
                }
            }
            int i12 = this.fadeincounter - 1;
            this.fadeincounter = i12;
            if (i12 == 0) {
                this.fadeoutcounter = 100;
                return;
            }
            return;
        }
        this.fadeoutcounter = 100;
    }

    private void makeIdleWave(float[] fArr) {
        float sin = ((float) Math.sin(this.wave1amp * 0.007f)) * 120.0f * 1024.0f;
        float sin2 = ((float) Math.sin(this.wave2amp * 0.023f)) * 80.0f * 1024.0f;
        float sin3 = ((float) Math.sin(this.wave3amp * 0.011f)) * 40.0f * 1024.0f;
        float sin4 = ((float) Math.sin(this.wave4amp * 0.031f)) * 20.0f * 1024.0f;
        for (int i = 0; i < 256; i++) {
            int i2 = i * 4;
            double sin5 = Math.sin((this.wave1pos + i2) * 0.013f);
            double d = sin;
            Double.isNaN(d);
            double d2 = sin5 * d;
            double sin6 = Math.sin((this.wave2pos + i2) * 0.029f);
            double d3 = sin2;
            Double.isNaN(d3);
            float f = (float) (d2 + (sin6 * d3));
            double sin7 = Math.sin((this.wave3pos + i2) * 0.005f);
            double d4 = sin3;
            Double.isNaN(d4);
            double d5 = sin7 * d4;
            double sin8 = Math.sin((this.wave4pos + i2) * 0.017f);
            double d6 = sin4;
            Double.isNaN(d6);
            float f2 = (float) (d5 + (sin8 * d6));
            if (f < 2.0f && f > -2.0f) {
                f = 2.0f;
            }
            int i3 = i * 8;
            fArr[i3 + 1] = f + f2;
            fArr[i3 + 5] = (-f) + f2;
        }
    }

    private void updateLineBuffers() {
        for (int i = 0; i < 256; i++) {
            int i2 = i * 8;
            int i3 = i * 4;
            float[] fArr = this.mLinePositions;
            float[] fArr2 = this.mPointData;
            fArr[i3] = fArr2[i2];
            int i4 = i3 + 1;
            fArr[i4] = fArr2[i2 + 1];
            int i5 = i3 + 2;
            fArr[i5] = fArr2[i2 + 4];
            int i6 = i3 + 3;
            fArr[i6] = fArr2[i2 + 5];
            float[] fArr3 = this.mLineTexCoords;
            fArr3[i3] = fArr2[i2 + 2];
            fArr3[i4] = fArr2[i2 + 3];
            fArr3[i5] = fArr2[i2 + 6];
            fArr3[i6] = fArr2[i2 + 7];
        }
        this.mLinePosBuffer = toFloatBuffer(this.mLinePositions);
        this.mLineTexBuffer = toFloatBuffer(this.mLineTexCoords);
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
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }
}
