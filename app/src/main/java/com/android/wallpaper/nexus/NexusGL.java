package com.android.wallpaper.nexus;

import android.content.res.Resources;
import android.opengl.GLES20;
import android.opengl.Matrix;
import com.android.wallpaper.gles.GLESScene;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class NexusGL extends GLESScene {
    private static final int RING_COUNT = 8;
    private static final int SEGMENT_COUNT = 64;
    private static final String TAG = "NexusGL";
    private int mColorHandle;
    private float mDeltaTime;
    private long mLastTimeMs;
    private float[] mMVPMatrix;
    private int mMatrixHandle;
    private float[] mModelMatrix;
    private int mPositionHandle;
    private int mProgram;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private Resources mResources;
    private Ring[] mRings;
    private float mTime;
    private float[] mViewMatrix;

    private static class Ring {
        float frequency;
        float hue;
        float phase;
        float radius;
        float thickness;

        private Ring() {
        }

        void init(Random random, int index) {
            this.radius = (index * 0.15f) + 0.2f;
            this.phase = random.nextFloat() * 360.0f;
            this.frequency = 1.0f - (index * 0.1f);
            this.thickness = 0.05f;
            this.hue = (index * 45.0f) % 360.0f;
        }

        float getAmplitude(float time) {
            return (((float) Math.sin((this.phase + time) * this.frequency)) * 0.5f) + 0.5f;
        }
    }

    public NexusGL(int width, int height) {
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
        GLES20.glClearColor(0.02f, 0.02f, 0.05f, 1.0f);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        createProgram();
        this.mRings = new Ring[8];
        for (int i = 0; i < 8; i++) {
            this.mRings[i] = new Ring();
            this.mRings[i].init(this.mRandom, i);
        }
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        Matrix.orthoM(this.mProjectionMatrix, 0, -1.0f, 1.0f, -1.5f, 1.5f, 0.1f, 10.0f);
        this.mTime = 0.0f;
    }

    private void createProgram() {
        int vs = compileShader(35633, "uniform mat4 uMVPMatrix;\nattribute vec4 aPosition;\nattribute vec3 aColor;\nvarying vec3 vColor;\nvarying float vAlpha;\nvoid main() {\n  gl_Position = uMVPMatrix * aPosition;\n  vColor = aColor;\n  vAlpha = aPosition.w;\n}\n");
        int fs = compileShader(35632, "precision mediump float;\nvarying vec3 vColor;\nvarying float vAlpha;\nvoid main() {\n  gl_FragColor = vec4(vColor, vAlpha);\n}\n");
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, vs);
        GLES20.glAttachShader(this.mProgram, fs);
        GLES20.glLinkProgram(this.mProgram);
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mColorHandle = GLES20.glGetAttribLocation(this.mProgram, "aColor");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        GLES20.glDeleteShader(vs);
        GLES20.glDeleteShader(fs);
    }

    private int compileShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        return shader;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        long now = System.currentTimeMillis();
        float min = Math.min((now - this.mLastTimeMs) * 0.001f, 0.2f);
        this.mDeltaTime = min;
        this.mLastTimeMs = now;
        this.mTime += min;
        GLES20.glClear(16640);
        GLES20.glUseProgram(this.mProgram);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        float[] mvMatrix = new float[16];
        Matrix.multiplyMM(mvMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, mvMatrix, 0);
        for (Ring ring : this.mRings) {
            drawRing(ring);
        }
    }

    private void drawRing(Ring ring) {
        float amplitude = ring.getAmplitude(this.mTime);
        float radius = ring.radius * amplitude;
        float alpha = 0.7f * amplitude;
        float[] color = new float[3];
        hsv2rgb(ring.hue, 1.0f, 1.0f, color);
        float[] vertices = new float[260];
        float[] colors = new float[195];
        int i = 0;
        while (i <= 64) {
            double d = i * 2;
            Double.isNaN(d);
            float angle = (float) ((d * 3.141592653589793d) / 64.0d);
            float x = ((float) Math.cos(angle)) * radius;
            float[] color2 = color;
            float y = ((float) Math.sin(angle)) * radius;
            vertices[i * 4] = x;
            vertices[(i * 4) + 1] = y;
            vertices[(i * 4) + 2] = 0.0f;
            vertices[(i * 4) + 3] = alpha;
            colors[i * 3] = color2[0];
            colors[(i * 3) + 1] = color2[1];
            colors[(i * 3) + 2] = color2[2];
            i++;
            color = color2;
        }
        FloatBuffer vertexBuffer = ByteBuffer.allocateDirect(vertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertexBuffer.put(vertices).position(0);
        FloatBuffer colorBuffer = ByteBuffer.allocateDirect(colors.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        colorBuffer.put(colors).position(0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 4, 5126, false, 16, (Buffer) vertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mColorHandle);
        GLES20.glVertexAttribPointer(this.mColorHandle, 3, 5126, false, 12, (Buffer) colorBuffer);
        GLES20.glDrawArrays(2, 0, 65);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mColorHandle);
    }

    private void hsv2rgb(float h, float s, float v, float[] rgb) {
        float c = v * s;
        float x = (1.0f - Math.abs(((h / 60.0f) % 2.0f) - 1.0f)) * c;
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
