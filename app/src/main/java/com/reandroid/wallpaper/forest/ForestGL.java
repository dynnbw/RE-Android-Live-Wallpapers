package com.reandroid.wallpaper.forest;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.view.MotionEvent;

import com.reandroid.gles.GLESScene;
import com.reandroid.utils.AssetLoader;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * Forest 壁纸 GLES2 渲染核心。
 * 100% 还原原 GLES1.1 视觉效果。
 */
public class ForestGL extends GLESScene {

    // ---- Scene ----
    private final Context mContext;
    private final ForestScene mScene;

    // ---- GL resources ----
    private int mProgram;
    private int mAPosition, mATexCoord;
    private int mUMVPMatrix, mUAlpha;
    private int mUTexture;

    private final float[] mProjectionMatrix = new float[16];
    private final float[] mModelMatrix = new float[16];
    private final float[] mMVPMatrix = new float[16];

    private int[] mTexIndex;
    private FloatBuffer mVertexBG, mVertexOverlay;
    private FloatBuffer mVertexStem, mVertexParticle;
    private FloatBuffer mTexCoordDefault;

    private boolean mGlReady;
    private long mLastFrameMs;

    /**
     * 一个世界单位在竖直方向比水平方向多占的像素倍数。
     *
     * 240x320 的世界按整块屏幕拉伸：竖直 2400/320 = 7.5 px/单位，水平 1080/240 =
     * 4.5 px/单位。藤蔓和粒子按世界尺寸是正方形/正常比例，但上屏后被拉成竖椭圆；
     * 绘制时把宽度乘上这个倍数即可抵消。
     */
    private float mSpriteAspect = 1f;

    private static final float[] VERTEX_BG = {
        0,
        0,
        0,
        ForestScene.SCREEN_H,
        0,
        0,
        0,
        ForestScene.SCREEN_H,
        0,
        ForestScene.SCREEN_H,
        ForestScene.SCREEN_H,
        0
    };
    private static final float[] VERTEX_OVERLAY = {
        0,
        0,
        0,
        ForestScene.SCREEN_H,
        0,
        0,
        0,
        ForestScene.SCREEN_H,
        0,
        ForestScene.SCREEN_H,
        ForestScene.SCREEN_H,
        0
    };
    private static final float[] VERTEX_PARTICLE = {0, 0, 0, 20, 0, 0, 0, 20, 0, 20, 20, 0};
    private static final float[] VERTEX_STEM = {0, 0, 0, 36, 0, 0, 0, 320, 0, 36, 320, 0};
    private static final float[] TEX_COORD_DEFAULT = {0, 1, 1, 1, 0, 0, 1, 0};

    public ForestGL(int width, int height, Context context) {
        super(width, height);
        mContext = context.getApplicationContext();
        mScene = new ForestScene();
    }

    @Override
    protected void onCreate() {
        mScene.setPreview(isPreview());
    }

    @Override
    public void release() {
        if (mTexIndex != null) {
            GLES30.glDeleteTextures(mTexIndex.length, mTexIndex, 0);
            mTexIndex = null;
        }
        if (mProgram != 0) {
            GLES30.glDeleteProgram(mProgram);
            mProgram = 0;
        }
        mGlReady = false;
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (mGlReady) {
            setupProjection(width, height);
        }
    }

    @Override
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        mScene.setOffset(xOffset, isPreview());
    }

    /** 插件设置注入（引擎按方法名反射调用）。 */
    public void setPluginPrefs(SharedPreferences prefs) {
        mScene.applyPrefs(prefs);
    }

    @Override
    public void onTouchEvent(MotionEvent event) {
        if (event == null) return;
        int action;
        switch (event.getActionMasked()) {
            case MotionEvent.ACTION_DOWN:
                action = ForestScene.ACTION_DOWN;
                break;
            case MotionEvent.ACTION_UP:
                action = ForestScene.ACTION_UP;
                break;
            case MotionEvent.ACTION_MOVE:
                action = ForestScene.ACTION_MOVE;
                break;
            default:
                return;
        }
        // Scale touch coords from screen space to 240x320 reference
        float sx = ForestScene.SCREEN_W / mWidth;
        float sy = ForestScene.SCREEN_H / mHeight;
        mScene.onTouchEvent(action, event.getX() * sx, event.getY() * sy);
    }

    @Override
    public void drawFrame(long timeMs) {
        if (!mGlReady) {
            initGL();
            return;
        }

        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT | GLES30.GL_DEPTH_BUFFER_BIT);

        mScene.update(timeMs);

        GLES30.glUseProgram(mProgram);

        // enable vertex/texcoord arrays
        GLES30.glEnableVertexAttribArray(mAPosition);
        GLES30.glEnableVertexAttribArray(mATexCoord);

        drawBackground();
        drawStems();
        drawParticles();

        GLES30.glDisableVertexAttribArray(mAPosition);
        GLES30.glDisableVertexAttribArray(mATexCoord);

        mLastFrameMs = timeMs;
    }

    // ---- GL init ----

    private void initGL() {
        String vs = "#version 300 es\n"
                + "in vec4 aPosition;\n"
                + "in vec2 aTexCoord;\n"
                + "out vec2 vTexCoord;\n"
                + "uniform mat4 uMVPMatrix;\n"
                + "void main() {\n"
                + "  gl_Position = uMVPMatrix * aPosition;\n"
                + "  vTexCoord = aTexCoord;\n"
                + "}";
        String fs = "#version 300 es\n"
                + "precision mediump float;\n"
                + "out vec4 fragColor;\n"
                + "in vec2 vTexCoord;\n"
                + "uniform sampler2D uTexture;\n"
                + "uniform float uAlpha;\n"
                + "void main() {\n"
                + "  vec4 c = texture(uTexture, vTexCoord);\n"
                + "  fragColor = vec4(c.rgb, c.a * uAlpha);\n"
                + "}";

        mProgram = createProgram(vs, fs);
        mAPosition = GLES30.glGetAttribLocation(mProgram, "aPosition");
        mATexCoord = GLES30.glGetAttribLocation(mProgram, "aTexCoord");
        mUMVPMatrix = GLES30.glGetUniformLocation(mProgram, "uMVPMatrix");
        mUAlpha = GLES30.glGetUniformLocation(mProgram, "uAlpha");
        mUTexture = GLES30.glGetUniformLocation(mProgram, "uTexture");

        GLES30.glClearColor(0, 0, 0, 1);

        setupProjection(mWidth, mHeight);
        initBuffers();
        loadTextures();
        mScene.init(mWidth, mHeight);

        mGlReady = true;
    }

    private void setupProjection(int width, int height) {
        GLES30.glViewport(0, 0, width, height);
        Matrix.orthoM(
                mProjectionMatrix, 0, 0, ForestScene.SCREEN_W, 0, ForestScene.SCREEN_H, -10, 1000);
        mSpriteAspect = width > 0
                ? (height * ForestScene.SCREEN_W) / ((float) width * ForestScene.SCREEN_H)
                : 1f;
    }

    private void initBuffers() {
        mVertexBG = makeBuffer(VERTEX_BG);
        mVertexOverlay = makeBuffer(VERTEX_OVERLAY);
        mVertexStem = makeBuffer(VERTEX_STEM);
        mVertexParticle = makeBuffer(VERTEX_PARTICLE);
        mTexCoordDefault = makeBuffer(TEX_COORD_DEFAULT);
    }

    private FloatBuffer makeBuffer(float[] data) {
        FloatBuffer fb = ByteBuffer.allocateDirect(data.length * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        fb.put(data).position(0);
        return fb;
    }

    // ---- texture loading ----

    private void loadTextures() {
        String[] assetNames = {
            "forest_bg_16_16",
            "forest_bg_overlay_256_512",
            "forest_bg2_16_16",
            "forest_particle_32_32",
            "forest_stem_a_64_512",
            "forest_stem_b_01_64_512",
            "forest_stem_c_64_512",
            "forest_stem_b_02_64_512"
        };

        mTexIndex = new int[assetNames.length];
        GLES30.glGenTextures(assetNames.length, mTexIndex, 0);
        for (int i = 0; i < assetNames.length; i++) {
            String assetPath = "forest/drawable/" + assetNames[i] + ".png";
            Bitmap bmp = AssetLoader.decodeBitmap(mContext, assetPath);
            GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, mTexIndex[i]);
            GLES30.glTexParameterf(
                    GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR);
            GLES30.glTexParameterf(
                    GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR);
            GLES30.glTexParameterf(
                    GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_CLAMP_TO_EDGE);
            GLES30.glTexParameterf(
                    GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_CLAMP_TO_EDGE);
            GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bmp, 0);
            bmp.recycle();
        }
    }

    // ---- draw calls ----

    private void drawBackground() {
        // 底图：日夜变换开启时固定用暖阳，再叠夜色；关闭时按设置二选一。
        boolean dayNight = mScene.mDayNightEnabled;
        // 横屏时整个场景下移 mLandscapeY，底图仍从下往上铺满到屏幕顶部，
        // 否则被下移让出来的顶部会是没画过的黑边。
        float shift = mScene.mLandscapeY;
        float stretch = (ForestScene.SCREEN_H - shift) / ForestScene.SCREEN_H;
        GLES30.glDisable(GLES30.GL_BLEND);
        bindTexture(mTexIndex[dayNight || !mScene.mNightBackground ? 0 : 2]);
        setAlpha(1.0f);
        Matrix.setIdentityM(mModelMatrix, 0);
        Matrix.translateM(mModelMatrix, 0, 0, shift, -100);
        if (stretch > 1.0f) Matrix.scaleM(mModelMatrix, 0, 1.0f, stretch, 1.0f);
        drawQuad(mVertexBG);

        float nightAlpha = dayNight ? 1.0f - mScene.mDayFactor : 0.0f;
        if (nightAlpha > 0.001f) {
            GLES30.glEnable(GLES30.GL_BLEND);
            GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
            bindTexture(mTexIndex[2]);
            setAlpha(nightAlpha);
            Matrix.setIdentityM(mModelMatrix, 0);
            Matrix.translateM(mModelMatrix, 0, 0, shift, -100);
            if (stretch > 1.0f) Matrix.scaleM(mModelMatrix, 0, 1.0f, stretch, 1.0f);
            drawQuad(mVertexBG);
        }

        // overlay layer (tex 1) with additive blend + pulsing alpha
        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE);
        bindTexture(mTexIndex[1]);
        setAlpha(mScene.mOverlayOutTime * mScene.mOverlayScale);
        Matrix.setIdentityM(mModelMatrix, 0);
        Matrix.translateM(mModelMatrix, 0, 30 + mScene.mXOffset, mScene.mLandscapeY, -100);
        drawQuad(mVertexOverlay);

        // restore blend
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
    }

    private void drawStems() {
        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
        bindVertex(mVertexStem);
        bindTexCoord(mTexCoordDefault);

        for (int i = 0; i < mScene.mVisibleStemCount; i++) {
            ForestScene.Stem s = mScene.mStems[i];
            bindTexture(mTexIndex[s.texIndex]);
            setAlpha(1.0f);

            Matrix.setIdentityM(mModelMatrix, 0);
            Matrix.translateM(mModelMatrix, 0, mScene.mXOffset + s.x, mScene.mLandscapeY, 0);
            Matrix.translateM(mModelMatrix, 0, ForestScene.STEM_WIDTH, ForestScene.STEM_HEIGHT, 0);
            Matrix.rotateM(mModelMatrix, 0, s.angle, 0, 0, 1);
            // 右边缘保持不动, 向左加宽, 抵消屏幕的横向压缩
            Matrix.translateM(
                    mModelMatrix,
                    0,
                    -ForestScene.STEM_WIDTH * mSpriteAspect,
                    -ForestScene.STEM_HEIGHT,
                    0);
            Matrix.scaleM(mModelMatrix, 0, mSpriteAspect, 1.0f, 1.0f);

            computeMVP();
            GLES30.glUniformMatrix4fv(mUMVPMatrix, 1, false, mMVPMatrix, 0);
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4);
        }
    }

    private void drawParticles() {
        // 粒子使用标准非预乘混合
        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
        bindTexture(mTexIndex[3]);
        bindVertex(mVertexParticle);
        bindTexCoord(mTexCoordDefault);

        for (int i = 0; i < ForestScene.MAX_PARTICLES; i++) {
            ForestScene.Particle p = mScene.mParticles[i];
            if (p.active != 1) continue;

            Matrix.setIdentityM(mModelMatrix, 0);
            Matrix.translateM(mModelMatrix, 0, p.x, p.y, 0);
            Matrix.translateM(mModelMatrix, 0, p.moveX, p.moveY, 0);
            Matrix.scaleM(mModelMatrix, 0, p.scaleWeight * mSpriteAspect, p.scaleWeight, 0);
            Matrix.translateM(
                    mModelMatrix, 0, -ForestScene.PARTICLE_GAP_X, -ForestScene.PARTICLE_GAP_Y, 1);

            setAlpha(p.outTime);
            computeMVP();
            GLES30.glUniformMatrix4fv(mUMVPMatrix, 1, false, mMVPMatrix, 0);
            GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4);
        }
    }

    // ---- helpers ----

    private void bindTexture(int tex) {
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex);
        GLES30.glUniform1i(mUTexture, 0);
    }

    private void bindVertex(FloatBuffer buf) {
        buf.position(0);
        GLES30.glVertexAttribPointer(mAPosition, 3, GLES30.GL_FLOAT, false, 0, buf);
    }

    private void bindTexCoord(FloatBuffer buf) {
        buf.position(0);
        GLES30.glVertexAttribPointer(mATexCoord, 2, GLES30.GL_FLOAT, false, 0, buf);
    }

    private void setAlpha(float a) {
        GLES30.glUniform1f(mUAlpha, a);
    }

    private void drawQuad(FloatBuffer verts) {
        verts.position(0);
        GLES30.glVertexAttribPointer(mAPosition, 3, GLES30.GL_FLOAT, false, 0, verts);
        bindTexCoord(mTexCoordDefault);
        computeMVP();
        GLES30.glUniformMatrix4fv(mUMVPMatrix, 1, false, mMVPMatrix, 0);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_STRIP, 0, 4);
    }

    private void computeMVP() {
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mModelMatrix, 0);
    }
}
