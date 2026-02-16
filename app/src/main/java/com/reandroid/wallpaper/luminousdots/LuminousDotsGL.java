package com.reandroid.wallpaper.luminousdots;

import android.content.res.Resources;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.util.Log;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.luminousdots.classes.GraphicCell;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphic;
import com.reandroid.wallpaper.luminousdots.utils.ESShader;
import com.reandroid.wallpaper.luminousdots.utils.PatternSetting;
import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;
import com.reandroid.wallpaper.musicvis.GLTextureUtils;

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

    // textures
    private int mGlowTex0;
    private int mGlowTex1;
    private int mGlowTex2;
    private int mObjTex0;
    private int mObjTex1;
    private int mObjTex2;

    private GraphicCell mGraphicCell;
    private PatternSetting mPatternSetting;
    private ConstGraphic mConst = new ConstGraphic();
    private boolean mInitialized = false;
    private static final String TAG = "LuminousDotsGL";

    public LuminousDotsGL(int width, int height) {
        super(width, height);
    }

    @Override
    protected void onCreate() {
        // 尝试使用原渲染器中的着色器声明（精简版）以兼容原有属性/uniform
        final String vs = "uniform int uIsGradiatObj;\nvarying  float vIsGradiatObj;\nuniform mat4 u_mvpMatrix;\nattribute vec3 a_position;\nattribute vec2 a_texCoord;\nattribute vec4 aColor;\nvarying vec2 v_texCoord;\nvarying float vAlpha;\nvarying vec4 vColor;\nvoid main() { v_texCoord = a_texCoord; gl_Position.xyz = a_position; gl_Position.w = 1.0; gl_Position = u_mvpMatrix * gl_Position; vColor = aColor; vIsGradiatObj = float(uIsGradiatObj); vAlpha = 1.0; }";
        final String fs = "precision mediump float; varying vec2 v_texCoord; varying float vAlpha; varying vec4 vColor; uniform float uAlpha; uniform vec4 uColor; uniform sampler2D s_texture; void main() { vec4 baseColor = texture2D(s_texture, v_texCoord); baseColor = baseColor * vColor; gl_FragColor = baseColor * vAlpha * uAlpha; }";
        mProgram = ESShader.loadProgram(vs, fs);
        if (mProgram == 0) {
            Log.w(TAG, "shader program failed to compile");
        }
        // store locations into SmallGLUT shared fields
        SmallGLUT.mProgramObject = mProgram;
        SmallGLUT.mMVPLoc = GLES20.glGetUniformLocation(mProgram, "u_mvpMatrix");
        SmallGLUT.mObjTexLoc = GLES20.glGetUniformLocation(mProgram, "s_texture");
        SmallGLUT.mColorLoc = GLES20.glGetUniformLocation(mProgram, "uColor");
        SmallGLUT.mAlphaLoc = GLES20.glGetUniformLocation(mProgram, "uAlpha");
        maPosition = GLES20.glGetAttribLocation(mProgram, "a_position");
        maTexCoord = GLES20.glGetAttribLocation(mProgram, "a_texCoord");
        // populate SmallGLUT shared handles (legacy code expects these static fields)
        SmallGLUT.maPositionHandle = maPosition;
        SmallGLUT.maTextureHandle = maTexCoord;
        SmallGLUT.maColorHandle = GLES20.glGetAttribLocation(mProgram, "aColor");
        SmallGLUT.maAlphaHandle = GLES20.glGetAttribLocation(mProgram, "aAlpha");

        float[] verts = new float[]{ -1f, -1f, 0f, 1f, -1f, 0f, -1f, 1f, 0f, 1f, 1f, 0f };
        float[] tex = new float[]{0f,1f, 1f,1f, 0f,0f, 1f,0f};

        mVertexBuffer = ByteBuffer.allocateDirect(verts.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        mVertexBuffer.put(verts).position(0);
        mTexCoordBuffer = ByteBuffer.allocateDirect(tex.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        mTexCoordBuffer.put(tex).position(0);

        // 纹理将在 resize/初始化阶段通过 GLTextureUtils 加载
        mPatternSetting = new PatternSetting(mConst);
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        float ratio = (float) width / (float) height;
        Matrix.orthoM(mProjection, 0, -ratio, ratio, -1, 1, -1, 1);
        // 更新 SmallGLUT 全局信息，供工具类使用
        SmallGLUT.mWidth = width;
        SmallGLUT.mHeight = height;
        System.arraycopy(mProjection, 0, SmallGLUT.mProjMatrix, 0, mProjection.length);

        // 初始化纹理与网格（延迟初始化，保证 resources 可用）
        if (!mInitialized) {
            try {
                mGlowTex0 = GLTextureUtils.loadTexture(mResources, R.drawable.glowdot);
            } catch (Exception e) { mGlowTex0 = 0; }
            try { mGlowTex1 = GLTextureUtils.loadTexture(mResources, R.drawable.glowbox); } catch (Exception e) { mGlowTex1 = 0; }
            try { mGlowTex2 = GLTextureUtils.loadTexture(mResources, R.drawable.glowround); } catch (Exception e) { mGlowTex2 = 0; }
            try { mObjTex0 = GLTextureUtils.loadTexture(mResources, R.drawable.dot0); } catch (Exception e) { mObjTex0 = 0; }
            try { mObjTex1 = GLTextureUtils.loadTexture(mResources, R.drawable.round0); } catch (Exception e) { mObjTex1 = 0; }
            try { mObjTex2 = GLTextureUtils.loadTexture(mResources, R.drawable.icon_box); } catch (Exception e) { mObjTex2 = 0; }

            // 构建 GraphicCell 网格，使用对角线 / 32 作为参考（近似原实现）
            int diag = (int) Math.hypot(width, height);
            int cellSize = Math.max(8, diag / 32);
            int cols = width / cellSize + 2;
            int rows = height / cellSize + 2;
            int pages = 3; // 保留若干页
            mGraphicCell = new GraphicCell(cols, rows, pages);
            mInitialized = true;
            Log.i(TAG, "Initialized LuminousDotsGL textures and GraphicCell: cols=" + cols + " rows=" + rows + " cellSize=" + cellSize);
        }
    }

    @Override
    public void drawFrame(long timeMs) {
        if (mProgram == 0) return;
        GLES20.glViewport(0, 0, mWidth, mHeight);
        GLES20.glClearColor(0f, 0f, 0f, 1f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        GLES20.glUseProgram(mProgram);

        // MVP
        Matrix.setIdentityM(mModel, 0);
        Matrix.multiplyMM(mMVP, 0, mProjection, 0, mModel, 0);
        GLES20.glUniformMatrix4fv(SmallGLUT.mMVPLoc, 1, false, mMVP, 0);
        // enable blending (legacy wallpaper uses additive/premultiplied blending)
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_ONE, GLES20.GL_ONE_MINUS_SRC_ALPHA);

        // bind texture unit 0
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mObjTex0 != 0 ? mObjTex0 : mObjTex1);
        GLES20.glUniform1i(SmallGLUT.mObjTexLoc, 0);

        // If GraphicCell exists, render its interleaved attribute buffers (legacy format: 12 floats per vertex)
        if (mGraphicCell != null) {
            final int attrCnt = 12;
            // iterate pages
            for (int page = 0; page < 3; page++) {
                FloatBuffer buf = mGraphicCell.getAttrBuffer(page);
                if (buf == null) continue;
                int totalFloats = buf.limit();
                int totalVertices = totalFloats / attrCnt; // number of vertices
                int objectCount = totalVertices / 4; // 4 verts per quad

                // draw each object (4 vertices) as TRIANGLE_STRIP
                for (int obj = 0; obj < objectCount; obj++) {
                    int startVertex = obj * 4;
                    int startFloat = startVertex * attrCnt;

                    // position (vec3) at offset 0
                    buf.position(startFloat + 0);
                    GLES20.glEnableVertexAttribArray(maPosition);
                    GLES20.glVertexAttribPointer(maPosition, 3, GLES20.GL_FLOAT, false, attrCnt * 4, buf);

                    // texcoord (vec2) at offset 3
                    if (maTexCoord >= 0) {
                        buf.position(startFloat + 3);
                        GLES20.glEnableVertexAttribArray(maTexCoord);
                        GLES20.glVertexAttribPointer(maTexCoord, 2, GLES20.GL_FLOAT, false, attrCnt * 4, buf);
                    }

                    // color (vec4) at offset 6
                    int colorHandle = SmallGLUT.maColorHandle;
                    if (colorHandle >= 0) {
                        buf.position(startFloat + 6);
                        GLES20.glEnableVertexAttribArray(colorHandle);
                        GLES20.glVertexAttribPointer(colorHandle, 4, GLES20.GL_FLOAT, false, attrCnt * 4, buf);
                    }

                    GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

                    // disable per-object attribute arrays
                    GLES20.glDisableVertexAttribArray(maPosition);
                    if (maTexCoord >= 0) GLES20.glDisableVertexAttribArray(maTexCoord);
                    if (colorHandle >= 0) GLES20.glDisableVertexAttribArray(colorHandle);
                }
            }
        } else {
            // fallback: draw full-screen quad
            GLES20.glEnableVertexAttribArray(maPosition);
            GLES20.glVertexAttribPointer(maPosition, 3, GLES20.GL_FLOAT, false, 0, mVertexBuffer);
            if (maTexCoord >= 0) {
                GLES20.glEnableVertexAttribArray(maTexCoord);
                GLES20.glVertexAttribPointer(maTexCoord, 2, GLES20.GL_FLOAT, false, 0, mTexCoordBuffer);
            }
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
            GLES20.glDisableVertexAttribArray(maPosition);
            if (maTexCoord >= 0) GLES20.glDisableVertexAttribArray(maTexCoord);
        }
    }

    @Override
    public void release() {
        if (mProgram != 0) {
            GLES20.glDeleteProgram(mProgram);
            mProgram = 0;
        }
        // delete textures
        int[] t = new int[1];
        if (mGlowTex0 != 0) { t[0] = mGlowTex0; GLES20.glDeleteTextures(1, t, 0); mGlowTex0 = 0; }
        if (mGlowTex1 != 0) { t[0] = mGlowTex1; GLES20.glDeleteTextures(1, t, 0); mGlowTex1 = 0; }
        if (mGlowTex2 != 0) { t[0] = mGlowTex2; GLES20.glDeleteTextures(1, t, 0); mGlowTex2 = 0; }
        if (mObjTex0 != 0) { t[0] = mObjTex0; GLES20.glDeleteTextures(1, t, 0); mObjTex0 = 0; }
        if (mObjTex1 != 0) { t[0] = mObjTex1; GLES20.glDeleteTextures(1, t, 0); mObjTex1 = 0; }
        if (mObjTex2 != 0) { t[0] = mObjTex2; GLES20.glDeleteTextures(1, t, 0); mObjTex2 = 0; }
    }
}
