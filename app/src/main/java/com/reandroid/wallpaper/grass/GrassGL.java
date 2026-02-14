package com.reandroid.wallpaper.grass;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Color;
import android.location.Location;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import java.lang.reflect.Array;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Calendar;
import java.util.Random;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class GrassGL extends GLESScene {
    private static final int B = 256;
    private static final int BLADE_COUNT = 180;
    private static final int BM = 255;
    private static final float HALF_PI = 1.5707964f;
    private static final float HALF_TESSELATION = 0.25f;
    private static final float MAX_BEND = 0.09f;
    private static final int N = 4096;
    private static final float PI = 3.1415927f;
    private static final String TAG = "GrassGL";
    private static final float TESSELATION = 0.5f;
    private static final int TEX_DAY = 3;
    private static final int TEX_NIGHT = 0;
    private static final int TEX_SUNRISE = 1;
    private static final int TEX_SUNSET = 2;
    private float[][] g2;
    private float mAfternoon;
    private Blade[] mBlades;
    private float mBrightness;
    private float mDawn;
    private float mDusk;
    private int mGrassColorHandle;
    private int mGrassMatrixHandle;
    private int mGrassPositionHandle;
    private int mGrassProgram;
    private boolean mIsCreated;
    private long mLastTimeMs;
    private Location mLocation;
    private float[] mMVPMatrix;
    private float[] mModelMatrix;
    private float mMorning;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private Resources mResources;
    private float[] mSkyMVPMatrix;
    private int mSkyMatrixHandle;
    private int mSkyPositionHandle;
    private int mSkyProgram;
    private int mSkyTexCoordHandle;
    private int mSkyTexHandle;
    private SunCalculator mSunCalculator;
    private int[] mTextures;
    private boolean mTexturesLoaded;
    private TimeZone mTimeZone;
    private float[] mViewMatrix;
    private float mWindOffset;
    private int[] p;

    private static class Blade {
        float angle;
        float b;
        float h;
        float hardness;
        float lengthX;
        float lengthY;
        float offset;
        float s;
        float scale;
        int size;
        float turbulencex;
        float xPos;
        float yPos;

        private Blade() {
        }

        void init(Random random) {
            this.angle = (random.nextFloat() * 0.1f) - 0.05f;
            this.size = random.nextInt(5) + 5;
            this.xPos = (random.nextFloat() - 0.5f) * 4.0f;
            this.yPos = (random.nextFloat() - 0.5f) * 3.333f;
            this.offset = (random.nextFloat() * 0.1f) - 0.05f;
            this.scale = (random.nextFloat() * 0.03f) + 0.05f;
            this.lengthX = (random.nextFloat() * 0.05f) + 0.1f;
            this.lengthY = (random.nextFloat() * 0.05f) + 0.1f;
            this.hardness = (random.nextFloat() * 0.5f) + 0.5f;
            this.h = (random.nextFloat() * 0.1f) + 0.3f;
            this.s = (random.nextFloat() * 0.2f) + 0.7f;
            this.b = (random.nextFloat() * 0.3f) + 0.6f;
            this.turbulencex = this.xPos * 0.006f;
        }
    }

    public GrassGL(int width, int height) {
        super(width, height);
        this.p = new int[514];
        this.g2 = (float[][]) Array.newInstance((Class<?>) Float.TYPE, 514, 2);
        this.mRandom = new Random(System.currentTimeMillis());
        this.mLocation = new Location("grass_wallpaper");
        this.mTimeZone = TimeZone.getDefault();
        this.mProjectionMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mSkyMVPMatrix = new float[16];
        this.mTextures = new int[4];
        this.mTexturesLoaded = false;
        this.mIsCreated = false;
        this.mBrightness = 1.0f;
        this.mWindOffset = 0.0f;
        this.mLocation.setLatitude(37.774898529052734d);
        this.mLocation.setLongitude(-122.41940307617188d);
        this.mLastTimeMs = System.currentTimeMillis();
    }

    private void init() {
        if (this.mIsCreated) {
            return;
        }
        onCreate();
        this.mIsCreated = true;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setResources(Resources resources) {
        this.mResources = resources;
        loadTextures();
    }

    private void initNoise() {
        for (int i = 0; i < 256; i++) {
            this.p[i] = i;
            this.g2[i][0] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            this.g2[i][1] = (this.mRandom.nextFloat() * 2.0f) - 1.0f;
            float[] fArr = this.g2[i];
            float f = fArr[0];
            float f2 = fArr[1];
            float len = (float) Math.sqrt((f * f) + (f2 * f2));
            float[] fArr2 = this.g2[i];
            fArr2[0] = fArr2[0] / len;
            fArr2[1] = fArr2[1] / len;
        }
        for (int i2 = 255; i2 >= 0; i2--) {
            int j = this.mRandom.nextInt(256);
            int[] iArr = this.p;
            int temp = iArr[i2];
            iArr[i2] = iArr[j];
            iArr[j] = temp;
        }
        for (int i3 = 0; i3 < 258; i3++) {
            int[] iArr2 = this.p;
            iArr2[i3 + 256] = iArr2[i3];
            float[][] fArr3 = this.g2;
            float[] fArr4 = fArr3[i3 + 256];
            float[] fArr5 = fArr3[i3];
            fArr4[0] = fArr5[0];
            fArr3[i3 + 256][1] = fArr5[1];
        }
    }

    private float turbulencef2(float x, float y, float octaves) {
        float t = 0.0f;
        for (float f = 1.0f; f <= octaves; f *= 2.0f) {
            t += Math.abs(noisef2(f * x, f * y)) / f;
        }
        return t;
    }

    private float noisef2(float x, float y) {
        float t = x + 4096.0f;
        int bx0 = ((int) t) & 255;
        int bx1 = (bx0 + 1) & 255;
        float rx0 = t - ((int) t);
        float rx1 = rx0 - 1.0f;
        float t2 = y + 4096.0f;
        int by0 = ((int) t2) & 255;
        int by1 = (by0 + 1) & 255;
        float ry0 = t2 - ((int) t2);
        float ry1 = ry0 - 1.0f;
        int[] iArr = this.p;
        int i = iArr[bx0];
        int j = iArr[bx1];
        int b00 = iArr[i + by0];
        int b10 = iArr[j + by0];
        int b01 = iArr[i + by1];
        int b11 = iArr[j + by1];
        float sx = noiseSCurve(rx0);
        float sy = noiseSCurve(ry0);
        float[][] fArr = this.g2;
        float[] fArr2 = fArr[b00];
        float u = (fArr2[0] * rx0) + (fArr2[1] * ry0);
        float[] fArr3 = fArr[b10];
        float v = (fArr3[0] * rx1) + (fArr3[1] * ry0);
        float a = mix(u, v, sx);
        float[][] fArr4 = this.g2;
        float[] fArr5 = fArr4[b01];
        float u2 = (fArr5[0] * rx0) + (fArr5[1] * ry1);
        float[] fArr6 = fArr4[b11];
        float v2 = (fArr6[0] * rx1) + (fArr6[1] * ry1);
        float b = mix(u2, v2, sx);
        return mix(a, b, sy) * 1.5f;
    }

    private float noiseSCurve(float t) {
        return t * t * (3.0f - (2.0f * t));
    }

    private float mix(float a, float b, float t) {
        return ((1.0f - t) * a) + (b * t);
    }

    private void loadTextures() {
        if (this.mResources == null) {
            Log.w(TAG, "Resources is null, skip texture load");
            return;
        }
        GLES20.glGenTextures(4, this.mTextures, 0);
        loadSingleTexture(R.drawable.sky, this.mTextures[0]);
        loadSingleTexture(R.drawable.sky, this.mTextures[1]);
        loadSingleTexture(R.drawable.sky, this.mTextures[2]);
        loadSingleTexture(R.drawable.sky, this.mTextures[3]);
        this.mTexturesLoaded = true;
        Log.d(TAG, "Textures loaded successfully (without aa_grass)");
    }

    private void loadSingleTexture(int resId, int texId) {
        GLES20.glBindTexture(3553, texId);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, 10497);
        GLES20.glTexParameteri(3553, 10243, 10497);
        Bitmap bitmap = null;
        try {
            try {
                BitmapFactory.Options options = new BitmapFactory.Options();
                options.inScaled = false;
                options.inPreferredConfig = Bitmap.Config.ARGB_8888;
                bitmap = BitmapFactory.decodeResource(this.mResources, resId, options);
                if (bitmap == null) {
                    Log.w(TAG, "Bitmap decode failed for resId: " + resId);
                    bitmap = Bitmap.createBitmap(256, 256, Bitmap.Config.ARGB_8888);
                    bitmap.eraseColor(Color.argb(255, 30, 80, 40));
                }
                GLUtils.texImage2D(3553, 0, bitmap, 0);
                if (bitmap == null || bitmap.isRecycled()) {
                    return;
                }
            } catch (Exception e) {
                Log.e(TAG, "Load texture failed", e);
                if (bitmap == null || bitmap.isRecycled()) {
                    return;
                }
            }
            bitmap.recycle();
        } catch (Throwable th) {
            if (bitmap != null && !bitmap.isRecycled()) {
                bitmap.recycle();
            }
            throw th;
        }
    }

    private int loadShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        if (shader != 0) {
            GLES20.glShaderSource(shader, source);
            GLES20.glCompileShader(shader);
            int[] compiled = new int[1];
            GLES20.glGetShaderiv(shader, 35713, compiled, 0);
            if (compiled[0] == 0) {
                Log.e(TAG, "Could not compile shader " + shaderType + ":" + GLES20.glGetShaderInfoLog(shader));
                GLES20.glDeleteShader(shader);
                return 0;
            }
            return shader;
        }
        return shader;
    }

    private int createProgram(String vertexSource, String fragmentSource) {
        int fragmentShader;
        int vertexShader = loadShader(35633, vertexSource);
        if (vertexShader == 0 || (fragmentShader = loadShader(35632, fragmentSource)) == 0) {
            return 0;
        }
        int program = GLES20.glCreateProgram();
        if (program != 0) {
            GLES20.glAttachShader(program, vertexShader);
            GLES20.glAttachShader(program, fragmentShader);
            GLES20.glLinkProgram(program);
            int[] linkStatus = new int[1];
            GLES20.glGetProgramiv(program, 35714, linkStatus, 0);
            if (linkStatus[0] != 1) {
                Log.e(TAG, "Could not link program: " + GLES20.glGetProgramInfoLog(program));
                GLES20.glDeleteProgram(program);
                return 0;
            }
            return program;
        }
        return program;
    }

    private void checkGLError(String op) {
        int error = GLES20.glGetError();
        if (error != 0) {
            Log.e(TAG, op + ": glError " + error);
            throw new RuntimeException(op + ": glError " + error);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        GLES20.glClearColor(0.05f, 0.1f, 0.15f, 1.0f);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        GLES20.glDisable(2929);
        initNoise();
        this.mSunCalculator = new SunCalculator(this.mLocation, this.mTimeZone.getID());
        updateSunTimes();
        createGrassProgram();
        createSkyProgram();
        initBlades();
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, 3.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        Matrix.orthoM(this.mProjectionMatrix, 0, -2.0f, 2.0f, -1.5f, 1.5f, 0.1f, 10.0f);
        checkGLError("GrassGL_onCreate");
        Log.d(TAG, "GL scene created successfully");
    }

    private void createGrassProgram() {
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec4 aPosition;\nattribute vec4 aColor;\nvarying vec4 vColor;\nvoid main() {\n  gl_Position = uMVPMatrix * aPosition;\n  vColor = aColor;\n}\n", "precision mediump float;\nvarying vec4 vColor;\nvoid main() {\n  gl_FragColor = vColor;\n}\n");
        this.mGrassProgram = createProgram;
        if (createProgram == 0) {
            Log.e(TAG, "Grass program create failed");
            return;
        }
        this.mGrassPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mGrassColorHandle = GLES20.glGetAttribLocation(this.mGrassProgram, "aColor");
        this.mGrassMatrixHandle = GLES20.glGetUniformLocation(this.mGrassProgram, "uMVPMatrix");
    }

    private void createSkyProgram() {
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec4 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * aPosition;\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uSkyTex;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_FragColor = texture2D(uSkyTex, vTexCoord);\n}\n");
        this.mSkyProgram = createProgram;
        if (createProgram == 0) {
            Log.e(TAG, "Sky program create failed");
            return;
        }
        this.mSkyPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mSkyTexCoordHandle = GLES20.glGetAttribLocation(this.mSkyProgram, "aTexCoord");
        this.mSkyMatrixHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uMVPMatrix");
        this.mSkyTexHandle = GLES20.glGetUniformLocation(this.mSkyProgram, "uSkyTex");
    }

    private void initBlades() {
        this.mBlades = new Blade[BLADE_COUNT];
        for (int i = 0; i < BLADE_COUNT; i++) {
            this.mBlades[i] = new Blade();
            this.mBlades[i].init(this.mRandom);
        }
        Log.d(TAG, "Blades initialized: 180");
    }

    private void drawBlade(Blade blade, float noiseTime) {
        float turbulence = turbulencef2(blade.turbulencex + noiseTime, noiseTime * 0.5f, 4.0f);
        float newAngle = (turbulence - 0.5f) * 0.5f;
        blade.angle = clamp(blade.angle + (((blade.offset + newAngle) - blade.angle) * 0.15f), -0.09f, MAX_BEND);
        float bottomX = blade.xPos + this.mWindOffset;
        float bottomY = blade.yPos;
        float bendDelta = blade.angle * blade.hardness;
        float si = blade.size * blade.scale;
        float bottomLeft = bottomX - si;
        float bottomY2 = bottomX + si;
        float bottomYPos = HALF_TESSELATION + bottomY;
        int color = hsbToRgb(blade.h, blade.s, mix(0.0f, blade.b, this.mBrightness));
        float r = Color.red(color) / 255.0f;
        float g = Color.green(color) / 255.0f;
        float b = Color.blue(color) / 255.0f;
        int vertexCount = (blade.size * 2) + 2;
        float[] vertices = new float[vertexCount * 7];
        int idx = 0 + 1;
        vertices[0] = bottomLeft;
        int idx2 = idx + 1;
        vertices[idx] = bottomYPos;
        int idx3 = idx2 + 1;
        vertices[idx2] = 0.0f;
        int idx4 = idx3 + 1;
        vertices[idx3] = r;
        int idx5 = idx4 + 1;
        vertices[idx4] = g;
        int idx6 = idx5 + 1;
        vertices[idx5] = b;
        int idx7 = idx6 + 1;
        vertices[idx6] = 1.0f;
        int idx8 = idx7 + 1;
        vertices[idx7] = bottomY2;
        int idx9 = idx8 + 1;
        vertices[idx8] = bottomYPos;
        int idx10 = idx9 + 1;
        vertices[idx9] = 0.0f;
        int idx11 = idx10 + 1;
        vertices[idx10] = r;
        int idx12 = idx11 + 1;
        vertices[idx11] = g;
        int idx13 = idx12 + 1;
        vertices[idx12] = b;
        int idx14 = idx13 + 1;
        vertices[idx13] = 1.0f;
        float bottomX2 = bottomX;
        int s = blade.size;
        float newAngle2 = 1.5707964f;
        while (s > 0) {
            float bottomLeft2 = bottomLeft;
            float topX = bottomX2 - (((float) Math.cos(newAngle2)) * blade.lengthX);
            float bottomRight = bottomY2;
            float topY = bottomY - (((float) Math.sin(newAngle2)) * blade.lengthY);
            float si2 = blade.scale * s;
            float spi = si2 - blade.scale;
            float topLeft = topX - spi;
            float topRight = topX + spi;
            float alpha = s / blade.size;
            int idx15 = idx14 + 1;
            vertices[idx14] = topLeft;
            int idx16 = idx15 + 1;
            vertices[idx15] = topY;
            int idx17 = idx16 + 1;
            vertices[idx16] = 0.0f;
            int idx18 = idx17 + 1;
            vertices[idx17] = r;
            int idx19 = idx18 + 1;
            vertices[idx18] = g;
            int idx20 = idx19 + 1;
            vertices[idx19] = b;
            int idx21 = idx20 + 1;
            vertices[idx20] = alpha;
            int idx22 = idx21 + 1;
            vertices[idx21] = topRight;
            int idx23 = idx22 + 1;
            vertices[idx22] = topY;
            int idx24 = idx23 + 1;
            vertices[idx23] = 0.0f;
            int idx25 = idx24 + 1;
            vertices[idx24] = r;
            int idx26 = idx25 + 1;
            vertices[idx25] = g;
            int idx27 = idx26 + 1;
            vertices[idx26] = b;
            idx14 = idx27 + 1;
            vertices[idx27] = alpha;
            bottomX2 = topX;
            newAngle2 += bendDelta;
            s--;
            bottomY = topY;
            bottomLeft = bottomLeft2;
            bottomY2 = bottomRight;
            si = si2;
        }
        int s2 = vertices.length;
        FloatBuffer vertexBuffer = ByteBuffer.allocateDirect(s2 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertexBuffer.put(vertices).position(0);
        GLES20.glEnableVertexAttribArray(this.mGrassPositionHandle);
        GLES20.glVertexAttribPointer(this.mGrassPositionHandle, 3, 5126, false, 28, (Buffer) vertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mGrassColorHandle);
        GLES20.glVertexAttribPointer(this.mGrassColorHandle, 4, 5126, false, 28, vertexBuffer.position(3));
        GLES20.glDrawArrays(5, 0, vertexCount);
        GLES20.glDisableVertexAttribArray(this.mGrassPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mGrassColorHandle);
        checkGLError("GrassGL_drawBlade");
    }

    private void drawSky() {
        int i;
        if (!this.mTexturesLoaded || (i = this.mSkyProgram) == 0) {
            return;
        }
        GLES20.glUseProgram(i);
        float[] skyModel = new float[16];
        Matrix.setIdentityM(skyModel, 0);
        Matrix.multiplyMM(this.mSkyMVPMatrix, 0, this.mViewMatrix, 0, skyModel, 0);
        float[] fArr = this.mSkyMVPMatrix;
        Matrix.multiplyMM(fArr, 0, this.mProjectionMatrix, 0, fArr, 0);
        GLES20.glUniformMatrix4fv(this.mSkyMatrixHandle, 1, false, this.mSkyMVPMatrix, 0);
        float[] skyVertices = {-1.0f, -1.0f, 0.0f, 0.0f, 1.0f, 1.0f, -1.0f, 0.0f, 1.0f, 1.0f, -1.0f, 1.0f, 0.0f, 0.0f, 0.0f, 1.0f, 1.0f, 0.0f, 1.0f, 0.0f};
        FloatBuffer skyBuffer = ByteBuffer.allocateDirect(skyVertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        skyBuffer.put(skyVertices).position(0);
        GLES20.glEnableVertexAttribArray(this.mSkyPositionHandle);
        GLES20.glVertexAttribPointer(this.mSkyPositionHandle, 3, 5126, false, 20, (Buffer) skyBuffer);
        GLES20.glEnableVertexAttribArray(this.mSkyTexCoordHandle);
        GLES20.glVertexAttribPointer(this.mSkyTexCoordHandle, 2, 5126, false, 20, skyBuffer.position(3));
        int skyTexId = selectSkyTexture();
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, skyTexId);
        GLES20.glUniform1i(this.mSkyTexHandle, 0);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mSkyPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mSkyTexCoordHandle);
        GLES20.glBindTexture(3553, 0);
        checkGLError("GrassGL_drawSky");
    }

    private int selectSkyTexture() {
        float f = this.mBrightness;
        if (f <= 0.1f) {
            return this.mTextures[0];
        }
        if (f <= 0.5f) {
            return this.mTextures[1];
        }
        if (f <= 0.9f) {
            return this.mTextures[2];
        }
        return this.mTextures[3];
    }

    private void updateSunTimes() {
        Calendar now = Calendar.getInstance(this.mTimeZone);
        double sunrise = this.mSunCalculator.computeSunriseTime(90.83d, now);
        double sunset = this.mSunCalculator.computeSunsetTime(90.83d, now);
        this.mDawn = (float) (sunrise - 0.5d);
        this.mMorning = (float) (sunrise + 1.0d);
        this.mAfternoon = (float) (sunset - 1.0d);
        this.mDusk = (float) (0.5d + sunset);
        Log.d(TAG, "Sun times - dawn: " + this.mDawn + ", morning: " + this.mMorning + ", afternoon: " + this.mAfternoon + ", dusk: " + this.mDusk);
    }

    /* JADX WARN: Removed duplicated region for block: B:12:0x0095  */
    /* JADX WARN: Removed duplicated region for block: B:18:? A[ADDED_TO_REGION, RETURN, SYNTHETIC] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateTimeState() {
        /*
            r14 = this;
            java.util.TimeZone r0 = r14.mTimeZone
            java.util.Calendar r0 = java.util.Calendar.getInstance(r0)
            r1 = 11
            int r1 = r0.get(r1)
            int r1 = r1 * 3600
            r2 = 12
            int r3 = r0.get(r2)
            int r3 = r3 * 60
            int r1 = r1 + r3
            r3 = 13
            int r4 = r0.get(r3)
            int r1 = r1 + r4
            float r1 = (float) r1
            r4 = 1202241536(0x47a8c000, float:86400.0)
            float r1 = r1 / r4
            float r4 = r14.mDawn
            r5 = 1036831949(0x3dcccccd, float:0.1)
            r6 = 0
            r7 = 1065353216(0x3f800000, float:1.0)
            int r8 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r8 < 0) goto L84
            float r8 = r14.mDusk
            int r9 = (r1 > r8 ? 1 : (r1 == r8 ? 0 : -1))
            if (r9 <= 0) goto L36
            goto L84
        L36:
            r9 = 1050253722(0x3e99999a, float:0.3)
            r10 = 1045220557(0x3e4ccccd, float:0.2)
            r11 = 1053609165(0x3ecccccd, float:0.4)
            int r12 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r12 < 0) goto L57
            float r12 = r14.mMorning
            int r13 = (r1 > r12 ? 1 : (r1 == r12 ? 0 : -1))
            if (r13 > 0) goto L57
            float r5 = r1 - r4
            float r12 = r12 - r4
            float r5 = r5 / r12
            float r4 = r14.mix(r6, r7, r5)
            r14.mBrightness = r4
            android.opengl.GLES20.glClearColor(r10, r9, r11, r7)
            goto L8f
        L57:
            float r4 = r14.mMorning
            int r4 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r4 <= 0) goto L6c
            float r4 = r14.mAfternoon
            int r4 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r4 >= 0) goto L6c
            r14.mBrightness = r7
            r4 = 1060320051(0x3f333333, float:0.7)
            android.opengl.GLES20.glClearColor(r5, r11, r4, r7)
            goto L8f
        L6c:
            float r4 = r14.mAfternoon
            int r5 = (r1 > r4 ? 1 : (r1 == r4 ? 0 : -1))
            if (r5 < 0) goto L8f
            int r5 = (r1 > r8 ? 1 : (r1 == r8 ? 0 : -1))
            if (r5 > 0) goto L8f
            float r5 = r1 - r4
            float r8 = r8 - r4
            float r5 = r5 / r8
            float r4 = r14.mix(r7, r6, r5)
            r14.mBrightness = r4
            android.opengl.GLES20.glClearColor(r9, r10, r11, r7)
            goto L8f
        L84:
            r14.mBrightness = r6
            r4 = 1028443341(0x3d4ccccd, float:0.05)
            r6 = 1041865114(0x3e19999a, float:0.15)
            android.opengl.GLES20.glClearColor(r4, r5, r6, r7)
        L8f:
            int r2 = r0.get(r2)
            if (r2 != 0) goto L9f
            int r2 = r0.get(r3)
            r3 = 5
            if (r2 >= r3) goto L9f
            r14.updateSunTimes()
        L9f:
            return
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.grass.GrassGL.updateTimeState():void");
    }

    private int hsbToRgb(float h, float s, float b) {
        float r = 0.0f;
        float g = 0.0f;
        float bVal = 0.0f;
        float hf = h - ((int) h);
        int i = (int) (hf * 6.0f);
        float f = (6.0f * hf) - i;
        float pv = (1.0f - s) * b;
        float qv = (1.0f - (s * f)) * b;
        float tv = (1.0f - ((1.0f - f) * s)) * b;
        switch (i) {
            case 0:
                r = b;
                g = tv;
                bVal = pv;
                break;
            case 1:
                r = qv;
                g = b;
                bVal = pv;
                break;
            case 2:
                r = pv;
                g = b;
                bVal = tv;
                break;
            case 3:
                r = pv;
                g = qv;
                bVal = b;
                break;
            case 4:
                r = tv;
                g = pv;
                bVal = b;
                break;
            case 5:
                r = b;
                g = pv;
                bVal = qv;
                break;
        }
        return Color.argb(255, (int) (r * 255.0f), (int) (g * 255.0f), (int) (255.0f * bVal));
    }

    private float clamp(float val, float min, float max) {
        return Math.max(min, Math.min(max, val));
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        if (!this.mIsCreated) {
            init();
        }
        long now = System.currentTimeMillis();
        float deltaTime = Math.min((now - this.mLastTimeMs) * 0.001f, 0.2f);
        this.mLastTimeMs = now;
        updateTimeState();
        GLES20.glClear(16384);
        drawSky();
        int i = this.mGrassProgram;
        if (i == 0) {
            return;
        }
        GLES20.glUseProgram(i);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        float[] fArr = this.mMVPMatrix;
        Matrix.multiplyMM(fArr, 0, this.mProjectionMatrix, 0, fArr, 0);
        GLES20.glUniformMatrix4fv(this.mGrassMatrixHandle, 1, false, this.mMVPMatrix, 0);
        float noiseTime = now * 4.0E-5f;
        for (Blade blade : this.mBlades) {
            drawBlade(blade, noiseTime);
        }
        float f = this.mWindOffset + (0.01f * deltaTime);
        this.mWindOffset = f;
        if (f > 1.0f) {
            this.mWindOffset = f - 1.0f;
        }
        checkGLError("GrassGL_drawFrame");
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        super.release();
        if (this.mTexturesLoaded) {
            GLES20.glDeleteTextures(4, this.mTextures, 0);
        }
        int i = this.mGrassProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
        }
        int i2 = this.mSkyProgram;
        if (i2 != 0) {
            GLES20.glDeleteProgram(i2);
        }
        Log.d(TAG, "GL scene released");
    }
}
