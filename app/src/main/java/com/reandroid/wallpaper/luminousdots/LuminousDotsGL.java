package com.reandroid.wallpaper.luminousdots;

import android.content.res.Resources;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.SystemClock;

import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * 简化的 LuminousDots 场景骨架。
 * 后续会把原始渲染逻辑逐步迁移到此类以实现 100% 视觉还原。
 */
public class LuminousDotsGL extends GLESScene {
    private int mProgram;
    private int maPosition;
    private int maTexCoord;
    private int muMVP;

    private FloatBuffer mVertexBuffer;
    private FloatBuffer mTexCoordBuffer;

    private final float[] mProjection = new float[16];
    private final float[] mModel = new float[16];
    private final float[] mMVP = new float[16];

    public LuminousDotsGL(int width, int height) {
        super(width, height);
    }

    @Override
    protected void onCreate() {
        // 创建简单着色器程序
        final String vs = "attribute vec4 aPosition;\nattribute vec2 aTex;\nuniform mat4 uMVP;\nvoid main(){ gl_Position = uMVP * aPosition; }";
        final String fs = "precision mediump float;\nvoid main(){ gl_FragColor = vec4(1.0,0.8,0.2,1.0); }";
        mProgram = ShaderUtils.createProgram(vs, fs);
        maPosition = GLES20.glGetAttribLocation(mProgram, "aPosition");
        maTexCoord = GLES20.glGetAttribLocation(mProgram, "aTex");
        muMVP = GLES20.glGetUniformLocation(mProgram, "uMVP");

        float[] verts = new float[]{
                -1f, -1f, 0f,
                1f, -1f, 0f,
                -1f, 1f, 0f,
                1f, 1f, 0f
        };
        float[] tex = new float[]{0f,1f, 1f,1f, 0f,0f, 1f,0f};

        mVertexBuffer = ByteBuffer.allocateDirect(verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        mVertexBuffer.put(verts).position(0);
        mTexCoordBuffer = ByteBuffer.allocateDirect(tex.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        mTexCoordBuffer.put(tex).position(0);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        float ratio = (float) width / (float) height;
        Matrix.orthoM(mProjection, 0, -ratio, ratio, -1, 1, -1, 1);
    }

    @Override
    public void drawFrame(long timeMs) {
        if (mProgram == 0) return;
        GLES20.glViewport(0, 0, mWidth, mHeight);
        GLES20.glClearColor(0f, 0f, 0f, 1f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        GLES20.glUseProgram(mProgram);

        Matrix.setIdentityM(mModel, 0);
        float t = (SystemClock.uptimeMillis() % 2000L) / 2000.0f;
        Matrix.rotateM(mModel, 0, t * 360f, 0f, 0f, 1f);
        Matrix.multiplyMM(mMVP, 0, mProjection, 0, mModel, 0);
        GLES20.glUniformMatrix4fv(muMVP, 1, false, mMVP, 0);

        GLES20.glEnableVertexAttribArray(maPosition);
        GLES20.glVertexAttribPointer(maPosition, 3, GLES20.GL_FLOAT, false, 0, mVertexBuffer);

        // draw two triangles as triangle strip
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

        GLES20.glDisableVertexAttribArray(maPosition);
    }

    @Override
    public void release() {
        if (mProgram != 0) {
            GLES20.glDeleteProgram(mProgram);
            mProgram = 0;
        }
    }
}
