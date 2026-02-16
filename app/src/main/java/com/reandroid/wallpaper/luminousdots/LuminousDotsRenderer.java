package com.reandroid.wallpaper.luminousdots;

import android.app.KeyguardManager;
import android.app.WallpaperManager;
import android.content.Context;
import android.content.SharedPreferences;
import android.opengl.ETC1Util;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.util.Log;
import android.view.WindowManager;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.luminousdots.classes.Const;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphic;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphicPattern_NAT_LUX;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphicPattern_UR;
import com.reandroid.wallpaper.luminousdots.classes.Glow;
import com.reandroid.wallpaper.luminousdots.classes.Model;
import com.reandroid.wallpaper.luminousdots.classes.RandomModel;
import com.reandroid.wallpaper.luminousdots.classes.RandomPatternAttr;
import com.reandroid.wallpaper.luminousdots.utils.ESShader;
import com.reandroid.wallpaper.luminousdots.utils.GraphicCell;
import com.reandroid.wallpaper.luminousdots.utils.RandomPatternThread;
import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.ShortBuffer;
import java.util.Calendar;
import java.util.ConcurrentModificationException;
import java.util.Iterator;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.RejectedExecutionException;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class LuminousDotsRenderer extends SmallGLUT {
    private static long targetFrameInterval = 31;
    public long alphaEventTimer;
    private long createRandomPatternTimer;
    int halfLayoutSize;
    private boolean isBatteryChanged;
    private Context mContext;
    public int mDotAmount;
    private Model mGradiationMask;
    private short[] mIndices;
    private ShortBuffer mIndicsBuffer;
    private Model mMDownPattern;
    private Model mMUpPattern;
    public int mMaxRandomCnt;
    private int xMaxOffset;
    private int yMaxOffset;
    private float screenLockGap = 0.0f;
    private long frame = 20;
    private ConcurrentHashMap<Integer, Glow> mGlowList = new ConcurrentHashMap<>();
    private ConstGraphic mConstGraphic = new ConstGraphic();
    public boolean isPreview = false;
    public boolean isVisible = false;
    public boolean isSurfaceSettingOver = true;
    public long SystemTimer = System.currentTimeMillis();
    public long screenOffTimer = 0;
    public float uAlpha = 1.0f;
    public float mBgAlphaLeftUp = 1.0f;
    public float mBgAlphaRightUp = 0.0f;
    public float mBgAlphaLeftDown = 0.0f;
    public float mBgAlphaRightDown = 1.0f;
    public float mPatternAlpha = 0.0f;
    public float mGlowAlpha = 0.0f;
    private float mScale = 1.6f;
    private float mLayoutSpeedTimer = 0.0f;
    private float mLayoutStartTimer = 0.0f;
    private float mLayoutMiddleTimer = 0.0f;
    private float mLayoutEndTimer = 0.0f;
    private int mRandomPatternSpeed = 80;
    private int mShape = 0;
    private int mRandomArea = 15;
    private int mUnitPattern = 0;
    private final float[][] rotateType = {new float[]{180.0f, 1.0f, 0.0f, 0.0f}, new float[]{0.0f, 1.0f, 0.0f, 0.0f}, new float[]{180.0f, 0.0f, 1.0f, 0.0f}, new float[]{180.0f, 0.0f, 0.0f, 1.0f}};
    private final int[][] rotateArrIdx = {new int[]{0, 1}, new int[]{2, 1}, new int[]{2, 3}, new int[]{1, 3}, new int[]{1, 0}, new int[]{3, 0}, new int[]{3, 2}, new int[]{0, 2}};
    public int rotateLayerIdx = 4;
    public int rotateIdxLeftUp = 1;
    public int rotateIdxRightUp = 1;
    public int rotateIdxLeftDown = 1;
    public int rotateIdxRightDown = 1;
    public int rotateIdxGlow = 1;
    private int currentHour = Calendar.getInstance().get(10);
    private final int[][] arrTimeRotateXY = {new int[]{25, 25}, new int[]{50, 0}, new int[]{25, -25}, new int[]{0, -50}, new int[]{-25, -25}, new int[]{-50, 0}, new int[]{-25, 25}, new int[]{0, 50}};
    public int rotateTimerIdx = 0;
    private float speedTimeRotate = 0.15f;
    private boolean isStartRotate = true;
    public float cameraPx = 0.0f;
    public float cameraPy = 50.0f;
    public float cameraPxPre = 0.0f;
    public float cameraPyPre = 50.0f;
    public long drawWaitingTimer = System.currentTimeMillis() - 1000;
    private ConcurrentHashMap<Integer, RandomPatternThread> patternThreadList = new ConcurrentHashMap<>();
    private ConcurrentHashMap<Integer, RandomModel> mapRandomPattern = new ConcurrentHashMap<>();
    public boolean isDrawingOver = true;
    public boolean isScreenOff = true;
    private boolean needUpdateConst = false;
    public long batteryUpdateTimer = System.currentTimeMillis();
    private float batteryLv2Max = 0.5f;
    private float batteryLv1Max = 0.7f;

    public LuminousDotsRenderer(Context context) {
        this.mContext = context;
    }

    public void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig) {
        Log.d("LuminousDots", "onSurfaceCreated called, gl10=" + gl10 + ", eGLConfig=" + eGLConfig);
        int i;
        int i2;
        while (this.mProgramObject == 0) {
            Log.d("LuminousDots", "Loading shader program...");
            this.mProgramObject = ESShader.loadProgram("uniform int uIsGradiatObj;                         \t\t\t\nvarying  float vIsGradiatObj;                         \t\t\nuniform float u_BatteryAlpha;                               \nuniform float u_gradiantUpYStart;                         \nuniform float u_gradiantDownYStart;                     \nuniform float u_gradiantYUpGap;                     \t\t\nuniform float u_gradiantYDownGap;                     \t\nuniform mat4 u_mvpMatrix;                   \t\t\t\t\nattribute vec3 a_position;                        \t\t\t\t\nattribute vec2 a_texCoord;   \t\t\t\t\t\t\t\t\t\nvarying vec2 v_texCoord;     \t\t\t\t\t\t\t\t\t\nvarying float vAlpha; \t\t\t\t\t\t\t\t\t\t\t\nattribute vec4 aColor;\t\t\t\t\t\t\t\t\t\t\t\nvarying vec4 vColor;\t\t\t\t\t \t\t\t\t\t\t\nvoid main()                                          \t\t\t\t\n{                                                    \t\t\t\t\t\n \tv_texCoord = a_texCoord;  \t\t\t\t\t\t\t\t\n  \tgl_Position.xyz = a_position;                      \t\t\n  \tgl_Position.w = 1.0;                      \t\t\t\t\t\n \tgl_Position = u_mvpMatrix * gl_Position;  \t\t\t\n  \tvColor = aColor;\t\t\t\t\t\t\t\t\t\t\t\t\n  \tvIsGradiatObj = float(uIsGradiatObj);\t\t\t\t\t\n  \tvAlpha = 1.0;\t\t\t\t\t\t\t\t\t\t\t\t\t\n\tif( vIsGradiatObj <  1.0 ){\t\t\t\t\t\t\t\t\t\n\t\tvColor.a = aColor.a * u_BatteryAlpha;\t\t\t\t\n  \t\tvAlpha = vColor.a;\t\t\t\t\t\t\t\t\t\t\n\t} \t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  \tfloat gradiantAlpha = 1.0;                \t\t\t\t\t\n  \tif(gl_Position.y < u_gradiantDownYStart && gl_Position.y < 0.0){     \t\t\t\t\t\t\t\t\t\t\n  \t\tif(u_gradiantYDownGap > (u_gradiantDownYStart - gl_Position.y )){\t\t\t\t\t\t\t\t\t\n  \t\t\tgradiantAlpha = 1.0  - ( (u_gradiantDownYStart - gl_Position.y) / u_gradiantYDownGap);\t\n  \t\t}else{\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  \t\t\tgradiantAlpha = 0.0;\t\t\t\t\t\t\t\t\n  \t\t}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  \t}\t\t\t\t\t\t\t\t\t\t\t     \t\t\t\t\t\n \tif(gl_Position.y > u_gradiantUpYStart && gl_Position.y > 0.0){     \t\t\t\t\t\t\t\t\t\t\n  \t\tif(u_gradiantYUpGap > ( gl_Position.y - u_gradiantUpYStart )){\t\t\t\t\t\t\t\t\t\t\n  \t\t\tgradiantAlpha = 1.0  - ( (gl_Position.y - u_gradiantUpYStart) / u_gradiantYUpGap);\t\t\n  \t\t}else{\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  \t\t\tgradiantAlpha = 0.0;\t\t\t\t\t\t\t\t\n  \t\t}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  \t}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n  vAlpha = vAlpha * gradiantAlpha;\t\t\t\t\t\t\n}\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n", "precision mediump float;                             \t\t\t\t\nvarying vec2 v_texCoord;                            \t\t\t\t\t\nvarying float vAlpha; \t\t\t\t\t\t\t\t\t\t\t\t\t\nvarying vec4 vColor; \t\t\t\t\t\t\t\t\t\t\t\t\t\nvarying float v_TexIdx;\t\t\t \t\t\t\t\t\t\t\t\t\t\nuniform float uAlpha;                         \t\t\t\t\t\t\t\nuniform vec4 uColor;                         \t\t\t\t\t\t\t\nuniform sampler2D s_texture;                         \t\t\t\t\nuniform sampler2D s_texture1;                         \t\t\t\t\nvarying float vIsGradiatObj;                         \t\t\t\t\t\nvoid main()                                          \t\t\t\t\t\t\n{                                                    \t\t\t\t\t\t\t\n  \tvec4 baseColor;\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n\tbaseColor = texture2D( s_texture, v_texCoord );\t\t\t\n\tif(vIsGradiatObj >= 1.0)\t\t\t\t\t\t\t\t\t\t\t\n \t\tbaseColor = uColor;\t\t\t\t\t\t\t\t\t\t\t\t\n\telse \t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\t\n\t\tbaseColor = baseColor*vColor;\t\t\t\t\t\t\t\t\n  \tgl_FragColor = baseColor*vAlpha*uAlpha;\t\t\t\t\t\n}                                              \t\t\t\t\t\t\t\t\n");
            Log.d("LuminousDots", "Shader program loaded: " + this.mProgramObject);
            mMVPLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_mvpMatrix");
            mObjTexLoc = GLES20.glGetUniformLocation(this.mProgramObject, "s_texture");
            mColorLoc = GLES20.glGetUniformLocation(this.mProgramObject, "uColor");
            mAlphaLoc = GLES20.glGetUniformLocation(this.mProgramObject, "uAlpha");
            mBatteryAlphaLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_BatteryAlpha");
            mGradiantDownStartLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_gradiantDownYStart");
            mGradiantUpStartLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_gradiantUpYStart");
            mGradiantGapUpLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_gradiantYUpGap");
            mGradiantGapDownLoc = GLES20.glGetUniformLocation(this.mProgramObject, "u_gradiantYDownGap");
            mIsGradiantLoc = GLES20.glGetUniformLocation(this.mProgramObject, "uIsGradiatObj");
            maPositionHandle = GLES20.glGetAttribLocation(this.mProgramObject, "a_position");
            maTextureHandle = GLES20.glGetAttribLocation(this.mProgramObject, "a_texCoord");
            maAlphaHandle = GLES20.glGetAttribLocation(this.mProgramObject, "aAlpha");
            maColorHandle = GLES20.glGetAttribLocation(this.mProgramObject, "aColor");
            Log.d("LuminousDots", "Attribute handles: pos=" + maPositionHandle + ", tex=" + maTextureHandle + ", alpha=" + maAlphaHandle + ", color=" + maColorHandle);
        }
        this.mScale = (((this.mContext.getSharedPreferences("luminousdots", 0).getInt("scaleRate", 0) + 5) * 17) + 85) / 88.0f;
        if (this.mScale < 1.9f) {
            i = R.raw.box0_64;
            i2 = R.raw.box0_1_64;
        } else {
            i = R.raw.box0_128;
            i2 = R.raw.box0_1_128;
        }
        InputStream openRawResource = this.mContext.getResources().openRawResource(i);
        this.mObjTexId0 = loadTexture(openRawResource, this.mObjTexId0, gl10);
        try {
            openRawResource.close();
        } catch (IOException e) {
            e.printStackTrace();
        }
        InputStream openRawResource2 = this.mContext.getResources().openRawResource(i2);
        this.mObjTexId0_1 = loadTexture(openRawResource2, this.mObjTexId0_1, gl10);
        try {
            openRawResource2.close();
        } catch (IOException e2) {
            e2.printStackTrace();
        }
        InputStream openRawResource3 = this.mContext.getResources().openRawResource(R.raw.round0);
        this.mObjTexId1 = loadTexture(openRawResource3, this.mObjTexId1, gl10);
        try {
            openRawResource3.close();
        } catch (IOException e3) {
            e3.printStackTrace();
        }
        InputStream openRawResource4 = this.mContext.getResources().openRawResource(R.raw.dot0);
        this.mObjTexId2 = loadTexture(openRawResource4, this.mObjTexId2, gl10);
        try {
            openRawResource4.close();
        } catch (IOException e4) {
            e4.printStackTrace();
        }
        InputStream openRawResource5 = this.mContext.getResources().openRawResource(R.raw.glowbox);
        this.mGlowTexId0 = loadTexture(openRawResource5, this.mGlowTexId0, gl10);
        try {
            openRawResource5.close();
        } catch (IOException e5) {
            e5.printStackTrace();
        }
        InputStream openRawResource6 = this.mContext.getResources().openRawResource(R.raw.glowround);
        this.mGlowTexId1 = loadTexture(openRawResource6, this.mGlowTexId1, gl10);
        try {
            openRawResource6.close();
        } catch (IOException e6) {
            e6.printStackTrace();
        }
        InputStream openRawResource7 = this.mContext.getResources().openRawResource(R.raw.glowdot);
        this.mGlowTexId2 = loadTexture(openRawResource7, this.mGlowTexId2, gl10);
        try {
            openRawResource7.close();
        } catch (IOException e7) {
            e7.printStackTrace();
        }
    }

    private int loadTexture(InputStream inputStream, int i, GL10 gl10) {
        int[] iArr = {i};
        if (i == 0) {
            GLES20.glGenTextures(1, iArr, 0);
            i = iArr[0];
        }
        GLES20.glBindTexture(3553, i);
        GLES20.glTexParameterf(3553, 10241, 9729.0f);
        GLES20.glTexParameterf(3553, 10240, 9728.0f);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        try {
            try {
                ETC1Util.loadTexture(3553, 0, 0, 6407, 33635, inputStream);
                try {
                    inputStream.close();
                } catch (IOException e) {
                }
            } catch (IOException e2) {
                Log.w("LuminusDots", ": Could not load texture: " + e2);
            }
            return i;
        } finally {
            try {
                inputStream.close();
            } catch (IOException e3) {
            }
        }
    }

    public void onSurfaceChanged(GL10 gl10, int i, int i2) {
        Log.d("LuminousDots", "onSurfaceChanged called: width=" + i + ", height=" + i2);
        int i3;
        WallpaperManager wallpaperManager = WallpaperManager.getInstance(this.mContext);
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        mWidth = windowManager.getDefaultDisplay().getWidth();
        mHeight = windowManager.getDefaultDisplay().getHeight();
        Log.d("LuminousDots", "Display size: " + mWidth + "x" + mHeight);
        if (mWidth <= 0 || mHeight <= 0) {
            Log.w("LuminousDots", "Invalid surface size, skipping initialization");
            return;
        }
        this.xMaxOffset = wallpaperManager.getDesiredMinimumWidth();
        this.yMaxOffset = wallpaperManager.getDesiredMinimumHeight();
        float f = ((float) mWidth) / ((float) mHeight);
        if (this.xMaxOffset <= mWidth) {
            this.xMaxOffset = mWidth;
        }
        if (this.yMaxOffset <= mHeight) {
            this.yMaxOffset = mHeight;
        }
        if (this.xMaxOffset > this.yMaxOffset) {
            i3 = this.xMaxOffset;
        } else {
            i3 = this.yMaxOffset;
        }
        if (this.xMaxOffset > this.yMaxOffset) {
            i3 = this.xMaxOffset;
        } else {
            i3 = this.yMaxOffset;
        }
        // 恢复原始投影矩阵设置，因为我们通过调整布局大小来适配不同屏幕比例
        Matrix.frustumM(mProjMatrix, 0, -f, f, -1.0f, 1.0f, 1.4f, i3 + 100);
        deleteAllRandomPattern();
        this.createRandomPatternTimer = System.currentTimeMillis();
        deleteAllPatternThread();
        Const.diagonalXY = i3;
        GLES20.glViewport(0, 0, mWidth, mHeight);
    }

    private boolean createConst() {
        int i;
        int i2;
        try {
            this.mIndices = new short[6144];
            this.mGlowList.clear();
            int i3 = 0;
            int i4 = 0;
            int i5 = 0;
            // 根本性适配现代手机屏幕比例：基于屏幕高度计算布局大小
            // 现代手机屏幕比例更高，需要更大的布局来填满屏幕
            float screenAspectRatio = (float) mWidth / (float) mHeight;
            int baseSize;
            if (screenAspectRatio > 1.8f) { // 18:9 或更高
                baseSize = (int) (mHeight * 0.8f); // 使用屏幕高度的80%作为基准
            } else if (screenAspectRatio > 1.6f) { // 16:9
                baseSize = (int) (mHeight * 0.7f); // 使用屏幕高度的70%作为基准
            } else { // 更方的屏幕
                baseSize = (int) (mHeight * 0.6f); // 使用屏幕高度的60%作为基准
            }
            int i6 = baseSize / 32;
            this.halfLayoutSize = i6 * 16;
            boolean z = false;
            GraphicCell graphicCell = this.mMUpPattern.mGraphicCell;
            GraphicCell graphicCell2 = this.mMDownPattern.mGraphicCell;
            int i7 = -this.halfLayoutSize;
            while (true) {
                int i8 = i7;
                if (i8 >= this.halfLayoutSize) {
                    break;
                }
                int i9 = i4;
                for (int i10 = this.halfLayoutSize; i10 > (-this.halfLayoutSize) && i5 < 1024; i10 -= i6) {
                    if (i5 % 3 == 0) {
                        if (this.mShape == 1) {
                            z = true;
                        }
                    } else {
                        z = false;
                    }
                    if (i5 < 32) {
                        i = 0;
                        i2 = i5;
                    } else {
                        i = i5 / 32;
                        i2 = i5 % 32;
                    }
                    float[] initObjAttr = graphicCell.getInitObjAttr(i8, i10, 0.0f, 0.0f);
                    initObjAttr[8] = 0;
                    initObjAttr[9] = 0;
                    float[][] fArr = this.mConstGraphic.objColor[this.mColorState];
                    initObjAttr[4] = fArr[this.mColorState][0];
                    initObjAttr[5] = fArr[this.mColorState][1];
                    initObjAttr[6] = fArr[this.mColorState][2];
                    initObjAttr[7] = fArr[this.mColorState][3];
                    initObjAttr[7] = fArr[this.mColorState][3] + 0.2f;
                    graphicCell.oneDotSetting(i3, 0, initObjAttr, i6, i6, z);
                    graphicCell2.oneDotSetting(i3, 0, initObjAttr, i6, i6, z);
                    for (int i11 = 0; i11 < this.mConstGraphic.GLOW_POS.length; i11++) {
                        int[] iArr = this.mConstGraphic.GLOW_POS[i11];
                        int i12 = iArr[0];
                        int i13 = iArr[1];
                        if (i12 == i && i13 == i2) {
                            Glow glow = new Glow(this.mConstGraphic, 1);
                            int i14 = iArr[3];
                            int i15 = iArr[2];
                            int i16 = iArr[5];
                            int i17 = iArr[6];
                            float levAlpha = getLevAlpha(i14);
                            initObjAttr[0] = i8 - ((int) (i6 * 1.15f));
                            initObjAttr[1] = ((int) (i6 * 1.15f)) + i10;
                            initObjAttr[2] = 0.0f;
                            initObjAttr[3] = levAlpha;
                            initObjAttr[8] = i16;
                            initObjAttr[9] = i17 + getRandomIntNum(1000, 3000);
                            float f = getdefaultalpha(40000L, i16, initObjAttr[9], 6500L, 6500L, levAlpha, Const.mSpeed, Const.mSpeedTimer);
                            float[][] fArr2 = this.mConstGraphic.glowColor[i15];
                            initObjAttr[4] = fArr2[this.mColorState][0];
                            initObjAttr[5] = fArr2[this.mColorState][1];
                            initObjAttr[6] = fArr2[this.mColorState][2];
                            initObjAttr[7] = f;
                            glow.mGraphicCell.oneDotSetting(0, 0, initObjAttr, (int) (i6 * 1.3f), (int) (i6 * 1.3f), false);
                            glow.mGraphicCell.commitPattern(0, System.currentTimeMillis());
                            this.mGlowList.remove(Integer.valueOf(i11));
                            this.mGlowList.put(Integer.valueOf(i11), glow);
                        }
                    }
                    short s = (short) (((short) (i9 / 6)) * 4);
                    this.mIndices[i9 + 0] = (short) (s + 0);
                    this.mIndices[i9 + 1] = (short) (s + 1);
                    this.mIndices[i9 + 2] = (short) (s + 2);
                    this.mIndices[i9 + 3] = (short) (s + 2);
                    this.mIndices[i9 + 4] = (short) (s + 1);
                    this.mIndices[i9 + 5] = (short) (s + 3);
                    i3 += 48;
                    i5++;
                    i9 += 6;
                }
                i7 = i8 + i6;
                i4 = i9;
            }
            ConstGraphicPattern_UR constGraphicPattern_UR = new ConstGraphicPattern_UR();
            ConstGraphicPattern_NAT_LUX constGraphicPattern_NAT_LUX = new ConstGraphicPattern_NAT_LUX();
            switch (this.mColorState) {
                case 0:
                    graphicCell.setAttrBuffer(0, this.mMUpPattern.mPatternSetting.createPattern(0, graphicCell.getAttrBuffer(0), constGraphicPattern_UR.OBJ_PATTERN, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    graphicCell2.setAttrBuffer(0, this.mMDownPattern.mPatternSetting.createPattern(0, graphicCell2.getAttrBuffer(0), constGraphicPattern_UR.OBJ_PATTERN_DOWN, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    break;
                case 1:
                    graphicCell.setAttrBuffer(0, this.mMUpPattern.mPatternSetting.createPattern(1, graphicCell.getAttrBuffer(0), constGraphicPattern_NAT_LUX.OBJ_PATTERN_ECO_LUX, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    graphicCell2.setAttrBuffer(0, this.mMDownPattern.mPatternSetting.createPattern(1, graphicCell2.getAttrBuffer(0), constGraphicPattern_NAT_LUX.OBJ_PATTERN_DOWN_ECO_LUX, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    break;
                case 2:
                    graphicCell.setAttrBuffer(0, this.mMUpPattern.mPatternSetting.createPattern(2, graphicCell.getAttrBuffer(0), constGraphicPattern_NAT_LUX.OBJ_PATTERN_ECO_LUX, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    graphicCell2.setAttrBuffer(0, this.mMDownPattern.mPatternSetting.createPattern(2, graphicCell2.getAttrBuffer(0), constGraphicPattern_NAT_LUX.OBJ_PATTERN_DOWN_ECO_LUX, this.mConstGraphic.objColor, 32, false, false, this.mDotAmount));
                    break;
            }
            long currentTimeMillis = System.currentTimeMillis();
            graphicCell.eventTimer = currentTimeMillis;
            graphicCell2.eventTimer = currentTimeMillis;
            this.mIndicsBuffer = ByteBuffer.allocateDirect(this.mIndices.length * 4).order(ByteOrder.nativeOrder()).asShortBuffer();
            this.mIndicsBuffer.put(this.mIndices).position(0);
            return true;
        } catch (NullPointerException e) {
            return false;
        }
    }

    private void updateAction() {
        int i = 2;
        if (this.isPreview || !batteryUpdate()) {
            this.SystemTimer = System.currentTimeMillis() - this.mNoViewedTimerGap;
            if (((float) (this.SystemTimer - this.alphaEventTimer)) > this.mLayoutMiddleTimer) {
                if (this.uAlpha <= 0.0f) {
                    increaseRotateIdx(true);
                    this.rotateLayerIdx++;
                    if (this.rotateLayerIdx > 3) {
                        this.rotateLayerIdx = 0;
                    }
                }
                this.uAlpha = (((float) (this.SystemTimer - this.alphaEventTimer)) - this.mLayoutMiddleTimer) / this.mLayoutSpeedTimer;
                if (this.uAlpha >= 1.0f) {
                    this.uAlpha = 1.0f;
                    if (((float) (this.SystemTimer - this.alphaEventTimer)) > this.mLayoutEndTimer) {
                        this.alphaEventTimer = this.SystemTimer;
                        increaseRotateIdx(false);
                    }
                }
            } else if (((float) (this.SystemTimer - this.alphaEventTimer)) > 0.0f) {
                this.uAlpha = (this.mLayoutSpeedTimer - ((float) (this.SystemTimer - this.alphaEventTimer))) / this.mLayoutSpeedTimer;
                if (this.uAlpha < 0.0f) {
                    this.uAlpha = 0.0f;
                }
            }
            if (this.mUnitPattern != 0 && this.mMaxRandomCnt == 0) {
                int i2 = this.mContext.getSharedPreferences("luminousdots", 0).getInt("unitCnt", 0) + 5;
                if (i2 != 0) {
                    if (i2 <= 2) {
                        i = 4;
                    } else if (i2 <= 4) {
                        i = 6;
                    } else if (i2 <= 5) {
                        i = 8;
                    } else if (i2 <= 6) {
                        i = 10;
                    } else if (i2 <= 8) {
                        i = 12;
                    } else if (i2 > 10) {
                        i = 5;
                    } else {
                        i = 14;
                    }
                }
                this.mMaxRandomCnt = i;
            }
            long currentTimeMillis = System.currentTimeMillis();
            if (this.mUnitPattern != 0 && this.mapRandomPattern.size() < this.mMaxRandomCnt && currentTimeMillis - this.createRandomPatternTimer > 2000) {
                createRandomPattern(this.mapRandomPattern.size());
                this.createRandomPatternTimer = currentTimeMillis - 1500;
            }
            if (!this.isStartRotate) {
                this.cameraPx += (this.arrTimeRotateXY[this.rotateTimerIdx][0] - this.cameraPx) * this.speedTimeRotate;
                this.cameraPy += (this.arrTimeRotateXY[this.rotateTimerIdx][1] - this.cameraPy) * this.speedTimeRotate;
            }
            if (Math.abs(this.arrTimeRotateXY[this.rotateTimerIdx][0] - this.cameraPx) <= 0.01f && Math.abs(this.arrTimeRotateXY[this.rotateTimerIdx][1] - this.cameraPy) <= 0.01f) {
                this.isStartRotate = true;
                this.cameraPx = this.arrTimeRotateXY[this.rotateTimerIdx][0];
                this.cameraPy = this.arrTimeRotateXY[this.rotateTimerIdx][1];
                this.rotateTimerIdx++;
                this.speedTimeRotate = 0.15f;
                if (this.rotateTimerIdx >= this.arrTimeRotateXY.length) {
                    this.rotateTimerIdx = 0;
                }
                this.currentHour = Calendar.getInstance().get(10);
            } else if (this.isStartRotate && Calendar.getInstance().get(10) != this.currentHour) {
                this.isStartRotate = false;
            }
        }
    }

    private void increaseRotateIdx(boolean z) {
        if (this.rotateLayerIdx < 4) {
            if (this.rotateLayerIdx % 2 == 0) {
                this.rotateIdxLeftUp++;
                if (this.rotateIdxLeftUp >= this.rotateArrIdx.length) {
                    this.rotateIdxLeftUp = 0;
                }
                this.rotateIdxRightDown++;
                if (this.rotateIdxRightDown >= this.rotateArrIdx.length) {
                    this.rotateIdxRightDown = 0;
                }
                this.rotateIdxLeftUp = checkRotateIdx(this.rotateIdxLeftUp, z);
                this.rotateIdxRightDown = checkRotateIdx(this.rotateIdxRightDown, z);
            } else {
                this.rotateIdxRightUp++;
                if (this.rotateIdxRightUp >= this.rotateArrIdx.length) {
                    this.rotateIdxRightUp = 0;
                }
                this.rotateIdxLeftDown++;
                if (this.rotateIdxLeftDown >= this.rotateArrIdx.length) {
                    this.rotateIdxLeftDown = 0;
                }
                this.rotateIdxRightUp = checkRotateIdx(this.rotateIdxRightUp, z);
                this.rotateIdxLeftDown = checkRotateIdx(this.rotateIdxLeftDown, z);
            }
            this.rotateIdxGlow = 1;
        }
    }

    private void initRotateIdx() {
        if (this.rotateLayerIdx < 4) {
            boolean z = ((float) (this.SystemTimer - this.alphaEventTimer)) < this.mLayoutMiddleTimer;
            if (this.rotateLayerIdx % 2 == 0) {
                this.rotateIdxLeftUp = checkRotateIdx(this.rotateIdxLeftUp, z);
                this.rotateIdxRightUp = checkRotateIdx(this.rotateIdxRightUp, !z);
                this.rotateIdxLeftDown = checkRotateIdx(this.rotateIdxLeftDown, z ? false : true);
                this.rotateIdxRightDown = checkRotateIdx(this.rotateIdxRightDown, z);
                return;
            }
            this.rotateIdxLeftUp = checkRotateIdx(this.rotateIdxLeftUp, !z);
            this.rotateIdxRightUp = checkRotateIdx(this.rotateIdxRightUp, z);
            this.rotateIdxLeftDown = checkRotateIdx(this.rotateIdxLeftDown, z);
            this.rotateIdxRightDown = checkRotateIdx(this.rotateIdxRightDown, z ? false : true);
        }
    }

    private int checkRotateIdx(int i, boolean z) {
        if ((z && i % 2 == 0) || (!z && i % 2 != 0)) {
            int i2 = i - 1;
            if (i2 < 0) {
                return this.rotateArrIdx.length - 1;
            }
            return i2;
        }
        return i;
    }

    private boolean batteryUpdate() {
        boolean z;
        if (Const.batteryLevel <= 15) {
            if (Const.uBatteryAlpha > this.batteryLv2Max) {
                Const.uBatteryAlpha -= 0.01f;
            }
            if (Const.uBatteryAlpha < this.batteryLv2Max) {
                Const.uBatteryAlpha = this.batteryLv2Max;
            }
            z = true;
        } else if (Const.batteryLevel <= 30) {
            if (Const.uBatteryAlpha > this.batteryLv1Max) {
                Const.uBatteryAlpha -= 0.01f;
                if (Const.uBatteryAlpha < this.batteryLv1Max) {
                    Const.uBatteryAlpha = this.batteryLv1Max;
                    z = true;
                }
                z = true;
            } else {
                if (Const.uBatteryAlpha < this.batteryLv1Max) {
                    Const.uBatteryAlpha += 0.01f;
                    if (Const.uBatteryAlpha > this.batteryLv1Max) {
                        Const.uBatteryAlpha = this.batteryLv1Max;
                        z = true;
                    }
                    z = true;
                }
                z = false;
            }
        } else {
            if (Const.batteryLevel > 30) {
                if (Const.uBatteryAlpha < 1.0f) {
                    Const.uBatteryAlpha += 0.01f;
                    z = true;
                } else {
                    z = false;
                }
                if (Const.uBatteryAlpha > 1.0f) {
                    Const.uBatteryAlpha = 1.0f;
                }
            }
            z = false;
        }
        if (!z && this.isBatteryChanged) {
            this.mNoViewedTimerGap += System.currentTimeMillis() - this.batteryUpdateTimer;
            this.isBatteryChanged = false;
        } else if (z) {
            if (!this.isBatteryChanged) {
                this.batteryUpdateTimer = System.currentTimeMillis();
            }
            this.isBatteryChanged = true;
        }
        if (this.isPreview) {
            return false;
        }
        return z;
    }

    public void setbatteryLvMax(int i) {
        switch (i) {
            case 0:
                if (this.mDotAmount >= 10) {
                    this.batteryLv2Max = 0.3f;
                    this.batteryLv1Max = 0.6f;
                    return;
                } else if (this.mDotAmount >= 5) {
                    this.batteryLv2Max = 0.4f;
                    this.batteryLv1Max = 0.6f;
                    return;
                } else {
                    this.batteryLv2Max = 0.5f;
                    this.batteryLv1Max = 0.7f;
                    return;
                }
            default:
                if (this.mDotAmount >= 5) {
                    this.batteryLv2Max = 0.4f;
                    this.batteryLv1Max = 0.6f;
                    return;
                }
                this.batteryLv2Max = 0.6f;
                this.batteryLv1Max = 0.7f;
                return;
        }
    }

    public boolean onDrawFrame(GL10 gl10) {
        Log.d("LuminousDots", "onDrawFrame called, isVisible=" + this.isVisible + ", isSurfaceSettingOver=" + this.isSurfaceSettingOver + ", isPreview=" + this.isPreview);
        Log.d("LuminousDots", "Const.isSurfaceClear=" + Const.isSurfaceClear + ", isScreenOff=" + this.isScreenOff);

        if (!this.isVisible || Const.isSurfaceClear) {
            Const.isSurfaceClear = false;
            this.isDrawingOver = true;
            Log.d("LuminousDots", "Skipping draw: not visible or surface clear");
            return false;
        }

        if (this.isScreenOff && !this.isPreview) {
            Log.d("LuminousDots", "Screen is off and not in preview mode");
            if (!this.isSurfaceSettingOver) {
                visible();
                this.mNoViewedTimerGap += System.currentTimeMillis() - this.drawWaitingTimer;
                this.isDrawingOver = true;
                return false;
            }
            if (this.mGlowAlpha <= 1.0f) {
                this.mGlowAlpha += 0.01f;
            }
            if (this.mGlowAlpha > 0.5f && this.uAlpha > 0.0f) {
                this.uAlpha -= 0.012f;
            }
            float f = this.uAlpha;
            this.mBgAlphaLeftDown = f;
            this.mBgAlphaRightUp = f;
            float f2 = 1.0f - this.uAlpha;
            this.mBgAlphaRightDown = f2;
            this.mBgAlphaLeftUp = f2;
            if (this.uAlpha < 0.0f) {
                this.isScreenOff = false;
                this.mNoViewedTimerGap = System.currentTimeMillis() - this.SystemTimer;
                this.batteryUpdateTimer = System.currentTimeMillis();
                this.alphaEventTimer = System.currentTimeMillis() - this.mNoViewedTimerGap;
                this.createRandomPatternTimer = System.currentTimeMillis();
            }
            GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, Const.uBatteryAlpha);
        } else if (!this.isSurfaceSettingOver) {
            Log.d("LuminousDots", "Surface not set, calling visible()");
            visible();
            this.isDrawingOver = true;
            return false;
        } else {
            updateAction();
            if (this.rotateLayerIdx % 2 == 0) {
                this.mBgAlphaLeftUp = this.uAlpha;
                this.mBgAlphaRightDown = this.uAlpha;
            } else {
                this.mBgAlphaRightUp = this.uAlpha;
                this.mBgAlphaLeftDown = this.uAlpha;
            }
            this.mGlowAlpha = 1.0f;
        }

        GLES20.glClear(16640);
        int error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            Log.e("LuminousDots", "OpenGL Error after glClear: " + error);
        }

        GLES20.glUseProgram(this.mProgramObject);
        error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            Log.e("LuminousDots", "OpenGL Error after glUseProgram: " + error);
        }

        if (this.screenLockGap > 0.0f) {
            KeyguardManager keyguardManager = (KeyguardManager) this.mContext.getSystemService("keyguard");
            if (!keyguardManager.inKeyguardRestrictedInputMode()) {
                this.screenLockGap -= 1.0f;
            }
            keyguardManager.exitKeyguardSecurely(null);
        }

        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 769);
        error = GLES20.glGetError();
        if (error != GLES20.GL_NO_ERROR) {
            Log.e("LuminousDots", "OpenGL Error after glEnable/glBlendFunc: " + error);
        }

        switch (this.mShape) {
            case 0:
                GLES20.glActiveTexture(33984);
                if (this.mColorState == 0) {
                    GLES20.glBindTexture(3553, this.mObjTexId0);
                }
                error = GLES20.glGetError();
                if (error != GLES20.GL_NO_ERROR) {
                    Log.e("LuminousDots", "OpenGL Error after glBindTexture: " + error);
                }
                break;
            case 1:
                GLES20.glActiveTexture(33984);
                GLES20.glBindTexture(3553, this.mObjTexId1);
                break;
            case 2:
                GLES20.glActiveTexture(33984);
                GLES20.glBindTexture(3553, this.mObjTexId2);
                break;
        }
        GLES20.glUniform1i(SmallGLUT.mObjTexLoc, 0);
        if (this.mColorState == 1) {
            GLES20.glUniform4f(mColorLoc, 0.031f, 0.07f, 0.0f, 1.0f);
        } else if (this.mColorState == 0) {
            GLES20.glUniform4f(mColorLoc, 0.015f, 0.027f, 0.055f, 1.0f);
        } else if (this.mColorState == 2) {
            GLES20.glUniform4f(mColorLoc, 0.094f, 0.05f, 0.008f, 1.0f);
        }
        switch (this.mColorState) {
            case 1:
                i = (int) (this.yMaxOffset * 0.7f);
                i2 = (int) ((-this.yMaxOffset) * 0.55f);
                i3 = this.yMaxOffset / 5;
                i4 = this.yMaxOffset / 4;
                break;
            case 2:
                i = (int) (this.yMaxOffset * 0.7f);
                i2 = (int) ((-this.yMaxOffset) * 0.55f);
                i3 = this.yMaxOffset / 5;
                i4 = (int) (this.yMaxOffset / 4.5f);
                break;
            default:
                i2 = (int) ((-this.yMaxOffset) * 0.3f);
                i = (int) (this.yMaxOffset * 0.5f);
                i3 = (int) (this.yMaxOffset / 2.5f);
                i4 = this.yMaxOffset / 2;
                break;
        }
        if (!this.isPreview) {
            if (mHeight >= mWidth) {
                GLES20.glUniform1f(mGradiantDownStartLoc, i2 - this.screenLockGap);
                GLES20.glUniform1f(mGradiantUpStartLoc, i);
                GLES20.glUniform1f(mGradiantGapUpLoc, i3);
                GLES20.glUniform1f(mGradiantGapDownLoc, i4);
            } else {
                GLES20.glUniform1f(mGradiantDownStartLoc, (-this.yMaxOffset) / 3.25f);
                GLES20.glUniform1f(mGradiantUpStartLoc, this.yMaxOffset * 0.35f);
                GLES20.glUniform1f(mGradiantGapUpLoc, this.yMaxOffset / ((this.yMaxOffset - 240) / 120));
                GLES20.glUniform1f(mGradiantGapDownLoc, this.yMaxOffset / ((this.yMaxOffset - 240) / 120));
            }
        } else {
            GLES20.glUniform1f(mGradiantDownStartLoc, (-this.yMaxOffset) * 2);
            GLES20.glUniform1f(mGradiantUpStartLoc, this.yMaxOffset * 2);
            GLES20.glUniform1f(mGradiantGapUpLoc, 0.0f);
            GLES20.glUniform1f(mGradiantGapDownLoc, 0.0f);
        }
        float f3 = this.halfLayoutSize * this.mScale;
        GLES20.glEnable(3089);
        GLES20.glScissor(0, 0, mWidth, mHeight);
        GLES20.glUniform1i(mIsGradiantLoc, 0);
        if (this.isPreview) {
            GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, 1.0f);
        } else {
            GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, Const.uBatteryAlpha);
        }
        if (this.mMUpPattern != null && this.mBgAlphaLeftUp > 0.0f) {
            GLES20.glUniform1f(mAlphaLoc, this.mBgAlphaLeftUp);
            this.mMUpPattern.setTransration((-f3) / 2.0f, f3, 0.0f);
            this.mMUpPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][0]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][0]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][0]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][0]][3]);
            this.mMUpPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMUpPattern != null && ((!this.isScreenOff || this.isPreview) && 1.0f - this.mBgAlphaLeftUp > 0.0f)) {
            GLES20.glUniform1f(mAlphaLoc, 1.0f - this.mBgAlphaLeftUp);
            this.mMUpPattern.setTransration((-f3) / 2.0f, f3, 0.0f);
            this.mMUpPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][1]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][1]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][1]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftUp][1]][3]);
            this.mMUpPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMDownPattern != null && ((!this.isScreenOff || this.isPreview) && this.mBgAlphaRightUp > 0.0f)) {
            GLES20.glUniform1f(mAlphaLoc, this.mBgAlphaRightUp);
            this.mMDownPattern.setTransration(f3 / 2.0f, f3, 0.0f);
            this.mMDownPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][0]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][0]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][0]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][0]][3]);
            this.mMDownPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMDownPattern != null && 1.0f - this.mBgAlphaRightUp > 0.0f) {
            GLES20.glUniform1f(mAlphaLoc, 1.0f - this.mBgAlphaRightUp);
            this.mMDownPattern.setTransration(f3 / 2.0f, f3, 0.0f);
            this.mMDownPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][1]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][1]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][1]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxRightUp][1]][3]);
            this.mMDownPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMDownPattern != null && ((!this.isScreenOff || this.isPreview) && this.mBgAlphaLeftDown > 0.0f)) {
            GLES20.glUniform1f(mAlphaLoc, this.mBgAlphaLeftDown);
            this.mMDownPattern.setTransration((-f3) / 2.0f, -f3, 0.0f);
            this.mMDownPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][0]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][0]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][0]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][0]][3]);
            this.mMDownPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMDownPattern != null && 1.0f - this.mBgAlphaLeftDown > 0.0f) {
            GLES20.glUniform1f(mAlphaLoc, 1.0f - this.mBgAlphaLeftDown);
            this.mMDownPattern.setTransration((-f3) / 2.0f, -f3, 0.0f);
            this.mMDownPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][1]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][1]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][1]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxLeftDown][1]][3]);
            this.mMDownPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMUpPattern != null && this.mBgAlphaRightDown > 0.0f) {
            GLES20.glUniform1f(mAlphaLoc, this.mBgAlphaRightDown);
            this.mMUpPattern.setTransration(f3 / 2.0f, -f3, 0.0f);
            this.mMUpPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][0]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][0]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][0]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][0]][3]);
            this.mMUpPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMUpPattern != null && ((!this.isScreenOff || this.isPreview) && 1.0f - this.mBgAlphaRightDown > 0.0f)) {
            GLES20.glUniform1f(mAlphaLoc, 1.0f - this.mBgAlphaRightDown);
            this.mMUpPattern.setTransration(f3 / 2.0f, -f3, 0.0f);
            this.mMUpPattern.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][1]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][1]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][1]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxRightDown][1]][3]);
            this.mMUpPattern.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy);
        }
        if (this.mMUpPattern != null) {
            this.mMUpPattern.startMotionThread(this.SystemTimer);
        }
        if (this.mMDownPattern != null) {
            this.mMDownPattern.startMotionThread(this.SystemTimer);
        }
        GLES20.glUniform1f(mAlphaLoc, 1.0f);
        if ((!this.isScreenOff || this.isPreview) && this.mUnitPattern != 0) {
            synchronized (this.mapRandomPattern) {
                for (Integer num : this.mapRandomPattern.keySet()) {
                    try {
                        RandomModel randomModel = this.mapRandomPattern.get(num);
                        if (randomModel != null) {
                            randomModel.setRotateAng(this.rotateType[this.rotateArrIdx[0][0]][0], this.rotateType[this.rotateArrIdx[0][0]][1], this.rotateType[this.rotateArrIdx[0][0]][2], this.rotateType[this.rotateArrIdx[0][0]][3]);
                            randomModel.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy, Const.mSpeedTimer);
                            if (randomModel.isEventEnd && this.patternThreadList.get(num) == null) {
                                createRandomPattern(num.intValue());
                            } else {
                                randomModel.startMotionThread(this.SystemTimer);
                            }
                        }
                    } catch (ConcurrentModificationException e) {
                        Log.e("LuminusDots", "Drawing random pattern", e);
                    }
                }
            }
        }
        updateRandomPattern();
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mGlowTexId0);
        GLES20.glActiveTexture(33985);
        GLES20.glBindTexture(3553, this.mGlowTexId1);
        GLES20.glActiveTexture(33986);
        GLES20.glBindTexture(3553, this.mGlowTexId2);
        synchronized (this.mGlowList) {
            for (Integer num2 : this.mGlowList.keySet()) {
                try {
                    glow = this.mGlowList.get(num2);
                } catch (ConcurrentModificationException e2) {
                    Log.e("LuminusDots", "Drawing glow", e2);
                }
                if (glow != null) {
                    glow.startMotionThread(this.SystemTimer);
                    GLES20.glUniform1f(mAlphaLoc, this.mGlowAlpha);
                    glow.setRotateAng(this.rotateType[this.rotateArrIdx[this.rotateIdxGlow][0]][0], this.rotateType[this.rotateArrIdx[this.rotateIdxGlow][0]][1], this.rotateType[this.rotateArrIdx[this.rotateIdxGlow][0]][2], this.rotateType[this.rotateArrIdx[this.rotateIdxGlow][0]][3]);
                    glow.draw(this.mIndicsBuffer, 0, this.mScale, j, this.cameraPx, this.cameraPy, this.mShape);
                }
            }
        }
        GLES20.glUniform1i(mIsGradiantLoc, 1);
        GLES20.glUniform1f(mAlphaLoc, 1.0f);
        if (this.mGradiationMask != null) {
            this.mGradiationMask.setRotateAng(this.rotateType[this.rotateArrIdx[0][1]][0], this.rotateType[this.rotateArrIdx[0][1]][1], this.rotateType[this.rotateArrIdx[0][1]][2], this.rotateType[this.rotateArrIdx[0][1]][3]);
            if (mWidth > mHeight) {
                this.mGradiationMask.setTransration(-this.xMaxOffset, this.yMaxOffset / 2, 0.0f);
                this.mGradiationMask.draw(this.mIndicsBuffer, 2, 1.0f, j, 0.0f, 50.0f);
                this.mGradiationMask.setTransration(-this.xMaxOffset, this.yMaxOffset / 4, 0.0f);
                this.mGradiationMask.draw(this.mIndicsBuffer, 0, 1.0f, j, 0.0f, 50.0f);
                this.mGradiationMask.setTransration(-this.xMaxOffset, (-this.yMaxOffset) / 5, 0.0f);
                this.mGradiationMask.draw(this.mIndicsBuffer, 1, 1.0f, j, 0.0f, 50.0f);
            } else {
                this.mGradiationMask.setTransration(-this.xMaxOffset, this.yMaxOffset / 1.518f, 0.0f);
                this.mGradiationMask.draw(this.mIndicsBuffer, 2, 1.0f, j, 0.0f, 50.0f);
                if (this.mColorState == 0) {
                    this.mGradiationMask.setTransration(-this.xMaxOffset, this.yMaxOffset / 2.18f, 0.0f);
                    this.mGradiationMask.draw(this.mIndicsBuffer, 0, 1.0f, j, 0.0f, 50.0f);
                    this.mGradiationMask.setTransration(-this.xMaxOffset, (-this.yMaxOffset) / 8.9f, 0.0f);
                    this.mGradiationMask.draw(this.mIndicsBuffer, 1, 1.0f, j, 0.0f, 50.0f);
                } else {
                    this.mGradiationMask.setTransration(-this.xMaxOffset, this.yMaxOffset / 2.18f, 0.0f);
                    this.mGradiationMask.draw(this.mIndicsBuffer, 0, 1.0f, j, 0.0f, 50.0f);
                    this.mGradiationMask.setTransration(-this.xMaxOffset, (-this.yMaxOffset) / 2.999f, 0.0f);
                    this.mGradiationMask.draw(this.mIndicsBuffer, 1, 1.0f, j, 0.0f, 50.0f);
                }
            }
        }
        GLES20.glDisable(3089);
        if (!this.isVisible && !this.isPreview) {
            this.isDrawingOver = true;
            return false;
        }
        long currentTimeMillis2 = System.currentTimeMillis() - currentTimeMillis;
        if (targetFrameInterval - currentTimeMillis2 > this.frame) {
            try {
                Thread.sleep(targetFrameInterval - currentTimeMillis2);
            } catch (InterruptedException e3) {
            }
        }
        this.isDrawingOver = true;
        return true;
    }

    private void updateRandomPattern() {
        synchronized (this.patternThreadList) {
            for (Integer num : this.patternThreadList.keySet()) {
                try {
                    RandomPatternThread randomPatternThread = this.patternThreadList.get(num);
                    if (randomPatternThread != null && !randomPatternThread.isRunning) {
                        randomPatternThread.interrupt();
                        this.patternThreadList.remove(num);
                    }
                    if (randomPatternThread != null) {
                        randomPatternThread.SystemTimer = this.SystemTimer;
                    }
                } catch (ConcurrentModificationException e) {
                    Log.e("LuminusDots", "Update random pattern ", e);
                }
            }
        }
    }

    public void deleteAllPatternThread() {
        if (this.patternThreadList != null) {
            for (Integer num : this.patternThreadList.keySet()) {
                RandomPatternThread randomPatternThread = null;
                try {
                    randomPatternThread = this.patternThreadList.get(num);
                } catch (ConcurrentModificationException e) {
                    Log.e("LuminusDots", "Delete random pattern thread. ", e);
                }
                if (randomPatternThread == null) {
                    break;
                }
                randomPatternThread.interrupt();
                this.patternThreadList.remove(num);
            }
            this.patternThreadList.clear();
        }
    }

    public void deleteAllRandomPattern() {
        if (this.mapRandomPattern != null) {
            Iterator<Integer> it = this.mapRandomPattern.keySet().iterator();
            while (it.hasNext()) {
                RandomModel randomModel = null;
                try {
                    randomModel = this.mapRandomPattern.get(it.next());
                } catch (ConcurrentModificationException e) {
                    Log.e("LuminusDots", "Drawing glow", e);
                }
                if (randomModel == null) {
                    break;
                }
                randomModel.mGraphicCell.removeBuffer();
                randomModel.stopMotionThread();
                it.remove();
            }
            this.mapRandomPattern.clear();
        }
    }

    private void createRandomPattern(int i) {
        float f;
        int i3;
        int i4;
        int i5;
        int i6;
        int randomIntNum = getRandomIntNum(0, this.mUnitPattern == 1 ? 2 : 4);
        int randomIntNum2 = getRandomIntNum(0, this.mConstGraphic.objColor.length - 1);
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences("luminousdots", 0);
        int i7 = sharedPreferences.getInt("scaleRate", 0) + 5;
        int speedLevel = sharedPreferences.getInt("speedRate", 0) + 5;
        if (speedLevel >= 6) {
            f = ((speedLevel * 9) + 80) / 100.0f;
        } else {
            f = ((speedLevel * 8) + 80) / 100.0f;
        }
        RandomPatternAttr randomPatternAttr = new RandomPatternAttr(i, this.mapRandomPattern, this.mConstGraphic, 32, 3, randomIntNum, randomIntNum2, this.mShape, this.mDotAmount, f);
        randomPatternAttr.colorTheme = this.mColorState;
        randomPatternAttr.colorIdx = randomIntNum2;
        if (mWidth <= mHeight) {
            i5 = i7 + 0;
            i6 = 30 - i7;
            i3 = i7 - 5;
            i4 = 30 - i7;
        } else {
            i3 = i7 + 0;
            i4 = 30 - i7;
            i5 = i7 - 5;
            i6 = 30 - i7;
        }
        randomPatternAttr.offsetX = getRandomIntNum(i5, i6);
        randomPatternAttr.offsetY = getRandomIntNum(i3, i4);
        if (this.mUnitPattern == 1) {
            if (randomIntNum < 1) {
                randomPatternAttr.offsetY = i3;
            } else {
                randomPatternAttr.offsetX = i5;
            }
        }
        randomPatternAttr.alphaLv = 3;
        randomPatternAttr.minusSpeed = 6500;
        randomPatternAttr.nextTime = 10;
        randomPatternAttr.startTime = getRandomIntNum(100, 1000);
        randomPatternAttr.isReverse = getRandomIntNum(0, 2) == 0;
        RandomPatternThread randomPatternThread = new RandomPatternThread(randomPatternAttr);
        try {
            randomPatternThread.SystemTimer = this.SystemTimer;
            randomPatternThread.start();
        } catch (RejectedExecutionException e) {
            e.printStackTrace();
        }
        this.patternThreadList.put(Integer.valueOf(i), randomPatternThread);
    }

    public void onScreenOffEvent() {
        this.isScreenOff = true;
        motionInit();
    }

    private void motionInit() {
        this.SystemTimer = System.currentTimeMillis();
        this.mBgAlphaLeftDown = 0.0f;
        this.mBgAlphaRightUp = 0.0f;
        this.mBgAlphaRightDown = 1.0f;
        this.mBgAlphaLeftUp = 1.0f;
        this.mGlowAlpha = 0.0f;
        this.mPatternAlpha = 0.0f;
        this.mNoViewedTimerGap = 0L;
        this.alphaEventTimer = 0L;
        this.uAlpha = 1.0f;
        this.rotateIdxGlow = 1;
        this.rotateIdxRightDown = 1;
        this.rotateIdxLeftDown = 1;
        this.rotateIdxRightUp = 1;
        this.rotateIdxLeftUp = 1;
        this.rotateLayerIdx = 4;
        Const.batteryLevel = 40;
        if (Const.batteryLevel <= 15) {
            Const.uBatteryAlpha = this.batteryLv2Max;
        } else if (Const.batteryLevel <= 30) {
            Const.uBatteryAlpha = this.batteryLv1Max;
        } else {
            Const.uBatteryAlpha = 1.0f;
        }
        this.screenLockGap = Const.diagonalXY * 0.1f;
        GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, Const.uBatteryAlpha);
    }

    public void visible() {
        int i;
        int i2;
        Glow glow = null;
        WallpaperManager wallpaperManager = WallpaperManager.getInstance(this.mContext);
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        mWidth = windowManager.getDefaultDisplay().getWidth();
        mHeight = windowManager.getDefaultDisplay().getHeight();
        if (mWidth <= 0 || mHeight <= 0) {
            return;
        }
        this.xMaxOffset = wallpaperManager.getDesiredMinimumWidth();
        this.yMaxOffset = wallpaperManager.getDesiredMinimumHeight();
        float f = ((float) mWidth) / ((float) mHeight);
        if (this.xMaxOffset <= mWidth) {
            this.xMaxOffset = mWidth;
        }
        if (this.yMaxOffset <= mHeight) {
            this.yMaxOffset = mHeight;
        }
        if (this.xMaxOffset > this.yMaxOffset) {
            i = this.xMaxOffset;
        } else {
            i = this.yMaxOffset;
        }
        Matrix.frustumM(mProjMatrix, 0, -f, f, -1.0f, 1.0f, 1.4f, i + 100);
        deleteAllRandomPattern();
        this.createRandomPatternTimer = System.currentTimeMillis();
        deleteAllPatternThread();
        SharedPreferences sharedPreferences = this.mContext.getSharedPreferences("luminousdots", 0);
        int parseInt = Integer.parseInt(sharedPreferences.getString("shapeRate", "0"));
        int parseInt2 = Integer.parseInt(sharedPreferences.getString("selectColor", "0"));
        this.mScale = (((sharedPreferences.getInt("scaleRate", 0) + 5) * 17) + 85) / 88.0f;
        this.mRandomArea = sharedPreferences.getInt("scaleRate", 0) + 5;
        float f2 = (((sharedPreferences.getInt("speedRate", 0) + 5) * 13) + 60) / 100.0f;
        Const.mSpeedTimer = (10 - (sharedPreferences.getInt("speedRate", 0) + 5)) * 650;
        this.mRandomPatternSpeed = (-sharedPreferences.getInt("speedRate", 0)) < 0 ? ((-sharedPreferences.getInt("speedRate", 0)) * 4) + 80 : ((-sharedPreferences.getInt("speedRate", 0)) * 6) + 80;
        int i3 = sharedPreferences.getInt("unitCnt", 0) + 5;
        if (i3 == 0) {
            i2 = 2;
        } else if (i3 <= 2) {
            i2 = 3;
        } else if (i3 <= 4) {
            i2 = 4;
        } else if (i3 <= 5) {
            i2 = 5;
        } else if (i3 <= 6) {
            i2 = 7;
        } else if (i3 <= 8) {
            i2 = 10;
        } else {
            i2 = i3 <= 10 ? 14 : 5;
        }
        int parseInt3 = Integer.parseInt(sharedPreferences.getString("unitPattern", "0"));
        if (parseInt3 > 2) {
            parseInt3 = 0;
        }
        this.mConstGraphic.setMapRandomObjShape(parseInt3);
        if (i3 != this.mDotAmount || this.mShape != parseInt || parseInt2 != this.mColorState || i != Const.diagonalXY) {
            this.needUpdateConst = true;
            Const.diagonalXY = i;
        }
        if (i3 != this.mDotAmount) {
            this.mDotAmount = i3;
            if (!this.isPreview) {
                onScreenOffEvent();
            }
        }
        this.mUnitPattern = parseInt3;
        this.mShape = parseInt;
        Const.mSpeed = f2;
        float f3 = (((sharedPreferences.getInt("speedRate", 0) + 5) * 4) + 60) / 100.0f;
        this.mLayoutSpeedTimer = 5000.0f / f3;
        this.mLayoutMiddleTimer = 5500.0f / f3;
        this.mLayoutEndTimer = 11000.0f / f3;
        this.mMaxRandomCnt = i2;
        if (this.mColorState != parseInt2) {
            this.mColorState = parseInt2;
        }
        if (this.mMUpPattern == null || this.mMDownPattern == null || this.mGradiationMask == null) {
            this.mMUpPattern = new Model(this.mConstGraphic, 32, 1);
            this.mMDownPattern = new Model(this.mConstGraphic, 32, 1);
            this.mGradiationMask = new Model(this.mConstGraphic, 1, 3);
            this.needUpdateConst = true;
        }
        if (this.needUpdateConst && !createConst()) {
            this.needUpdateConst = true;
            return;
        }
        Const.batteryLevel = 40;
        if (Const.batteryLevel <= 15) {
            Const.uBatteryAlpha = this.batteryLv2Max;
        } else if (Const.batteryLevel <= 30) {
            Const.uBatteryAlpha = this.batteryLv1Max;
        } else {
            Const.uBatteryAlpha = 1.0f;
        }
        GLES20.glUniform1f(SmallGLUT.mBatteryAlphaLoc, Const.uBatteryAlpha);
        setbatteryLvMax(this.mColorState);
        this.mMUpPattern.setMotionThread(0, Const.mSpeed, Const.mSpeedTimer);
        this.mMDownPattern.setMotionThread(0, Const.mSpeed, Const.mSpeedTimer);
        for (Integer num : this.mGlowList.keySet()) {
            try {
                glow = this.mGlowList.get(num);
            } catch (ConcurrentModificationException e) {
                Log.e("LuminusDots", "Drawing glow", e);
            }
            if (glow == null) {
                break;
            }
            glow.setMotionThread(0, Const.mSpeed, Const.mSpeedTimer);
        }
        float[] initObjAttr = this.mGradiationMask.mGraphicCell.getInitObjAttr(0.0f, 0.0f, 0.0f, 1.0f);
        if (mWidth > mHeight) {
            this.mGradiationMask.mGraphicCell.oneDotSetting(0, 0, initObjAttr, this.xMaxOffset * 2, (int) (this.yMaxOffset / 2.225f), false);
            this.mGradiationMask.mGraphicCell.oneDotSetting(0, 2, initObjAttr, this.xMaxOffset * 2, this.yMaxOffset / 4, false);
        } else {
            if (this.mColorState == 0) {
                this.mGradiationMask.mGraphicCell.oneDotSetting(0, 0, initObjAttr, this.xMaxOffset * 2, (int) (this.yMaxOffset / 1.75f), false);
            } else {
                this.mGradiationMask.mGraphicCell.oneDotSetting(0, 0, initObjAttr, this.xMaxOffset * 2, (int) (this.yMaxOffset / 1.26f), false);
            }
            this.mGradiationMask.mGraphicCell.oneDotSetting(0, 2, initObjAttr, this.xMaxOffset * 2, this.yMaxOffset / 5, false);
        }
        this.mGradiationMask.mGraphicCell.oneDotSetting(0, 1, initObjAttr, this.xMaxOffset * 2, (int) (this.yMaxOffset / 1.75f), false);
        this.createRandomPatternTimer = System.currentTimeMillis();
        initRotateIdx();
        this.isSurfaceSettingOver = true;
    }

    public void invisible(boolean z) {
        Glow glow = null;
        this.needUpdateConst = false;
        this.isSurfaceSettingOver = false;
        deleteAllPatternThread();
        deleteAllRandomPattern();
        if (z) {
            if (this.mMUpPattern != null) {
                this.mMUpPattern.stopMotionThread();
            }
            if (this.mMDownPattern != null) {
                this.mMDownPattern.stopMotionThread();
            }
            if (this.mGlowList != null) {
                for (Integer num : this.mGlowList.keySet()) {
                    try {
                        glow = this.mGlowList.get(num);
                    } catch (ConcurrentModificationException e) {
                        Log.e("LuminusDots", "Drawing glow", e);
                    }
                    if (glow == null) {
                        break;
                    }
                    glow.stopMotionThread();
                }
            }
            Const.resourceDeleted = true;
        }
    }

    public void release() {
        Glow glow = null;
        deleteAllRandomPattern();
        deleteAllPatternThread();
        if (this.mIndicsBuffer != null) {
            this.mIndicsBuffer.clear();
            this.mIndicsBuffer = null;
        }
        if (this.mMUpPattern != null && this.mMUpPattern.mGraphicCell != null) {
            this.mMUpPattern.stopMotionThread();
            this.mMUpPattern.mGraphicCell.removeBuffer();
        }
        if (this.mMDownPattern != null && this.mMDownPattern.mGraphicCell != null) {
            this.mMDownPattern.stopMotionThread();
            this.mMDownPattern.mGraphicCell.removeBuffer();
        }
        if (this.mGlowList != null) {
            Iterator<Integer> it = this.mGlowList.keySet().iterator();
            while (it.hasNext()) {
                try {
                    glow = this.mGlowList.get(it.next());
                } catch (ConcurrentModificationException e) {
                    Log.e("LuminusDots", "Drawing glow", e);
                }
                if (glow == null) {
                    break;
                }
                glow.mGraphicCell.removeBuffer();
                glow.stopMotionThread();
                it.remove();
            }
            this.mGlowList.clear();
        }
        if (this.mGradiationMask != null && this.mGradiationMask.mGraphicCell != null) {
            this.mGradiationMask.mGraphicCell.removeBuffer();
        }
        this.mMUpPattern = null;
        this.mMDownPattern = null;
        this.mGradiationMask = null;
        Const.resourceDeleted = true;
        this.isScreenOff = true;
        this.isVisible = false;
    }
}
