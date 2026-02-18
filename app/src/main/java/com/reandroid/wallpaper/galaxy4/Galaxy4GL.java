package com.reandroid.wallpaper.galaxy4;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class Galaxy4GL extends GLESScene {
    private static final int BG_STAR_COUNT = 11000;
    private static final int DEFAULT_BG_STAR_COUNT = 11000;
    private static final int DEFAULT_SPACE_CLOUD_COUNT = 25;
    private static final int GALAXY_RADIUS = 300;
    private static final int MAX_BG_STAR_COUNT = 20000;
    private static final int MAX_SPACE_CLOUD_COUNT = 100;
    private static final int MIN_BG_STAR_COUNT = 1000;
    private static final int MIN_SPACE_CLOUD_COUNT = 5;
    private static final int SPACE_CLOUD_COUNT = 25;
    private static final int STATIC_STAR_COUNT = 50;
    private static final String TAG = "Galaxy4GL";
    private int mBgProgram;
    private FloatBuffer mBgStarBuffer;
    private int mBgStarCount;
    private int mBgStarProgram;
    private float[] mBgStars;
    private int mCloudProgram;
    private Context mContext;
    private boolean mGLInitialized;
    private float[] mMVPMatrix;
    private float[] mProjMatrix;
    private Random mRandom;
    private float mScreenHeight;
    private float mScreenWidth;
    private FloatBuffer mSpaceCloudBuffer;
    private int mSpaceCloudCount;
    private float[] mSpaceClouds;
    private FloatBuffer mStaticStarBuffer;
    private int mStaticStarProgram;
    private float[] mStaticStars;
    private int mTexBg;
    private int mTexCloud;
    private int mTexStaticStar;
    private int mTexStaticStar2;

    private float mapf(float f, float f2, float f3, float f4, float f5) {
        return f3 + ((f3 - f4) * ((f5 - f) / (f2 - f)));
    }

    public Galaxy4GL(int i, int i2, Context context) {
        super(i, i2);
        this.mBgStarCount = 11000;
        this.mSpaceCloudCount = 25;
        this.mGLInitialized = false;
        this.mMVPMatrix = new float[16];
        this.mProjMatrix = new float[16];
        this.mRandom = new Random();
        this.mContext = context;
        loadParticleCountsFromPreferences();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        Log.d(TAG, "onCreate - 将在GL线程初始化");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(4, new int[]{this.mTexBg, this.mTexCloud, this.mTexStaticStar, this.mTexStaticStar2}, 0);
        this.mTexBg = 0;
        this.mTexCloud = 0;
        this.mTexStaticStar = 0;
        this.mTexStaticStar2 = 0;
        int i = this.mBgProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mBgProgram = 0;
        }
        int i2 = this.mCloudProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
            this.mCloudProgram = 0;
        }
        int i3 = this.mBgStarProgram;
        if (i3 != 0) {
            GLES20.glDeleteProgram(i3);
            this.mBgStarProgram = 0;
        }
        int i4 = this.mStaticStarProgram;
        if (i4 != 0) {
            GLES20.glDeleteProgram(i4);
            this.mStaticStarProgram = 0;
        }
        this.mSpaceCloudBuffer = null;
        this.mBgStarBuffer = null;
        this.mStaticStarBuffer = null;
        this.mGLInitialized = false;
    }

    private void loadParticleCountsFromPreferences() {
        Context context = this.mContext;
        if (context != null) {
            SharedPreferences sharedPreferences = context.getSharedPreferences("wallpaper_settings", 0);
            this.mBgStarCount = sharedPreferences.getInt("galaxy4_bg_star_count", 11000);
            this.mSpaceCloudCount = sharedPreferences.getInt("galaxy4_space_cloud_count", 25);
            this.mBgStarCount = Math.max(1000, Math.min(MAX_BG_STAR_COUNT, this.mBgStarCount));
            this.mSpaceCloudCount = Math.max(5, Math.min(MAX_SPACE_CLOUD_COUNT, this.mSpaceCloudCount));
            Log.d(TAG, "加载粒子数量 - 背景星星: " + this.mBgStarCount + ", 星云: " + this.mSpaceCloudCount);
        }
    }

    public void setBgStarCount(int i) {
        int max = Math.max(1000, Math.min(MAX_BG_STAR_COUNT, i));
        if (max != this.mBgStarCount) {
            this.mBgStarCount = max;
            Context context = this.mContext;
            if (context != null) {
                context.getSharedPreferences("wallpaper_settings", 0).edit().putInt("galaxy4_bg_star_count", this.mBgStarCount).apply();
            }
            this.mGLInitialized = false;
            Log.d(TAG, "背景星星数量已修改为: " + this.mBgStarCount);
        }
    }

    public void setSpaceCloudCount(int i) {
        int max = Math.max(5, Math.min(MAX_SPACE_CLOUD_COUNT, i));
        if (max != this.mSpaceCloudCount) {
            this.mSpaceCloudCount = max;
            Context context = this.mContext;
            if (context != null) {
                context.getSharedPreferences("wallpaper_settings", 0).edit().putInt("galaxy4_space_cloud_count", this.mSpaceCloudCount).apply();
            }
            this.mGLInitialized = false;
            Log.d(TAG, "星云数量已修改为: " + this.mSpaceCloudCount);
        }
    }

    private void initGL() {
        if (this.mGLInitialized || this.mResources == null) {
            return;
        }
        Log.d(TAG, "initGL 开始执行");
        this.mGLInitialized = true;
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.5f);
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        createPrograms();
        loadTextures();
        positionParticles();
        Log.d(TAG, "initGL 执行完成");
    }

    private void createPrograms() {
        this.mBgProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_bg_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_bg_fs));
        this.mCloudProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_cloud_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_cloud_fs));
        this.mBgStarProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_bg_star_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_bg_star_fs));
        this.mStaticStarProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_static_star_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy4_static_star_fs));
        Log.d(TAG, "着色器程序创建完成");
    }

    private int createShaderProgram(String str, String str2) {
        int compileShader = compileShader(35633, str);
        int compileShader2 = compileShader(35632, str2);
        int glCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(glCreateProgram, compileShader);
        GLES20.glAttachShader(glCreateProgram, compileShader2);
        GLES20.glLinkProgram(glCreateProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(glCreateProgram, 35714, iArr, 0);
        if (iArr[0] == 0) {
            Log.e(TAG, "程序链接错误: " + GLES20.glGetProgramInfoLog(glCreateProgram));
            GLES20.glDeleteProgram(glCreateProgram);
            return 0;
        }
        GLES20.glDeleteShader(compileShader);
        GLES20.glDeleteShader(compileShader2);
        return glCreateProgram;
    }

    private int compileShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateShader;
        }
        Log.e(TAG, "着色器编译错误: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private void loadTextures() {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        this.mTexBg = loadTexture(R.drawable.galaxy4_bg, options);
        this.mTexCloud = loadTexture(R.drawable.galaxy4_cloud, options);
        this.mTexStaticStar = loadTexture(R.drawable.galaxy4_staticstar, options);
        this.mTexStaticStar2 = loadTexture(R.drawable.galaxy4_staticstar2, options);
        Log.d(TAG, "纹理加载完成");
    }

    private int loadTexture(int i, BitmapFactory.Options options) {
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i, options);
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        decodeResource.recycle();
        return iArr[0];
    }

    private void positionParticles() {
        float f;
        float f2;
        this.mScreenWidth = this.mWidth;
        float f3 = this.mHeight;
        this.mScreenHeight = f3;
        float f4 = this.mScreenWidth;
        if (f4 > f3) {
            this.mScreenHeight = f4;
            f2 = f4 / f3;
            f = 1.0f;
        } else {
            this.mScreenWidth = f3;
            f = f3 / f4;
            f2 = 1.0f;
        }
        float f5 = 300.0f / (this.mScreenWidth * 0.5f);
        this.mSpaceClouds = new float[this.mSpaceCloudCount * 3];
        for (int i = 0; i < this.mSpaceCloudCount; i++) {
            float mapf = mapf(-4.0f, 304.0f, 0.0f, f5, (Math.abs(randomGauss()) * 300.0f * 0.5f) + (this.mRandom.nextFloat() * 64.0f));
            float f6 = 1.0f - (mapf / 300.0f);
            float randomGauss = randomGauss() * 0.4f * f6;
            float f7 = mapf > 45.0f ? randomGauss * f6 * 0.6f : randomGauss * 0.72f;
            int i2 = i * 3;
            this.mSpaceClouds[i2] = this.mRandom.nextFloat() * 6.2831855f;
            float[] fArr = this.mSpaceClouds;
            fArr[i2 + 1] = mapf;
            fArr[i2 + 2] = f7 / 5.0f;
        }
        this.mBgStars = new float[this.mBgStarCount * 3];
        for (int i3 = 0; i3 < this.mBgStarCount; i3++) {
            float mapf2 = mapf(-4.0f, 304.0f, 0.0f, f5, (Math.abs(randomGauss()) * 300.0f * 0.5f) + (this.mRandom.nextFloat() * 64.0f));
            float f8 = 1.0f - (mapf2 / 300.0f);
            float randomGauss2 = randomGauss() * 0.4f * f8;
            float f9 = mapf2 > 45.0f ? randomGauss2 * f8 * 0.6f : randomGauss2 * 0.72f;
            int i4 = i3 * 3;
            this.mBgStars[i4] = this.mRandom.nextFloat() * 6.2831855f;
            float[] fArr2 = this.mBgStars;
            fArr2[i4 + 1] = mapf2;
            fArr2[i4 + 2] = f9 / 5.0f;
        }
        this.mStaticStars = new float[150];
        for (int i5 = 0; i5 < 50; i5++) {
            int i6 = i5 * 3;
            this.mStaticStars[i6] = ((this.mRandom.nextFloat() * 2.0f) - 1.0f) * f2;
            this.mStaticStars[i6 + 1] = ((this.mRandom.nextFloat() * 2.0f) - 1.0f) * f;
            this.mStaticStars[i6 + 2] = (this.mRandom.nextFloat() * 9.0f) + 1.0f;
        }
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(this.mSpaceClouds.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        this.mSpaceCloudBuffer = asFloatBuffer;
        asFloatBuffer.put(this.mSpaceClouds);
        this.mSpaceCloudBuffer.position(0);
        ByteBuffer allocateDirect2 = ByteBuffer.allocateDirect(this.mBgStars.length * 4);
        allocateDirect2.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer2 = allocateDirect2.asFloatBuffer();
        this.mBgStarBuffer = asFloatBuffer2;
        asFloatBuffer2.put(this.mBgStars);
        this.mBgStarBuffer.position(0);
        ByteBuffer allocateDirect3 = ByteBuffer.allocateDirect(this.mStaticStars.length * 4);
        allocateDirect3.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer3 = allocateDirect3.asFloatBuffer();
        this.mStaticStarBuffer = asFloatBuffer3;
        asFloatBuffer3.put(this.mStaticStars);
        this.mStaticStarBuffer.position(0);
        updateProjectionMatrix();
        Log.d(TAG, "粒子位置初始化完成");
    }

    private void updateProjectionMatrix() {
        float f = this.mWidth / this.mHeight;
        Matrix.frustumM(this.mProjMatrix, 0, -f, f, -1.0f, 1.0f, 1.0f, 100.0f);
        float[] fArr = new float[16];
        float[] fArr2 = new float[16];
        Matrix.setRotateM(fArr2, 0, 180.0f, 0.0f, 1.0f, 0.0f);
        Matrix.multiplyMM(fArr, 0, this.mProjMatrix, 0, fArr2, 0);
        float[] fArr3 = new float[16];
        Matrix.setIdentityM(fArr3, 0);
        Matrix.scaleM(fArr3, 0, -1.0f, 1.0f, 1.0f);
        Matrix.multiplyMM(fArr2, 0, fArr, 0, fArr3, 0);
        Matrix.translateM(this.mMVPMatrix, 0, fArr2, 0, 0.0f, 0.0f, 1.0f);
    }

    private float randomGauss() {
        float f = 0.0f;
        float f2 = 2.0f;
        while (f2 >= 1.0f) {
            f = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            float nextFloat = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            f2 = (nextFloat * nextFloat) + (f * f);
        }
        double d = f2;
        double log = Math.log(d) * (-2.0d);
        Double.isNaN(d);
        return f * ((float) Math.sqrt(log / d));
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (!this.mGLInitialized) {
            initGL();
            return;
        }
        GLES20.glClear(16384);
        float f = j / 1000.0f;
        drawBackground();
        for (int i = 0; i < this.mSpaceCloudCount; i++) {
            float[] fArr = this.mSpaceClouds;
            int i2 = i * 3;
            fArr[i2] = fArr[i2] - 0.065f;
        }
        this.mSpaceCloudBuffer.position(0);
        this.mSpaceCloudBuffer.put(this.mSpaceClouds);
        this.mSpaceCloudBuffer.position(0);
        drawSpaceClouds();
        for (int i3 = 0; i3 < this.mBgStarCount; i3++) {
            float[] fArr2 = this.mBgStars;
            int i4 = i3 * 3;
            fArr2[i4] = fArr2[i4] - 0.007f;
        }
        this.mBgStarBuffer.position(0);
        this.mBgStarBuffer.put(this.mBgStars);
        this.mBgStarBuffer.position(0);
        drawBgStars();
        drawStaticStars(f);
    }

    private void drawBackground() {
        GLES20.glUseProgram(this.mBgProgram);
        FloatBuffer createFloatBuffer = createFloatBuffer(new float[]{-1.0f, -1.0f, 0.0f, 1.0f, 1.0f, -1.0f, 1.0f, 1.0f, -1.0f, 1.0f, 0.0f, 0.0f, 1.0f, 1.0f, 1.0f, 0.0f});
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mBgProgram, "aPosition");
        int glGetAttribLocation2 = GLES20.glGetAttribLocation(this.mBgProgram, "aTexCoord");
        int glGetUniformLocation = GLES20.glGetUniformLocation(this.mBgProgram, "uTexture");
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation2);
        createFloatBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 2, 5126, false, 16, (Buffer) createFloatBuffer);
        createFloatBuffer.position(2);
        GLES20.glVertexAttribPointer(glGetAttribLocation2, 2, 5126, false, 16, (Buffer) createFloatBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexBg);
        GLES20.glUniform1i(glGetUniformLocation, 0);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation2);
    }

    private void drawSpaceClouds() {
        GLES20.glUseProgram(this.mCloudProgram);
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mCloudProgram, "aPosition");
        int glGetUniformLocation = GLES20.glGetUniformLocation(this.mCloudProgram, "uMVPMatrix");
        int glGetUniformLocation2 = GLES20.glGetUniformLocation(this.mCloudProgram, "uTexture");
        GLES20.glUniformMatrix4fv(glGetUniformLocation, 1, false, this.mMVPMatrix, 0);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        this.mSpaceCloudBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 3, 5126, false, 0, (Buffer) this.mSpaceCloudBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexCloud);
        GLES20.glUniform1i(glGetUniformLocation2, 0);
        GLES20.glDrawArrays(0, 0, this.mSpaceCloudCount);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
    }

    private void drawBgStars() {
        GLES20.glUseProgram(this.mBgStarProgram);
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mBgStarProgram, "aPosition");
        GLES20.glUniformMatrix4fv(GLES20.glGetUniformLocation(this.mBgStarProgram, "uMVPMatrix"), 1, false, this.mMVPMatrix, 0);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        this.mBgStarBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 3, 5126, false, 0, (Buffer) this.mBgStarBuffer);
        GLES20.glDrawArrays(0, 0, this.mBgStarCount);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
    }

    private void drawStaticStars(float f) {
        GLES20.glUseProgram(this.mStaticStarProgram);
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mStaticStarProgram, "aPosition");
        int glGetAttribLocation2 = GLES20.glGetAttribLocation(this.mStaticStarProgram, "aPointSize");
        int glGetUniformLocation = GLES20.glGetUniformLocation(this.mStaticStarProgram, "uMVPMatrix");
        int glGetUniformLocation2 = GLES20.glGetUniformLocation(this.mStaticStarProgram, "uTexture1");
        int glGetUniformLocation3 = GLES20.glGetUniformLocation(this.mStaticStarProgram, "uTexture2");
        int glGetUniformLocation4 = GLES20.glGetUniformLocation(this.mStaticStarProgram, "uTime");
        float[] fArr = new float[16];
        Matrix.setIdentityM(fArr, 0);
        GLES20.glUniformMatrix4fv(glGetUniformLocation, 1, false, fArr, 0);
        GLES20.glUniform1f(glGetUniformLocation4, f);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation2);
        this.mStaticStarBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 2, 5126, false, 12, (Buffer) this.mStaticStarBuffer);
        this.mStaticStarBuffer.position(2);
        GLES20.glVertexAttribPointer(glGetAttribLocation2, 1, 5126, false, 12, (Buffer) this.mStaticStarBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexStaticStar);
        GLES20.glUniform1i(glGetUniformLocation2, 0);
        GLES20.glActiveTexture(33985);
        GLES20.glBindTexture(3553, this.mTexStaticStar2);
        GLES20.glUniform1i(glGetUniformLocation3, 1);
        GLES20.glDrawArrays(0, 0, 50);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation2);
    }

    private FloatBuffer createFloatBuffer(float[] fArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        asFloatBuffer.put(fArr);
        asFloatBuffer.position(0);
        return asFloatBuffer;
    }
}
