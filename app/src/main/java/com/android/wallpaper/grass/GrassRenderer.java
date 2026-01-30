package com.android.wallpaper.grass;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.location.Location;
import android.location.LocationListener;
import android.location.LocationManager;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.Build;
import android.os.Bundle;
import android.util.Log;
import android.view.MotionEvent;

import com.android.wallpaper.base.GLRenderScene;
import com.android.wallpaper.fall.MathUtils;
import com.android.wallpaper.util.GLUtil;
import com.android.wallpaper.util.TextureUtil;
import com.android.wallpaper.R;

import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import java.nio.ByteBuffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Calendar;
import java.util.TimeZone;

/**
 * 草地壁纸渲染器（全量修复所有编译错误）
 */
public class GrassRenderer extends GLRenderScene {
    // 常量定义
    private static final String TAG = "GrassRenderer";
    private static final int BLADES_COUNT = 200;
    private static final float TESSELATION = 0.5f;
    private static final float MAX_BEND = 0.09f;
    private static final float HALF_PI = (float) Math.PI / 2.0f;
    private static final int B = 256;
    private static final int BM = 255;
    private static final int N = 4096;

    // 草叶数据模型
    private static class Blade {
        float angle;
        int size;
        float xPos;
        float yPos;
        float offset;
        float scale;
        float lengthX;
        float lengthY;
        float hardness;
        float h;
        float s;
        float b;
        float turbulencex;
    }

    // OpenGL资源
    private int mGrassProgram;
    private int mSkyProgram;
    private int mTextureNight;
    private int mTextureSunrise;
    private int mTextureSky;
    private int mTextureSunset;
    private int mTextureAa;
    private FloatBuffer mBladeVertexBuffer;
    private ShortBuffer mBladeIndexBuffer;
    private int mBladeIndexCount;

    // 矩阵
    private Blade[] mBlades = new Blade[BLADES_COUNT];
    private float[] mMVPMatrix = new float[16];
    private float[] mProjectionMatrix = new float[16];
    private float[] mViewMatrix = new float[16];

    // 时间参数
    private float mDawn = 6.0f / 24.0f;
    private float mMorning = 8.0f / 24.0f;
    private float mAfternoon = 16.0f / 24.0f;
    private float mDusk = 18.0f / 24.0f;
    private int mIsPreview = 0;

    // 系统服务
    private Context mContext;
    private LocationManager mLocationManager;
    private LocationUpdater mLocationUpdater;
    private TimezoneTracker mTimezoneTracker;

    // 噪声表
    private static int[] p = new int[B + B + 2];
    private static float[][] g2 = new float[B + B + 2][2];

    public GrassRenderer(Context context) {
        super(context);
        mContext = context.getApplicationContext();
        mLocationManager = (LocationManager) mContext.getSystemService(Context.LOCATION_SERVICE);
        initBlades();
        initNoise();
    }

    /**
     * 初始化草叶数据
     */
    private void initBlades() {
        for (int i = 0; i < BLADES_COUNT; i++) {
            Blade blade = new Blade();
            float size = MathUtils.random(4.0f) + 4.0f;
            blade.angle = 0.0f;
            blade.size = (int) (size / TESSELATION);
            blade.xPos = MathUtils.random(-mWidth, mWidth);
            blade.yPos = mHeight;
            blade.offset = MathUtils.random(0.2f) - 0.1f;
            blade.scale = 4.0f / (size / TESSELATION) + (MathUtils.random(0.6f) + 0.2f) * TESSELATION;
            blade.lengthX = (MathUtils.random(4.5f) + 3.0f) * TESSELATION * size;
            blade.lengthY = (MathUtils.random(5.5f) + 2.0f) * TESSELATION * size;
            blade.hardness = (MathUtils.random(1.0f) + 0.2f) * TESSELATION;
            blade.h = MathUtils.random(0.02f) + 0.2f;
            blade.s = MathUtils.random(0.22f) + 0.78f;
            blade.b = MathUtils.random(0.65f) + 0.35f;
            blade.turbulencex = blade.xPos * 0.006f;

            mBlades[i] = blade;
        }
        createBladeMesh();
    }

    /**
     * 创建草叶网格缓冲
     */
    private void createBladeMesh() {
        int totalVertices = 0;
        short[] indices = new short[BLADES_COUNT * 6 * 10];
        int idxIdx = 0;
        int vertexOffset = 0;

        for (Blade blade : mBlades) {
            int vertexCount = blade.size * 2 + 2;
            totalVertices += vertexCount;

            for (int ct = 0; ct < blade.size; ct++) {
                short v0 = (short) (vertexOffset + ct * 2);
                short v1 = (short) (v0 + 1);
                short v2 = (short) (v0 + 2);
                short v3 = (short) (v0 + 3);

                indices[idxIdx++] = v0;
                indices[idxIdx++] = v1;
                indices[idxIdx++] = v2;
                indices[idxIdx++] = v1;
                indices[idxIdx++] = v3;
                indices[idxIdx++] = v2;
            }
            vertexOffset += vertexCount;
        }

        mBladeIndexCount = idxIdx;
        mBladeIndexBuffer = GLUtil.createShortBuffer(indices);

        float[] vertices = new float[totalVertices * 5];
        mBladeVertexBuffer = GLUtil.createFloatBuffer(vertices);
    }

    /**
     * 初始化噪声表
     */
    private void initNoise() {
        int i, j, k;
        for (i = 0; i < B; i++) {
            p[i] = i;
            for (j = 0; j < 2; j++) {
                g2[i][j] = MathUtils.random(-1.0f, 1.0f);
            }
            normalize2(g2[i]);
        }

        for (i = B - 1; i >= 0; i--) {
            k = p[i];
            p[i] = p[j = MathUtils.randomInt(B)]; // 使用randomInt避免类型转换
            p[j] = k;
        }

        for (i = 0; i < B + 2; i++) {
            p[B + i] = p[i];
            System.arraycopy(g2[i], 0, g2[B + i], 0, 2);
        }
    }

    /**
     * 2D向量归一化
     */
    private void normalize2(float[] v) {
        float s = MathUtils.mag(v[0], v[1]);
        v[0] /= s;
        v[1] /= s;
    }

    /**
     * 2D噪声函数
     */
    private float noisef2(float x, float y) {
        int bx0, bx1, by0, by1, b00, b10, b01, b11;
        float rx0, rx1, ry0, ry1, sx, sy, a, b, u, v;
        float[] q;
        int i, j;

        float t = x + N;
        bx0 = ((int) t) & BM;
        bx1 = (bx0 + 1) & BM;
        rx0 = t - (int) t;
        rx1 = rx0 - 1.0f;

        t = y + N;
        by0 = ((int) t) & BM;
        by1 = (by0 + 1) & BM;
        ry0 = t - (int) t;
        ry1 = ry0 - 1.0f;

        i = p[bx0];
        j = p[bx1];
        b00 = p[i + by0];
        b10 = p[j + by0];
        b01 = p[i + by1];
        b11 = p[j + by1];

        sx = sCurve(rx0);
        sy = sCurve(ry0);

        q = g2[b00];
        u = rx0 * q[0] + ry0 * q[1];
        q = g2[b10];
        v = rx1 * q[0] + ry0 * q[1];
        a = MathUtils.lerp(u, v, sx);

        q = g2[b01];
        u = rx0 * q[0] + ry1 * q[1];
        q = g2[b11];
        v = rx1 * q[0] + ry1 * q[1];
        b = MathUtils.lerp(u, v, sx);
        b = MathUtils.lerp(a, b, sy);

        return 1.5f * b;
    }

    /**
     * 湍流噪声
     */
    private float turbulencef2(float x, float y, float octaves) {
        float t = 0.0f;
        for (float f = 1.0f; f <= octaves; f *= 2) {
            t += Math.abs(noisef2(f * x, f * y)) / f;
        }
        return t;
    }

    /**
     * S曲线
     */
    private float sCurve(float t) {
        return t * t * (3.0f - 2.0f * t);
    }

    @Override
    public void onSurfaceCreated(GL10 gl, EGLConfig config) {
        // 编译Shader
        mGrassProgram = GrassShader.createProgram(mResources, R.raw.grass_vertex, R.raw.grass_fragment);
        mSkyProgram = GrassShader.createProgram(mResources, R.raw.grass_sky_vertex, R.raw.grass_sky_fragment);

        // 加载纹理
        mTextureNight = TextureUtil.loadTexture(mResources, R.drawable.night);
        mTextureSunrise = TextureUtil.loadTexture(mResources, R.drawable.sunrise);
        mTextureSky = TextureUtil.loadTexture(mResources, R.drawable.sky);
        mTextureSunset = TextureUtil.loadTexture(mResources, R.drawable.sunset);
        mTextureAa = generateAlphaTexture();

        // 初始化矩阵
        Matrix.setLookAtM(mViewMatrix, 0, 0, 0, 3, 0, 0, 0, 0, 1, 0);

        // 渲染状态
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glEnable(GLES20.GL_BLEND);
        GLES20.glBlendFunc(GLES20.GL_SRC_ALPHA, GLES20.GL_ONE_MINUS_SRC_ALPHA);
        GLES20.glDisable(GLES20.GL_DEPTH_TEST);

        // 注册定位和时区监听
        registerLocationAndTimezone();

        GLUtil.checkGLError(TAG + "_onSurfaceCreated");
    }

    /**
     * 生成抗锯齿Alpha纹理（修复byte[] vs float[]类型转换）
     */
    private int generateAlphaTexture() {
        int[] textureId = new int[1];
        GLES20.glGenTextures(1, textureId, 0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, textureId[0]);

        // 设置纹理参数
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR_MIPMAP_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
        GLES20.glTexParameteri(GLES20.GL_TEXTURE_2D, GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

        // Mipmap 0 (2x2) - 修复类型转换：byte[] → ByteBuffer
        byte[] mip0 = new byte[]{0, -1, -1, 0};
        ByteBuffer mip0Buffer = ByteBuffer.allocateDirect(mip0.length);
        mip0Buffer.put(mip0);
        mip0Buffer.position(0);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 0, GLES20.GL_ALPHA, 2, 2, 0,
                GLES20.GL_ALPHA, GLES20.GL_UNSIGNED_BYTE, mip0Buffer);

        // Mipmap 1 (1x2)
        byte[] mip1 = new byte[]{64, 64};
        ByteBuffer mip1Buffer = ByteBuffer.allocateDirect(mip1.length);
        mip1Buffer.put(mip1);
        mip1Buffer.position(0);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 1, GLES20.GL_ALPHA, 1, 2, 0,
                GLES20.GL_ALPHA, GLES20.GL_UNSIGNED_BYTE, mip1Buffer);

        // Mipmap 2 (1x1)
        byte[] mip2 = new byte[]{0};
        ByteBuffer mip2Buffer = ByteBuffer.allocateDirect(mip2.length);
        mip2Buffer.put(mip2);
        mip2Buffer.position(0);
        GLES20.glTexImage2D(GLES20.GL_TEXTURE_2D, 2, GLES20.GL_ALPHA, 1, 1, 0,
                GLES20.GL_ALPHA, GLES20.GL_UNSIGNED_BYTE, mip2Buffer);

        // 生成Mipmap
        GLES20.glGenerateMipmap(GLES20.GL_TEXTURE_2D);

        return textureId[0];
    }

    /**
     * 注册定位和时区监听（修复API33+广播导出属性）
     */
    private void registerLocationAndTimezone() {
        // 时区广播
        if (mTimezoneTracker == null) {
            mTimezoneTracker = new TimezoneTracker();
            IntentFilter filter = new IntentFilter();
            filter.addAction(Intent.ACTION_DATE_CHANGED);
            filter.addAction(Intent.ACTION_TIME_CHANGED);
            filter.addAction(Intent.ACTION_TIMEZONE_CHANGED);

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                mContext.registerReceiver(mTimezoneTracker, filter, Context.RECEIVER_NOT_EXPORTED);
            } else {
                mContext.registerReceiver(mTimezoneTracker, filter);
            }
        }

        // 定位更新
        if (mLocationUpdater == null && GrassUtil.hasLocationPermission(mContext)) {
            mLocationUpdater = new LocationUpdater();
            try {
                mLocationManager.requestLocationUpdates(
                        LocationManager.NETWORK_PROVIDER,
                        3600000, 150000,
                        mLocationUpdater
                );
            } catch (IllegalArgumentException | SecurityException e) {
                Log.e(TAG, "Request location updates failed", e);
            }
        } else if (!GrassUtil.hasLocationPermission(mContext)) {
            Log.w(TAG, "No location permission, use default sun times");
        }

        updateSunTimes();
    }

    /**
     * 更新日出日落时间
     */
    private void updateSunTimes() {
        try {
            if (!GrassUtil.hasLocationPermission(mContext)) return;

            Location location = mLocationManager.getLastKnownLocation(LocationManager.NETWORK_PROVIDER);
            if (location != null) {
                // 简化版日出日落计算（实际项目可替换为完整SunCalculator）
                mDawn = 6.0f / 24.0f;
                mDusk = 18.0f / 24.0f;
                mMorning = mDawn + 1.0f / 12.0f;
                mAfternoon = mDusk - 1.0f / 12.0f;
            }
        } catch (SecurityException e) {
            Log.e(TAG, "Update sun times failed", e);
        }
    }

    @Override
    public void onSurfaceChanged(GL10 gl, int width, int height) {
        mWidth = width;
        mHeight = height;
        GLES20.glViewport(0, 0, width, height);

        // 更新投影矩阵
        Matrix.orthoM(mProjectionMatrix, 0, 0, width, height, 0, 1.0f, 7.0f);
        Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mViewMatrix, 0);

        // 更新草叶位置
        updateBlades();
    }

    /**
     * 更新草叶位置
     */
    private void updateBlades() {
        for (Blade blade : mBlades) {
            blade.xPos = MathUtils.random(-mWidth, mWidth);
            blade.turbulencex = blade.xPos * 0.006f;
            blade.yPos = mHeight;
        }
    }

    @Override
    public void onDrawFrame(GL10 gl) {
        GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);

        // 绘制天空
        drawSky();

        // 更新草叶顶点
        updateBladeVertices();

        // 绘制草叶
        drawGrass();

        GLUtil.checkGLError(TAG + "_onDrawFrame");
    }

    /**
     * 绘制天空背景
     */
    private void drawSky() {
        GLES20.glUseProgram(mSkyProgram);

        // MVP矩阵
        int mvpLoc = GLES20.glGetUniformLocation(mSkyProgram, "u_MVPMatrix");
        GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mMVPMatrix, 0);

        // 当前时间
        float now = getCurrentTime();
        int timeLoc = GLES20.glGetUniformLocation(mSkyProgram, "u_Time");
        GLES20.glUniform1f(timeLoc, now);

        // 天空阶段参数
        int phaseLoc = GLES20.glGetUniformLocation(mSkyProgram, "u_PhaseParams");
        GLES20.glUniform4f(phaseLoc, mDawn, mMorning, mAfternoon, mDusk);

        // 绑定纹理
        int texId = getSkyTextureId(now);
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, texId);
        int texLoc = GLES20.glGetUniformLocation(mSkyProgram, "u_Texture");
        GLES20.glUniform1i(texLoc, 0);

        // 全屏四边形
        float[] skyVertices = {
                0, 0, 0,
                mWidth, 0, 0,
                0, mHeight, 0,
                mWidth, mHeight, 0
        };
        FloatBuffer vertexBuffer = GLUtil.createFloatBuffer(skyVertices);
        int posLoc = GLES20.glGetAttribLocation(mSkyProgram, "a_Position");
        GLES20.glEnableVertexAttribArray(posLoc);
        GLES20.glVertexAttribPointer(posLoc, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer);

        // 纹理坐标
        float[] texCoords = {
                0, 1,
                2, 1,
                0, 0,
                2, 0
        };
        FloatBuffer texBuffer = GLUtil.createFloatBuffer(texCoords);
        int texCoordLoc = GLES20.glGetAttribLocation(mSkyProgram, "a_TexCoord");
        GLES20.glEnableVertexAttribArray(texCoordLoc);
        GLES20.glVertexAttribPointer(texCoordLoc, 2, GLES20.GL_FLOAT, false, 0, texBuffer);

        // 绘制
        GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

        // 清理状态
        GLES20.glDisableVertexAttribArray(posLoc);
        GLES20.glDisableVertexAttribArray(texCoordLoc);
    }

    /**
     * 获取当前时间（0~1）
     */
    private float getCurrentTime() {
        if (mIsPreview == 1) {
            return MathUtils.random(0.0f, 1.0f);
        }

        Calendar cal = Calendar.getInstance(TimeZone.getDefault());
        int hour = cal.get(Calendar.HOUR_OF_DAY);
        int minute = cal.get(Calendar.MINUTE);
        int second = cal.get(Calendar.SECOND);
        return (hour * 3600 + minute * 60 + second) / 86400.0f;
    }

    /**
     * 获取天空纹理ID
     */
    private int getSkyTextureId(float now) {
        if (now >= 0.0f && now < mDawn) {
            return mTextureNight;
        } else if (now >= mDawn && now <= mMorning) {
            float mid = (mDawn + mMorning) / 2;
            return now <= mid ? mTextureNight : mTextureSunrise;
        } else if (now > mMorning && now < mAfternoon) {
            return mTextureSky;
        } else if (now >= mAfternoon && now <= mDusk) {
            float mid = (mAfternoon + mDusk) / 2;
            return now <= mid ? mTextureSky : mTextureSunset;
        } else {
            return mTextureNight;
        }
    }

    /**
     * 更新草叶顶点数据
     */
    private void updateBladeVertices() {
        float now = System.currentTimeMillis() * 0.00004f;
        float brightness = getGrassBrightness();
        float xOffset = mXOffset * mWidth;
        int vertexIdx = 0;

        for (Blade blade : mBlades) {
            float turbulence = turbulencef2(blade.turbulencex, now, 4.0f) - 0.5f;
            float newAngle = turbulence * 0.5f;
            blade.angle = MathUtils.lerp(
                    blade.angle,
                    MathUtils.constrain(newAngle + blade.offset, -MAX_BEND, MAX_BEND),
                    0.15f
            );

            float currentAngle = HALF_PI;
            float bottomX = blade.xPos + xOffset;
            float bottomY = blade.yPos;
            float d = blade.angle * blade.hardness;
            float si = blade.size * blade.scale;
            float bottomLeft = bottomX - si;
            float bottomRight = bottomX + si;
            float bottom = bottomY + TESSELATION * 0.5f;

            // HSB转RGB
            float[] color = GrassUtil.hsbToRgb(blade.h, blade.s, MathUtils.lerp(0.0f, blade.b, brightness));

            // 底部顶点
            mBladeVertexBuffer.put(vertexIdx++, bottomLeft);
            mBladeVertexBuffer.put(vertexIdx++, bottom);
            mBladeVertexBuffer.put(vertexIdx++, color[0]);
            mBladeVertexBuffer.put(vertexIdx++, color[1]);
            mBladeVertexBuffer.put(vertexIdx++, color[2]);

            mBladeVertexBuffer.put(vertexIdx++, bottomRight);
            mBladeVertexBuffer.put(vertexIdx++, bottom);
            mBladeVertexBuffer.put(vertexIdx++, color[0]);
            mBladeVertexBuffer.put(vertexIdx++, color[1]);
            mBladeVertexBuffer.put(vertexIdx++, color[2]);

            // 草叶主体
            for (int size = blade.size; size > 0; size--) {
                float topX = bottomX - (float) Math.cos(currentAngle) * blade.lengthX;
                float topY = bottomY - (float) Math.sin(currentAngle) * blade.lengthY;
                float spi = (float) size * blade.scale - blade.scale;
                float topLeft = topX - spi;
                float topRight = topX + spi;

                mBladeVertexBuffer.put(vertexIdx++, topLeft);
                mBladeVertexBuffer.put(vertexIdx++, topY);
                mBladeVertexBuffer.put(vertexIdx++, color[0]);
                mBladeVertexBuffer.put(vertexIdx++, color[1]);
                mBladeVertexBuffer.put(vertexIdx++, color[2]);

                mBladeVertexBuffer.put(vertexIdx++, topRight);
                mBladeVertexBuffer.put(vertexIdx++, topY);
                mBladeVertexBuffer.put(vertexIdx++, color[0]);
                mBladeVertexBuffer.put(vertexIdx++, color[1]);
                mBladeVertexBuffer.put(vertexIdx++, color[2]);

                bottomX = topX;
                bottomY = topY;
                currentAngle += d;
            }
        }

        mBladeVertexBuffer.position(0);
    }

    /**
     * 获取草叶亮度
     */
    private float getGrassBrightness() {
        float now = getCurrentTime();
        if (now >= 0.0f && now < mDawn) {
            return 0.0f;
        } else if (now >= mDawn && now <= mMorning) {
            float mid = mDawn + (mMorning - mDawn) * 0.5f;
            return now <= mid ? MathUtils.norm(mDawn, mid, now) : 1.0f;
        } else if (now > mMorning && now < mAfternoon) {
            return 1.0f;
        } else if (now >= mAfternoon && now <= mDusk) {
            float mid = mAfternoon + (mDusk - mAfternoon) * 0.5f;
            return now <= mid ? 1.0f : 1.0f - MathUtils.norm(mid, mDusk, now);
        } else {
            return 0.0f;
        }
    }

    /**
     * 绘制草叶
     */
    private void drawGrass() {
        GLES20.glUseProgram(mGrassProgram);

        // MVP矩阵
        int mvpLoc = GLES20.glGetUniformLocation(mGrassProgram, "u_MVPMatrix");
        GLES20.glUniformMatrix4fv(mvpLoc, 1, false, mMVPMatrix, 0);

        // 绑定Alpha纹理
        GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
        GLES20.glBindTexture(GLES20.GL_TEXTURE_2D, mTextureAa);
        int texLoc = GLES20.glGetUniformLocation(mGrassProgram, "u_AlphaTexture");
        GLES20.glUniform1i(texLoc, 0);

        // 顶点位置
        int posLoc = GLES20.glGetAttribLocation(mGrassProgram, "a_Position");
        GLES20.glEnableVertexAttribArray(posLoc);
        GLES20.glVertexAttribPointer(posLoc, 2, GLES20.GL_FLOAT, false, 5 * 4, mBladeVertexBuffer);

        // 顶点颜色
        int colorLoc = GLES20.glGetAttribLocation(mGrassProgram, "a_Color");
        GLES20.glEnableVertexAttribArray(colorLoc);
        mBladeVertexBuffer.position(2);
        GLES20.glVertexAttribPointer(colorLoc, 3, GLES20.GL_FLOAT, false, 5 * 4, mBladeVertexBuffer);

        // 绘制草叶
        GLES20.glDrawElements(
                GLES20.GL_TRIANGLES,
                mBladeIndexCount,
                GLES20.GL_UNSIGNED_SHORT,
                mBladeIndexBuffer
        );

        // 清理状态
        GLES20.glDisableVertexAttribArray(posLoc);
        GLES20.glDisableVertexAttribArray(colorLoc);
        mBladeVertexBuffer.position(0);
    }

    /**
     * 定位更新监听器
     */
    private class LocationUpdater implements LocationListener {
        @Override
        public void onLocationChanged(Location location) {
            updateSunTimes();
        }

        @Override
        public void onStatusChanged(String provider, int status, Bundle extras) {}

        @Override
        public void onProviderEnabled(String provider) {}

        @Override
        public void onProviderDisabled(String provider) {}
    }

    /**
     * 时区广播接收器
     */
    private class TimezoneTracker extends BroadcastReceiver {
        @Override
        public void onReceive(Context context, Intent intent) {
            updateSunTimes();
        }
    }

    @Override
    public void release() {
        // 释放OpenGL资源
        GLES20.glDeleteProgram(mGrassProgram);
        GLES20.glDeleteProgram(mSkyProgram);
        int[] textures = {mTextureNight, mTextureSunrise, mTextureSky, mTextureSunset, mTextureAa};
        GLES20.glDeleteTextures(textures.length, textures, 0);

        // 取消广播和定位
        if (mTimezoneTracker != null) {
            try {
                mContext.unregisterReceiver(mTimezoneTracker);
            } catch (IllegalArgumentException e) {
                Log.e(TAG, "Unregister receiver failed", e);
            }
            mTimezoneTracker = null;
        }

        if (mLocationUpdater != null && mLocationManager != null) {
            try {
                mLocationManager.removeUpdates(mLocationUpdater);
            } catch (SecurityException e) {
                Log.e(TAG, "Remove location updates failed", e);
            }
            mLocationUpdater = null;
        }

        // 清空引用
        mBlades = null;
        mBladeVertexBuffer = null;
        mBladeIndexBuffer = null;
        mContext = null;
        mLocationManager = null;
    }

    @Override
    protected int createProgram(int vertexResId, int fragmentResId) {
        return GrassShader.createProgram(mResources, vertexResId, fragmentResId);
    }

    @Override
    public void onTouchEvent(MotionEvent event) {
        super.onTouchEvent(event);
    }

    /**
     * 设置预览模式
     */
    public void setPreviewMode(int isPreview) {
        mIsPreview = isPreview;
    }
}