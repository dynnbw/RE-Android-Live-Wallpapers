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
class JellyfishWaterDrops2 extends GLBaseView {
    private float mAddAlpha;
    private int mAddAlphaHandle;
    private float[] mAddColorData;
    private int mAddColorHandle;
    private int mAgeHandle;
    private int mAlphaTextureHandle;
    private int mAlphaTextureId;
    private int mEmitterHandle;
    private Random mGenerater;
    private boolean mIsSlow;
    private int mLifeHandle;
    private int mMVPMatrixHandle;
    private int mMoveHandle;
    private int mNumberOfParticles;
    private float[] mParticleVertices;
    private int mPositionHandle;
    private int mProgramHandle;
    private float mScale;
    private int mScaleHandle;
    private int mSizeHandle;
    private int mSpeedHandle;
    private int mTextureHandle;
    private int mTextureID;
    private float mTimeCounter;
    private int mTimesHandle;
    private FloatBuffer mVertexBuffer;

    public JellyfishWaterDrops2() {
        this.mNumberOfParticles = 25;
        this.mTimeCounter = 0.0f;
        this.mParticleVertices = new float[325];
        this.mGenerater = new Random(System.currentTimeMillis());
        this.mAddAlpha = 0.0f;
        this.mAddColorData = new float[]{0.0f, 0.0f, 0.0f, 0.0f};
        this.mScale = 1.0f;
        this.mIsSlow = false;
    }

    public JellyfishWaterDrops2(Context context) {
        super(context);
        this.mNumberOfParticles = 25;
        this.mTimeCounter = 0.0f;
        this.mParticleVertices = new float[325];
        this.mGenerater = new Random(System.currentTimeMillis());
        this.mAddAlpha = 0.0f;
        this.mAddColorData = new float[]{0.0f, 0.0f, 0.0f, 0.0f};
        this.mScale = 1.0f;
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
        this.mProgramHandle = GLHelper.getCreatedAndLinkedProgram(GLHelper.getCompiledShader(35633, "precision mediump float;\t\t\t\t\t\t\t\t\t\nuniform mat4 u_MVPMatrix;\t\t\t\t\t\t\t\t\t\nattribute vec4 a_Position;\t\t\t\t\t\t\t\t\t\nattribute vec4 a_EmitterPosition;\t\t\t\t\t\t\t\nattribute vec4 a_move;\t\t\t\t\t\t\t\t\t\t\nuniform float a_time;\t\t\t\t\t\t\t\t\t\t\nattribute float a_Scale;\t\t\t\t\t\t\t\t\t\nattribute float a_life;\t\t\t\t\t\t\t\t\t\nattribute float a_age;\t\t\t\t\t\t\t\t\t\t\nattribute float a_size;\t\t\t\t\t\t\t\t\t\nattribute float a_angle;\t\t\t\t\t\t\t\t\t\nattribute float a_speed;\t\t\t\t\t\t\t\t\t\nattribute vec4 a_AddColor;\t\t\t\t\t\t\t\t\t\nvarying float alpha;\t\t\t\t\t\t\t\t\t\t\nvarying vec4 v_AddColor;\t\t\t\t\t\t\t\t\t\nfloat time;\t\t\t\t\t\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\t\t\n\t\tfloat td = a_life/a_age;\t\t\t\t\t\t\t\n\t\ttd /= 10.0;\t\t\t\t\t\t\t\t\t\t\t\n\t\tfloat df = a_time/td;\t\t\t\t\t\t\t\t\n\t\tint div = int(df);\t\t\t\t\t\t\t\t\t\n\t\tdf = float(div);\t\t\t\t\t\t\t\t\t\n\t\ttd *= df;\t\t\t\t\t\t\t\t\t\t\t\n\t\ttime = a_time - td;\t\t\t\t\t\t\t\t\t\n\tfloat tempAlpha = (time * 20.0 * a_age);\t\t\t\t\n\tif(tempAlpha >= a_life){\t\t\t\t\t\t\t\t\n\t\talpha = a_life * 2.0 - tempAlpha;\t\t\t\t\t\n\t}else{\t\t\t\t\t\t\t\t\t\t\t\t\t\n\t\talpha = tempAlpha;\t\t\t\t\t\t\t\t\t\n\t}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n\tgl_Position = a_Position;\t\t\t\t\t\t\t\t\n\tvec4 move = a_move;\t\t\t\t\t\t\t\t\t\t\n\tmove.x *= a_Scale;\t\t\t\t\t\t\t\t\t\t\n\tmove.y *= a_Scale;\t\t\t\t\t\t\t\t\t\t\n\tgl_Position += (time * move * 0.3 * 0.3);\t\t\t\t\n\tgl_Position = u_MVPMatrix * gl_Position;\t\t\t\t\n\tgl_PointSize = (a_size - gl_Position.z) * a_Scale;\t\t\n \tif(gl_PointSize < 0.0)gl_PointSize = 0.0;\t\t\t\t\n\tvec4 ePosition = u_MVPMatrix * a_EmitterPosition;\t\t\n\tfloat speed = time * 0.5 * 0.4;\t\t\t\t\t\t\t\n\tgl_Position.x += (ePosition.x - gl_Position.x) * speed; \n\tgl_Position.y += (ePosition.y - gl_Position.y) * speed; \n\tv_AddColor = a_AddColor;\t\t\t\t\t\t\t\t\n}"), GLHelper.getCompiledShader(35632, "precision mediump float;\t\t\t\t\t\t\t\t\t\nuniform sampler2D u_texture;\t\t\t\t\t\t\t\t\nuniform sampler2D s_AlphaTexture;\t\t\t\t\t\t\t\nuniform float u_AddAlpha;\t\t\t\t\t\t\t\t\t\nvarying float alpha;\t\t\t\t\t\t\t\t\t\t\nvarying vec4 v_AddColor;\t\t\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\t\t\n\tvec4 tex = texture2D(u_texture, gl_PointCoord);\t\t\t\n\tvec4 alphaTexture;\t\t\t\t\t\t\t\t\t\t\n\talphaTexture = texture2D(s_AlphaTexture, gl_PointCoord);\n\tgl_FragColor = tex + v_AddColor;\t\t\t\t\t\t\n\tgl_FragColor.w = (alphaTexture.r * alpha + u_AddAlpha) * 0.25;\t\t\t\n}"));
        this.mTextureID = GLHelper.getTexture(getContext(), R.drawable.particle_mip_0);
        this.mAlphaTextureId = GLHelper.getTexture(getContext(), R.drawable.particle_mip_0_alpha);
        this.mMVPMatrixHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_MVPMatrix");
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_Position");
        this.mTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_texture");
        this.mAlphaTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "s_AlphaTexture");
        this.mMoveHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_move");
        this.mTimesHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "a_time");
        this.mLifeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_life");
        this.mAgeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_age");
        this.mSizeHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_size");
        this.mSpeedHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_speed");
        this.mEmitterHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_EmitterPosition");
        this.mAddAlphaHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_AddAlpha");
        this.mAddColorHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_AddColor");
        this.mScaleHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_Scale");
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
        int i = this.mAddColorHandle;
        float[] fArr = this.mAddColorData;
        GLES20.glVertexAttrib4f(i, fArr[0], fArr[1], fArr[2], fArr[3]);
        GLES20.glDisableVertexAttribArray(this.mAddColorHandle);
        GLES20.glVertexAttrib1f(this.mScaleHandle, this.mScale);
        GLES20.glDisableVertexAttribArray(this.mScaleHandle);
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
        GLES20.glUniform1f(this.mAddAlphaHandle, this.mAddAlpha);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void draw() {
        GLES20.glDrawArrays(0, 0, this.mNumberOfParticles);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void update(float[] fArr) {
        GLES20.glUniformMatrix4fv(this.mMVPMatrixHandle, 1, false, fArr, 0);
    }

    private void setParticleData(float f, float f2, float f3) {
        float f4 = 0.1f / this.mNumberOfParticles;
        float f5 = 2.5f;
        for (int i = 0; i < this.mNumberOfParticles; i++) {
            f5 += f4;
            int nextFloat = (int) (this.mGenerater.nextFloat() * 360.0f);
            float[] fArr = this.mParticleVertices;
            int i2 = i * 13;
            fArr[i2 + 0] = f;
            fArr[i2 + 1] = f2;
            fArr[i2 + 2] = f3;
            double d = nextFloat;
            double cos = Math.cos(Math.toRadians(d));
            double d2 = f5;
            Double.isNaN(d2);
            Double.isNaN(d2);
            fArr[i2 + 3] = (float) (cos * d2);
            double sin = Math.sin(Math.toRadians(d));
            Double.isNaN(d2);
            float[] fArr2 = this.mParticleVertices;
            Double.isNaN(d2);
            fArr2[i2 + 4] = (float) (sin * d2);
            fArr2[i2 + 5] = this.mGenerater.nextFloat() - 0.5f;
            this.mParticleVertices[i2 + 6] = MathHelper.getRandomFloat(0.8f, 1.0f);
            this.mParticleVertices[i2 + 7] = MathHelper.getRandomFloat(0.01f, 0.06f);
            this.mParticleVertices[i2 + 8] = MathHelper.getRandomFloat(20.0f, 47.5f);
            this.mParticleVertices[i2 + 9] = MathHelper.getRandomFloat(20.0f, 40.0f);
            float[] fArr3 = this.mParticleVertices;
            fArr3[i2 + 10] = 0.2f;
            fArr3[i2 + 11] = -0.2f;
            fArr3[i2 + 12] = this.mGenerater.nextFloat() - 0.5f;
        }
        this.mVertexBuffer.put(this.mParticleVertices).position(0);
    }

    private void updateTimeCounter() {
        if (this.mIsSlow) {
            double d = this.mTimeCounter;
            Double.isNaN(d);
            Double.isNaN(d);
            this.mTimeCounter = (float) (d + 0.002d);
            return;
        }
        double d2 = this.mTimeCounter;
        Double.isNaN(d2);
        Double.isNaN(d2);
        this.mTimeCounter = (float) (d2 + 0.004d);
    }

    public void initTimeCounter() {
        this.mTimeCounter = 0.0f;
    }

    public void setAddAlpha(float f) {
        this.mAddAlpha = f;
    }

    public void setScale(float f) {
        this.mScale = f;
    }

    public void setNumberOfParticles(int i) {
        this.mNumberOfParticles = i;
        this.mParticleVertices = null;
        this.mParticleVertices = new float[i * 13];
        this.mVertexBuffer = null;
        initByteBuffer();
    }

    public void setIsSlow(boolean z) {
        this.mIsSlow = z;
    }

    public boolean isSlow() {
        return this.mIsSlow;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
        GLHelper.deleteTextures(this.mTextureID);
        GLHelper.deleteTextures(this.mAlphaTextureId);
        super.remove();
    }
}
