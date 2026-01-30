package com.android.wallpaper.fall;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;

import com.android.wallpaper.base.GLRenderScene;
import com.android.wallpaper.util.GLUtil;
import com.android.wallpaper.util.TextureUtil;
import com.android.wallpaper.R;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 * 修复点：
 * 1. 修正R类导入路径，解决"程序包R不存在"
 * 2. 补全所有成员变量定义，解决"找不到符号"
 * 3. 修正构造方法参数，适配GLRenderScene基类
 */
public class FallRenderer extends GLRenderScene {
    private static final String TAG = "FallRenderer";
    private static final int PARTICLE_COUNT = 100;

    // 补全所有缺失的符号定义
    private int mProgram;
    private int mTextureId;
    private FloatBuffer mVertexBuffer;
    private ShortBuffer mIndexBuffer;
    private int mIndexCount;
    private float[] mMVPMatrix = new float[16];
    private float[] mProjectionMatrix = new float[16];
    private float[] mViewMatrix = new float[16];
    private float[] mParticlePositions = new float[PARTICLE_COUNT * 3];

    // 修复：构造方法仅传Context，适配GLRenderScene基类
    public FallRenderer(Context context) {
        super(context);
        initParticles();
        initBuffers();
    }

    private void initParticles() {
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            mParticlePositions[i * 3] = MathUtils.random(-mWidth, mWidth);
            mParticlePositions[i * 3 + 1] = MathUtils.random(-mHeight, mHeight);
            mParticlePositions[i * 3 + 2] = 0.0f;
        }
    }

    private void initBuffers() {
        float[] vertices = new float[PARTICLE_COUNT * 3];
        System.arraycopy(mParticlePositions, 0, vertices, 0, vertices.length);

        short[] indices = new short[PARTICLE_COUNT];
        for (short i = 0; i < PARTICLE_COUNT; i++) {
            indices[i] = i;
        }
        mIndexCount = indices.length;

        mVertexBuffer = GLUtil.createFloatBuffer(vertices);
        mIndexBuffer = GLUtil.createShortBuffer(indices);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, javax.microedition.khronos.egl.EGLConfig config) {
        // 修复：使用正确的R类资源引用
        mProgram = FallShader.createProgram(mResources, R.raw.fall_vertex, R.raw.fall_fragment);
        mTextureId = TextureUtil.loadTexture(mResources, R.drawable.fall_particle);

        Matrix.setLookAtM(mViewMatrix, 0, 0, 0, 3, 0, 0, 0, 0, 1, 0);
        Matrix.orthoM(mProjectionMatrix, 0, 0, mWidth, mHeight, 0, 1.0f, 7.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);

        GLES20.glClearColor(0.1f, 0.1f, 0.1f, 1.0f);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);

        GLUtil.checkGLError(TAG + "_onSurfaceCreated");
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        mWidth = width;
        mHeight = height;
        GLES20.glViewport(0, 0, width, height);

        Matrix.orthoM(mProjectionMatrix, 0, 0, width, height, 0, 1.0f, 7.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        if (mProgram == 0 || !TextureUtil.isTextureValid(mTextureId)) {
            return;
        }

        GLES20.glUseProgram(mProgram);

        int mvpLoc = GLES20.glGetUniformLocation(mProgram, "u_MVPMatrix");
        GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mMVPMatrix, 0);

        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTextureId);
        int texLoc = GLES20.glGetUniformLocation(mProgram, "u_Texture");
        GLES20.glUniform1i(texLoc, 0);

        int posLoc = GLES20.glGetAttribLocation(mProgram, "a_Position");
        GLES20.glEnableVertexAttribArray(posLoc);
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, mVertexBuffer);

        GLES20.glDrawElements(GLES20.GL_POINTS, mIndexCount, GLES20.GL_UNSIGNED_SHORT, mIndexBuffer);

        GLES20.glDisableVertexAttribArray(posLoc);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, 0);

        GLUtil.checkGLError(TAG + "_onDrawFrame");
    }

    @Override
    public void release() {
        if (mProgram != 0) {
            GLES20.glDeleteProgram(mProgram);
        }
        TextureUtil.releaseTexture(mTextureId);

        mVertexBuffer = null;
        mIndexBuffer = null;
    }

    @Override
    protected int createProgram(int vertexResId, int fragmentResId) {
        return FallShader.createProgram(mResources, vertexResId, fragmentResId);
    }
}