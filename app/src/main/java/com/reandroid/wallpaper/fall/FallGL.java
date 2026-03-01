package com.reandroid.wallpaper.fall;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.settings.WallpaperSettings;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.Random;

/* loaded from: classes.dex */
public class FallGL extends GLESScene {
    private static final int DEFAULT_LEAVES_COUNT = 14;
    private static final int DEFAULT_RANDOM_DROPS = 10;
    private static final int DEFAULT_WATER_MESH_DROPS = 10;
    private static final float LEAF_SIZE = 0.55f;
    private static final int MESH_RESOLUTION = 48;
    private static final float RIPPLE_SPEED = 0.3f;
    private static final String TAG = "FallGL";
    private int mAlphaHandle;
    private float mBackgroundScale;
    private int mColorHandle;
    private float mDeltaTime;
    private Drop[] mDrops;
    private int mFrameCount;
    private boolean mGLInitialized;
    private float mGlHeight;
    private float mGlWidth;
    private boolean mInitialized;
    private int mLastLeafCount;
    private long mLastTimeMs;
    private int mLastWaterDropCount;
    private int mLeafCount;
    private int[] mLeafTextures;
    private Leaf[] mLeaves;
    private float[] mMVPMatrix;
    private int mMatrixHandle;
    private int mMeshHeight;
    private int mMeshWidth;
    private float[] mModelMatrix;
    private int mPositionHandle;
    private int mProgram;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private float mRippleTime;
    private int mRiverbedTexture;
    private int mRotate;
    private int mSamplerHandle;
    private int mTexCoordHandle;
    private float[] mViewMatrix;
    private int mWaterDropCount;
    private Drop[] mWaterDrops;
    private int mWaterMeshIndexCount;
    private short[] mWaterMeshIndices;
    private FloatBuffer mWaterMeshTexCoordBuffer;
    private float[] mWaterMeshTexCoordsBase;
    private FloatBuffer mWaterMeshVertexBuffer;
    private int mWaterMeshVertexCount;
    private float[] mWaterMeshVertices;
    private float mXOffset;

    private static class Leaf {
        float altitude;
        float angle;
        float deltaX;
        float deltaY;
        int leafTextureIndex;
        boolean rippled;
        float scale;
        float spin;
        float x;
        float y;

        private Leaf() {
        }

        void init(Random random, int i, boolean z) {
            this.leafTextureIndex = random.nextInt(i);
            this.x = (random.nextFloat() - 0.5f) * 4.0f;
            this.y = (random.nextFloat() - 0.5f) * 3.333f;
            this.scale = (random.nextFloat() * 0.1f) + 0.4f;
            this.angle = random.nextFloat() * 360.0f;
            this.spin = (random.nextFloat() - 0.5f) * 0.016f;
            this.altitude = z ? 0.7f : -1.0f;
            this.deltaX = (random.nextFloat() - 0.5f) * 0.02f;
            this.deltaY = -((random.nextFloat() * 0.008f) + 0.036f);
            this.rippled = !z;
        }
    }

    private static class Drop {
        float ampE;
        float ampS;
        float spread;
        float x;
        float y;

        private Drop() {
        }

        void init() {
            this.ampS = 0.0f;
            this.ampE = 0.0f;
            this.spread = 1.0f;
        }

        void update(float f) {
            float f2 = this.ampS;
            if (f2 > 0.0f) {
                this.spread = this.spread + (f * 30.0f);
                this.ampE = (f2 * ((float) Math.exp(this.spread * (-0.02f)))) / ((this.spread * 0.01f) + 1.0f);
            }
        }
    }

    public FallGL(int i, int i2) {
        super(i, i2);
        this.mRandom = new Random();
        this.mLeafCount = 14;
        this.mLastLeafCount = 14;
        this.mProjectionMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mFrameCount = 0;
        this.mXOffset = 0.5f;
        this.mRotate = 0;
        this.mGlWidth = 2.0f;
        this.mGlHeight = 3.333f;
        this.mBackgroundScale = 0.75f;
        this.mRippleTime = 0.0f;
        this.mWaterDropCount = 10;
        this.mLastWaterDropCount = 10;
        this.mLastTimeMs = System.currentTimeMillis();
        Log.d(TAG, "FallGL创建: " + i + "x" + i2);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        Log.d(TAG, "onCreate()调用, mResources=" + this.mResources + ", 宽度=" + this.mWidth + ", 高度=" + this.mHeight);
        prepareNonGLResources();
        if (this.mResources == null) {
            Log.w(TAG, "onCreate: 资源为空，GL初始化将在GL线程上下文就绪时执行");
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        int[] iArr = this.mLeafTextures;
        if (iArr != null && iArr.length > 0) {
            GLES20.glDeleteTextures(iArr.length, iArr, 0);
            this.mLeafTextures = null;
        }
        int i = this.mRiverbedTexture;
        if (i != 0) {
            GLES20.glDeleteTextures(1, new int[]{i}, 0);
            this.mRiverbedTexture = 0;
        }
        int i2 = this.mProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
            this.mProgram = 0;
        }
        this.mWaterMeshVertexBuffer = null;
        this.mWaterMeshTexCoordBuffer = null;
        this.mGLInitialized = false;
    }

    private void prepareNonGLResources() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        int fallLeafCount = WallpaperSettings.getFallLeafCount(14);
        this.mLeafCount = fallLeafCount;
        this.mLastLeafCount = fallLeafCount;
        this.mLeaves = new Leaf[fallLeafCount];
        int i = 0;
        while (true) {
            if (i >= this.mLeafCount) {
                break;
            }
            this.mLeaves[i] = new Leaf();
            this.mLeaves[i].init(this.mRandom, getLeafTextureCount(), false);
            i++;
        }
        Log.d(TAG, "初始化" + this.mLeafCount + "片叶子");
        this.mDrops = new Drop[10];
        for (int i2 = 0; i2 < 10; i2++) {
            this.mDrops[i2] = new Drop();
            this.mDrops[i2].init();
        }
        Log.d(TAG, "初始化10个水滴");
        this.mRotate = this.mWidth > this.mHeight ? 1 : 0;
        this.mGlHeight = ((this.mWidth > this.mHeight ? this.mWidth : this.mHeight) * 2.0f) / (this.mWidth > this.mHeight ? this.mHeight : this.mWidth);
        int max = Math.max(1, WallpaperSettings.getFallMaxDrops(10));
        this.mWaterDropCount = max;
        this.mLastWaterDropCount = max;
        this.mWaterDrops = new Drop[max];
        for (int i3 = 0; i3 < this.mWaterDropCount; i3++) {
            this.mWaterDrops[i3] = new Drop();
            this.mWaterDrops[i3].init();
        }
        createWaterMesh();
        Log.d(TAG, "水面网格创建完成");
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        float[] fArr = this.mProjectionMatrix;
        float f = this.mGlHeight;
        Matrix.orthoM(fArr, 0, -1.0f, 1.0f, ((-f) / 2.0f) * 0.9f, (f / 2.0f) * 0.9f, 0.1f, 10.0f);
        Log.d(TAG, "非GL矩阵初始化完成，Y轴缩放: 0.9");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        this.mRotate = i > i2 ? 1 : 0;
        float f = ((i > i2 ? i : i2) * 2.0f) / (i > i2 ? i2 : i);
        this.mGlHeight = f;
        Matrix.orthoM(this.mProjectionMatrix, 0, -1.0f, 1.0f, ((-f) / 2.0f) * 0.9f, 0.9f * (f / 2.0f), 0.1f, 10.0f);
        createWaterMesh();
    }

    private void createWaterMesh() {
        float f = this.mGlHeight;
        int i = ((int) ((48.0f * f) / 2.0f)) + 2;
        ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i2 = 0; i2 <= i; i2++) {
            float f2 = i2 / i;
            float f3 = (((f2 * 2.0f) - 1.0f) * f) / 2.0f;
            for (int i3 = 0; i3 <= 50; i3++) {
                float f4 = i3 / 50;
                arrayList.add(Float.valueOf((f4 * 2.0f) - 1.0f));
                arrayList.add(Float.valueOf(f3));
                arrayList.add(Float.valueOf(0.0f));
                arrayList2.add(Float.valueOf(f4));
                arrayList2.add(Float.valueOf(f2));
            }
        }
        ArrayList arrayList3 = new ArrayList();
        for (int i4 = 0; i4 < i; i4++) {
            int i5 = i4 * 51;
            for (int i6 = 0; i6 < 50; i6++) {
                int i7 = i5 + i6;
                int i8 = i7 + 50 + 1;
                arrayList3.add(Integer.valueOf(i7));
                int i9 = i7 + 1;
                arrayList3.add(Integer.valueOf(i9));
                arrayList3.add(Integer.valueOf(i8));
                arrayList3.add(Integer.valueOf(i9));
                arrayList3.add(Integer.valueOf(i8 + 1));
                arrayList3.add(Integer.valueOf(i8));
            }
        }
        this.mWaterMeshVertexCount = arrayList.size() / 3;
        this.mWaterMeshIndexCount = arrayList3.size();
        this.mMeshWidth = 51;
        this.mMeshHeight = i + 1;
        int size = arrayList.size();
        float[] fArr = new float[size];
        for (int i10 = 0; i10 < arrayList.size(); i10++) {
            fArr[i10] = ((Float) arrayList.get(i10)).floatValue();
        }
        this.mWaterMeshVertices = (float[]) fArr.clone();
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(size * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mWaterMeshVertexBuffer = asFloatBuffer;
        asFloatBuffer.put(fArr).position(0);
        int size2 = arrayList2.size();
        float[] fArr2 = new float[size2];
        for (int i11 = 0; i11 < arrayList2.size(); i11++) {
            fArr2[i11] = ((Float) arrayList2.get(i11)).floatValue();
        }
        this.mWaterMeshTexCoordsBase = (float[]) fArr2.clone();
        FloatBuffer asFloatBuffer2 = ByteBuffer.allocateDirect(size2 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mWaterMeshTexCoordBuffer = asFloatBuffer2;
        asFloatBuffer2.put(fArr2).position(0);
        this.mWaterMeshIndices = new short[arrayList3.size()];
        for (int i12 = 0; i12 < arrayList3.size(); i12++) {
            this.mWaterMeshIndices[i12] = (short) ((Integer) arrayList3.get(i12)).intValue();
        }
        Log.d(TAG, "水面网格: " + this.mWaterMeshVertexCount + " 个顶点, " + this.mWaterMeshIndexCount + " 个索引");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        if (this.mGLInitialized) {
            return;
        }
        this.mGLInitialized = true;
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        Log.d(TAG, "GL: 设置清屏颜色为黑色 (0, 0, 0)");
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        Log.d(TAG, "GL: 设置视口为 " + this.mWidth + "x" + this.mHeight);
        Log.d(TAG, "GL线程: 创建着色器程序...");
        createProgram();
        Log.d(TAG, "GL线程: 加载纹理...");
        try {
            this.mLeafTextures = loadLeafTextures();
            Log.d(TAG, "加载" + this.mLeafTextures.length + "个枫叶纹理");
        } catch (Exception e) {
            Log.e(TAG, "GL线程加载枫叶纹理失败", e);
            this.mLeafTextures = createPlaceholderLeafTextures();
            Log.d(TAG, "创建" + this.mLeafTextures.length + "个枫叶占位纹理");
        }
        try {
            this.mRiverbedTexture = loadTexture(R.drawable.pond);
            Log.d(TAG, "河床纹理加载完成: " + this.mRiverbedTexture);
        } catch (Exception e2) {
            Log.e(TAG, "GL线程加载河床纹理失败", e2);
            this.mRiverbedTexture = createPlaceholderTexture(256, 256, Color.parseColor("#4A6FA5"));
            Log.d(TAG, "创建河床占位纹理: " + this.mRiverbedTexture);
        }
        Log.d(TAG, "GL初始化完成");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void onCommand(String str, int i, int i2, int i3) {
        Log.i(TAG, "onCommand: 动作=" + str + " x=" + i + " y=" + i2 + " z=" + i3);
        if (str == null || !str.toLowerCase().contains("tap")) {
            return;
        }
        addDrop(i, i2);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffset = f;
    }

    private void createProgram() {
        String readRawText = RawResourceLoader.readRawText(this.mResources, R.raw.fall_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mResources, R.raw.fall_fs);
        int compileShader = compileShader(35633, readRawText);
        int compileShader2 = compileShader(35632, readRawText2);
        if (compileShader == 0 || compileShader2 == 0) {
            Log.e(TAG, "着色器编译失败!");
            return;
        }
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, compileShader);
        GLES20.glAttachShader(this.mProgram, compileShader2);
        GLES20.glLinkProgram(this.mProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(this.mProgram, 35714, iArr, 0);
        if (iArr[0] != 1) {
            Log.e(TAG, "程序链接失败: " + GLES20.glGetProgramInfoLog(this.mProgram));
        }
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        Log.d(TAG, "程序创建完成。句柄: 位置=" + this.mPositionHandle + ", 纹理坐标=" + this.mTexCoordHandle + ", 矩阵=" + this.mMatrixHandle + ", 透明度=" + this.mAlphaHandle + ", 采样器=" + this.mSamplerHandle + ", 颜色=" + this.mColorHandle);
        GLES20.glDeleteShader(compileShader);
        GLES20.glDeleteShader(compileShader2);
    }

    private int compileShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] == 1) {
            return glCreateShader;
        }
        Log.e(TAG, (i == 35633 ? "顶点" : "片段") + "着色器编译失败: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private int loadTexture(int i) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i, options);
        if (decodeResource == null) {
            Log.e(TAG, "解码资源失败: " + i);
            return 0;
        }
        Log.d(TAG, "加载纹理: " + i + " (" + decodeResource.getWidth() + "x" + decodeResource.getHeight() + ")");
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        int glGetError = GLES20.glGetError();
        if (glGetError != 0) {
            Log.e(TAG, "加载纹理GL错误: " + glGetError);
        }
        decodeResource.recycle();
        return iArr[0];
    }

    private int createPlaceholderTexture(int i, int i2, int i3) {
        Log.d(TAG, "创建占位纹理: " + i + "x" + i2);
        Bitmap createBitmap = Bitmap.createBitmap(i, i2, Bitmap.Config.ARGB_8888);
        new Canvas(createBitmap).drawColor(i3);
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLUtils.texImage2D(3553, 0, createBitmap, 0);
        createBitmap.recycle();
        return iArr[0];
    }

    private int getLeafTextureCount() {
        int[] iArr = this.mLeafTextures;
        if (iArr != null) {
            return iArr.length;
        }
        return WallpaperSettings.isGreenLeavesEnabled(false) ? 20 : 14;
    }

    private int[] loadLeafTextures() {
        boolean isGreenLeavesEnabled = WallpaperSettings.isGreenLeavesEnabled(false);
        int[] iArr = isGreenLeavesEnabled ? new int[]{R.drawable.leaves_0, R.drawable.leaves_1, R.drawable.leaves_2, R.drawable.leaves_3, R.drawable.leaves_4, R.drawable.leaves_5, R.drawable.leaves_6, R.drawable.leaves_7, R.drawable.leaves_8, R.drawable.leaves_9, R.drawable.leaves_10, R.drawable.leaves_11, R.drawable.leaves_12, R.drawable.leaves_13, R.drawable.leaves_14, R.drawable.leaves_15, R.drawable.leaves_16, R.drawable.leaves_17, R.drawable.leaves_18, R.drawable.leaves_19} : new int[]{R.drawable.leaves_0, R.drawable.leaves_1, R.drawable.leaves_2, R.drawable.leaves_3, R.drawable.leaves_4, R.drawable.leaves_5, R.drawable.leaves_6, R.drawable.leaves_7, R.drawable.leaves_8, R.drawable.leaves_9, R.drawable.leaves_10, R.drawable.leaves_11, R.drawable.leaves_12, R.drawable.leaves_13};
        int length = iArr.length;
        int[] iArr2 = new int[length];
        for (int i = 0; i < iArr.length; i++) {
            iArr2[i] = loadLeafTexture(iArr[i]);
        }
        Log.d(TAG, "加载" + length + "个枫叶纹理 (绿色叶子: " + isGreenLeavesEnabled + ")");
        return iArr2;
    }

    private int loadLeafTexture(int i) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i, options);
        if (decodeResource == null) {
            Log.e(TAG, "解码枫叶纹理资源失败: " + i);
            return 0;
        }
        Log.d(TAG, "加载枫叶纹理: " + i + " (" + decodeResource.getWidth() + "x" + decodeResource.getHeight() + ")");
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9987);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        GLES20.glGenerateMipmap(3553);
        int glGetError = GLES20.glGetError();
        if (glGetError != 0) {
            Log.e(TAG, "加载枫叶纹理GL错误: " + glGetError);
        }
        decodeResource.recycle();
        return iArr[0];
    }

    private int[] createPlaceholderLeafTextures() {
        int[] iArr = new int[14];
        int[] iArr2 = {Color.parseColor("#8B4513"), Color.parseColor("#A0522D"), Color.parseColor("#8B6914"), Color.parseColor("#B8860B"), Color.parseColor("#D2691E"), Color.parseColor("#CD853F"), Color.parseColor("#DEB887"), Color.parseColor("#F4A460"), Color.parseColor("#FF8C00"), Color.parseColor("#FFA500"), Color.parseColor("#FFD700"), Color.parseColor("#FFFF00"), Color.parseColor("#FF6347"), Color.parseColor("#FF4500")};
        for (int i = 0; i < 14; i++) {
            iArr[i] = createPlaceholderTexture(64, 64, iArr2[i]);
        }
        return iArr;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        long currentTimeMillis = System.currentTimeMillis();
        float min = Math.min((currentTimeMillis - this.mLastTimeMs) * 0.001f, 0.2f);
        this.mDeltaTime = min;
        this.mLastTimeMs = currentTimeMillis;
        this.mRippleTime += min * RIPPLE_SPEED;
        if (this.mFrameCount == 0) {
            Log.d(TAG, "首次drawFrame()开始");
        }
        this.mFrameCount++;
        GLES20.glClear(16640);
        if (!this.mInitialized) {
            if (this.mResources == null) {
                return;
            }
            Log.d(TAG, "drawFrame中资源可用，通过start()初始化GL资源");
            start();
        }
        int i = this.mProgram;
        if (i == 0) {
            Log.w(TAG, "程序未初始化");
            return;
        }
        GLES20.glUseProgram(i);
        ensureWaterDropCount();
        updateDrops();
        updateLeaves();
        drawWaterQuad();
        for (Leaf leaf : this.mLeaves) {
            drawLeaf(leaf);
        }
        int glGetError = GLES20.glGetError();
        if (glGetError != 0) {
            Log.w(TAG, "drawFrame中GL错误: " + glGetError);
        }
    }

    private void drawWaterQuad() {
        updateWaterMesh();
        Matrix.setIdentityM(this.mModelMatrix, 0);
        float[] fArr = new float[16];
        Matrix.multiplyMM(fArr, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, fArr, 0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
        GLES20.glUniform4f(this.mColorHandle, 1.0f, 1.0f, 1.0f, 1.0f);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        this.mWaterMeshVertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 12, (Buffer) this.mWaterMeshVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        this.mWaterMeshTexCoordBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 8, (Buffer) this.mWaterMeshTexCoordBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mRiverbedTexture);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        ShortBuffer asShortBuffer = ByteBuffer.allocateDirect(this.mWaterMeshIndices.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        asShortBuffer.put(this.mWaterMeshIndices).position(0);
        GLES20.glDrawElements(4, this.mWaterMeshIndexCount, 5123, asShortBuffer);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    private void updateWaterMesh() {
        Drop[] dropArr;
        float f;
        float f2;
        float f3;
        float f4;
        int i;
        if (this.mWaterMeshVertices == null || (dropArr = this.mWaterDrops) == null || this.mWaterDropCount <= 0) {
            return;
        }
        for (Drop drop : dropArr) {
            drop.spread += this.mDeltaTime * 30.0f;
            drop.ampE = drop.ampS / drop.spread;
        }
        float f5 = 2.0f;
        int i2 = ((int) ((this.mGlHeight * 48.0f) / 2.0f)) + 2;
        float[] fArr = new float[this.mWaterMeshTexCoordsBase.length];
        int i3 = 0;
        while (i3 < i2) {
            int i4 = 0;
            while (i4 < 50) {
                int i5 = (i3 * 50) + i4;
                int i6 = i5 * 3;
                float[] fArr2 = this.mWaterMeshVertices;
                float f6 = fArr2[i6];
                float f7 = fArr2[i6 + 1];
                float f8 = f6 + 1.0f;
                float f9 = this.mGlHeight;
                float f10 = (f9 * 0.5f) + f7;
                if (this.mRotate < 1) {
                    f2 = f10 * (3.333f / f9) * 0.33f;
                    float f11 = this.mXOffset;
                    f = (f8 * 0.25f) + (f11 * 0.5f);
                    f6 += f11 * f5;
                    f3 = 1.0f;
                } else {
                    f = f8 * 0.5f;
                    f2 = f10 * (3.333f / f9) * 0.3125f;
                    f3 = 2.5f;
                }
                float f12 = this.mBackgroundScale;
                float f13 = ((f - 0.5f) * f12) + 0.5f;
                float f14 = ((f2 - 0.5f) * f12) + 0.5f;
                float f15 = (f6 + 1.0f) * (this.mMeshWidth - 1) * 0.5f;
                float f16 = ((f7 / (f9 * 0.5f)) + 1.0f) * (this.mMeshHeight - 1) * 0.5f;
                Drop[] dropArr2 = this.mWaterDrops;
                int length = dropArr2.length;
                int i7 = 0;
                while (i7 < length) {
                    Drop drop2 = dropArr2[i7];
                    float f17 = drop2.x - f15;
                    int i8 = i2;
                    float f18 = drop2.y - f16;
                    float f19 = f17 * f3;
                    Drop[] dropArr3 = dropArr2;
                    float f20 = f3;
                    float sqrt = (float) Math.sqrt((f19 * f19) + (f18 * f18));
                    if (sqrt < drop2.spread) {
                        f4 = f16;
                        i = length;
                        float sin = (((drop2.ampE * 0.12f) * sqrt) / (drop2.spread * drop2.spread)) * ((float) Math.sin(drop2.spread - sqrt));
                        f13 += f19 * sin;
                        f14 += f18 * sin;
                    } else {
                        f4 = f16;
                        i = length;
                    }
                    i7++;
                    i2 = i8;
                    f3 = f20;
                    f16 = f4;
                    dropArr2 = dropArr3;
                    length = i;
                }
                int i9 = i5 * 2;
                fArr[i9] = f13;
                fArr[i9 + 1] = f14;
                i4++;
                i2 = i2;
                f5 = 2.0f;
            }
            i3++;
            f5 = 2.0f;
        }
        this.mWaterMeshTexCoordBuffer.clear();
        this.mWaterMeshTexCoordBuffer.put(fArr).position(0);
    }

    private void updateDrops() {
        for (Drop drop : this.mDrops) {
            drop.update(this.mDeltaTime);
        }
        if (this.mRandom.nextFloat() < RIPPLE_SPEED) {
            Drop drop2 = this.mDrops[this.mRandom.nextInt(10)];
            drop2.ampS = 1.0f;
            drop2.spread = 0.0f;
            drop2.x = (this.mRandom.nextFloat() - 0.5f) * 2.0f;
            drop2.y = (this.mRandom.nextFloat() - 0.5f) * 3.0f;
        }
    }

    private void ensureWaterDropCount() {
        int max = Math.max(1, WallpaperSettings.getFallMaxDrops(10));
        if (max != this.mLastWaterDropCount || this.mWaterDrops == null) {
            this.mWaterDropCount = max;
            this.mLastWaterDropCount = max;
            this.mWaterDrops = new Drop[max];
            for (int i = 0; i < this.mWaterDropCount; i++) {
                this.mWaterDrops[i] = new Drop();
                this.mWaterDrops[i].init();
            }
            Log.d(TAG, "更新最大涟漪水滴数量: " + this.mWaterDropCount);
        }
    }

    private void updateLeaves() {
        int fallLeafCount = WallpaperSettings.getFallLeafCount(14);
        if (fallLeafCount != this.mLastLeafCount && fallLeafCount > 0) {
            this.mLeafCount = fallLeafCount;
            this.mLastLeafCount = fallLeafCount;
            this.mLeaves = new Leaf[fallLeafCount];
            for (int i = 0; i < this.mLeafCount; i++) {
                this.mLeaves[i] = new Leaf();
                this.mLeaves[i].init(this.mRandom, getLeafTextureCount(), false);
            }
            Log.d(TAG, "更新叶子数量为 " + this.mLeafCount);
        }
        for (Leaf leaf : this.mLeaves) {
            if (leaf.altitude <= 0.0f) {
                if (!leaf.rippled) {
                    genLeafDrop(leaf, 1.5f);
                    leaf.rippled = true;
                    leaf.spin *= 0.25f;
                }
                leaf.x += leaf.deltaX * this.mDeltaTime;
                leaf.y += leaf.deltaY * this.mDeltaTime;
                leaf.angle += leaf.spin;
                float f = ((-this.mGlHeight) / 2.0f) - 0.33f;
                if (leaf.x > 1.33f || leaf.x < -1.33f || leaf.y < f) {
                    leaf.init(this.mRandom, getLeafTextureCount(), true);
                }
            } else {
                leaf.altitude -= this.mDeltaTime * 0.15f;
                leaf.angle += leaf.spin * 2.0f;
            }
        }
    }

    private void genLeafDrop(Leaf leaf, float f) {
        float f2 = leaf.x / this.mGlWidth;
        float f3 = (f2 + 1.0f) * (this.mMeshWidth - 1) * 0.5f;
        float f4 = ((leaf.y / (this.mGlHeight * 0.5f)) + 1.0f) * (this.mMeshHeight - 1) * 0.5f;
        if (this.mWaterDrops == null || this.mWaterDropCount <= 0) {
            return;
        }
        int i = 0;
        float f5 = Float.MAX_VALUE;
        for (int i2 = 0; i2 < this.mWaterDropCount; i2++) {
            if (this.mWaterDrops[i2].ampE < f5) {
                f5 = this.mWaterDrops[i2].ampE;
                i = i2;
            }
        }
        Drop drop = this.mWaterDrops[i];
        drop.ampS = f;
        drop.spread = 0.0f;
        drop.x = f3;
        drop.y = f4;
        Log.i(TAG, "叶子落水，网格坐标: (" + f3 + ", " + f4 + "), 振幅: " + f);
    }

    private void drawLeaf(Leaf leaf) {
        float f;
        if (leaf.altitude > 0.0f) {
            float clamp = clamp(leaf.altitude >= 0.4f ? 1.0f - ((leaf.altitude - 0.4f) / 0.1f) : 1.0f, 0.0f, 1.0f) * 0.15f;
            float f2 = leaf.altitude * 0.2f;
            drawLeafQuad(leaf.x - f2, leaf.y - f2, leaf.scale, leaf.angle, this.mLeafTextures[leaf.leafTextureIndex % this.mLeafTextures.length], clamp, true);
        }
        if (leaf.altitude > 0.0f) {
            f = clamp(leaf.altitude >= 0.4f ? 1.0f - ((leaf.altitude - 0.4f) / 0.1f) : 1.0f, 0.0f, 1.0f);
        } else {
            f = 1.0f;
        }
        drawLeafQuad(leaf.x, leaf.y, leaf.scale, leaf.angle, this.mLeafTextures[leaf.leafTextureIndex % this.mLeafTextures.length], f, false);
    }

    private void drawLeafQuad(float f, float f2, float f3, float f4, int i, float f5, boolean z) {
        float f6 = f - (this.mXOffset * 2.0f);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, f6, f2, 0.0f);
        Matrix.rotateM(this.mModelMatrix, 0, f4, 0.0f, 0.0f, 1.0f);
        Matrix.scaleM(this.mModelMatrix, 0, f3, f3, 1.0f);
        float[] fArr = new float[16];
        Matrix.multiplyMM(fArr, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, fArr, 0);
        drawQuad(-0.55f, -0.55f, LEAF_SIZE, LEAF_SIZE, i, f5, z);
    }

    private void drawQuad(float f, float f2, float f3, float f4, int i, float f5, boolean z) {
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(80).order(ByteOrder.nativeOrder()).asFloatBuffer();
        asFloatBuffer.put(new float[]{f, f4, 0.0f, 0.0f, 0.0f, f3, f4, 0.0f, 1.0f, 0.0f, f3, f2, 0.0f, 1.0f, 1.0f, f, f2, 0.0f, 0.0f, 1.0f}).position(0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glUniform1f(this.mAlphaHandle, f5);
        if (z) {
            GLES20.glUniform4f(this.mColorHandle, 0.0f, 0.0f, 0.0f, 1.0f);
        } else {
            GLES20.glUniform4f(this.mColorHandle, 1.0f, 1.0f, 1.0f, 1.0f);
        }
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 20, (Buffer) asFloatBuffer);
        asFloatBuffer.position(3);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 20, (Buffer) asFloatBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    public void addDrop(int i, int i2) {
        if (this.mWaterDrops == null || this.mWaterDropCount <= 0) {
            return;
        }
        int i3 = 0;
        float f = Float.MAX_VALUE;
        for (int i4 = 0; i4 < this.mWaterDropCount; i4++) {
            if (this.mWaterDrops[i4].ampE < f) {
                f = this.mWaterDrops[i4].ampE;
                i3 = i4;
            }
        }
        float f2 = ((i / this.mWidth) * 2.0f) - 1.0f;
        float f3 = this.mGlHeight;
        float f4 = ((1.0f - (i2 / this.mHeight)) * f3) - (f3 * 0.5f);
        if (this.mRotate == 0) {
            f2 += this.mXOffset * 2.0f;
        }
        float f5 = (f2 + 1.0f) * (this.mMeshWidth - 1) * 0.5f;
        float f6 = ((f4 / (f3 * 0.5f)) + 1.0f) * (this.mMeshHeight - 1) * 0.5f;
        Drop drop = this.mWaterDrops[i3];
        drop.ampS = 1.2f;
        drop.spread = 0.0f;
        drop.x = f5;
        drop.y = f6;
        Log.i(TAG, "触摸产生涟漪，网格坐标: (" + f5 + ", " + f6 + ")");
    }

    private float clamp(float f, float f2, float f3) {
        return Math.max(f2, Math.min(f3, f));
    }
}
