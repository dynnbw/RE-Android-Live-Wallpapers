package com.reandroid.wallpaper.seismo;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.GLES30;

import com.reandroid.gles.GLESScene;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;

/**
 * 地震波的 GLES 渲染。
 *
 * <p>原版用 Canvas 画折线。这里把折线拆成一段段四边形，再在每个采样点补一个
 * 小方块填住折角；颜色、粗细和坐标映射都照原版：时间向下流、加速度左右摆。
 */
public class SeismoGL extends GLESScene implements SensorEventListener {

    /** 10 秒 / 33 ms ≈ 303 个样本，留点余量。 */
    private static final int MAX_SAMPLES = 400;
    /** 每段线两个三角形，每个采样点再加一个小方块。 */
    private static final int VERTS_PER_SAMPLE = 12;

    private static final int FLOATS_PER_VERTEX = 2;

    private static final String VERTEX_SHADER = "attribute vec2 aPosition;\n"
            + "void main() {\n"
            + "    gl_Position = vec4(aPosition, 0.0, 1.0);\n"
            + "}\n";

    private static final String FRAGMENT_SHADER = "precision mediump float;\n"
            + "uniform vec4 uColor;\n"
            + "void main() {\n"
            + "    gl_FragColor = uColor;\n"
            + "}\n";

    private final Context mContext;
    private final SeismoScene mScene = new SeismoScene();
    private final FloatBuffer mVertexBuffer;

    private int mProgram;
    private int mPositionLoc;
    private int mColorLoc;
    private int mVertexCount;

    private SensorManager mSensorManager;
    private Sensor mAccelerometer;
    private boolean mSensorRegistered;

    private volatile float mAccX;
    private volatile float mAccY;
    private volatile float mAccZ;

    public SeismoGL(int width, int height, Context context) {
        super(width, height);
        mContext = context;
        mVertexBuffer = ByteBuffer.allocateDirect(
                        MAX_SAMPLES * VERTS_PER_SAMPLE * FLOATS_PER_VERTEX * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
    }

    /** 设置页注入入口（{@code PluginPrefsInjector} 按方法名反射查找）。 */
    public void setPluginPrefs(SharedPreferences prefs) {
        mScene.setPluginPrefs(prefs);
    }

    @Override
    protected void onCreate() {
        if (mProgram != 0) {
            return;
        }
        mProgram = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);
        if (mProgram == 0) {
            return;
        }
        mPositionLoc = GLES30.glGetAttribLocation(mProgram, "aPosition");
        mColorLoc = GLES30.glGetUniformLocation(mProgram, "uColor");
        GLES30.glEnable(GLES30.GL_BLEND);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
    }

    @Override
    public void start() {
        mScene.reset();
        registerSensor();
    }

    @Override
    public void stop() {
        unregisterSensor();
    }

    @Override
    public void release() {
        unregisterSensor();
        if (mProgram != 0) {
            GLES30.glDeleteProgram(mProgram);
            mProgram = 0;
        }
    }

    @Override
    public void drawFrame(long timeMs) {
        if (mProgram == 0) {
            return;
        }

        mScene.update(timeMs, mAccX, mAccY, mAccZ);

        GLES30.glViewport(0, 0, mWidth, mHeight);
        int background = mScene.backgroundColor();
        GLES30.glClearColor(
                ((background >> 16) & 0xFF) / 255f,
                ((background >> 8) & 0xFF) / 255f,
                (background & 0xFF) / 255f,
                1f);
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);

        buildLineGeometry();
        if (mVertexCount == 0) {
            return;
        }

        int line = mScene.lineColor();
        GLES30.glUseProgram(mProgram);
        GLES30.glUniform4f(
                mColorLoc,
                ((line >> 16) & 0xFF) / 255f,
                ((line >> 8) & 0xFF) / 255f,
                (line & 0xFF) / 255f,
                ((line >>> 24) & 0xFF) / 255f);
        mVertexBuffer.position(0);
        GLES30.glEnableVertexAttribArray(mPositionLoc);
        GLES30.glVertexAttribPointer(
                mPositionLoc, FLOATS_PER_VERTEX, GLES30.GL_FLOAT, false, 0, mVertexBuffer);
        GLES30.glDrawArrays(GLES30.GL_TRIANGLES, 0, mVertexCount);
        GLES30.glDisableVertexAttribArray(mPositionLoc);
    }

    private void buildLineGeometry() {
        mVertexBuffer.clear();
        mVertexCount = 0;

        int count = mScene.size();
        if (count == 0) {
            return;
        }
        long newestMs = mScene.get(count - 1).timeMs;
        // 原版线宽 = 画布宽度 / 300
        float half = Math.max(1f, mWidth / 300f) * 0.5f;

        float prevX = 0f;
        float prevY = 0f;
        boolean hasPrev = false;
        for (int i = 0; i < count; i++) {
            SeismoScene.Sample sample = mScene.get(i);
            float x = (mScene.axisValue(sample) / SeismoScene.MAX_ACCELERATION + 1f)
                    * (mWidth * 0.5f);
            float y = ((sample.timeMs - newestMs) / 1000f + SeismoScene.DISPLAY_MS / 1000f)
                    * mHeight
                    / (SeismoScene.DISPLAY_MS / 1000f);
            if (hasPrev) {
                addSegment(prevX, prevY, x, y, half);
            }
            addJoint(x, y, half);
            prevX = x;
            prevY = y;
            hasPrev = true;
        }
        mVertexBuffer.position(0);
    }

    private void addSegment(float x0, float y0, float x1, float y1, float half) {
        float dx = x1 - x0;
        float dy = y1 - y0;
        float length = (float) Math.hypot(dx, dy);
        if (length < 0.0001f) {
            return;
        }
        float nx = -dy / length * half;
        float ny = dx / length * half;
        addVertex(x0 + nx, y0 + ny);
        addVertex(x1 + nx, y1 + ny);
        addVertex(x0 - nx, y0 - ny);
        addVertex(x0 - nx, y0 - ny);
        addVertex(x1 + nx, y1 + ny);
        addVertex(x1 - nx, y1 - ny);
    }

    private void addJoint(float x, float y, float half) {
        addVertex(x - half, y - half);
        addVertex(x + half, y - half);
        addVertex(x - half, y + half);
        addVertex(x - half, y + half);
        addVertex(x + half, y - half);
        addVertex(x + half, y + half);
    }

    private void addVertex(float x, float y) {
        if (mVertexCount >= MAX_SAMPLES * VERTS_PER_SAMPLE) {
            return;
        }
        mVertexBuffer.put(x / mWidth * 2f - 1f);
        mVertexBuffer.put(1f - y / mHeight * 2f);
        mVertexCount++;
    }

    private void registerSensor() {
        if (mSensorRegistered) {
            return;
        }
        if (mSensorManager == null) {
            mSensorManager = (SensorManager) mContext.getSystemService(Context.SENSOR_SERVICE);
            if (mSensorManager != null) {
                mAccelerometer = mSensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER);
            }
        }
        if (mSensorManager != null && mAccelerometer != null) {
            mSensorManager.registerListener(this, mAccelerometer, SensorManager.SENSOR_DELAY_GAME);
            mSensorRegistered = true;
        }
    }

    private void unregisterSensor() {
        if (mSensorRegistered && mSensorManager != null) {
            mSensorManager.unregisterListener(this);
        }
        mSensorRegistered = false;
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null
                || event.sensor == null
                || event.sensor.getType() != Sensor.TYPE_ACCELEROMETER
                || event.values == null
                || event.values.length < 3) {
            return;
        }
        mAccX = event.values[0];
        mAccY = event.values[1];
        mAccZ = event.values[2];
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {
        // 加速度计精度变化不影响波形
    }
}
