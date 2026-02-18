package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import android.graphics.Bitmap;
import android.opengl.GLES20;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class Sea2 extends GLBaseView {
    private Bitmap mBackgroundImage;
    private float mBrightness;
    private int mBrightnessHandle;
    private ShortBuffer mIndices;
    private final short[] mIndicesData;
    private int mMVPMatrixHandle;
    private int mPositionHandle;
    private int mProgramHandle;
    private int mTexCoordHandle;
    private int mTextureHandle;
    private int mTextureId;
    private FloatBuffer mVertices;
    private float[] mVerticesData;

    public Sea2() {
        this.mVerticesData = new float[]{-10.0f, 10.0f, -10.0f, 0.0f, 0.0f, -10.0f, -10.0f, -10.0f, 0.0f, 1.0f, 10.0f, -10.0f, -10.0f, 1.0f, 1.0f, 10.0f, 10.0f, -10.0f, 1.0f, 0.0f};
        this.mIndicesData = new short[]{0, 1, 2, 0, 2, 3};
        this.mBrightness = 0.0f;
        this.mBackgroundImage = null;
    }

    public Sea2(Context context) {
        super(context);
        this.mVerticesData = new float[]{-10.0f, 10.0f, -10.0f, 0.0f, 0.0f, -10.0f, -10.0f, -10.0f, 0.0f, 1.0f, 10.0f, -10.0f, -10.0f, 1.0f, 1.0f, 10.0f, 10.0f, -10.0f, 1.0f, 0.0f};
        this.mIndicesData = new short[]{0, 1, 2, 0, 2, 3};
        this.mBrightness = 0.0f;
        this.mBackgroundImage = null;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initByteBuffer() {
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(this.mVerticesData.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mVertices = asFloatBuffer;
        asFloatBuffer.put(this.mVerticesData).position(0);
        ShortBuffer asShortBuffer = ByteBuffer.allocateDirect(this.mIndicesData.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        this.mIndices = asShortBuffer;
        asShortBuffer.put(this.mIndicesData).position(0);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initShader() {
        if (isInitShader()) {
            return;
        }
        int createdAndLinkedProgram = GLHelper.getCreatedAndLinkedProgram(GLHelper.getCompiledShader(35633, "uniform mat4 u_MVPMatrix;\t\t\t\t\t\t\t\nattribute vec4 a_position;\t\t\t\t\t\t\t\nattribute vec2 a_texCoord;\t\t\t\t\t\t\t\nvarying vec2 v_texCoord;\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\n\tgl_Position = u_MVPMatrix * a_position;\t\t\t\n\tv_texCoord = a_texCoord;\t\t\t\t\t\t\n}"), GLHelper.getCompiledShader(35632, "precision mediump float;\t\t\t\t\t\t\t\nvarying vec2 v_texCoord;\t\t\t\t\t\t\t\nuniform float u_brightness;\t\t\t\t\t\t\nuniform sampler2D s_texture;\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\n\tfloat val = u_brightness;\t\t\t\t\t\t\n \tvec4 color = vec4(val, val, val, 0.0);\t\t\t\n\tgl_FragColor = texture2D(s_texture, v_texCoord) + color; \n}\t\t\t\t\t\t\t\t\t\t\t\t\t\n"));
        this.mProgramHandle = createdAndLinkedProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createdAndLinkedProgram, "a_position");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_texCoord");
        this.mTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "s_texture");
        this.mMVPMatrixHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_MVPMatrix");
        this.mBrightnessHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_brightness");
        changeTextureToBackground();
        super.initShader();
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void setForDrawing() {
        GLES20.glUseProgram(this.mProgramHandle);
        this.mVertices.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 20, (Buffer) this.mVertices);
        this.mVertices.position(3);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 20, (Buffer) this.mVertices);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTextureId);
        GLES20.glEnable(3553);
        GLES20.glUniform1i(this.mTextureHandle, 0);
        GLES20.glUniform1f(this.mBrightnessHandle, this.mBrightness);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void draw() {
        GLES20.glDrawElements(4, 6, 5123, this.mIndices);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void update(float[] fArr) {
        GLES20.glUniformMatrix4fv(this.mMVPMatrixHandle, 1, false, fArr, 0);
    }

    public void changeTextureToBackground() {
        Bitmap bitmap = this.mBackgroundImage;
        if (bitmap != null) {
            this.mTextureId = GLHelper.getTextureByBitmap(bitmap);
        } else {
            int i = this.mTextureId;
            if (i > 0) {
                GLHelper.deleteTextures(i);
                this.mTextureId = 0;
            }
        }
        System.gc();
    }

    public void setBackgroundImage(Bitmap bitmap) {
        this.mBackgroundImage = bitmap;
    }

    public void removeBackgroundImage() {
        Bitmap bitmap = this.mBackgroundImage;
        if (bitmap != null) {
            bitmap.recycle();
            System.gc();
        }
        this.mBackgroundImage = null;
    }

    public boolean hasBackgroundImage() {
        return this.mBackgroundImage != null;
    }

    public void changeDisplay(int i, int i2) {
        float f;
        float f2;
        float f3 = i / i2;
        float f4 = 10.6f;
        if (i > i2) {
            f4 = 10.6f * f3;
            f = 9.5f * f3;
            f2 = 10.2f * f3;
        } else {
            f = 9.8f;
            f2 = 10.6f;
        }
        float[] fArr = this.mVerticesData;
        float f5 = -f4;
        fArr[0] = f5;
        fArr[5] = f5;
        fArr[10] = f4;
        fArr[15] = f4;
        fArr[1] = f;
        float f6 = -f2;
        fArr[6] = f6;
        fArr[11] = f6;
        fArr[16] = f;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
        GLHelper.deleteTextures(this.mTextureId);
        if (this.mBackgroundImage != null) {
            this.mBackgroundImage = null;
        }
        super.remove();
    }
}
