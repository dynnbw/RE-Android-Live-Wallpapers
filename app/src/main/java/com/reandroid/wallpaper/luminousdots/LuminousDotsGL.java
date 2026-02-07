package com.reandroid.wallpaper.luminousdots;

import android.content.res.Resources;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLUtils;
import android.util.Log;

import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.luminousdots.classes.GraphicCell;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphic;
import com.reandroid.wallpaper.luminousdots.classes.Const;
import com.reandroid.wallpaper.luminousdots.classes.Model;
import com.reandroid.wallpaper.luminousdots.classes.Glow;
import com.reandroid.wallpaper.luminousdots.utils.ESShader;
import com.reandroid.wallpaper.luminousdots.utils.PatternSetting;
import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;
import com.reandroid.wallpaper.musicvis.GLTextureUtils;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.concurrent.ConcurrentHashMap;
import android.view.MotionEvent;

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
    private int halfLayoutSize = 0;
    // surface settings flag to match original renderer
    private boolean isSurfaceSettingOver = true;

    private GraphicCell mGraphicCell;
    private PatternSetting mPatternSetting;
    private ConstGraphic mConst = new ConstGraphic();
    private Model mMUpPattern;
    private Model mMDownPattern;
    private short[] mIndices;
    private ShortBuffer mIndicesBuffer;
    private ConcurrentHashMap<Integer, com.reandroid.wallpaper.luminousdots.classes.Glow> mGlowList = new ConcurrentHashMap<>();
    private boolean mInitialized = false;
    private float mScale = 1.6f;
    private static final String TAG = "LuminousDotsGL";
    private float mSpeed = 5.0f;
    private boolean mTouchFeedback = true;
    // debug frame counter for periodic logging
    private int debugFrameCount = 0;
    // 临时调试：在屏幕上直接绘制纯色 quad 以验证 shader/绘制管线
    private boolean DEBUG_DRAW_TEST_QUAD = true;

    // 设置项更新接口
    public void updateSettings(float speed, boolean touchFeedback) {
        // speed: 1..10 (SeekBar). Map to original formulas from LuminousDotsRenderer
        mSpeed = speed;
        mTouchFeedback = touchFeedback;
        try {
            float s = speed; // use user value directly
            // original mapping: Const.mSpeed = (((x*13)+60)/100.0f)
            Const.mSpeed = (((s * 13f) + 60f) / 100.0f);
            // original mapping: Const.mSpeedTimer = (10 - x) * 650
            Const.mSpeedTimer = (10f - s) * 650f;
            // layout timers scale factor
            float f3 = (((s * 4f) + 60f) / 100.0f);
            if (f3 <= 0.01f) f3 = 0.01f;
            mLayoutSpeedTimer = 5000.0f / f3;
            mLayoutMiddleTimer = 5500.0f / f3;
            mLayoutEndTimer = 11000.0f / f3;
        } catch (Exception ignored) {}
    }

    // 动画定时与过渡控制（移植自原渲染器的布局/透明度控制）
    private long alphaEventTimer = System.currentTimeMillis();
    private float mLayoutSpeedTimer = 5000.0f; // ms
    private float mLayoutMiddleTimer = 2000.0f; // ms
    private float mLayoutEndTimer = 8000.0f; // ms
    private long mNoViewedTimerGap = 0;
    private float uAlpha = 1.0f;
    // Random pattern management
    private java.util.concurrent.ConcurrentHashMap<Integer, com.reandroid.wallpaper.luminousdots.classes.RandomModel> mapRandomPattern = new java.util.concurrent.ConcurrentHashMap<>();
    private java.util.concurrent.ConcurrentHashMap<Integer, com.reandroid.wallpaper.luminousdots.utils.RandomPatternThread> patternThreadList = new java.util.concurrent.ConcurrentHashMap<>();
    private long createRandomPatternTimer = System.currentTimeMillis();
    private int mMaxRandomCnt = 0;
    private int mNextGlowId = 1000;

        // 旋转与相机控制（来自原 LuminousDotsRenderer）
        private final float[][] rotateType = new float[][]{
            {180.0f, 1.0f, 0.0f, 0.0f},
            {0.0f, 1.0f, 0.0f, 0.0f},
            {180.0f, 0.0f, 1.0f, 0.0f},
            {180.0f, 0.0f, 0.0f, 1.0f}
        };
        private final int[][] rotateArrIdx = new int[][]{
            {0,1},{2,1},{2,3},{1,3},{1,0},{3,0},{3,2},{0,2}
        };
        private int rotateLayerIdx = 4;
        private int rotateIdxLeftUp = 1;
        private int rotateIdxRightUp = 1;
        private int rotateIdxLeftDown = 1;
        private int rotateIdxRightDown = 1;
        private int rotateIdxGlow = 1;
        private final int[][] arrTimeRotateXY = new int[][]{{25,25},{50,0},{25,-25},{0,-50},{-25,-25},{-50,0},{-25,25},{0,50}};
        private int rotateTimerIdx = 0;
        private float speedTimeRotate = 0.15f;
        private boolean isStartRotate = true;
        private float cameraPx = 0.0f;
        private float cameraPy = 50.0f;

    // 更新过渡/透明度状态
    private void updateAction() {
        long SystemTimer = System.currentTimeMillis() - mNoViewedTimerGap;
        long delta = SystemTimer - alphaEventTimer;
        if (delta > (long) mLayoutMiddleTimer) {
            if (uAlpha <= 0.0f) {
                increaseRotateIdx(true);
                rotateLayerIdx++;
                if (rotateLayerIdx > 3) rotateLayerIdx = 0;
            }
            float v = ((float) (delta) - mLayoutMiddleTimer) / mLayoutSpeedTimer;
            if (v >= 1.0f) {
                uAlpha = 1.0f;
                if (delta > (long) mLayoutEndTimer) {
                    alphaEventTimer = SystemTimer;
                }
            } else {
                uAlpha = v;
            }
        } else if (delta > 0) {
            float v = (mLayoutSpeedTimer - ((float) delta)) / mLayoutSpeedTimer;
            if (v < 0.0f) v = 0.0f;
            uAlpha = v;
        }
        // camera smooth transition when not starting rotate
        if (!isStartRotate) {
            cameraPx += (arrTimeRotateXY[rotateTimerIdx][0] - cameraPx) * speedTimeRotate;
            cameraPy += (arrTimeRotateXY[rotateTimerIdx][1] - cameraPy) * speedTimeRotate;
        }
    }

    private void increaseRotateIdx(boolean forward) {
        if (forward) {
            rotateIdxLeftUp = checkRotateIdx(rotateIdxLeftUp + 1, true);
            rotateIdxRightUp = checkRotateIdx(rotateIdxRightUp + 1, true);
            rotateIdxLeftDown = checkRotateIdx(rotateIdxLeftDown + 1, true);
            rotateIdxRightDown = checkRotateIdx(rotateIdxRightDown + 1, true);
            rotateIdxGlow = checkRotateIdx(rotateIdxGlow + 1, true);
        } else {
            rotateIdxLeftUp = checkRotateIdx(rotateIdxLeftUp - 1, false);
            rotateIdxRightUp = checkRotateIdx(rotateIdxRightUp - 1, false);
            rotateIdxLeftDown = checkRotateIdx(rotateIdxLeftDown - 1, false);
            rotateIdxRightDown = checkRotateIdx(rotateIdxRightDown - 1, false);
            rotateIdxGlow = checkRotateIdx(rotateIdxGlow - 1, false);
        }
    }

    private int checkRotateIdx(int idx, boolean forward) {
        if (idx < 0) idx = rotateArrIdx.length - 1;
        if (idx >= rotateArrIdx.length) idx = 0;
        return idx;
    }

    // 创建随机图案（简化移植）
    private void createRandomPattern(int arrIdx) {
        try {
            com.reandroid.wallpaper.luminousdots.classes.RandomPatternAttr attr = new com.reandroid.wallpaper.luminousdots.classes.RandomPatternAttr(arrIdx, mapRandomPattern, mConst, 4, 16, 0, 0, 5, 5, mSpeed);
            com.reandroid.wallpaper.luminousdots.utils.RandomPatternThread t = new com.reandroid.wallpaper.luminousdots.utils.RandomPatternThread(attr);
            t.SystemTimer = System.currentTimeMillis();
            patternThreadList.put(arrIdx, t);
            t.start();
        } catch (Exception e) {
            Log.w(TAG, "createRandomPattern failed", e);
        }
    }

    private void deleteAllRandomPattern() {
        try {
            mapRandomPattern.clear();
        } catch (Exception ignored) {}
    }

    private void deleteAllPatternThread() {
        try {
            for (Integer k : patternThreadList.keySet()) {
                Thread t = patternThreadList.get(k);
                if (t != null && t.isAlive()) {
                    t.interrupt();
                }
            }
            patternThreadList.clear();
        } catch (Exception ignored) {}
    }

    private void updateRandomPattern() {
        synchronized (patternThreadList) {
            for (Integer num : patternThreadList.keySet()) {
                try {
                    com.reandroid.wallpaper.luminousdots.utils.RandomPatternThread randomPatternThread = patternThreadList.get(num);
                    if (randomPatternThread != null && !randomPatternThread.isRunning) {
                        randomPatternThread.interrupt();
                        patternThreadList.remove(num);
                    }
                    if (randomPatternThread != null) {
                        randomPatternThread.SystemTimer = System.currentTimeMillis();
                    }
                } catch (java.util.ConcurrentModificationException e) {
                    Log.e(TAG, "Update random pattern ", e);
                }
            }
        }
    }

    private void checkGLError(String op) {
        int error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            Log.e(TAG, op + ": glError " + error);
        }
    }

    @Override
    public void onTouchEvent(MotionEvent event) {
        if (!mTouchFeedback) return;
        if (event == null) return;
        int action = event.getAction();
        if (action == MotionEvent.ACTION_DOWN || action == MotionEvent.ACTION_MOVE) {
            createGlowAt(event.getX(), event.getY());
        }
    }

    // 创建触摸反馈 glow（将屏幕坐标转换为场景坐标）
    private void createGlowAt(float px, float py) {
        try {
            float worldX = px - (mWidth / 2.0f);
            float worldY = (mHeight / 2.0f) - py;
            com.reandroid.wallpaper.luminousdots.classes.Glow glow = new com.reandroid.wallpaper.luminousdots.classes.Glow(mConst, 1);
            float[] attr = new float[]{worldX, worldY, 0.0f, 1.0f, 0.032f, 0.032f, 0.032f, 1.0f, 0, 0, 0, 0};
            glow.mGraphicCell.oneDotSetting(0, 0, attr, 16, 16, false);
            glow.mGraphicCell.commitPattern(0, System.currentTimeMillis());
            long now = System.currentTimeMillis();
            glow.mGraphicCell.eventTimer = now;
            glow.setMotionThread(0, mSpeed, Const.mSpeedTimer);
            glow.startMotionThread(now);
            mGlowList.put(mNextGlowId++, glow);
        } catch (Exception e) {
            Log.w(TAG, "createGlowAt failed", e);
        }
    }

    public LuminousDotsGL(int width, int height) {
        super(width, height);
    }

    @Override
    protected void onCreate() {
        // 尝试使用原渲染器中的着色器声明（精简版）以兼容原有属性/uniform
        final String vs = "uniform int uIsGradiatObj;                         \t\t\t\nvarying  float vIsGradiatObj;                         \t\t\nuniform float u_BatteryAlpha;                               \nuniform float u_gradiantUpYStart;                         \nuniform float u_gradiantDownYStart;                     \nuniform float u_gradiantYUpGap;                     \t\t\nuniform float u_gradiantYDownGap;                     \t\nuniform mat4 u_mvpMatrix;                   \t\t\t\t\nattribute vec3 a_position;                        \t\t\t\t\nattribute vec2 a_texCoord;   \t\t\t\t\t\t\t\nvarying vec2 v_texCoord;     \t\t\t\t\t\t\t\nvarying float vAlpha; \t\t\t\t\t\t\t\t\nattribute vec4 aColor;\t\t\t\t\t\t\t\t\t\nvarying vec4 vColor;\t\t\t\t \t\t\t\t\nvoid main()                                          \t\t\t\t\n{                                                    \t\t\t\t\t\t\n \t\tv_texCoord = a_texCoord;  \t\t\t\t\t\t\t\n  \tgl_Position.xyz = a_position;                      \t\t\n  \tgl_Position.w = 1.0;                      \t\t\t\t\t\n \tgl_Position = u_mvpMatrix * gl_Position;  \t\t\t\n  \tvColor = aColor;\t\t\t\t\t\t\t\t\t\t\n  \tvIsGradiatObj = float(uIsGradiatObj);\t\t\t\t\t\t\n  \tvAlpha = 1.0;\t\t\t\t\t\t\t\t\t\n\tif( vIsGradiatObj <  1.0 )\t\t\t\t\t\t\t\n\t\tvColor.a = aColor.a * u_BatteryAlpha;\t\t\t\n  \t\tvAlpha = vColor.a;\t\t\t\t\t\t\t\n\t} \t\t\t\t\t\t\t\n  \t\tfloat gradiantAlpha = 1.0;                \t\t\t\t\n  \t\tif(gl_Position.y < u_gradiantDownYStart && gl_Position.y < 0.0){     \t\t\t\n  \t\t\tif(u_gradiantYDownGap > (u_gradiantDownYStart - gl_Position.y )){\t\t\n  \t\t\t\tgradiantAlpha = 1.0  - ( (u_gradiantDownYStart - gl_Position.y) / u_gradiantYDownGap);\t\n  \t\t\t}else{\t\t\t\t\t\t\t\n  \t\t\t\tgradiantAlpha = 0.0;\t\t\t\t\n  \t\t\t}\t\t\t\t\t\n  \t\t}\t\t\t\t\t\t\t\n \t\tif(gl_Position.y > u_gradiantUpYStart && gl_Position.y > 0.0){     \t\t\t\n  \t\t\tif(u_gradiantYUpGap > ( gl_Position.y - u_gradiantUpYStart )){\t\t\n  \t\t\t\tgradiantAlpha = 1.0  - ( (gl_Position.y - u_gradiantUpYStart) / u_gradiantYUpGap);\t\n  \t\t\t}else{\t\t\t\t\t\t\t\n  \t\t\t\tgradiantAlpha = 0.0;\t\t\t\t\n  \t\t\t}\t\t\t\t\t\n  \t\t}\t\t\t\t\t\t\n  vAlpha = vAlpha * gradiantAlpha;\t\t\t\n}";
        final String fs = "precision mediump float;                             \t\t\t\nvarying vec2 v_texCoord;                            \t\t\t\t\nvarying float vAlpha; \t\t\t\t\t\t\t\t\t\nvarying vec4 vColor; \t\t\t\t\t\t\t\t\t\nvarying float v_TexIdx;\t\t\t \t\t\t\t\t\nuniform float uAlpha;                         \t\t\t\t\t\t\nuniform vec4 uColor;                         \t\t\t\t\t\t\nuniform sampler2D s_texture;                         \t\t\t\nuniform sampler2D s_texture1;                         \t\t\t\nvarying float vIsGradiatObj;                         \t\t\t\t\nvoid main()                                          \t\t\t\t\n{                                                    \t\t\t\t\n  \tvec4 baseColor;\t\t\t\t\t\t\t\t\t\n\tbaseColor = texture2D( s_texture, v_texCoord );\t\t\n\tif(vIsGradiatObj >= 1.0)\t\t\t\t\t\t\t\n \t\tbaseColor = uColor;\t\t\t\t\t\t\t\n\telse \t\t\t\t\t\t\t\t\t\t\t\n\t\tbaseColor = baseColor*vColor;\t\t\t\t\t\n  \tgl_FragColor = baseColor*vAlpha*uAlpha;\t\t\t\t\n}";
        final String vs_fixed =
            "uniform int uIsGradiatObj;\n" +
            "uniform float u_BatteryAlpha;\n" +
            "uniform float u_gradiantUpYStart;\n" +
            "uniform float u_gradiantDownYStart;\n" +
            "uniform float u_gradiantYUpGap;\n" +
            "uniform float u_gradiantYDownGap;\n" +
            "uniform mat4 u_mvpMatrix;\n" +
            "attribute vec3 a_position;\n" +
            "attribute vec2 a_texCoord;\n" +
            "attribute vec4 aColor;\n" +
            "varying vec2 v_texCoord;\n" +
            "varying float vAlpha;\n" +
            "varying vec4 vColor;\n" +
            "varying float vIsGradiatObj;\n" +
            "void main() {\n" +
            "    v_texCoord = a_texCoord;\n" +
            "    vec4 pos = vec4(a_position, 1.0);\n" +
            "    gl_Position = u_mvpMatrix * pos;\n" +
            "    vColor = aColor;\n" +
            "    vIsGradiatObj = float(uIsGradiatObj);\n" +
            "    vAlpha = 1.0;\n" +
            "    if (vIsGradiatObj < 1.0) {\n" +
            "        vColor.a = aColor.a * u_BatteryAlpha;\n" +
            "        vAlpha = vColor.a;\n" +
            "    }\n" +
            "    float gradiantAlpha = 1.0;\n" +
            "    if (gl_Position.y < u_gradiantDownYStart && gl_Position.y < 0.0) {\n" +
            "        if (u_gradiantYDownGap > (u_gradiantDownYStart - gl_Position.y)) {\n" +
            "            gradiantAlpha = 1.0 - ((u_gradiantDownYStart - gl_Position.y) / u_gradiantYDownGap);\n" +
            "        } else {\n" +
            "            gradiantAlpha = 0.0;\n" +
            "        }\n" +
            "    }\n" +
            "    if (gl_Position.y > u_gradiantUpYStart && gl_Position.y > 0.0) {\n" +
            "        if (u_gradiantYUpGap > (gl_Position.y - u_gradiantUpYStart)) {\n" +
            "            gradiantAlpha = 1.0 - ((gl_Position.y - u_gradiantUpYStart) / u_gradiantYUpGap);\n" +
            "        } else {\n" +
            "            gradiantAlpha = 0.0;\n" +
            "        }\n" +
            "    }\n" +
            "    vAlpha = vAlpha * gradiantAlpha;\n" +
            "}\n";
        mProgram = ESShader.loadProgram(vs_fixed, fs);
        if (mProgram == 0) {
            Log.w(TAG, "shader program failed to compile");
        }
        // log program info and check link status
        try {
            int[] linkStatus = new int[1];
            GLES20.glGetProgramiv(mProgram, GLES20.GL_LINK_STATUS, linkStatus, 0);
            String progLog = GLES20.glGetProgramInfoLog(mProgram);
            Log.i(TAG, "Program linkStatus=" + linkStatus[0] + " infoLog=" + progLog);
            checkGLError("glGetProgramInfoLog");
        } catch (Exception _e) {
            Log.w(TAG, "Unable to query shader program info", _e);
        }
        // store locations into SmallGLUT shared fields
        SmallGLUT.mProgramObject = mProgram;
        SmallGLUT.mMVPLoc = GLES20.glGetUniformLocation(mProgram, "u_mvpMatrix");
        SmallGLUT.mObjTexLoc = GLES20.glGetUniformLocation(mProgram, "s_texture");
        SmallGLUT.mColorLoc = GLES20.glGetUniformLocation(mProgram, "uColor");
        SmallGLUT.mAlphaLoc = GLES20.glGetUniformLocation(mProgram, "uAlpha");
        SmallGLUT.mBatteryAlphaLoc = GLES20.glGetUniformLocation(mProgram, "u_BatteryAlpha");
        SmallGLUT.mGradiantDownStartLoc = GLES20.glGetUniformLocation(mProgram, "u_gradiantDownYStart");
        SmallGLUT.mGradiantUpStartLoc = GLES20.glGetUniformLocation(mProgram, "u_gradiantUpYStart");
        SmallGLUT.mGradiantGapUpLoc = GLES20.glGetUniformLocation(mProgram, "u_gradiantYUpGap");
        SmallGLUT.mGradiantGapDownLoc = GLES20.glGetUniformLocation(mProgram, "u_gradiantYDownGap");
        SmallGLUT.mIsGradiantLoc = GLES20.glGetUniformLocation(mProgram, "uIsGradiatObj");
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
        // Use original renderer projection: perspective frustum based on diagonal
        int diagonal = (int) Math.hypot(width, height);
        Const.diagonalXY = diagonal;
        float f = (float) width / (float) height;
        // near plane 1.4f, far plane = diagonal + 100 (match original)
        Matrix.frustumM(mProjection, 0, -f, f, -1.0f, 1.0f, 1.4f, (float) (diagonal + 100));
        // 更新 SmallGLUT 全局信息，供工具类使用
        SmallGLUT.mWidth = width;
        SmallGLUT.mHeight = height;
        System.arraycopy(mProjection, 0, SmallGLUT.mProjMatrix, 0, mProjection.length);

        // 初始化纹理与网格（延迟初始化，保证 resources 可用）
        if (!mInitialized) {
            // mark surface setting not finished until createConst completes (match original timing)
            isSurfaceSettingOver = false;
            try {
                mGlowTex0 = loadTexture(mResources, R.drawable.glowdot);
            } catch (Exception e) { mGlowTex0 = 0; }
            try { mGlowTex1 = loadTexture(mResources, R.drawable.glowbox); } catch (Exception e) { mGlowTex1 = 0; }
            try { mGlowTex2 = loadTexture(mResources, R.drawable.glowround); } catch (Exception e) { mGlowTex2 = 0; }
            try { mObjTex0 = loadTexture(mResources, R.drawable.dot0); } catch (Exception e) { mObjTex0 = 0; }
            try { mObjTex1 = loadTexture(mResources, R.drawable.round0); } catch (Exception e) { mObjTex1 = 0; }
            try { mObjTex2 = loadTexture(mResources, R.drawable.icon_box); } catch (Exception e) { mObjTex2 = 0; }

            Log.i(TAG, "Textures loaded: glow0="+mGlowTex0+" glow1="+mGlowTex1+" glow2="+mGlowTex2+" obj0="+mObjTex0+" obj1="+mObjTex1+" obj2="+mObjTex2);

            // 构建 GraphicCell 网格，使用对角线 / 32 作为参考（近似原实现）
            int diag = (int) Math.hypot(width, height);
            int cellSize = Math.max(8, diag / 32);
            int cols = width / cellSize + 2;
            int rows = height / cellSize + 2;
            int pages = 3; // 保留若干页
            mGraphicCell = new GraphicCell(cols, rows, pages);
            // create model instances (use square obj count approximated by max(cols,rows))
            int objCnt = Math.max(8, Math.min(32, Math.max(cols, rows)));
            mMUpPattern = new Model(mConst, objCnt, pages);
            mMDownPattern = new Model(mConst, objCnt, pages);
            // create base pattern buffers (will be filled in createConst)
            createConst();
            mInitialized = true;
            Log.i(TAG, "Initialized LuminousDotsGL textures and GraphicCell: cols=" + cols + " rows=" + rows + " cellSize=" + cellSize);
        }
    }

    // initialize indices, patterns and glow list
    private boolean createConst() {
        try {
            // Mirror original renderer: prepare indices sized 6144
            mIndices = new short[6144];
            int idx = 0;
            int vbase = 0;
            int quadIndex = 0;
            // compute grid step based on diagonal
            int step = Math.max(1, ((int) Const.diagonalXY) / 32);
            // half layout size similar to original
            halfLayoutSize = step * 16;
            boolean z = false;
            com.reandroid.wallpaper.luminousdots.classes.GraphicCell gcUp = mMUpPattern != null ? mMUpPattern.mGraphicCell : null;
            com.reandroid.wallpaper.luminousdots.classes.GraphicCell gcDown = mMDownPattern != null ? mMDownPattern.mGraphicCell : null;
            int layoutX = -halfLayoutSize;
            int placed = 0;
            int outIdx = 0;
            while (layoutX < halfLayoutSize) {
                int innerIdx = outIdx;
                for (int layoutY = halfLayoutSize; layoutY > (-halfLayoutSize) && placed < 1024; layoutY -= step) {
                    if (placed % 3 == 0) {
                        if (0 == 1) { // mShape not exposed here; keep false by default
                            z = true;
                        }
                    } else {
                        z = false;
                    }
                    int i = 0;
                    int i2 = placed;
                    if (placed >= 32) {
                        i = placed / 32;
                        i2 = placed % 32;
                    }
                    if (gcUp != null) {
                        float[] initObjAttr = gcUp.getInitObjAttr(layoutX, layoutY, 0.0f, 0.0f);
                        initObjAttr[8] = 0;
                        initObjAttr[9] = 0;
                        int colorState = 0;
                        float[][] fArr = mConst.objColor[colorState];
                        initObjAttr[4] = fArr[colorState][0];
                        initObjAttr[5] = fArr[colorState][1];
                        initObjAttr[6] = fArr[colorState][2];
                        initObjAttr[7] = fArr[colorState][3];
                        initObjAttr[7] = fArr[colorState][3] + 0.2f;
                        gcUp.oneDotSetting(vbase, 0, initObjAttr, step, step, z);
                        if (gcDown != null) gcDown.oneDotSetting(vbase, 0, initObjAttr, step, step, z);
                    }
                    // check glow positions and initialize glows similar to original
                    int[][] glowPos = mConst.GLOW_POS;
                    for (int gi = 0; gi < glowPos.length; gi++) {
                        int[] gp = glowPos[gi];
                        int gx = gp[0];
                        int gy = gp[1];
                        int page = gp[3];
                        if (gx == i && gy == i2) {
                            com.reandroid.wallpaper.luminousdots.classes.Glow glow = new com.reandroid.wallpaper.luminousdots.classes.Glow(mConst, 1);
                            int colorIdx = gp[2];
                            int lev = gp[3];
                            int t0 = gp[5];
                            int t1 = gp[6];
                            float levAlpha = getLevAlpha(gp[3]);
                            float[] initAttr = gcUp != null ? gcUp.getInitObjAttr(layoutX - (int) (step * 1.15f), layoutY + (int) (step * 1.15f), 0.0f, 0.0f) : new float[12];
                            initAttr[3] = levAlpha;
                            initAttr[8] = gp[5];
                            initAttr[9] = gp[6] + getRandomIntNum(1000, 3000);
                            float f = SmallGLUT.getdefaultalpha(40000L, (long) gp[5], (long) initAttr[9], 6500L, 6500L, levAlpha, Const.mSpeed, Const.mSpeedTimer);
                            float[][] glowColors = mConst.glowColor[colorIdx];
                            int colorState = 0;
                            initAttr[4] = glowColors[colorState][0];
                            initAttr[5] = glowColors[colorState][1];
                            initAttr[6] = glowColors[colorState][2];
                            initAttr[7] = f;
                            glow.mGraphicCell.oneDotSetting(0, 0, initAttr, (int) (step * 1.3f), (int) (step * 1.3f), false);
                            glow.mGraphicCell.commitPattern(0, System.currentTimeMillis());
                            mGlowList.remove(Integer.valueOf(gi));
                            mGlowList.put(gi, glow);
                        }
                    }
                    short s = (short) (((short) (innerIdx / 6)) * 4);
                    mIndices[innerIdx + 0] = (short) (s + 0);
                    mIndices[innerIdx + 1] = (short) (s + 1);
                    mIndices[innerIdx + 2] = (short) (s + 2);
                    mIndices[innerIdx + 3] = (short) (s + 2);
                    mIndices[innerIdx + 4] = (short) (s + 1);
                    mIndices[innerIdx + 5] = (short) (s + 3);
                    vbase += 48;
                    placed++;
                    innerIdx += 6;
                }
                layoutX += step;
                outIdx = innerIdx;
            }

            // finalize index buffer
            mIndicesBuffer = ByteBuffer.allocateDirect(mIndices.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
            mIndicesBuffer.put(mIndices).position(0);

            // populate attr buffers using PatternSetting similar to original (use UR patterns as default)
            int colorState = 0;
            com.reandroid.wallpaper.luminousdots.classes.ConstGraphicPattern_UR ur = new com.reandroid.wallpaper.luminousdots.classes.ConstGraphicPattern_UR();
            if (mMUpPattern != null && mMUpPattern.mGraphicCell != null) {
                FloatBuffer bufUp = mMUpPattern.mGraphicCell.getAttrBuffer(0);
                if (bufUp == null) {
                    bufUp = ByteBuffer.allocateDirect(4 * 12 * 1024 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
                }
                mMUpPattern.mGraphicCell.setAttrBuffer(0, mPatternSetting.createPattern(0, bufUp, ur.OBJ_PATTERN, mConst.objColor, 32, false, false, 32));
            }
            if (mMDownPattern != null && mMDownPattern.mGraphicCell != null) {
                FloatBuffer bufDown = mMDownPattern.mGraphicCell.getAttrBuffer(0);
                if (bufDown == null) {
                    bufDown = ByteBuffer.allocateDirect(4 * 12 * 1024 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
                }
                mMDownPattern.mGraphicCell.setAttrBuffer(0, mPatternSetting.createPattern(0, bufDown, ur.OBJ_PATTERN_DOWN, mConst.objColor, 32, false, false, 32));
            }

            // mark surface setting over
            isSurfaceSettingOver = true;
            createRandomPatternTimer = System.currentTimeMillis();
            return true;
        } catch (Exception e) {
            return false;
        }
    }

    @Override
    public void drawFrame(long timeMs) {
        if (mProgram == 0) return;
        // follow original: skip drawing until surface setting finished
        if (!isSurfaceSettingOver) return;
        // debug frame counter
        debugFrameCount++;
        if (debugFrameCount > 1000000) debugFrameCount = 0;
        GLES20.glViewport(0, 0, mWidth, mHeight);
        // clear to black (match original: clear color + depth)
        GLES20.glClearColor(0f, 0f, 0f, 1f);
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

        GLES20.glUseProgram(mProgram);
        checkGLError("glUseProgram");

        // MVP
        Matrix.setIdentityM(mModel, 0);
        Matrix.multiplyMM(mMVP, 0, mProjection, 0, mModel, 0);
        GLES20.glUniformMatrix4fv(SmallGLUT.mMVPLoc, 1, false, mMVP, 0);
        checkGLError("glUniformMatrix4fv");
        // 临时诊断绘制：如果开启则直接绘制一个不受纹理影响的纯色 quad（方便判断 shader 与 attribute 是否工作）
        if (DEBUG_DRAW_TEST_QUAD) {
            try {
                if (SmallGLUT.mIsGradiantLoc >= 0) GLES20.glUniform1i(SmallGLUT.mIsGradiantLoc, 1);
                if (SmallGLUT.mColorLoc >= 0) GLES20.glUniform4f(SmallGLUT.mColorLoc, 1.0f, 0.0f, 1.0f, 1.0f); // magenta
                GLES20.glEnableVertexAttribArray(maPosition);
                GLES20.glVertexAttribPointer(maPosition, 3, GLES20.GL_FLOAT, false, 0, mVertexBuffer);
                if (maTexCoord >= 0) {
                    GLES20.glEnableVertexAttribArray(maTexCoord);
                    GLES20.glVertexAttribPointer(maTexCoord, 2, GLES20.GL_FLOAT, false, 0, mTexCoordBuffer);
                }
                GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);
                GLES20.glDisableVertexAttribArray(maPosition);
                if (maTexCoord >= 0) GLES20.glDisableVertexAttribArray(maTexCoord);
                checkGLError("DEBUG_DRAW_TEST_QUAD");
                // 绘制测试后直接返回，不执行后续复杂绘制
                return;
            } catch (Exception e) {
                Log.w(TAG, "DEBUG_DRAW_TEST_QUAD failed", e);
            }
        }
        // set basic uniform defaults (battery/gradient/color/alpha)
        // update transitional alpha state
        updateAction();
        GLES20.glUniform1f(SmallGLUT.mAlphaLoc, uAlpha);
        GLES20.glUniform4f(SmallGLUT.mColorLoc, 1.0f, 1.0f, 1.0f, 1.0f);
        if (SmallGLUT.mBatteryAlphaLoc >= 0) GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, 1.0f);
        if (SmallGLUT.mGradiantDownStartLoc >= 0) GLES20.glUniform1f(SmallGLUT.mGradiantDownStartLoc, -10000.0f);
        if (SmallGLUT.mGradiantUpStartLoc >= 0) GLES20.glUniform1f(SmallGLUT.mGradiantUpStartLoc, 10000.0f);
        if (SmallGLUT.mGradiantGapUpLoc >= 0) GLES20.glUniform1f(SmallGLUT.mGradiantGapUpLoc, 10000.0f);
        if (SmallGLUT.mGradiantGapDownLoc >= 0) GLES20.glUniform1f(SmallGLUT.mGradiantGapDownLoc, 10000.0f);
        if (SmallGLUT.mIsGradiantLoc >= 0) GLES20.glUniform1i(SmallGLUT.mIsGradiantLoc, 0);
        // enable blending (match original renderer: SRC_ALPHA, ONE_MINUS_SRC_ALPHA)
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);

        // bind texture unit 0
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mObjTex0 != 0 ? mObjTex0 : mObjTex1);
        checkGLError("glBindTexture obj");
        GLES20.glUniform1i(SmallGLUT.mObjTexLoc, 0);
        checkGLError("glUniform1i objTexLoc");

        // Setup scissor and gradient/uniforms similar to original renderer
        float f3 = halfLayoutSize * mScale;
        GLES20.glEnable(GLES20.GL_SCISSOR_TEST);
        GLES20.glScissor(0, 0, mWidth, mHeight);
        if (SmallGLUT.mIsGradiantLoc >= 0) GLES20.glUniform1i(SmallGLUT.mIsGradiantLoc, 0);
        if (SmallGLUT.mBatteryAlphaLoc >= 0) GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, 1.0f);

        // Periodic debug log to diagnose black screen (low frequency)
        if (debugFrameCount == 1 || debugFrameCount % 120 == 0) {
            Log.i(TAG, "DBG frame=" + debugFrameCount + " program=" + mProgram
                + " objTex0=" + mObjTex0 + " objTex1=" + mObjTex1 + " glow0=" + mGlowTex0
                + " mMUpPattern=" + (mMUpPattern != null)
                + " upBuf=" + (mMUpPattern != null && mMUpPattern.mGraphicCell != null && mMUpPattern.mGraphicCell.getAttrBuffer(0) != null)
                + " mGlowList=" + mGlowList.size()
                + " randomPattern=" + mapRandomPattern.size());
        }

        // Prefer drawing using Model/Glow objects if initialized
        if (mMUpPattern != null && mMUpPattern.mGraphicCell != null) {
            // draw up/down patterns
            // bind object texture
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mObjTex0 != 0 ? mObjTex0 : mObjTex1);
            GLES20.glUniform1i(SmallGLUT.mObjTexLoc, 0);

            // draw models
                if (mMUpPattern != null) {
                    mMUpPattern.draw(mIndicesBuffer, 0, mScale, System.currentTimeMillis(), 0.0f, 1.0f);
                    checkGLError("mMUpPattern.draw");
                }
                if (mMDownPattern != null) {
                    mMDownPattern.draw(mIndicesBuffer, 0, mScale, System.currentTimeMillis(), 0.0f, 1.0f);
                    checkGLError("mMDownPattern.draw");
                }

            // draw random patterns (来自原渲染器的顺序: models -> random patterns -> glows)
            long nowRand = System.currentTimeMillis();
            if (mMUpPattern != null) {
                synchronized (mapRandomPattern) {
                    for (Integer num : mapRandomPattern.keySet()) {
                        try {
                            com.reandroid.wallpaper.luminousdots.classes.RandomModel randomModel = mapRandomPattern.get(num);
                            if (randomModel != null) {
                                randomModel.setRotateAng(rotateType[rotateArrIdx[0][0]][0], rotateType[rotateArrIdx[0][0]][1], rotateType[rotateArrIdx[0][0]][2], rotateType[rotateArrIdx[0][0]][3]);
                                randomModel.draw(mIndicesBuffer, 0, mScale, nowRand, cameraPx, cameraPy, Const.mSpeedTimer);
                                if (randomModel.isEventEnd && patternThreadList.get(num) == null) {
                                    createRandomPattern(num.intValue());
                                } else {
                                    randomModel.startMotionThread(nowRand);
                                }
                            }
                        } catch (java.util.ConcurrentModificationException e) {
                            Log.e(TAG, "Drawing random pattern", e);
                        }
                    }
                }
            }

            // update random pattern thread list (clear finished threads)
            updateRandomPattern();

            // draw glows (may use different glow textures)
            int[] texGlow = new int[]{mGlowTex0, mGlowTex1, mGlowTex2};
            int gi = 0;
            for (Integer key : mGlowList.keySet()) {
                com.reandroid.wallpaper.luminousdots.classes.Glow glow = mGlowList.get(key);
                if (glow == null) continue;
                int tex = texGlow[gi % texGlow.length];
                GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
                GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, tex != 0 ? tex : mGlowTex0);
                    checkGLError("glBindTexture glow");
                GLES20.glUniform1i(SmallGLUT.mObjTexLoc, 0);
                    checkGLError("glUniform1i glowTexLoc");
                glow.draw(mIndicesBuffer, 0, mScale, System.currentTimeMillis(), 0.0f, 1.0f, 0);
                    checkGLError("glow.draw");
                gi++;
            }
            // 清理已结束的触摸/临时 glow，防止无限增长
            try {
                long nowCleanup = System.currentTimeMillis();
                java.util.Iterator<Integer> it = mGlowList.keySet().iterator();
                while (it.hasNext()) {
                    Integer k = it.next();
                    com.reandroid.wallpaper.luminousdots.classes.Glow g = mGlowList.get(k);
                    if (g == null) { it.remove(); continue; }
                    boolean remove = false;
                    if (g.motionThread == null) {
                        // 如果 motionThread 已结束，等待一小段时间再删除
                        long t = g.mGraphicCell != null ? g.mGraphicCell.eventTimer : 0;
                        if (nowCleanup - t > 2000) remove = true;
                    }
                    if (remove) {
                        try { if (g.mGraphicCell != null) g.mGraphicCell.removeBuffer(); } catch (Exception ignored) {}
                        mGlowList.remove(k);
                    }
                }
            } catch (Exception ignored) {}
            // Ensure motion threads for models and glows are running
            long now = System.currentTimeMillis();
            try {
                if (mMUpPattern != null) {
                    mMUpPattern.mGraphicCell.eventTimer = now;
                    mMUpPattern.setMotionThread(0, mSpeed, Const.mSpeedTimer);
                    mMUpPattern.startMotionThread(now);
                }
                if (mMDownPattern != null) {
                    mMDownPattern.mGraphicCell.eventTimer = now;
                    mMDownPattern.setMotionThread(0, mSpeed, Const.mSpeedTimer);
                    mMDownPattern.startMotionThread(now);
                }
                int gi2 = 0;
                for (Integer key2 : mGlowList.keySet()) {
                    com.reandroid.wallpaper.luminousdots.classes.Glow g = mGlowList.get(key2);
                    if (g == null) continue;
                    g.mGraphicCell.eventTimer = now;
                    g.setMotionThread(0, mSpeed, Const.mSpeedTimer);
                    g.startMotionThread(now);
                    gi2++;
                }
            } catch (Exception ignored) {}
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

        // stop and clear glow list
        try {
            for (Integer k : mGlowList.keySet()) {
                com.reandroid.wallpaper.luminousdots.classes.Glow g = mGlowList.get(k);
                if (g != null) {
                    try { g.stopMotionThread(); } catch (Exception ignored) {}
                    try { if (g.mGraphicCell != null) g.mGraphicCell.removeBuffer(); } catch (Exception ignored) {}
                }
            }
            mGlowList.clear();
        } catch (Exception ignored) {}

        // stop random pattern threads and clear patterns
        try { deleteAllPatternThread(); } catch (Exception ignored) {}
        try { deleteAllRandomPattern(); } catch (Exception ignored) {}
    }

    // Load texture from resource with parameters matching original renderer
    private int loadTexture(Resources res, int resId) {
        final int[] textures = new int[1];
        GLES20.glGenTextures(1, textures, 0);
        int textureId = textures[0];
        if (textureId == 0) return 0;

        final BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap bitmap = BitmapFactory.decodeResource(res, resId, options);
        if (bitmap == null) {
            GLES20.glDeleteTextures(1, textures, 0);
            return 0;
        }

        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId);
        // original: MIN_FILTER = GL_LINEAR, MAG_FILTER = GL_NEAREST, wrap = CLAMP_TO_EDGE
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_NEAREST);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

        GLUtils.texImage2D(GLES20.GL_TEXTURE_2D, 0, bitmap, 0);
        bitmap.recycle();

        return textureId;
    }

    @Override
    public void start() {
        // reset timers for a fresh start
        alphaEventTimer = System.currentTimeMillis();
    }

    // Helpers copied/adapted from SmallGLUT to support placement logic
    private float getLevAlpha(int i) {
        switch (i) {
            case 0:
                return (float) ((Math.random() * (0.8f - 0.4f)) + 0.4f);
            case 1:
                return (float) ((Math.random() * (1.0f - 0.5f)) + 0.5f);
            case 2:
                return (float) ((Math.random() * (1.2f - 1.0f)) + 1.0f);
            case 3:
                return (float) ((Math.random() * (1.5f - 1.2f)) + 1.2f);
            case 4:
                return (float) ((Math.random() * (1.8f - 1.5f)) + 1.5f);
            case 5:
                return 4.5f;
            default:
                return 0.5f;
        }
    }

    private int getRandomIntNum(int min, int max) {
        return (int) ((Math.random() * (max - min)) + min);
    }

    @Override
    public void stop() {
        // stop model motion threads
        try {
            if (mMUpPattern != null) mMUpPattern.stopMotionThread();
        } catch (Exception ignored) {}
        try {
            if (mMDownPattern != null) mMDownPattern.stopMotionThread();
        } catch (Exception ignored) {}
        // stop glows
        try {
            for (Integer k : mGlowList.keySet()) {
                com.reandroid.wallpaper.luminousdots.classes.Glow g = mGlowList.get(k);
                if (g != null) g.stopMotionThread();
            }
        } catch (Exception ignored) {}
        // stop pattern threads and clear random patterns
        try { deleteAllPatternThread(); } catch (Exception ignored) {}
        try { deleteAllRandomPattern(); } catch (Exception ignored) {}
    }
}
