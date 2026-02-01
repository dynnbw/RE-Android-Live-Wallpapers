package com.android.wallpaper.galaxy;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import com.android.wallpaper.R;
import com.android.wallpaper.gles.GLESScene;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class GalaxyGL extends GLESScene {
    private static final float ELLIPSE_RATIO = 0.892f;
    private static final float ELLIPSE_TWIST = 0.023f;
    private static final int PARTICLE_COUNT = 12000;
    private static final float PARTICLE_SIZE = 2.0f;
    private static final String TAG = "GalaxyGL";
    private int mColorHandle;
    private float mDeltaTime;
    private int mFlareTexture;
    private long mLastTimeMs;
    private float[] mMVPMatrix;
    private int mMatrixHandle;
    private float[] mModelMatrix;
    private FloatBuffer mParticleColorBuffer;
    private FloatBuffer mParticleVertexBuffer;
    private Particle[] mParticles;
    private int mPositionHandle;
    private int mProgram;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private Resources mResources;
    private float mRotationAngle;
    private int mSamplerHandle;
    private int mSizeHandle;
    private int mSpaceTexture;
    private float[] mViewMatrix;

    private static class Particle {
        float angle;
        float[] color;
        float radius;
        float speed;
        float z;

        private Particle() {
            this.color = new float[4];
        }

        void init(Random random, GalaxyGL galaxy) {
            float abs = ((float) Math.abs(random.nextGaussian())) * 0.5f;
            this.radius = abs;
            float min = Math.min(abs, 1.5f);
            this.radius = min;
            this.speed = 0.2f / (min + 0.1f);
            this.angle = random.nextFloat() * 360.0f;
            this.z = (random.nextFloat() - 0.5f) * 0.3f;
            float hue = this.radius * 60.0f;
            float value = (random.nextFloat() * 0.2f) + 0.8f;
            galaxy.hsv2rgb(hue, 0.8f, value, this.color);
            this.color[3] = (random.nextFloat() * 0.3f) + 0.7f;
        }

        void update(float deltaTime, float angle) {
            this.angle = angle;
        }

        void getPosition(float[] pos) {
            float x = this.radius * ((float) Math.cos(Math.toRadians(this.angle)));
            float y = this.radius * GalaxyGL.ELLIPSE_RATIO * ((float) Math.sin(Math.toRadians(this.angle)));
            pos[0] = x;
            pos[1] = y;
            pos[2] = this.z;
        }
    }

    public GalaxyGL(int width, int height) {
        super(width, height);
        this.mRandom = new Random();
        this.mProjectionMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mWidth = width;
        this.mHeight = height;
        this.mLastTimeMs = System.currentTimeMillis();
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setResources(Resources res) {
        this.mResources = res;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mResources == null) {
            return;
        }
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        createProgram();
        this.mFlareTexture = loadTexture(R.drawable.flares);
        this.mSpaceTexture = loadTexture(R.drawable.space);
        this.mParticles = new Particle[PARTICLE_COUNT];
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            this.mParticles[i] = new Particle();
            this.mParticles[i].init(this.mRandom, this);
        }
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        Matrix.perspectiveM(this.mProjectionMatrix, 0, 45.0f, this.mWidth / this.mHeight, 0.1f, 100.0f);
    }

    private void createProgram() {
        int vs = compileShader(35633, "uniform mat4 uMVPMatrix;\nattribute vec3 aPosition;\nattribute vec4 aColor;\nattribute float aSize;\nvarying vec4 vColor;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 1.0);\n  gl_PointSize = aSize;\n  vColor = aColor;\n}\n");
        int fs = compileShader(35632, "precision mediump float;\nvarying vec4 vColor;\nuniform sampler2D uSampler;\nvoid main() {\n  vec2 center = gl_PointCoord - vec2(0.5);\n  float dist = length(center * 2.0);\n  if (dist > 1.0) discard;\n  gl_FragColor = vColor;\n}\n");
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, vs);
        GLES20.glAttachShader(this.mProgram, fs);
        GLES20.glLinkProgram(this.mProgram);
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mColorHandle = GLES20.glGetAttribLocation(this.mProgram, "aColor");
        this.mSizeHandle = GLES20.glGetAttribLocation(this.mProgram, "aSize");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        GLES20.glDeleteShader(vs);
        GLES20.glDeleteShader(fs);
    }

    private int compileShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        return shader;
    }

    private int loadTexture(int resourceId) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeResource(this.mResources, resourceId, options);
        int[] texture = new int[1];
        GLES20.glGenTextures(1, texture, 0);
        GLES20.glBindTexture(3553, texture[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        bitmap.recycle();
        return texture[0];
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        long now = System.currentTimeMillis();
        float min = Math.min((now - this.mLastTimeMs) * 0.001f, 0.2f);
        this.mDeltaTime = min;
        this.mLastTimeMs = now;
        float f = this.mRotationAngle + (min * 15.0f);
        this.mRotationAngle = f;
        if (f >= 360.0f) {
            this.mRotationAngle = f - 360.0f;
        }
        GLES20.glClear(16640);
        GLES20.glUseProgram(this.mProgram);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.rotateM(this.mModelMatrix, 0, this.mRotationAngle, 0.0f, 0.0f, 1.0f);
        float[] mvMatrix = new float[16];
        Matrix.multiplyMM(mvMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, mvMatrix, 0);
        updateAndDrawParticles();
    }

    private void updateAndDrawParticles() {
        float[] positions = new float[36000];
        float[] colors = new float[48000];
        float[] sizes = new float[PARTICLE_COUNT];
        for (int i = 0; i < PARTICLE_COUNT; i++) {
            Particle p = this.mParticles[i];
            p.speed = 0.2f / (p.radius + 0.1f);
            float f = p.angle;
            float f2 = p.speed;
            float f3 = this.mDeltaTime;
            float newAngle = f + (f2 * f3 * 50.0f);
            p.update(f3, newAngle);
            float[] pos = new float[3];
            p.getPosition(pos);
            positions[i * 3] = pos[0];
            positions[(i * 3) + 1] = pos[1];
            positions[(i * 3) + 2] = pos[2];
            colors[i * 4] = p.color[0];
            colors[(i * 4) + 1] = p.color[1];
            colors[(i * 4) + 2] = p.color[2];
            colors[(i * 4) + 3] = p.color[3];
            sizes[i] = 2.0f;
        }
        int i2 = positions.length;
        FloatBuffer positionBuffer = ByteBuffer.allocateDirect(i2 * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        positionBuffer.put(positions).position(0);
        FloatBuffer colorBuffer = ByteBuffer.allocateDirect(colors.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        colorBuffer.put(colors).position(0);
        FloatBuffer sizeBuffer = ByteBuffer.allocateDirect(sizes.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        sizeBuffer.put(sizes).position(0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 12, (Buffer) positionBuffer);
        GLES20.glEnableVertexAttribArray(this.mColorHandle);
        GLES20.glVertexAttribPointer(this.mColorHandle, 4, 5126, false, 16, (Buffer) colorBuffer);
        GLES20.glEnableVertexAttribArray(this.mSizeHandle);
        GLES20.glVertexAttribPointer(this.mSizeHandle, 1, 5126, false, 4, (Buffer) sizeBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mFlareTexture);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glDrawArrays(0, 0, PARTICLE_COUNT);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mColorHandle);
        GLES20.glDisableVertexAttribArray(this.mSizeHandle);
    }

    /* JADX INFO: Access modifiers changed from: private */
    public void hsv2rgb(float h, float s, float v, float[] rgb) {
        float c = v * s;
        float x = (1.0f - Math.abs(((h / 60.0f) % PARTICLE_SIZE) - 1.0f)) * c;
        float m = v - c;
        float r = 0.0f;
        float g = 0.0f;
        float b = 0.0f;
        if (h >= 0.0f && h < 60.0f) {
            r = c;
            g = x;
            b = 0.0f;
        } else if (h >= 60.0f && h < 120.0f) {
            r = x;
            g = c;
            b = 0.0f;
        } else if (h >= 120.0f && h < 180.0f) {
            r = 0.0f;
            g = c;
            b = x;
        } else if (h >= 180.0f && h < 240.0f) {
            r = 0.0f;
            g = x;
            b = c;
        } else if (h >= 240.0f && h < 300.0f) {
            r = x;
            g = 0.0f;
            b = c;
        } else if (h >= 300.0f && h < 360.0f) {
            r = c;
            g = 0.0f;
            b = x;
        }
        rgb[0] = r + m;
        rgb[1] = g + m;
        rgb[2] = b + m;
    }
}
