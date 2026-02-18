package com.reandroid.wallpaper.galaxy;

import android.content.Context;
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
public class GalaxyGL extends GLESScene {
    private static final int DEFAULT_PARTICLE_COUNT = 12000;
    private static final float ELLIPSE_RATIO = 0.892f;
    private static final float ELLIPSE_TWIST = 0.023333333f;
    private static final int GALAXY_RADIUS = 300;
    private static final int MAX_PARTICLE_COUNT = 20000;
    private static final int MIN_PARTICLE_COUNT = 1000;
    private static final float PI = 3.1415f;
    private static final String TAG = "GalaxyGL";
    private static final float TWO_PI = 6.283f;
    private int mBgProgram;
    private Context mContext;
    private boolean mGLInitialized;
    private long mLastTime;
    private float[] mLightMatrix;
    private int mLightProgram;
    private float[] mMVPMatrix;
    private FloatBuffer mParticleColorBuffer;
    private float[] mParticleColors;
    private int mParticleCount;
    private FloatBuffer mParticlePositionBuffer;
    private float[] mParticlePositions;
    private int mParticleProgram;
    private float[] mParticleSpeeds;
    private float[] mProjMatrix;
    private Random mRandom;
    private float mScreenHeight;
    private float mScreenWidth;
    private int mTexFlares;
    private int mTexLight1;
    private int mTexSpace;
    private float mXOffset;

    private float mapf(float f, float f2, float f3, float f4, float f5) {
        return f3 + ((f3 - f4) * ((f5 - f) / (f2 - f)));
    }

    public GalaxyGL(int i, int i2, Context context) {
        super(i, i2);
        this.mParticleCount = DEFAULT_PARTICLE_COUNT;
        this.mGLInitialized = false;
        this.mMVPMatrix = new float[16];
        this.mProjMatrix = new float[16];
        this.mLightMatrix = new float[16];
        this.mRandom = new Random();
        this.mLastTime = 0L;
        this.mXOffset = 0.5f;
        this.mContext = context;
        loadParticleCountFromPreferences();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        Log.d(TAG, "onCreate - 将在GL线程初始化");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(3, new int[]{this.mTexSpace, this.mTexFlares, this.mTexLight1}, 0);
        this.mTexSpace = 0;
        this.mTexFlares = 0;
        this.mTexLight1 = 0;
        int i = this.mBgProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mBgProgram = 0;
        }
        int i2 = this.mParticleProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
            this.mParticleProgram = 0;
        }
        int i3 = this.mLightProgram;
        if (i3 != 0) {
            GLES20.glDeleteProgram(i3);
            this.mLightProgram = 0;
        }
        this.mParticlePositionBuffer = null;
        this.mParticleColorBuffer = null;
        this.mGLInitialized = false;
    }

    private void loadParticleCountFromPreferences() {
        Context context = this.mContext;
        if (context != null) {
            int i = context.getSharedPreferences("wallpaper_settings", 0).getInt("galaxy_particle_count", DEFAULT_PARTICLE_COUNT);
            this.mParticleCount = i;
            this.mParticleCount = Math.max(1000, Math.min(MAX_PARTICLE_COUNT, i));
            Log.d(TAG, "加载的粒子数量: " + this.mParticleCount);
        }
    }

    public void setParticleCount(int i) {
        int max = Math.max(1000, Math.min(MAX_PARTICLE_COUNT, i));
        if (max != this.mParticleCount) {
            this.mParticleCount = max;
            Context context = this.mContext;
            if (context != null) {
                context.getSharedPreferences("wallpaper_settings", 0).edit().putInt("galaxy_particle_count", this.mParticleCount).apply();
            }
            this.mGLInitialized = false;
            Log.d(TAG, "粒子数量已修改为: " + this.mParticleCount);
        }
    }

    private void initGL() {
        if (this.mGLInitialized || this.mResources == null) {
            return;
        }
        Log.d(TAG, "initGL 开始执行");
        this.mGLInitialized = true;
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        createPrograms();
        loadTextures();
        initParticles();
        this.mLastTime = System.currentTimeMillis();
        Log.d(TAG, "initGL 执行完成");
    }

    private void createPrograms() {
        this.mBgProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_bg_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_bg_fs));
        this.mParticleProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_particle_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_particle_fs));
        this.mLightProgram = createShaderProgram(RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_light_vs), RawResourceLoader.readRawText(this.mResources, R.raw.galaxy_light_fs));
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
            Log.e(TAG, "程序链接失败: " + GLES20.glGetProgramInfoLog(glCreateProgram));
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
        Log.e(TAG, "着色器编译失败: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private void loadTextures() {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        this.mTexSpace = loadTexture(R.drawable.galaxy_space, options);
        this.mTexFlares = loadTexture(R.drawable.galaxy_flares, options);
        this.mTexLight1 = loadTexture(R.drawable.light1, options);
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

    private void initParticles() {
        float f = 300.0f / (this.mWidth * 0.5f);
        int i = this.mParticleCount;
        this.mParticlePositions = new float[i * 3];
        this.mParticleColors = new float[i * 4];
        this.mParticleSpeeds = new float[i];
        for (int i2 = 0; i2 < this.mParticleCount; i2++) {
            float abs = (Math.abs(randomGauss()) * 300.0f * 0.5f) + (this.mRandom.nextFloat() * 64.0f);
            float f2 = abs / 300.0f;
            float f3 = 1.0f - f2;
            float randomGauss = randomGauss() * 0.4f * f3;
            int i3 = i2 * 4;
            if (abs < 99.00001f) {
                float[] fArr = this.mParticleColors;
                fArr[i3] = (f2 * 35.0f) + 220.0f;
                fArr[i3 + 1] = 220.0f;
                fArr[i3 + 2] = 220.0f;
            } else {
                float[] fArr2 = this.mParticleColors;
                fArr2[i3] = 180.0f;
                fArr2[i3 + 1] = 180.0f;
                fArr2[i3 + 2] = Math.min((f2 * 115.0f) + 140.0f, 255.0f);
            }
            this.mParticleColors[i3 + 3] = ((this.mRandom.nextFloat() * 0.9f) + 1.2f) * 6.0f;
            float f4 = abs > 45.0f ? randomGauss * f3 * 0.6f : randomGauss * 0.72f;
            float mapf = mapf(-4.0f, 304.0f, 0.0f, f, abs);
            int i4 = i2 * 3;
            this.mParticlePositions[i4] = this.mRandom.nextFloat() * TWO_PI;
            float[] fArr3 = this.mParticlePositions;
            fArr3[i4 + 1] = mapf;
            fArr3[i4 + 2] = f4 / 5.0f;
            this.mParticleSpeeds[i2] = ((this.mRandom.nextFloat() * 0.001f) + 0.0015f) * ((f / mapf) + 0.5f) * 0.8f;
        }
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(this.mParticlePositions.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        this.mParticlePositionBuffer = asFloatBuffer;
        asFloatBuffer.put(this.mParticlePositions);
        this.mParticlePositionBuffer.position(0);
        ByteBuffer allocateDirect2 = ByteBuffer.allocateDirect(this.mParticleColors.length * 4);
        allocateDirect2.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer2 = allocateDirect2.asFloatBuffer();
        this.mParticleColorBuffer = asFloatBuffer2;
        asFloatBuffer2.put(this.mParticleColors);
        this.mParticleColorBuffer.position(0);
        if (this.mWidth > this.mHeight) {
            float f5 = this.mWidth / this.mHeight;
            Matrix.frustumM(this.mProjMatrix, 0, -f5, f5, -1.0f, 1.0f, 1.0f, 100.0f);
        } else {
            float f6 = this.mHeight / this.mWidth;
            Matrix.frustumM(this.mProjMatrix, 0, -1.0f, 1.0f, -f6, f6, 1.0f, 100.0f);
        }
        float[] fArr4 = new float[16];
        float[] fArr5 = new float[16];
        Matrix.setRotateM(fArr4, 0, 180.0f, 0.0f, 1.0f, 0.0f);
        Matrix.multiplyMM(fArr5, 0, this.mProjMatrix, 0, fArr4, 0);
        Matrix.setIdentityM(fArr4, 0);
        Matrix.scaleM(fArr4, 0, -2.0f, 2.0f, 1.0f);
        Matrix.multiplyMM(this.mProjMatrix, 0, fArr5, 0, fArr4, 0);
        Matrix.setIdentityM(fArr4, 0);
        Matrix.translateM(fArr4, 0, 0.0f, 0.0f, 2.0f);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjMatrix, 0, fArr4, 0);
        Log.d(TAG, "粒子初始化完成");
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

    private void calcMatrix(float[] fArr, float f) {
        float f2 = f * 50.0f;
        float abs = Math.abs(f2);
        Matrix.setIdentityM(fArr, 0);
        Matrix.translateM(fArr, 0, 0.0f, 0.0f, 10.0f - ((abs * 6.0f) / 50.0f));
        if (this.mHeight > this.mWidth) {
            Matrix.scaleM(fArr, 0, 6.6f, 6.0f, 1.0f);
        } else {
            Matrix.scaleM(fArr, 0, 12.6f, 12.0f, 1.0f);
        }
        Matrix.rotateM(fArr, 0, abs, 1.0f, 0.0f, 0.0f);
        Matrix.rotateM(fArr, 0, f2, 0.0f, 0.4f, 0.1f);
        float[] fArr2 = new float[16];
        Matrix.multiplyMM(fArr2, 0, this.mProjMatrix, 0, fArr, 0);
        System.arraycopy(fArr2, 0, fArr, 0, 16);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffset = f;
    }

    private void updateParticles() {
        for (int i = 0; i < this.mParticleCount; i++) {
            float[] fArr = this.mParticlePositions;
            int i2 = i * 3;
            fArr[i2] = fArr[i2] + this.mParticleSpeeds[i];
        }
        this.mParticlePositionBuffer.position(0);
        this.mParticlePositionBuffer.put(this.mParticlePositions);
        this.mParticlePositionBuffer.position(0);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (!this.mGLInitialized) {
            initGL();
            return;
        }
        GLES20.glClear(16384);
        drawBackground();
        calcMatrix(this.mMVPMatrix, (this.mXOffset * 2.0f) - 1.0f);
        updateParticles();
        drawParticles();
        drawLights();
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
        GLES20.glBindTexture(3553, this.mTexSpace);
        GLES20.glUniform1i(glGetUniformLocation, 0);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation2);
    }

    private void drawParticles() {
        GLES20.glUseProgram(this.mParticleProgram);
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mParticleProgram, "aPosition");
        int glGetAttribLocation2 = GLES20.glGetAttribLocation(this.mParticleProgram, "aColor");
        int glGetUniformLocation = GLES20.glGetUniformLocation(this.mParticleProgram, "uMVPMatrix");
        int glGetUniformLocation2 = GLES20.glGetUniformLocation(this.mParticleProgram, "uTexture");
        GLES20.glUniformMatrix4fv(glGetUniformLocation, 1, false, this.mMVPMatrix, 0);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation2);
        this.mParticlePositionBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 3, 5126, false, 0, (Buffer) this.mParticlePositionBuffer);
        this.mParticleColorBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation2, 4, 5126, false, 0, (Buffer) this.mParticleColorBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexFlares);
        GLES20.glUniform1i(glGetUniformLocation2, 0);
        GLES20.glDrawArrays(0, 0, this.mParticleCount);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation);
        GLES20.glDisableVertexAttribArray(glGetAttribLocation2);
    }

    private void drawLights() {
        GLES20.glUseProgram(this.mLightProgram);
        int glGetAttribLocation = GLES20.glGetAttribLocation(this.mLightProgram, "aPosition");
        int glGetAttribLocation2 = GLES20.glGetAttribLocation(this.mLightProgram, "aTexCoord");
        int glGetUniformLocation = GLES20.glGetUniformLocation(this.mLightProgram, "uMVPMatrix");
        int glGetUniformLocation2 = GLES20.glGetUniformLocation(this.mLightProgram, "uTexture");
        float f = (512.0f / this.mWidth) * 1.1f;
        float f2 = (512.0f / this.mWidth) * 1.2f;
        float f3 = -f;
        float f4 = -f2;
        FloatBuffer createFloatBuffer = createFloatBuffer(new float[]{f3, f4, 0.0f, 0.0f, 0.0f, f, f4, 0.0f, 1.0f, 0.0f, f3, f2, 0.0f, 0.0f, 1.0f, f, f2, 0.0f, 1.0f, 1.0f});
        GLES20.glEnableVertexAttribArray(glGetAttribLocation);
        GLES20.glEnableVertexAttribArray(glGetAttribLocation2);
        GLES20.glUniformMatrix4fv(glGetUniformLocation, 1, false, this.mMVPMatrix, 0);
        createFloatBuffer.position(0);
        GLES20.glVertexAttribPointer(glGetAttribLocation, 3, 5126, false, 20, (Buffer) createFloatBuffer);
        createFloatBuffer.position(3);
        GLES20.glVertexAttribPointer(glGetAttribLocation2, 2, 5126, false, 20, (Buffer) createFloatBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mTexLight1);
        GLES20.glUniform1i(glGetUniformLocation2, 0);
        GLES20.glDrawArrays(5, 0, 4);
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
