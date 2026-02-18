package com.reandroid.wallpaper.musicvis;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/* loaded from: classes.dex */
public class MusicVisVuScene extends GLESScene {
    private float mAngle;
    private AudioCapture mAudioCapture;
    private final Context mContext;
    private final float[] mModel;
    private final float[] mMvp;
    private int mMvpLoc;
    private int mNeedleMass;
    private int mNeedlePos;
    private int mNeedleSpeed;
    private int mPeak;
    private FloatBuffer mPosBuffer;
    private int mPosLoc;
    private int mProgram;
    private final float[] mProj;
    private float[] mQuadUvs;
    private int mSamplerLoc;
    private int mSpringForceAtOrigin;
    private int mTexBackground;
    private int mTexBlack;
    private FloatBuffer mTexBuffer;
    private int mTexFrame;
    private int mTexLoc;
    private int mTexNeedle;
    private int mTexPeakOff;
    private int mTexPeakOn;
    private int[] mVizData;

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
    }

    public MusicVisVuScene(int i, int i2, Context context) {
        super(i, i2);
        this.mProj = new float[16];
        this.mModel = new float[16];
        this.mMvp = new float[16];
        this.mVizData = new int[1024];
        this.mNeedlePos = 0;
        this.mNeedleSpeed = 0;
        this.mNeedleMass = 10;
        this.mSpringForceAtOrigin = ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION;
        this.mAngle = 0.0f;
        this.mPeak = 0;
        this.mContext = context;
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
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mProgram == 0) {
            return;
        }
        updateNeedle();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(16384);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(1, 771);
        setModelMatrix(0.0f, -0.369f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0041f, 0.0041f, 0.0041f);
        drawQuad(this.mTexBackground, -208.0f, -33.0f, 0.0f, 208.0f, 200.0f, 0.0f);
        drawQuad(this.mPeak > 0 ? this.mTexPeakOn : this.mTexPeakOff, 140.0f, 70.0f, -1.0f, 196.0f, 128.0f, -1.0f);
        setModelMatrix(0.0f, -0.6027f, 0.0f, this.mAngle - 90.0f, 0.0f, 0.0f, 1.0f, 0.0041f, 0.0041f, 0.0041f);
        drawQuad(this.mTexNeedle, -44.0f, -45.0f, 0.0f, 44.0f, 217.0f, 0.0f);
        setModelMatrix(0.0f, -0.369f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0041f, 0.0041f, 0.0041f);
        drawQuadNoTex(this.mTexBlack, -100.0f, -105.0f, 0.0f, 100.0f, -55.0f, 0.0f);
        drawQuad(this.mTexFrame, -236.0f, -60.0f, 0.0f, 236.0f, 230.0f, 0.0f);
    }

    private void initGLIfNeeded() {
        if (this.mProgram != 0 || this.mResources == null) {
            return;
        }
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_vu_vs), RawResourceLoader.readRawText(this.mResources, R.raw.musicvis_vu_fs));
        this.mProgram = createProgram;
        if (createProgram == 0) {
            return;
        }
        this.mPosLoc = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexLoc = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMvpLoc = GLES20.glGetUniformLocation(this.mProgram, "uMVP");
        this.mSamplerLoc = GLES20.glGetUniformLocation(this.mProgram, "uTex");
        this.mQuadUvs = RawResourceLoader.readRawFloatArray(this.mResources, R.raw.musicvis_quad_uv);
        this.mTexBackground = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_background);
        this.mTexFrame = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_frame);
        this.mTexNeedle = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_needle);
        this.mTexPeakOn = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_peak_on);
        this.mTexPeakOff = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_vu_peak_off);
        this.mTexBlack = GLTextureUtils.loadTexture(this.mResources, R.drawable.musicvis_black);
        updateProjection();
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

    private void updateProjection() {
        if (this.mWidth > this.mHeight) {
            float f = this.mWidth / this.mHeight;
            Matrix.orthoM(this.mProj, 0, -f, f, -1.0f, 1.0f, -1.0f, 1.0f);
        } else {
            float f2 = this.mHeight / this.mWidth;
            Matrix.orthoM(this.mProj, 0, -1.0f, 1.0f, -f2, f2, -1.0f, 1.0f);
        }
    }

    private void setModelMatrix(float f, float f2, float f3, float f4, float f5, float f6, float f7, float f8, float f9, float f10) {
        Matrix.setIdentityM(this.mModel, 0);
        Matrix.translateM(this.mModel, 0, f, f2, f3);
        if (f4 != 0.0f) {
            Matrix.rotateM(this.mModel, 0, f4, f5, f6, f7);
        }
        Matrix.scaleM(this.mModel, 0, f8, f9, f10);
        Matrix.multiplyMM(this.mMvp, 0, this.mProj, 0, this.mModel, 0);
    }

    private void drawQuad(int i, float f, float f2, float f3, float f4, float f5, float f6) {
        drawQuadInternal(i, f, f2, f3, f4, f5, f6, true);
    }

    private void drawQuadNoTex(int i, float f, float f2, float f3, float f4, float f5, float f6) {
        drawQuadInternal(i, f, f2, f3, f4, f5, f6, false);
    }

    private void drawQuadInternal(int i, float f, float f2, float f3, float f4, float f5, float f6, boolean z) {
        float[] fArr = this.mQuadUvs;
        this.mPosBuffer = toFloatBuffer(new float[]{f, f2, f3, f4, f2, f3, f, f5, f6, f4, f5, f6});
        this.mTexBuffer = toFloatBuffer(fArr);
        GLES20.glUseProgram(this.mProgram);
        GLES20.glUniformMatrix4fv(this.mMvpLoc, 1, false, this.mMvp, 0);
        GLES20.glUniform1i(this.mSamplerLoc, 0);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glEnableVertexAttribArray(this.mPosLoc);
        GLES20.glEnableVertexAttribArray(this.mTexLoc);
        GLES20.glVertexAttribPointer(this.mPosLoc, 3, 5126, false, 0, (Buffer) this.mPosBuffer);
        GLES20.glVertexAttribPointer(this.mTexLoc, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPosLoc);
        GLES20.glDisableVertexAttribArray(this.mTexLoc);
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
