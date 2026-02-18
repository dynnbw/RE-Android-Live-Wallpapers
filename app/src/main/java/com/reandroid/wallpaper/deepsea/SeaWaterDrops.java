package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import android.opengl.GLES20;
import com.reandroid.wallpaper.R;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class SeaWaterDrops extends GLBaseView {
    private final int DISPLAY_HEIGHT;
    private final int DISPLAY_WIDTH;
    private int mAgeHandle;
    private int mAlphaTextureHandle;
    private int mAlphaTextureId;
    private float[] mBackupVertices;
    private int mEmitterHandle;
    private Random mGenerater;
    private boolean mIsSlow;
    private int mLifeHandle;
    private int mMVPMatrixHandle;
    private int mMoveHandle;
    private float[] mParticleVertices;
    private int mPositionHandle;
    private int mProgramHandle;
    private int mSizeHandle;
    private int mSpeedHandle;
    private int mTextureHandle;
    private int mTextureID;
    private float mTimeCounter;
    private int mTimesHandle;
    private FloatBuffer mVertexBuffer;

    public SeaWaterDrops() {
        this.DISPLAY_WIDTH = 720;
        this.DISPLAY_HEIGHT = 1184;
        this.mTimeCounter = 0.0f;
        this.mParticleVertices = new float[1170];
        this.mBackupVertices = new float[1170];
        this.mGenerater = new Random(System.currentTimeMillis());
        this.mIsSlow = false;
    }

    public SeaWaterDrops(Context context) {
        super(context);
        this.DISPLAY_WIDTH = 720;
        this.DISPLAY_HEIGHT = 1184;
        this.mTimeCounter = 0.0f;
        this.mParticleVertices = new float[1170];
        this.mBackupVertices = new float[1170];
        this.mGenerater = new Random(System.currentTimeMillis());
        this.mIsSlow = false;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initByteBuffer() {
        this.mVertexBuffer = ByteBuffer.allocateDirect(this.mParticleVertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        setParticleData(0.0f, 0.0f, 0.0f);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initShader() {
        if (isInitShader()) {
            return;
        }
        this.mProgramHandle = GLHelper.getCreatedAndLinkedProgram(GLHelper.getCompiledShader(35633, "precision mediump float;\t\t\t\t\t\t\t\t\t\nuniform mat4 u_MVPMatrix;\t\t\t\t\t\t\t\t\t\nattribute vec4 a_Position;\t\t\t\t\t\t\t\t\t\nattribute vec4 a_EmitterPosition;\t\t\t\t\t\t\t\nattribute vec4 a_move;\t\t\t\t\t\t\t\t\t\t\nuniform float a_time;\t\t\t\t\t\t\t\t\t\t\nattribute float a_life;\t\t\t\t\t\t\t\t\t\nattribute float a_age;\t\t\t\t\t\t\t\t\t\t\nattribute float a_size;\t\t\t\t\t\t\t\t\t\nattribute float a_angle;\t\t\t\t\t\t\t\t\t\nattribute float a_speed;\t\t\t\t\t\t\t\t\t\nvarying float alpha;\t\t\t\t\t\t\t\t\t\t\nfloat time;\t\t\t\t\t\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\t\t\n\talpha = a_life - (a_time * 10.0 * a_age);\t\t\t\t\n\ttime = a_time;\t\t\t\t\t\t\t\t\t\t\t\n\tif(alpha < 0.0){\t\t\t\t\t\t\t\t\t\t\n\t\tfloat td = a_life/a_age;\t\t\t\t\t\t\t\n\t\ttd /= 10.0;\t\t\t\t\t\t\t\t\t\t\t\n\t\tfloat df = a_time/td;\t\t\t\t\t\t\t\t\n\t\tint div = int(df);\t\t\t\t\t\t\t\t\t\n\t\tdf = float(div);\t\t\t\t\t\t\t\t\t\n\t\ttd *= df;\t\t\t\t\t\t\t\t\t\t\t\n\t\ttime = a_time - td;\t\t\t\t\t\t\t\t\t\n\t\talpha = a_life - (time * 10.0 * a_age);\t\t\t\t\n\t}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n\tgl_PointSize = a_size;\t\t\t\t\t\t\t\t\t\n \tif(gl_PointSize < 0.0)gl_PointSize = 0.0;\t\t\t\t\n\tgl_Position = a_Position;\t\t\t\t\t\t\t\t\n\tgl_Position += (time * a_move * 0.3);\t\t\t\t\t\n\tgl_Position = u_MVPMatrix * gl_Position;\t\t\t\t\n}"), GLHelper.getCompiledShader(35632, "precision mediump float;\t\t\t\t\t\t\t\t\t\nuniform sampler2D u_texture;\t\t\t\t\t\t\t\t\nuniform sampler2D s_AlphaTexture;\t\t\t\t\t\t\t\nvarying float alpha;\t\t\t\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\t\t\n\tvec4 tex = texture2D(u_texture, gl_PointCoord);\t\t\t\n\tvec4 alphaTexture;\t\t\t\t\t\t\t\t\t\t\n\talphaTexture = texture2D(s_AlphaTexture, gl_PointCoord);\n\tgl_FragColor = tex;\t\t\t\t\t\t\t\t\t\t\n\tgl_FragColor.w = alphaTexture.r * alpha * 0.5;\t\t\t\t\t\t\t\n}"));
        this.mTextureID = GLHelper.getTexture(getContext(), R.drawable.particle_mip_0);
        this.mAlphaTextureId = GLHelper.getTexture(getContext(), R.drawable.particle_mip_0_alpha);
        this.mAlphaTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "s_AlphaTexture");
        this.mMVPMatrixHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_MVPMatrix");
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_Position");
        this.mTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_texture");
        this.mMoveHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_move");
        this.mTimesHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "a_time");
        this.mLifeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_life");
        this.mAgeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_age");
        this.mSizeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_size");
        this.mSpeedHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_speed");
        this.mEmitterHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_EmitterPosition");
        super.initShader();
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void setForDrawing() {
        GLES20.glUseProgram(this.mProgramHandle);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTextureID);
        GLES20.glUniform1i(this.mTextureHandle, 0);
        GLES20.glActiveTexture(33985);
        GLES20.glBindTexture(3553, this.mAlphaTextureId);
        GLES20.glUniform1i(this.mAlphaTextureHandle, 1);
        GLES20.glEnable(3553);
        updateTimeCounter();
        this.mVertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        this.mVertexBuffer.position(3);
        GLES20.glVertexAttribPointer(this.mMoveHandle, 3, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mMoveHandle);
        this.mVertexBuffer.position(6);
        GLES20.glVertexAttribPointer(this.mLifeHandle, 1, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mLifeHandle);
        this.mVertexBuffer.position(7);
        GLES20.glVertexAttribPointer(this.mAgeHandle, 1, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mAgeHandle);
        this.mVertexBuffer.position(8);
        GLES20.glVertexAttribPointer(this.mSizeHandle, 1, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mSizeHandle);
        this.mVertexBuffer.position(9);
        GLES20.glVertexAttribPointer(this.mSpeedHandle, 1, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mSpeedHandle);
        this.mVertexBuffer.position(10);
        GLES20.glVertexAttribPointer(this.mEmitterHandle, 3, 5126, false, 52, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mEmitterHandle);
        GLES20.glUniform1f(this.mTimesHandle, this.mTimeCounter);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void draw() {
        GLES20.glDrawArrays(0, 0, 90);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void update(float[] fArr) {
        GLES20.glUniformMatrix4fv(this.mMVPMatrixHandle, 1, false, fArr, 0);
    }

    private void setParticleData(float f, float f2, float f3) {
        for (int i = 0; i < 90; i++) {
            float nextFloat = (this.mGenerater.nextFloat() - 0.5f) * 3.0f;
            float nextFloat2 = (this.mGenerater.nextFloat() - 0.5f) * 5.0f;
            if (nextFloat < 1.0f && nextFloat > -1.0f && nextFloat2 < 1.5f && nextFloat2 > -1.5f) {
                if (nextFloat <= 0.0f && nextFloat >= -1.0f) {
                    nextFloat -= 1.0f;
                } else if (nextFloat <= 1.0f && nextFloat >= 0.0f) {
                    nextFloat += 1.0f;
                }
            }
            float[] fArr = this.mBackupVertices;
            float[] fArr2 = this.mParticleVertices;
            int i2 = i * 13;
            int i3 = i2 + 0;
            fArr2[i3] = nextFloat;
            fArr[i3] = nextFloat;
            int i4 = i2 + 1;
            fArr2[i4] = nextFloat2;
            fArr[i4] = nextFloat2;
            float nextFloat3 = this.mGenerater.nextFloat() - 0.5f;
            int i5 = i2 + 2;
            fArr2[i5] = nextFloat3;
            fArr[i5] = nextFloat3;
            float[] fArr3 = this.mBackupVertices;
            float[] fArr4 = this.mParticleVertices;
            float nextFloat4 = (this.mGenerater.nextFloat() - 0.5f) * 3.0f;
            int i6 = i2 + 3;
            fArr4[i6] = nextFloat4;
            fArr3[i6] = nextFloat4;
            float[] fArr5 = this.mBackupVertices;
            float[] fArr6 = this.mParticleVertices;
            float nextFloat5 = (this.mGenerater.nextFloat() - 0.5f) * 5.0f;
            int i7 = i2 + 4;
            fArr6[i7] = nextFloat5;
            fArr5[i7] = nextFloat5;
            float[] fArr7 = this.mBackupVertices;
            float[] fArr8 = this.mParticleVertices;
            float nextFloat6 = this.mGenerater.nextFloat() - 0.5f;
            int i8 = i2 + 5;
            fArr8[i8] = nextFloat6;
            fArr7[i8] = nextFloat6;
            float[] fArr9 = this.mBackupVertices;
            float[] fArr10 = this.mParticleVertices;
            float randomFloat = MathHelper.getRandomFloat(0.5f, 1.0f);
            int i9 = i2 + 6;
            fArr10[i9] = randomFloat;
            fArr9[i9] = randomFloat;
            float[] fArr11 = this.mBackupVertices;
            float[] fArr12 = this.mParticleVertices;
            float randomFloat2 = MathHelper.getRandomFloat(0.01f, 0.1f);
            int i10 = i2 + 7;
            fArr12[i10] = randomFloat2;
            fArr11[i10] = randomFloat2;
            float[] fArr13 = this.mBackupVertices;
            float[] fArr14 = this.mParticleVertices;
            float randomFloat3 = MathHelper.getRandomFloat(10.0f, 20.0f);
            int i11 = i2 + 8;
            fArr14[i11] = randomFloat3;
            fArr13[i11] = randomFloat3;
            float[] fArr15 = this.mBackupVertices;
            float[] fArr16 = this.mParticleVertices;
            float randomFloat4 = MathHelper.getRandomFloat(20.0f, 40.0f);
            int i12 = i2 + 9;
            fArr16[i12] = randomFloat4;
            fArr15[i12] = randomFloat4;
            float[] fArr17 = this.mBackupVertices;
            float[] fArr18 = this.mParticleVertices;
            float nextFloat7 = this.mGenerater.nextFloat();
            int i13 = i2 + 10;
            fArr18[i13] = nextFloat7;
            fArr17[i13] = nextFloat7;
            float[] fArr19 = this.mBackupVertices;
            float[] fArr20 = this.mParticleVertices;
            float nextFloat8 = this.mGenerater.nextFloat();
            int i14 = i2 + 11;
            fArr20[i14] = nextFloat8;
            fArr19[i14] = nextFloat8;
            float[] fArr21 = this.mBackupVertices;
            float[] fArr22 = this.mParticleVertices;
            float nextFloat9 = this.mGenerater.nextFloat() - 0.5f;
            int i15 = i2 + 12;
            fArr22[i15] = nextFloat9;
            fArr21[i15] = nextFloat9;
        }
        this.mVertexBuffer.put(this.mParticleVertices).position(0);
    }

    private void updateTimeCounter() {
        if (this.mIsSlow) {
            double d = this.mTimeCounter;
            Double.isNaN(d);
            this.mTimeCounter = (float) (d + 0.003d);
        } else {
            double d2 = this.mTimeCounter;
            Double.isNaN(d2);
            this.mTimeCounter = (float) (d2 + 0.01d);
        }
    }

    public void setIsSlow(boolean z) {
        this.mIsSlow = z;
    }

    public boolean isSlow() {
        return this.mIsSlow;
    }

    public void changeData(int i, int i2) {
        if (i > 720) {
            changeDataByWidth(i / 720.0f);
        } else {
            changeDataByWidth(1.0f);
        }
        if (i2 > 1184) {
            changeDataByHeight(i2 / 1184.0f);
        } else {
            changeDataByHeight(1.0f);
        }
    }

    private void changeDataByWidth(float f) {
        for (int i = 0; i < 90; i++) {
            if (f == 1.0f) {
                float[] fArr = this.mParticleVertices;
                int i2 = i * 13;
                int i3 = i2 + 0;
                float[] fArr2 = this.mBackupVertices;
                fArr[i3] = fArr2[i3];
                int i4 = i2 + 3;
                fArr[i4] = fArr2[i4];
            } else {
                float nextFloat = (this.mGenerater.nextFloat() - 0.5f) * f * 3.0f;
                float[] fArr3 = this.mParticleVertices;
                int i5 = i * 13;
                fArr3[i5 + 0] = nextFloat;
                fArr3[i5 + 3] = nextFloat;
            }
        }
    }

    private void changeDataByHeight(float f) {
        for (int i = 0; i < 90; i++) {
            if (f == 1.0f) {
                float[] fArr = this.mParticleVertices;
                int i2 = i * 13;
                int i3 = i2 + 1;
                float[] fArr2 = this.mBackupVertices;
                fArr[i3] = fArr2[i3];
                int i4 = i2 + 4;
                fArr[i4] = fArr2[i4];
            } else {
                float[] fArr3 = this.mParticleVertices;
                float[] fArr4 = this.mBackupVertices;
                int i5 = i * 13;
                int i6 = i5 + 1;
                float f2 = fArr4[i6] * f;
                fArr4[i6] = f2;
                fArr3[i6] = f2;
                int i7 = i5 + 4;
                float f3 = fArr4[i7] * f;
                fArr4[i7] = f3;
                fArr3[i7] = f3;
            }
        }
    }

    public void resetData() {
        this.mVertexBuffer.put(this.mParticleVertices).position(0);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
        GLHelper.deleteTextures(this.mTextureID);
        GLHelper.deleteTextures(this.mAlphaTextureId);
        super.remove();
    }
}
