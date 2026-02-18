package com.reandroid.wallpaper.flsorescence;

import android.opengl.GLES20;
import android.opengl.Matrix;
import androidx.vectordrawable.graphics.drawable.PathInterpolatorCompat;
import com.reandroid.wallpaper.gles.GLESScene;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class FlsorescenceGL extends GLESScene {
    private static final int MAX_DOTS = 200;
    public static final String PREFS_NAME = "flsorescence";
    private static final String TAG = "FlsorescenceGL";
    private static final String fragmentShaderCode = "precision mediump float;uniform sampler2D uTexture;varying vec2 vTexCoord;varying vec4 vColor;varying float vAlpha;void main() {  vec4 texColor = texture2D(uTexture, vTexCoord);  gl_FragColor = vec4(vColor.rgb, texColor.a * vAlpha);}";
    private static final String vertexShaderCode = "uniform mat4 uMVPMatrix;attribute vec4 aPosition;attribute vec2 aTexCoord;attribute vec4 aColor;attribute float aAlpha;varying vec2 vTexCoord;varying vec4 vColor;varying float vAlpha;void main() {  gl_Position = uMVPMatrix * aPosition;  vTexCoord = aTexCoord;  vColor = aColor;  vAlpha = aAlpha;}";
    private final int[][] GLOW_POS;
    private int mActiveDots;
    private int mColorScheme;
    private int[] mDotTextures;
    private FlsorescenceDot[] mFlsorescenceDots;
    private ShortBuffer mIndexBuffer;
    private long mLastTime;
    private float[] mMVPMatrix;
    private float[] mModelMatrix;
    private int mPattern;
    private int mProgram;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private float mScale;
    private float mScreenRatio;
    private int mShape;
    private float mSpeed;
    private FloatBuffer mTexCoordBuffer;
    private float mTime;
    private int mUnitCnt;
    private FloatBuffer mVertexBuffer;
    private float[] mViewMatrix;
    private int maAlphaHandle;
    private int maColorHandle;
    private int maPositionHandle;
    private int maTexCoordHandle;
    private int muMVPMatrixHandle;
    private int muTextureHandle;
    private final float[][][] objColor;

    private static class FlsorescenceDot {
        float alpha;
        float[] color;
        float life;
        float maxLife;
        float rotation;
        float rotationSpeed;
        float size;
        long startTime;
        int type;
        float vx;
        float vy;
        float x;
        float y;

        private FlsorescenceDot() {
        }
    }

    public FlsorescenceGL(int i, int i2) {
        super(i, i2);
        this.mMVPMatrix = new float[16];
        this.mProjectionMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mFlsorescenceDots = new FlsorescenceDot[200];
        this.mActiveDots = 50;
        this.mRandom = new Random();
        this.mShape = 0;
        this.mColorScheme = 0;
        this.mScale = 1.0f;
        this.mSpeed = 1.0f;
        this.mPattern = 0;
        this.mUnitCnt = 0;
        this.mLastTime = System.currentTimeMillis();
        this.mTime = 0.0f;
        this.mDotTextures = new int[4];
        this.objColor = new float[][][]{new float[][]{new float[]{0.117f, 0.372f, 0.921f, 1.0f}, new float[]{0.408f, 0.753f, 0.858f, 1.0f}, new float[]{0.46f, 0.137f, 0.519f, 0.5f}, new float[]{0.462f, 0.227f, 0.874f, 1.0f}, new float[]{0.016f, 0.016f, 0.016f, 1.0f}, new float[]{0.141f, 0.224f, 0.926f, 1.0f}, new float[]{0.016f, 0.094f, 0.149f, 1.0f}, new float[]{0.082f, 0.047f, 0.259f, 1.0f}, new float[]{0.2f, 0.2f, 0.2f, 1.0f}, new float[]{0.016f, 0.016f, 0.016f, 1.0f}, new float[]{0.102f, 0.22f, 0.4f, 1.0f}, new float[]{0.133f, 0.067f, 0.196f, 0.5f}, new float[]{0.086f, 0.122f, 0.294f, 1.0f}, new float[]{0.075f, 0.094f, 0.18f, 1.0f}, new float[]{0.102f, 0.18f, 0.376f, 1.0f}, new float[]{0.047f, 0.121f, 0.173f, 1.0f}}, new float[][]{new float[]{0.633f, 0.888f, 0.067f, 1.0f}, new float[]{0.42f, 0.812f, 0.106f, 1.0f}, new float[]{0.811f, 0.809f, 0.007f, 1.0f}, new float[]{0.518f, 0.831f, 0.016f, 1.0f}, new float[]{0.365f, 0.906f, 0.035f, 0.7f}}, new float[][]{new float[]{0.882f, 0.419f, 0.125f, 1.0f}, new float[]{0.925f, 0.616f, 0.07f, 1.0f}, new float[]{0.745f, 0.58f, 0.12f, 1.0f}, new float[]{0.914f, 0.663f, 0.063f, 1.0f}, new float[]{0.921f, 0.45f, 0.133f, 1.0f}}};
        this.GLOW_POS = new int[][]{new int[]{7, 1, 1, 2, 0, PathInterpolatorCompat.MAX_NUM_POINTS, 11000}, new int[]{17, 4, 2, 2, 0, 5200, 13700}, new int[]{22, 3, 0, 2, 0, 3600, 10700}, new int[]{6, 17, 2, 2, 0, 1800, 9700}, new int[]{12, 9, 0, 2, 0, PathInterpolatorCompat.MAX_NUM_POINTS, 10000}, new int[]{17, 11, 0, 2, 0, 4200, 13700}, new int[]{22, 13, 2, 2, 0, 2200, 11700}, new int[]{23, 18, 1, 2, 0, 1200, 7700}, new int[]{21, 22, 1, 2, 0, 4000, 12000}, new int[]{10, 24, 2, 2, 0, 2000, 8600}};
        this.mScreenRatio = i / i2;
        for (int i3 = 0; i3 < 200; i3++) {
            this.mFlsorescenceDots[i3] = new FlsorescenceDot();
            this.mFlsorescenceDots[i3].color = new float[4];
        }
        for (int i4 = 0; i4 < this.mActiveDots; i4++) {
            initDot(i4);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        initVertices();
        int loadShader = loadShader(35633, vertexShaderCode);
        int loadShader2 = loadShader(35632, fragmentShaderCode);
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(this.mProgram, loadShader2);
        GLES20.glLinkProgram(this.mProgram);
        this.maPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.maTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.maColorHandle = GLES20.glGetAttribLocation(this.mProgram, "aColor");
        this.maAlphaHandle = GLES20.glGetAttribLocation(this.mProgram, "aAlpha");
        this.muMVPMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.muTextureHandle = GLES20.glGetUniformLocation(this.mProgram, "uTexture");
        createTextures();
        float width = getWidth() / getHeight();
        Matrix.orthoM(this.mProjectionMatrix, 0, -width, width, -1.0f, 1.0f, -1.0f, 1.0f);
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, -1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        int[] iArr = this.mDotTextures;
        if (iArr == null || iArr.length <= 0) {
            return;
        }
        GLES20.glDeleteTextures(iArr.length, iArr, 0);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        float f = (j - this.mLastTime) / 1000.0f;
        this.mLastTime = System.currentTimeMillis();
        this.mTime += this.mSpeed * f;
        updateDots(f);
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(16384);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        GLES20.glUseProgram(this.mProgram);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, this.mViewMatrix, 0);
        GLES20.glUniformMatrix4fv(this.muMVPMatrixHandle, 1, false, this.mMVPMatrix, 0);
        drawDots();
        GLES20.glDisable(3042);
    }

    private void drawDots() {
        for (int i = 0; i < this.mActiveDots; i++) {
            FlsorescenceDot flsorescenceDot = this.mFlsorescenceDots[i];
            Matrix.setIdentityM(this.mModelMatrix, 0);
            Matrix.translateM(this.mModelMatrix, 0, flsorescenceDot.x, flsorescenceDot.y, 0.0f);
            Matrix.scaleM(this.mModelMatrix, 0, flsorescenceDot.size * this.mScale, flsorescenceDot.size * this.mScale, 1.0f);
            Matrix.rotateM(this.mModelMatrix, 0, flsorescenceDot.rotation, 0.0f, 0.0f, 1.0f);
            Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, this.mViewMatrix, 0);
            float[] fArr = this.mMVPMatrix;
            Matrix.multiplyMM(fArr, 0, fArr, 0, this.mModelMatrix, 0);
            GLES20.glUniformMatrix4fv(this.muMVPMatrixHandle, 1, false, this.mMVPMatrix, 0);
            GLES20.glVertexAttrib4fv(this.maColorHandle, flsorescenceDot.color, 0);
            GLES20.glVertexAttrib1f(this.maAlphaHandle, flsorescenceDot.alpha);
            int i2 = flsorescenceDot.type % 4;
            GLES20.glActiveTexture(33984);
            GLES20.glBindTexture(3553, this.mDotTextures[i2]);
            GLES20.glUniform1i(this.muTextureHandle, 0);
            GLES20.glVertexAttribPointer(this.maPositionHandle, 3, 5126, false, 0, (Buffer) this.mVertexBuffer);
            GLES20.glEnableVertexAttribArray(this.maPositionHandle);
            GLES20.glVertexAttribPointer(this.maTexCoordHandle, 2, 5126, false, 0, (Buffer) this.mTexCoordBuffer);
            GLES20.glEnableVertexAttribArray(this.maTexCoordHandle);
            GLES20.glDrawElements(4, 6, 5123, this.mIndexBuffer);
        }
    }

    private void updateDots(float f) {
        for (int i = 0; i < this.mActiveDots; i++) {
            FlsorescenceDot flsorescenceDot = this.mFlsorescenceDots[i];
            flsorescenceDot.life -= f;
            if (flsorescenceDot.life <= 0.0f) {
                initDot(i);
            } else {
                float f2 = flsorescenceDot.life / flsorescenceDot.maxLife;
                if (f2 < 0.2f) {
                    flsorescenceDot.alpha = f2 * 5.0f;
                } else if (f2 > 0.8f) {
                    flsorescenceDot.alpha = (1.0f - f2) * 5.0f;
                } else {
                    flsorescenceDot.alpha = 1.0f;
                }
                flsorescenceDot.x += flsorescenceDot.vx * f * this.mSpeed;
                flsorescenceDot.y += flsorescenceDot.vy * f * this.mSpeed;
                flsorescenceDot.rotation += flsorescenceDot.rotationSpeed * f;
                updateDotMotion(flsorescenceDot, f, i);
                if (flsorescenceDot.x < -1.5f || flsorescenceDot.x > 1.5f || flsorescenceDot.y < -1.5f || flsorescenceDot.y > 1.5f) {
                    initDot(i);
                }
            }
        }
    }

    private void updateDotMotion(FlsorescenceDot flsorescenceDot, float f, int i) {
        int i2 = this.mPattern;
        if (i2 == 1) {
            float f2 = (this.mTime * 0.5f) % 1.0f;
            if (f2 < 0.2f) {
                flsorescenceDot.vx = 0.1f;
                flsorescenceDot.vy = 0.0f;
                return;
            }
            if (f2 < 0.4f) {
                flsorescenceDot.vx = 0.0f;
                flsorescenceDot.vy = 0.1f;
                return;
            } else if (f2 < 0.6f) {
                flsorescenceDot.vx = -0.1f;
                flsorescenceDot.vy = 0.0f;
                return;
            } else if (f2 < 0.8f) {
                flsorescenceDot.vx = 0.0f;
                flsorescenceDot.vy = -0.1f;
                return;
            } else {
                flsorescenceDot.vx = 0.05f;
                flsorescenceDot.vy = 0.05f;
                return;
            }
        }
        if (i2 != 2) {
            return;
        }
        float f3 = (this.mTime * 0.5f) % 1.0f;
        if (f3 < 0.2f) {
            flsorescenceDot.vx = -0.1f;
            flsorescenceDot.vy = 0.0f;
            return;
        }
        if (f3 < 0.4f) {
            flsorescenceDot.vx = 0.0f;
            flsorescenceDot.vy = -0.1f;
        } else if (f3 < 0.6f) {
            flsorescenceDot.vx = 0.1f;
            flsorescenceDot.vy = 0.0f;
        } else if (f3 < 0.8f) {
            flsorescenceDot.vx = 0.0f;
            flsorescenceDot.vy = 0.1f;
        } else {
            flsorescenceDot.vx = -0.05f;
            flsorescenceDot.vy = -0.05f;
        }
    }

    private void initDot(int i) {
        FlsorescenceDot flsorescenceDot = this.mFlsorescenceDots[i];
        flsorescenceDot.x = (this.mRandom.nextFloat() - 0.5f) * 2.0f;
        flsorescenceDot.y = (this.mRandom.nextFloat() - 0.5f) * 2.0f;
        flsorescenceDot.vx = (this.mRandom.nextFloat() - 0.5f) * 0.2f;
        flsorescenceDot.vy = (this.mRandom.nextFloat() - 0.5f) * 0.2f;
        flsorescenceDot.size = (this.mRandom.nextFloat() * 0.07f) + 0.03f;
        flsorescenceDot.type = this.mRandom.nextInt(4);
        setColor(flsorescenceDot);
        flsorescenceDot.maxLife = (this.mRandom.nextFloat() * 10.0f) + 5.0f;
        flsorescenceDot.life = flsorescenceDot.maxLife;
        flsorescenceDot.rotation = this.mRandom.nextFloat() * 360.0f;
        flsorescenceDot.rotationSpeed = (this.mRandom.nextFloat() - 0.5f) * 45.0f;
        flsorescenceDot.startTime = System.currentTimeMillis();
    }

    private void setColor(FlsorescenceDot flsorescenceDot) {
        int i = this.mColorScheme;
        if (i >= 0) {
            float[][][] fArr = this.objColor;
            if (i < fArr.length) {
                float[][] fArr2 = fArr[i];
                float[] fArr3 = fArr2[this.mRandom.nextInt(fArr2.length)];
                flsorescenceDot.color[0] = fArr3[0];
                flsorescenceDot.color[1] = fArr3[1];
                flsorescenceDot.color[2] = fArr3[2];
                flsorescenceDot.color[3] = fArr3[3];
                return;
            }
        }
        flsorescenceDot.color[0] = 0.117f;
        flsorescenceDot.color[1] = 0.372f;
        flsorescenceDot.color[2] = 0.921f;
        flsorescenceDot.color[3] = 1.0f;
    }

    private void initVertices() {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(48);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        this.mVertexBuffer = asFloatBuffer;
        asFloatBuffer.put(new float[]{-0.5f, -0.5f, 0.0f, 0.5f, -0.5f, 0.0f, -0.5f, 0.5f, 0.0f, 0.5f, 0.5f, 0.0f});
        this.mVertexBuffer.position(0);
        ByteBuffer allocateDirect2 = ByteBuffer.allocateDirect(32);
        allocateDirect2.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer2 = allocateDirect2.asFloatBuffer();
        this.mTexCoordBuffer = asFloatBuffer2;
        asFloatBuffer2.put(new float[]{0.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f});
        this.mTexCoordBuffer.position(0);
        ByteBuffer allocateDirect3 = ByteBuffer.allocateDirect(12);
        allocateDirect3.order(ByteOrder.nativeOrder());
        ShortBuffer asShortBuffer = allocateDirect3.asShortBuffer();
        this.mIndexBuffer = asShortBuffer;
        asShortBuffer.put(new short[]{0, 1, 2, 1, 3, 2});
        this.mIndexBuffer.position(0);
    }

    private void createTextures() {
        for (int i = 0; i < 4; i++) {
            this.mDotTextures[i] = createDefaultTexture();
        }
    }

    private int createDefaultTexture() {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        int i = iArr[0];
        GLES20.glBindTexture(3553, i);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(16384);
        allocateDirect.order(ByteOrder.nativeOrder());
        for (int i2 = 0; i2 < 64; i2++) {
            for (int i3 = 0; i3 < 64; i3++) {
                float f = 64 / 2.0f;
                float f2 = i3 - f;
                float f3 = i2 - f;
                float sqrt = ((float) Math.sqrt((f2 * f2) + (f3 * f3))) / f;
                float max = Math.max(0.0f, (float) Math.exp((-sqrt) * sqrt * 2.0f));
                allocateDirect.put((byte) -1);
                allocateDirect.put((byte) -1);
                allocateDirect.put((byte) -1);
                allocateDirect.put((byte) (max * 255.0f));
            }
        }
        allocateDirect.position(0);
        GLES20.glTexImage2D(3553, 0, 6408, 64, 64, 0, 6408, 5121, allocateDirect);
        return i;
    }

    private int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        return glCreateShader;
    }

    public void setShape(int i) {
        this.mShape = i;
    }

    public void setColorScheme(int i) {
        this.mColorScheme = i;
        for (int i2 = 0; i2 < this.mActiveDots; i2++) {
            setColor(this.mFlsorescenceDots[i2]);
        }
    }

    public void setScale(float f) {
        this.mScale = f;
    }

    public void setSpeed(float f) {
        this.mSpeed = f;
    }

    public void setPattern(int i) {
        this.mPattern = i;
    }

    public void setUnitCnt(int i) {
        this.mUnitCnt = i;
        this.mActiveDots = Math.min(200, Math.max(10, (i * 10) + 50));
        for (int i2 = 0; i2 < this.mActiveDots; i2++) {
            if (this.mFlsorescenceDots[i2].life <= 0.0f) {
                initDot(i2);
            }
        }
    }

    public void setActiveDots(int i) {
        this.mActiveDots = Math.min(200, Math.max(1, i));
        for (int i2 = 0; i2 < this.mActiveDots; i2++) {
            if (this.mFlsorescenceDots[i2].life <= 0.0f) {
                initDot(i2);
            }
        }
    }
}
