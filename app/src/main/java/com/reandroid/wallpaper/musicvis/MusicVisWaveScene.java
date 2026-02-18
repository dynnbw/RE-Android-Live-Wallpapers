package com.reandroid.wallpaper.musicvis;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;
import androidx.preference.PreferenceManager;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* loaded from: classes.dex */
public class MusicVisWaveScene extends GLESScene {
    private static final int FADEIN_LENGTH = 15;
    private static final float FADEOUT_FACTOR = 0.95f;
    private static final int FADEOUT_LENGTH = 100;
    private static final int LINE_COUNT = 1024;
    private static final String TAG = "MusicVisWaveScene";
    private int fadeincounter;
    private int fadeoutcounter;
    private final float[] idleWave;
    private int lastWaveCounter;
    private short[] mAnalyzer;
    private AudioCapture mAudioCapture;
    private final Context mContext;
    private boolean mHasPrefInit;
    private int mIdle;
    private final Mode mMode;
    private final float[] mModel;
    private final float[] mMvp;
    private int mMvpLoc;
    private final float[] mPointData;
    private FloatBuffer mPosBuffer;
    private int mPosLoc;
    private final float[] mPositions;
    private int mProgram;
    private final float[] mProj;
    private int mSamplerLoc;
    private FloatBuffer mTexBuffer;
    private final float[] mTexCoords;
    private int mTexLoc;
    private int mTextureId;
    private final int mTextureResId;
    private boolean mUseTriangleStrip;
    private int[] mVizData;
    private int mWaveCounter;
    private float mYRotation;
    private int wave1amp;
    private int wave1pos;
    private int wave2amp;
    private int wave2pos;
    private int wave3amp;
    private int wave3pos;
    private int wave4amp;
    private int wave4pos;

    public enum Mode {
        PCM,
        FFT
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
    }

    public MusicVisWaveScene(int i, int i2, Context context, Mode mode, int i3) {
        super(i, i2);
        this.mPointData = new float[8192];
        this.mPositions = new float[4096];
        this.mTexCoords = new float[4096];
        this.mProj = new float[16];
        this.mModel = new float[16];
        this.mMvp = new float[16];
        this.mVizData = new int[1024];
        this.mAnalyzer = new short[512];
        this.mIdle = 0;
        this.mWaveCounter = 0;
        this.mYRotation = 0.0f;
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
        this.idleWave = new float[8192];
        this.lastWaveCounter = 0;
        this.mUseTriangleStrip = true;
        this.mHasPrefInit = false;
        this.mContext = context;
        this.mMode = mode;
        this.mTextureResId = i3;
        initPointData();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        if (this.mAudioCapture == null) {
            this.mAudioCapture = new AudioCapture(this.mMode == Mode.FFT ? 1 : 0, this.mMode == Mode.FFT ? 512 : 1024);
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
        this.mYRotation = f * 4.0f * (this.mMode == Mode.FFT ? 360.0f : 180.0f);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mProgram == 0) {
            return;
        }
        updateRenderMode();
        updateWaveData();
        applyIdleAndFade();
        updateBuffers();
        updateMvp();
        GLES20.glClear(16384);
        GLES20.glUseProgram(this.mProgram);
        GLES20.glUniformMatrix4fv(this.mMvpLoc, 1, false, this.mMvp, 0);
        GLES20.glUniform1i(this.mSamplerLoc, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTextureId);
        GLES20.glEnableVertexAttribArray(this.mPosLoc);
        GLES20.glEnableVertexAttribArray(this.mTexLoc);
        GLES20.glVertexAttribPointer(this.mPosLoc, 2, 5126, false, 0, (Buffer) this.mPosBuffer);
        GLES20.glVertexAttribPointer(this.mTexLoc, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glDrawArrays(this.mUseTriangleStrip ? 5 : 1, 0, 2048);
        GLES20.glDisableVertexAttribArray(this.mPosLoc);
        GLES20.glDisableVertexAttribArray(this.mTexLoc);
    }

    private void initGLIfNeeded() {
        if (this.mProgram != 0 || this.mResources == null) {
            return;
        }
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_wave_vs), RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_wave_fs));
        this.mProgram = createProgram;
        if (createProgram == 0) {
            Log.e(TAG, "Program creation failed");
            return;
        }
        this.mPosLoc = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexLoc = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMvpLoc = GLES20.glGetUniformLocation(this.mProgram, "uMVP");
        this.mSamplerLoc = GLES20.glGetUniformLocation(this.mProgram, "uTex");
        this.mTextureId = GLTextureUtils.loadTexture(this.mResources, this.mTextureResId);
    }

    private void updateRenderMode() {
        boolean z = PreferenceManager.getDefaultSharedPreferences(this.mContext).getBoolean("musicvis_use_triangle_strip", true);
        if (this.mHasPrefInit && z == this.mUseTriangleStrip) {
            return;
        }
        this.mUseTriangleStrip = z;
        this.mHasPrefInit = true;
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
        int i2 = 0;
        if (this.mAudioCapture == null) {
            i = 0;
        } else if (this.mMode == Mode.PCM) {
            int[] formattedData = this.mAudioCapture.getFormattedData(1, 1);
            this.mVizData = formattedData;
            i = formattedData.length;
        } else {
            int[] formattedData2 = this.mAudioCapture.getFormattedData(1, 1);
            this.mVizData = formattedData2;
            i = formattedData2.length / 2;
        }
        if (i == 0) {
            if (this.mIdle == 0) {
                this.mIdle = 1;
                return;
            }
            return;
        }
        if (this.mMode == Mode.PCM) {
            int length = this.mPointData.length / 8;
            if (i > length) {
                i = length;
            }
            if (this.mIdle != 0) {
                this.mIdle = 0;
            }
            while (i2 < i) {
                int i3 = this.mVizData[i2];
                float[] fArr = this.mPointData;
                int i4 = i2 * 8;
                fArr[i4 + 1] = i3;
                fArr[i4 + 5] = -i3;
                i2++;
            }
        } else {
            int i5 = i / 2;
            short[] sArr = this.mAnalyzer;
            if (i5 > sArr.length) {
                i5 = sArr.length;
            }
            if (this.mIdle != 0) {
                this.mIdle = 0;
            }
            for (int i6 = 1; i6 < i5 - 1; i6++) {
                int[] iArr = this.mVizData;
                int i7 = i6 * 2;
                int i8 = iArr[i7];
                int i9 = iArr[i7 + 1];
                short s = (short) (((i8 * i8) + (i9 * i9)) * ((i6 / 16) + 1));
                short[] sArr2 = this.mAnalyzer;
                int i10 = sArr2[i6] - 800;
                if (s < i10) {
                    s = (short) i10;
                }
                sArr2[i6] = s;
            }
            int length2 = this.mPointData.length / 8;
            int min = Math.min(this.mWidth, length2);
            int i11 = (length2 - min) / 2;
            int i12 = 0;
            int i13 = 0;
            while (i2 < min) {
                float f = this.mAnalyzer[i12] / 8.0f;
                if (f < 1.0f && f > -1.0f) {
                    f = 1.0f;
                }
                float[] fArr2 = this.mPointData;
                int i14 = (i2 + i11) * 8;
                fArr2[i14 + 1] = f;
                fArr2[i14 + 5] = -f;
                i13 += i5;
                if (i13 > min) {
                    i12++;
                    i13 -= min;
                }
                i2++;
            }
        }
        this.mWaveCounter++;
    }

    private void applyIdleAndFade() {
        int i = this.mWidth;
        if (i > 1024) {
            i = 1024;
        }
        int i2 = (1024 - i) / 2;
        int i3 = 1024 - i2;
        if (this.mIdle != 0) {
            if (this.fadeoutcounter > 0) {
                while (i2 < i3) {
                    int i4 = i2 * 8;
                    int i5 = i4 + 1;
                    float abs = Math.abs(this.mPointData[i5]) * FADEOUT_FACTOR;
                    if (abs < 2.0f) {
                        abs = 2.0f;
                    }
                    float[] fArr = this.mPointData;
                    fArr[i5] = abs;
                    fArr[i4 + 5] = -abs;
                    i2++;
                }
                int i6 = this.fadeoutcounter - 1;
                this.fadeoutcounter = i6;
                if (i6 == 0) {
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
            int i7 = this.lastWaveCounter;
            int i8 = this.mWaveCounter;
            if (i7 != i8) {
                this.lastWaveCounter = i8;
                while (i2 < i3) {
                    int i9 = i2 * 8;
                    int i10 = i9 + 1;
                    float abs2 = Math.abs(this.mPointData[i10]);
                    float[] fArr2 = this.mPointData;
                    int i11 = this.fadeincounter;
                    float[] fArr3 = this.idleWave;
                    fArr2[i10] = (((15 - i11) * abs2) + (fArr3[i10] * i11)) / 15.0f;
                    int i12 = i9 + 5;
                    fArr2[i12] = (((-abs2) * (15 - i11)) + (fArr3[i12] * i11)) / 15.0f;
                    i2++;
                }
            }
            int i13 = this.fadeincounter - 1;
            this.fadeincounter = i13;
            if (i13 == 0) {
                this.fadeoutcounter = FADEOUT_LENGTH;
                return;
            }
            return;
        }
        this.fadeoutcounter = FADEOUT_LENGTH;
    }

    private void makeIdleWave(float[] fArr) {
        float sin = ((float) Math.sin(this.wave1amp * 0.007f)) * 120.0f;
        float sin2 = ((float) Math.sin(this.wave2amp * 0.023f)) * 80.0f;
        float sin3 = ((float) Math.sin(this.wave3amp * 0.011f)) * 40.0f;
        float sin4 = ((float) Math.sin(this.wave4amp * 0.031f)) * 20.0f;
        int i = (1024 - this.mWidth) / 2;
        if (i < 0) {
            i = 0;
        }
        int i2 = 1024 - i;
        while (i < i2) {
            double sin5 = Math.sin((this.wave1pos + i) * 0.013f);
            double d = sin;
            Double.isNaN(d);
            double d2 = sin5 * d;
            double sin6 = Math.sin((this.wave2pos + i) * 0.029f);
            double d3 = sin2;
            Double.isNaN(d3);
            float f = (float) (d2 + (sin6 * d3));
            double sin7 = Math.sin((this.wave3pos + i) * 0.005f);
            double d4 = sin3;
            Double.isNaN(d4);
            double d5 = sin7 * d4;
            double sin8 = Math.sin((this.wave4pos + i) * 0.017f);
            double d6 = sin4;
            Double.isNaN(d6);
            float f2 = (float) (d5 + (sin8 * d6));
            if (f < 2.0f && f > -2.0f) {
                f = 2.0f;
            }
            int i3 = i * 8;
            fArr[i3 + 1] = f + f2;
            fArr[i3 + 5] = (-f) + f2;
            i++;
        }
        this.wave1pos++;
        this.wave1amp++;
        this.wave2pos--;
        this.wave2amp++;
        this.wave3pos++;
        this.wave3amp++;
        this.wave4pos++;
        this.wave4amp++;
    }

    private void updateBuffers() {
        for (int i = 0; i < 1024; i++) {
            int i2 = i * 8;
            int i3 = i * 4;
            float[] fArr = this.mPositions;
            float[] fArr2 = this.mPointData;
            fArr[i3] = fArr2[i2];
            int i4 = i3 + 1;
            fArr[i4] = fArr2[i2 + 1];
            int i5 = i3 + 2;
            fArr[i5] = fArr2[i2 + 4];
            int i6 = i3 + 3;
            fArr[i6] = fArr2[i2 + 5];
            float[] fArr3 = this.mTexCoords;
            fArr3[i3] = fArr2[i2 + 2];
            fArr3[i4] = fArr2[i2 + 3];
            fArr3[i5] = fArr2[i2 + 6];
            fArr3[i6] = fArr2[i2 + 7];
        }
        this.mPosBuffer = toFloatBuffer(this.mPositions);
        this.mTexBuffer = toFloatBuffer(this.mTexCoords);
    }

    private void updateMvp() {
        float f;
        float f2;
        float f3;
        float f4;
        if (this.mWidth > this.mHeight) {
            float f5 = this.mWidth / this.mHeight;
            f4 = f5;
            f3 = -f5;
            f2 = -1.0f;
            f = 1.0f;
        } else {
            float f6 = this.mHeight / this.mWidth;
            f = f6;
            f2 = -f6;
            f3 = -1.0f;
            f4 = 1.0f;
        }
        Matrix.orthoM(this.mProj, 0, f3, f4, f2, f, -1.0f, 1.0f);
        float abs = ((Math.abs((float) Math.sin(Math.toRadians(this.mYRotation))) * 2.0f) + 1.0f) * 0.004165f;
        Matrix.setIdentityM(this.mModel, 0);
        Matrix.rotateM(this.mModel, 0, this.mYRotation, 0.0f, 0.0f, 1.0f);
        Matrix.scaleM(this.mModel, 0, abs, abs, abs);
        Matrix.multiplyMM(this.mMvp, 0, this.mProj, 0, this.mModel, 0);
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
        Log.e(TAG, "Link failed: " + GLES20.glGetProgramInfoLog(glCreateProgram));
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
