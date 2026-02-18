package com.reandroid.wallpaper.noisefield;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import android.view.MotionEvent;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.lang.reflect.Array;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class NoiseFieldGL extends GLESScene {
    private static final int B = 256;
    private static final float BASE_FRAME_MS = 35.0f;
    private static final int BM = 255;
    private static final int DOT_COUNT = 83;
    private static final int N = 4096;
    private static final String TAG = "NoiseFieldGL";
    private final float[][] g2;
    private FloatBuffer mBgColorBuffer;
    private int mBgColorLoc;
    private float[] mBgColors;
    private FloatBuffer mBgPosBuffer;
    private int mBgPositionLoc;
    private float[] mBgPositions;
    private int mBgProgram;
    private int mBgVertexCount;
    private final Context mContext;
    private final float[] mDotAlpha;
    private FloatBuffer mDotAlphaBuffer;
    private int mDotAlphaLoc;
    private final float[] mDotAlphaStart;
    private final int[] mDotDeath;
    private final int[] mDotLife;
    private int mDotMvpLoc;
    private FloatBuffer mDotPosBuffer;
    private int mDotPositionLoc;
    private final float[] mDotPositions;
    private int mDotProgram;
    private int mDotScaleLoc;
    private FloatBuffer mDotSpeedBuffer;
    private int mDotSpeedLoc;
    private final float[] mDotSpeeds;
    private int mDotTexLoc;
    private int mDotTexture;
    private final float[] mDotWander;
    private boolean mInitialized;
    private long mLastFrameTimeMs;
    private final float[] mMvp;
    private final Random mRandom;
    private float mScaleSize;
    private boolean mTouchDown;
    private float mTouchFrameScale;
    private float mTouchInfluence;
    private float mTouchX;
    private float mTouchY;
    private final int[] p;

    private float mix(float f, float f2, float f3) {
        return f + (f3 * (f2 - f));
    }

    private float noiseSCurve(float f) {
        return f * f * (3.0f - (f * 2.0f));
    }

    public NoiseFieldGL(int i, int i2, Context context) {
        super(i, i2);
        this.mRandom = new Random();
        this.mScaleSize = 1.0f;
        this.mMvp = new float[16];
        this.mDotPositions = new float[249];
        this.mDotSpeeds = new float[DOT_COUNT];
        this.mDotAlpha = new float[DOT_COUNT];
        this.mDotAlphaStart = new float[DOT_COUNT];
        this.mDotWander = new float[DOT_COUNT];
        this.mDotLife = new int[DOT_COUNT];
        this.mDotDeath = new int[DOT_COUNT];
        this.p = new int[514];
        this.g2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 514, 2);
        this.mTouchDown = false;
        this.mTouchInfluence = 0.0f;
        this.mTouchX = 0.0f;
        this.mTouchY = 0.0f;
        this.mLastFrameTimeMs = 0L;
        this.mTouchFrameScale = 1.0f;
        this.mContext = context;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mResources == null) {
            return;
        }
        this.mScaleSize = this.mResources.getDisplayMetrics().densityDpi / 240.0f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        initNoise();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void onTouchEvent(MotionEvent motionEvent) {
        int actionMasked = motionEvent.getActionMasked();
        if (actionMasked == 1 || actionMasked == 6 || actionMasked == 3) {
            if (this.mTouchDown) {
                this.mTouchDown = false;
            }
        } else if (actionMasked == 0 || actionMasked == 2 || actionMasked == 5) {
            if (!this.mTouchDown) {
                this.mTouchDown = true;
            }
            if (motionEvent.getPointerCount() > 0) {
                touch(motionEvent.getX(0), motionEvent.getY(0));
            }
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(1, new int[]{this.mDotTexture}, 0);
        this.mDotTexture = 0;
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
    public void onCommand(String str, int i, int i2, int i3) {
        if ("android.wallpaper.tap".equals(str) || "android.wallpaper.secondaryTap".equals(str)) {
            touch(i, i2);
            this.mTouchDown = false;
            this.mTouchInfluence = 1.0f;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        updateMvp();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mInitialized) {
            updateFrameScale(j);
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            GLES20.glClear(16384);
            drawDots();
            drawBackground();
            updateParticles();
        }
    }

    private void updateFrameScale(long j) {
        long j2 = this.mLastFrameTimeMs;
        if (j2 == 0) {
            this.mLastFrameTimeMs = j;
            this.mTouchFrameScale = 1.0f;
            return;
        }
        long j3 = j - j2;
        if (j3 < 1) {
            j3 = 1;
        }
        float f = j3 / BASE_FRAME_MS;
        if (f < 0.25f) {
            f = 0.25f;
        }
        if (f > 3.0f) {
            f = 3.0f;
        }
        this.mTouchFrameScale = f;
        this.mLastFrameTimeMs = j;
    }

    private void initGLIfNeeded() {
        if (this.mInitialized || this.mResources == null) {
            return;
        }
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        String readRawText = RawResourceLoader.readRawText(this.mResources, R.raw.noisefield_bg_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mResources, R.raw.noisefield_bg_fs);
        String readRawText3 = RawResourceLoader.readRawText(this.mResources, R.raw.noisefield_dot_vs);
        String readRawText4 = RawResourceLoader.readRawText(this.mResources, R.raw.noisefield_dot_fs);
        this.mBgProgram = createProgram(readRawText, readRawText2);
        int createProgram = createProgram(readRawText3, readRawText4);
        this.mDotProgram = createProgram;
        int i = this.mBgProgram;
        if (i == 0 || createProgram == 0) {
            Log.e(TAG, "Shader program creation failed");
            return;
        }
        this.mBgPositionLoc = GLES20.glGetAttribLocation(i, "ATTRIB_position");
        this.mBgColorLoc = GLES20.glGetAttribLocation(this.mBgProgram, "ATTRIB_color");
        this.mDotPositionLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_position");
        this.mDotSpeedLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_speed");
        this.mDotAlphaLoc = GLES20.glGetAttribLocation(this.mDotProgram, "ATTRIB_alpha");
        this.mDotMvpLoc = GLES20.glGetUniformLocation(this.mDotProgram, "UNI_MVP");
        this.mDotScaleLoc = GLES20.glGetUniformLocation(this.mDotProgram, "UNI_scaleSize");
        this.mDotTexLoc = GLES20.glGetUniformLocation(this.mDotProgram, "UNI_Tex0");
        createBackgroundMesh();
        positionParticles();
        updateParticleBuffers();
        updateMvp();
        this.mDotTexture = loadTexture(R.drawable.noisefield_dot);
        this.mInitialized = true;
    }

    private void createBackgroundMesh() {
        float[] readRawFloatArray = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.noisefield_bg_mesh);
        int length = readRawFloatArray.length / 5;
        this.mBgVertexCount = length;
        this.mBgPositions = new float[length * 3];
        this.mBgColors = new float[length * 4];
        for (int i = 0; i < length; i++) {
            int i2 = i * 5;
            int i3 = i * 3;
            int i4 = i * 4;
            float[] fArr = this.mBgPositions;
            fArr[i3] = readRawFloatArray[i2];
            fArr[i3 + 1] = readRawFloatArray[i2 + 1];
            fArr[i3 + 2] = 0.0f;
            float[] fArr2 = this.mBgColors;
            fArr2[i4] = readRawFloatArray[i2 + 2];
            fArr2[i4 + 1] = readRawFloatArray[i2 + 3];
            fArr2[i4 + 2] = readRawFloatArray[i2 + 4];
            fArr2[i4 + 3] = 1.0f;
        }
        this.mBgPosBuffer = toFloatBuffer(this.mBgPositions);
        this.mBgColorBuffer = toFloatBuffer(this.mBgColors);
    }

    private void drawBackground() {
        GLES20.glUseProgram(this.mBgProgram);
        GLES20.glEnableVertexAttribArray(this.mBgPositionLoc);
        GLES20.glEnableVertexAttribArray(this.mBgColorLoc);
        GLES20.glVertexAttribPointer(this.mBgPositionLoc, 3, 5126, false, 0, (Buffer) this.mBgPosBuffer);
        GLES20.glVertexAttribPointer(this.mBgColorLoc, 4, 5126, false, 0, (Buffer) this.mBgColorBuffer);
        GLES20.glDrawArrays(4, 0, this.mBgVertexCount);
        GLES20.glDisableVertexAttribArray(this.mBgPositionLoc);
        GLES20.glDisableVertexAttribArray(this.mBgColorLoc);
    }

    private void drawDots() {
        GLES20.glUseProgram(this.mDotProgram);
        GLES20.glUniformMatrix4fv(this.mDotMvpLoc, 1, false, this.mMvp, 0);
        GLES20.glUniform1f(this.mDotScaleLoc, this.mScaleSize);
        GLES20.glUniform1i(this.mDotTexLoc, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mDotTexture);
        GLES20.glEnableVertexAttribArray(this.mDotPositionLoc);
        GLES20.glEnableVertexAttribArray(this.mDotSpeedLoc);
        GLES20.glEnableVertexAttribArray(this.mDotAlphaLoc);
        GLES20.glVertexAttribPointer(this.mDotPositionLoc, 3, 5126, false, 0, (Buffer) this.mDotPosBuffer);
        GLES20.glVertexAttribPointer(this.mDotSpeedLoc, 1, 5126, false, 0, (Buffer) this.mDotSpeedBuffer);
        GLES20.glVertexAttribPointer(this.mDotAlphaLoc, 1, 5126, false, 0, (Buffer) this.mDotAlphaBuffer);
        GLES20.glDrawArrays(0, 0, DOT_COUNT);
        GLES20.glDisableVertexAttribArray(this.mDotPositionLoc);
        GLES20.glDisableVertexAttribArray(this.mDotSpeedLoc);
        GLES20.glDisableVertexAttribArray(this.mDotAlphaLoc);
    }

    private void updateMvp() {
        float[] fArr = new float[16];
        float[] fArr2 = new float[16];
        if (this.mWidth > this.mHeight) {
            float f = this.mWidth / this.mHeight;
            Matrix.frustumM(fArr, 0, -f, f, -1.0f, 1.0f, 1.0f, 100.0f);
        } else {
            float f2 = this.mHeight / this.mWidth;
            Matrix.frustumM(fArr, 0, -0.5f, 1.0f, -f2, f2, 1.0f, 100.0f);
        }
        Matrix.setRotateM(fArr2, 0, 180.0f, 0.0f, 1.0f, 0.0f);
        Matrix.multiplyMM(this.mMvp, 0, fArr, 0, fArr2, 0);
        Matrix.setIdentityM(fArr2, 0);
        Matrix.scaleM(fArr2, 0, -1.0f, 1.0f, 1.0f);
        Matrix.multiplyMM(fArr, 0, this.mMvp, 0, fArr2, 0);
        Matrix.setIdentityM(fArr2, 0);
        Matrix.translateM(fArr2, 0, 0.0f, 0.0f, 1.0f);
        Matrix.multiplyMM(this.mMvp, 0, fArr, 0, fArr2, 0);
    }

    private void positionParticles() {
        for (int i = 0; i < DOT_COUNT; i++) {
            int i2 = i * 3;
            this.mDotPositions[i2] = rand(-1.0f, 1.0f);
            this.mDotPositions[i2 + 1] = rand(-1.0f, 1.0f);
            this.mDotPositions[i2 + 2] = 0.0f;
            this.mDotSpeeds[i] = rand(2.0E-4f, 0.02f);
            this.mDotWander[i] = rand(0.5f, 1.5f);
            this.mDotDeath[i] = 0;
            this.mDotLife[i] = randInt(300, 800);
            this.mDotAlphaStart[i] = rand(0.01f, 1.0f);
            this.mDotAlpha[i] = this.mDotAlphaStart[i];
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:13:0x0038, code lost:
    
        if (r6 <= 1.7f) goto L16;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateParticles() {
        /*
            Method dump skipped, instructions count: 566
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.noisefield.NoiseFieldGL.updateParticles():void");
    }

    private void updateParticleBuffers() {
        this.mDotPosBuffer = toFloatBuffer(this.mDotPositions);
        this.mDotSpeedBuffer = toFloatBuffer(this.mDotSpeeds);
        this.mDotAlphaBuffer = toFloatBuffer(this.mDotAlpha);
    }

    private void touch(float f, float f2) {
        float f3;
        float f4;
        if (!(this.mWidth > this.mHeight)) {
            f4 = this.mHeight / this.mWidth;
            f3 = 1.0f;
        } else {
            f3 = this.mWidth / this.mHeight;
            f4 = 1.0f;
        }
        this.mTouchInfluence = 1.0f;
        this.mTouchX = (((f / this.mWidth) * f3) * 2.0f) - f3;
        this.mTouchY = -((((f2 / this.mHeight) * f4) * 2.0f) - f4);
    }

    private void initNoise() {
        for (int i = 0; i < 256; i++) {
            this.p[i] = i;
            this.g2[i][0] = rand(-1.0f, 1.0f);
            this.g2[i][1] = rand(-1.0f, 1.0f);
            normalize2(this.g2[i]);
        }
        for (int i2 = 255; i2 >= 0; i2--) {
            int i3 = this.p[i2];
            int nextInt = this.mRandom.nextInt(256);
            int[] iArr = this.p;
            iArr[i2] = iArr[nextInt];
            iArr[nextInt] = i3;
        }
        for (int i4 = 0; i4 < 258; i4++) {
            int[] iArr2 = this.p;
            int i5 = i4 + 256;
            iArr2[i5] = iArr2[i4];
            float[][] fArr = this.g2;
            float[] fArr2 = fArr[i5];
            float[] fArr3 = fArr[i4];
            fArr2[0] = fArr3[0];
            fArr2[1] = fArr3[1];
        }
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

    private void normalize2(float[] fArr) {
        float f = fArr[0];
        float f2 = fArr[1];
        float sqrt = (float) Math.sqrt((f * f) + (f2 * f2));
        fArr[0] = fArr[0] / sqrt;
        fArr[1] = fArr[1] / sqrt;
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

    private int randInt(int i, int i2) {
        return i + this.mRandom.nextInt((i2 - i) + 1);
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
