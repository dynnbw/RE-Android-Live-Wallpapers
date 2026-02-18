package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import android.opengl.GLES20;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class Sunshine extends GLBaseView {
    private float mAddAlpha;
    private int mAddAlphaHandle;
    private ShortBuffer mIndices;
    private final short[] mIndicesData;
    private float mLight;
    private int mLightHandle;
    private int mMVPMatrixHandle;
    private int mPositionHandle;
    private int mProgramHandle;
    private int mTexCoordHandle;
    private int mTextureHandle;
    private int mTextureId;
    private FloatBuffer mVertices;
    private float[] mVerticesData;

    public Sunshine() {
        this(GLESWallpaper.getAppContext());
    }

    public Sunshine(Context context) {
        super(context);
        this.mVerticesData = new float[]{-10.5f, 16.0f, -10.0f, 0.0f, 0.0f, -10.5f, -16.0f, -10.0f, 0.0f, 1.0f, 10.5f, -16.0f, -10.0f, 1.0f, 1.0f, 10.5f, 16.0f, -10.0f, 1.0f, 0.0f};
        this.mIndicesData = new short[]{0, 1, 2, 0, 2, 3};
        this.mAddAlpha = -1.0f;
        this.mLight = -1.0f;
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
        int createdAndLinkedProgram = GLHelper.getCreatedAndLinkedProgram(GLHelper.getCompiledShader(35633, "uniform mat4 u_MVPMatrix;\t\t\t\t\t\t\t\nattribute vec4 a_position;\t\t\t\t\t\t\t\nattribute vec2 a_texCoord;\t\t\t\t\t\t\t\nvarying vec2 v_texCoord;\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\n\tgl_Position = u_MVPMatrix * a_position;\t\t\t\n\tv_texCoord = a_texCoord;\t\t\t\t\t\t\n}"), GLHelper.getCompiledShader(35632, "precision mediump float;\t\t\t\t\t\t\t\nuniform sampler2D s_texture;\t\t\t\t\t\t\nuniform float u_Light;\t\t\t\t\t\t\t\t\nuniform float u_AddAlpha;\t\t\t\t\t\t\t\nvarying vec2 v_texCoord;\t\t\t\t\t\t\t\nvoid main(){\t\t\t\t\t\t\t\t\t\t\n\tfloat val = u_Light;\t\t\t\t\t\t\t\n\tvec4 addColor = vec4(val, val, val, u_AddAlpha);\t\t\n\tgl_FragColor = texture2D(s_texture, v_texCoord) + addColor; \n}\t\t\t\t\t\t\t\t\t\t\t\t\t\n"));
        this.mProgramHandle = createdAndLinkedProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createdAndLinkedProgram, "a_position");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgramHandle, "a_texCoord");
        this.mTextureHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "s_texture");
        this.mMVPMatrixHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_MVPMatrix");
        this.mAddAlphaHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_AddAlpha");
        this.mLightHandle = GLES20.glGetUniformLocation(this.mProgramHandle, "u_Light");
        this.mTextureId = getTextureId();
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
        GLES20.glUniform1f(this.mAddAlphaHandle, this.mAddAlpha);
        GLES20.glUniform1f(this.mLightHandle, this.mLight);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void draw() {
        Log.d("DeepSea", "Sea.draw() executing - about to call glDrawElements");
        GLES20.glDrawElements(4, 6, 5123, this.mIndices);
        Log.d("DeepSea", "Sea.draw() completed");
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void update(float[] fArr) {
        GLES20.glUniformMatrix4fv(this.mMVPMatrixHandle, 1, false, fArr, 0);
    }

    protected int getTextureId() {
        return GLHelper.getTexture(getContext(), R.drawable.light_s512x512_opt);
    }

    public void setAddAlpha(float f) {
        this.mAddAlpha = f;
    }

    public void setLight(float f) {
        this.mLight = f;
    }

    public void changeDisplay(int i, int i2) {
        float f = (i / i2) * 10.0f;
        float f2 = f + (0.5f * f);
        float[] fArr = this.mVerticesData;
        float f3 = -f2;
        fArr[0] = f3;
        fArr[5] = f3;
        fArr[10] = f2;
        fArr[15] = f2;
        fArr[1] = 15.5f;
        fArr[6] = -15.5f;
        fArr[11] = -15.5f;
        fArr[16] = 15.5f;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
        GLHelper.deleteTextures(this.mTextureId);
        super.remove();
    }
}
