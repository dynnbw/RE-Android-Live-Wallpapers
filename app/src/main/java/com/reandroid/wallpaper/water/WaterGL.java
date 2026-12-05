/*
 * Copyright (C) 2009 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.reandroid.wallpaper.water;

import android.content.Context;
import android.graphics.Bitmap;
import android.opengl.GLES30;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.view.MotionEvent;

import com.reandroid.gles.GLESScene;
import com.reandroid.utils.AssetLoader;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.Random;

/**
 * 2009 年初版 Water（Basic 壁纸）的 GLES 重制。
 *
 * 参考实现是当时的 fall.rs / FallRS：河床照片和半透明云层叠在带涟漪的网格上，
 * 14 片阔叶从顶部飘落，落水时激起波纹。这里按原版参数逐项还原，没有日夜、
 * 藻光等后来加的东西。
 */
public class WaterGL extends GLESScene {

    private static final int MESH_RESOLUTION = 48;
    private static final int LEAVES_COUNT = 14;
    private static final int LEAVES_TEXTURES = 4;
    private static final float LEAF_SIZE = 0.55f;
    private static final float GL_WIDTH = 2.0f;
    /** 参考实现的逻辑帧率：逐帧常量按 30fps 写，运行时再按真实帧间隔换算。 */
    private static final float REFERENCE_FPS = 30f;
    /** 每参考帧（30fps）的下落步进，乘时间系数后与实际刷新率无关。 */
    private static final float LEAF_FALL_STEP = 0.005f;
    /** 涟漪对 UV 的扰动强度。参考实现的 0.005 在实际分辨率下几乎看不见，这里加强到可感知。 */
    private static final float RIPPLE_UV_SCALE = 5.0f;
    /** 云层（天空反射）的不透明度；icon 里的云是水面主体，不能只做淡叠层。 */
    private static final float CLOUD_ALPHA = 0.85f;

    private final Context mContext;

    private int mWaterProgram;
    private int mLeafProgram;
    private int mWaterPosHandle;
    private int mWaterTexHandle;
    private int mWaterMvpHandle;
    private int mWaterSamplerHandle;
    private int mWaterColorHandle;
    private int mWaterXformHandle;
    private int mLeafPosHandle;
    private int mLeafTexHandle;
    private int mLeafMvpHandle;
    private int mLeafSamplerHandle;
    private int mLeafColorHandle;

    private int mRiverbedTex;
    private int mLeavesTex;
    private int mCloudsTex;

    private int mMeshW;
    private int mMeshH;
    private float mGlHeight = 2.0f;
    private float[] mPosX = new float[0];
    private float[] mPosY = new float[0];
    private float[] mVertZ = new float[0];
    private float[] mBaseU = new float[0];
    private float[] mBaseV = new float[0];
    private float[] mSrcU = new float[0];
    private float[] mSrcT = new float[0];
    private FloatBuffer mPosBuffer;
    private FloatBuffer mTexBuffer;
    private ShortBuffer mIndexBuffer;

    private final WaterRippleField mRipples = new WaterRippleField();
    /** 上一帧的时间戳；-1 表示还没有基准。 */
    private long mLastFrameMs = -1L;
    /** 涟漪生成的时间累加器，单位是参考帧。 */
    private float mDropSpawnAccum;

    private final float[] mLeafX = new float[LEAVES_COUNT];
    private final float[] mLeafY = new float[LEAVES_COUNT];
    private final float[] mLeafScale = new float[LEAVES_COUNT];
    private final float[] mLeafAngle = new float[LEAVES_COUNT];
    private final float[] mLeafSpin = new float[LEAVES_COUNT];
    private final float[] mLeafU1 = new float[LEAVES_COUNT];
    private final float[] mLeafU2 = new float[LEAVES_COUNT];
    private final float[] mLeafAltitude = new float[LEAVES_COUNT];
    private final float[] mLeafRippled = new float[LEAVES_COUNT];
    private final float[] mLeafDx = new float[LEAVES_COUNT];
    private final float[] mLeafDy = new float[LEAVES_COUNT];

    private float mXOffset;
    private float mSkyX;
    private float mSkyY;
    private float mSkySpeedX;
    private float mSkySpeedY;
    private boolean mRotate;
    private boolean mReady;

    private final float[] mProj = new float[16];
    private final float[] mModel = new float[16];
    private final float[] mMvp = new float[16];
    private final float[] mLeafModel = new float[16];
    private final float[] mLeafVerts = new float[20];
    private final FloatBuffer mLeafQuad = createFloatBuffer(new float[20]);
    private final Random mRandom = new Random();

    private final Object mDropLock = new Object();
    private float mPendingDropX = Float.NaN;
    private float mPendingDropY;

    public WaterGL(Context context, int width, int height) {
        super(width, height);
        mContext = context;
    }

    @Override
    protected void onCreate() {
        String waterVs = AssetLoader.readText(mContext, "water/shaders/water_vs.glsl");
        String waterFs = AssetLoader.readText(mContext, "water/shaders/water_fs.glsl");
        String leafVs = AssetLoader.readText(mContext, "water/shaders/leaf_vs.glsl");
        String leafFs = AssetLoader.readText(mContext, "water/shaders/leaf_fs.glsl");
        mWaterProgram = createProgram(waterVs, waterFs);
        mLeafProgram = createProgram(leafVs, leafFs);
        if (mWaterProgram == 0 || mLeafProgram == 0) {
            return;
        }

        mWaterPosHandle = GLES30.glGetAttribLocation(mWaterProgram, "aPosition");
        mWaterTexHandle = GLES30.glGetAttribLocation(mWaterProgram, "aTexCoord");
        mWaterMvpHandle = GLES30.glGetUniformLocation(mWaterProgram, "uMVPMatrix");
        mWaterSamplerHandle = GLES30.glGetUniformLocation(mWaterProgram, "uSampler");
        mWaterColorHandle = GLES30.glGetUniformLocation(mWaterProgram, "uColor");
        mWaterXformHandle = GLES30.glGetUniformLocation(mWaterProgram, "uTexXform");

        mLeafPosHandle = GLES30.glGetAttribLocation(mLeafProgram, "aPosition");
        mLeafTexHandle = GLES30.glGetAttribLocation(mLeafProgram, "aTexCoord");
        mLeafMvpHandle = GLES30.glGetUniformLocation(mLeafProgram, "uMVPMatrix");
        mLeafSamplerHandle = GLES30.glGetUniformLocation(mLeafProgram, "uSampler");
        mLeafColorHandle = GLES30.glGetUniformLocation(mLeafProgram, "uColor");

        mRiverbedTex = loadTexture("water/drawable/riverbed.jpg");
        mLeavesTex = loadTexture("water/drawable/leaves.png");
        mCloudsTex = loadTexture("water/drawable/clouds.jpg");

        mRipples.reset();
        buildMesh();
        initLeaves();
        mSkySpeedX = random(-0.001f, 0.001f);
        mSkySpeedY = random(0.00008f, 0.0002f);
        mReady = true;
    }

    @Override
    public void resize(int width, int height) {
        super.resize(width, height);
        if (mReady) {
            buildMesh();
            // 网格尺寸变了，叶子的初始位置也按新高度重新铺一遍。
            initLeaves();
        }
    }

    @Override
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        mXOffset = xOffset;
    }

    @Override
    public void onTouchEvent(MotionEvent event) {
        if (event.getActionMasked() == MotionEvent.ACTION_DOWN) {
            queueDrop(event.getX() + mWidth * mXOffset, event.getY());
        }
    }

    @Override
    public void onCommand(String action, int x, int y, int z) {
        if ("android.wallpaper.tap".equals(action) || "android.home.drop".equals(action)) {
            queueDrop(x + mWidth * mXOffset, y);
        }
    }

    private void queueDrop(float x, float y) {
        synchronized (mDropLock) {
            mPendingDropX = x;
            mPendingDropY = y;
        }
    }

    @Override
    public void drawFrame(long timeMs) {
        if (!mReady) {
            return;
        }
        float frameScale = advanceTime(timeMs);
        consumePendingDrop();

        // 参考实现每帧生成一圈涟漪；按时间累加，换刷新率时密度不变。
        mDropSpawnAccum += frameScale;
        while (mDropSpawnAccum >= 1f) {
            mDropSpawnAccum -= 1f;
            if (anyDropDecayed()) {
                int i = mRandom.nextInt(LEAVES_COUNT);
                genLeafDrop(i, mRandom.nextFloat() * 0.3f + 0.1f);
            }
        }

        generateRipples(frameScale);
        uploadMesh();

        GLES30.glClearColor(0f, 0f, 0f, 1f);
        GLES30.glClear(GLES30.GL_COLOR_BUFFER_BIT);
        GLES30.glEnable(GLES30.GL_BLEND);

        Matrix.setIdentityM(mModel, 0);
        if (mRotate) {
            Matrix.rotateM(mModel, 0, 90f, 0f, 0f, 1f);
        }
        Matrix.multiplyMM(mMvp, 0, mProj, 0, mModel, 0);

        drawWater(mRiverbedTex, 0.5f, -1f, 0.5f * mXOffset, 0f, 1f, GLES30.GL_ONE, GLES30.GL_ONE);
        drawWater(
                mCloudsTex,
                1f,
                1f,
                mSkyX + mXOffset,
                mSkyY,
                CLOUD_ALPHA,
                GLES30.GL_SRC_ALPHA,
                GLES30.GL_ONE_MINUS_SRC_ALPHA);

        mSkyX += mSkySpeedX * frameScale;
        mSkyY += mSkySpeedY * frameScale;
        if (mSkyX > 1f || mSkyX < -1f) mSkyX = 0f;
        if (mSkyY > 1f) mSkyY = 0f;

        drawLeaves(frameScale);
    }

    private void consumePendingDrop() {
        float px;
        float py;
        synchronized (mDropLock) {
            if (Float.isNaN(mPendingDropX)) return;
            px = mPendingDropX;
            py = mPendingDropY;
            mPendingDropX = Float.NaN;
        }
        addDrop(px, py);
    }

    /**
     * 把相邻两帧的真实间隔换算成"参考帧数"（30fps 下 1 帧 = 1）。
     *
     * <p>第一帧按一帧算；间隔为负或异常大时夹住，避免切后台回来动画瞬移。
     */
    private float advanceTime(long timeMs) {
        float scale = frameScale(mLastFrameMs, timeMs);
        mLastFrameMs = timeMs;
        return scale;
    }

    static float frameScale(long previousMs, long nowMs) {
        if (previousMs < 0L) {
            return 1f;
        }
        float dt = (nowMs - previousMs) / 1000f;
        if (dt < 0f) {
            dt = 0f;
        }
        if (dt > 0.1f) {
            dt = 0.1f;
        }
        return dt * REFERENCE_FPS;
    }

    private void buildMesh() {
        int min = Math.min(mWidth, mHeight);
        int max = Math.max(mWidth, mHeight);
        if (min <= 0) return;
        int w0 = MESH_RESOLUTION;
        int h0 = (int) (MESH_RESOLUTION * (max / (float) min));
        mGlHeight = 2.0f * max / (float) min;
        float quadWidth = 2.0f / w0;
        float quadHeight = mGlHeight / h0;

        int wRes = w0 + 2;
        int hRes = h0 + 2;
        mMeshW = wRes + 1;
        mMeshH = hRes + 1;
        int vertexCount = mMeshW * mMeshH;
        mPosX = new float[vertexCount];
        mPosY = new float[vertexCount];
        mVertZ = new float[vertexCount];
        mBaseU = new float[vertexCount];
        mBaseV = new float[vertexCount];
        mSrcU = new float[vertexCount];
        mSrcT = new float[vertexCount];

        int idx = 0;
        for (int y = 0; y <= hRes; y++) {
            boolean shift = (y & 1) == 0;
            float yPos = y * quadHeight - mGlHeight * 0.5f - quadHeight;
            float t = 1.0f - y / (float) hRes;
            for (int x = 0; x <= wRes; x++) {
                float xPos = -1.0f + x * quadWidth - (shift ? quadWidth : quadWidth * 0.5f);
                mPosX[idx] = xPos;
                mPosY[idx] = yPos;
                mBaseU[idx] = x / (float) wRes;
                mBaseV[idx] = t;
                mSrcU[idx] = mBaseU[idx];
                mSrcT[idx] = mBaseV[idx];
                idx++;
            }
        }

        short[] indices = new short[wRes * hRes * 6];
        int ic = 0;
        for (int y = 0; y < hRes; y++) {
            boolean shift = (y & 1) == 0;
            int base = y * mMeshW;
            for (int x = 0; x < wRes; x++) {
                int i = base + x;
                int iwr1 = i + mMeshW;
                if (shift) {
                    indices[ic++] = (short) i;
                    indices[ic++] = (short) (i + 1);
                    indices[ic++] = (short) iwr1;
                    indices[ic++] = (short) (i + 1);
                    indices[ic++] = (short) (iwr1 + 1);
                    indices[ic++] = (short) iwr1;
                } else {
                    indices[ic++] = (short) i;
                    indices[ic++] = (short) (iwr1 + 1);
                    indices[ic++] = (short) iwr1;
                    indices[ic++] = (short) i;
                    indices[ic++] = (short) (i + 1);
                    indices[ic++] = (short) (iwr1 + 1);
                }
            }
        }

        mPosBuffer = ByteBuffer.allocateDirect(vertexCount * 3 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        mTexBuffer = ByteBuffer.allocateDirect(vertexCount * 2 * 4)
                .order(ByteOrder.nativeOrder())
                .asFloatBuffer();
        mIndexBuffer = ByteBuffer.allocateDirect(indices.length * 2)
                .order(ByteOrder.nativeOrder())
                .asShortBuffer();
        mIndexBuffer.put(indices).position(0);

        updateProjection();
    }

    private void updateProjection() {
        mRotate = mWidth > mHeight;
        float xHalf = mRotate ? mWidth / (float) mHeight : 1f;
        float yHalf = mRotate ? 1f : mHeight / (float) mWidth;
        Matrix.orthoM(mProj, 0, -xHalf, xHalf, -yHalf, yHalf, -1f, 1f);
    }

    private void initLeaves() {
        for (int i = 0; i < LEAVES_COUNT; i++) {
            int sprite = mRandom.nextInt(LEAVES_TEXTURES);
            mLeafX[i] = random(-GL_WIDTH, GL_WIDTH);
            mLeafY[i] = random(-mGlHeight * 0.5f, mGlHeight * 0.5f);
            mLeafScale[i] = random(0.4f, 0.5f);
            mLeafAngle[i] = random(0f, 360f);
            mLeafSpin[i] = (float) Math.toDegrees(random(-0.02f, 0.02f)) * 0.25f;
            mLeafU1[i] = sprite / (float) LEAVES_TEXTURES;
            mLeafU2[i] = (sprite + 1f) / LEAVES_TEXTURES;
            mLeafAltitude[i] = -1f;
            mLeafRippled[i] = 1f;
            mLeafDx[i] = random(-0.02f, 0.02f) / 60f;
            mLeafDy[i] = -0.08f * random(0.9f, 1.1f) / 60f;
        }
    }

    private void generateRipples(float frameScale) {
        int width = mMeshW;
        int height = mMeshH;
        float ratio = width / GL_WIDTH;
        float xShift = mXOffset * ratio * 2f;
        float fw = 1f / width;
        float fh = 1f / height;

        for (int y = 0; y < height; y++) {
            int row = y * width;
            for (int x = 0; x < width; x++) {
                float z = 0f;
                for (int d = 0; d < WaterRippleField.MAX_DROPS; d++) {
                    float amp = mRipples.amplitude(d);
                    if (amp > 0.01f) {
                        float dx = (mRipples.x(d) - xShift) - x;
                        float dy = mRipples.y(d) - y;
                        float dist2 = dx * dx + dy * dy;
                        float spread = mRipples.spread(d);
                        if (dist2 < spread * spread) {
                            float dist = (float) Math.sqrt(dist2);
                            float a = amp * (dist / spread);
                            z += (float) Math.sin(spread - dist) * a;
                        }
                    }
                }
                mVertZ[row + x] = z;
            }
        }

        for (int y = 0; y < height - 1; y++) {
            int row = y * width;
            for (int x = 0; x < width - 1; x++) {
                int i = row + x;
                float n1x = mPosX[i + 1] - mPosX[i];
                float n1y = mPosY[i + 1] - mPosY[i];
                float n1z = mVertZ[i + 1] - mVertZ[i];
                float n2x = mPosX[i + width] - mPosX[i];
                float n2y = mPosY[i + width] - mPosY[i];
                float n2z = mVertZ[i + width] - mVertZ[i];

                float n3x = n1y * n2z - n1z * n2y;
                float n3y = n1z * n2x - n1x * n2z;

                float m1x = mPosX[i + width + 1] - mPosX[i];
                float m1y = mPosY[i + width + 1] - mPosY[i];
                float m1z = mVertZ[i + width + 1] - mVertZ[i];
                float m2x = m1y * n2z - m1z * n2y;
                float m2y = m1z * n2x - m1x * n2z;

                mSrcU[i] = x * fw + (n3x + m2x) * RIPPLE_UV_SCALE;
                mSrcT[i] = y * fh + (n3y + m2y) * RIPPLE_UV_SCALE;
            }
        }

        mRipples.advance(frameScale);
    }

    private boolean anyDropDecayed() {
        for (int i = 0; i < WaterRippleField.MAX_DROPS; i++) {
            if (mRipples.amplitude(i) < 0.005f) {
                return true;
            }
        }
        return false;
    }

    private void drop(float x, float y, float amp) {
        // 网格行号在参考实现里是向下取整后再翻转的，这里保持逐位一致
        mRipples.add((int) x, (int) (mMeshH - (int) y - 1f), amp);
    }

    private void addDrop(float x, float y) {
        if (!mRotate) {
            drop((x / mWidth) * mMeshW, (y / mHeight) * mMeshH, 1f);
        } else {
            drop(mMeshW - (y / mHeight) * mMeshW, (x / mWidth) * mMeshH, 1f);
        }
    }

    private void genLeafDrop(int i, float amp) {
        float nx = (mLeafX[i] + GL_WIDTH * 0.5f) / GL_WIDTH;
        float ny = (mLeafY[i] + mGlHeight * 0.5f) / mGlHeight;
        drop(nx * mMeshW, mMeshH - ny * mMeshH, amp);
    }

    private void uploadMesh() {
        int count = mMeshW * mMeshH;
        mPosBuffer.position(0);
        mTexBuffer.position(0);
        for (int i = 0; i < count; i++) {
            mPosBuffer.put(mPosX[i]).put(mPosY[i]).put(mVertZ[i]);
            mTexBuffer.put(mSrcU[i]).put(mSrcT[i]);
        }
        mPosBuffer.position(0);
        mTexBuffer.position(0);
    }

    private void drawWater(
            int texture,
            float sx,
            float sy,
            float tx,
            float ty,
            float alpha,
            int srcBlend,
            int dstBlend) {
        GLES30.glUseProgram(mWaterProgram);
        GLES30.glBlendFunc(srcBlend, dstBlend);
        GLES30.glUniformMatrix4fv(mWaterMvpHandle, 1, false, mMvp, 0);
        GLES30.glUniform4f(mWaterXformHandle, sx, sy, tx, ty);
        GLES30.glUniform4f(mWaterColorHandle, 1f, 1f, 1f, alpha);
        GLES30.glUniform1i(mWaterSamplerHandle, 0);
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, texture);

        GLES30.glEnableVertexAttribArray(mWaterPosHandle);
        GLES30.glVertexAttribPointer(mWaterPosHandle, 3, GLES30.GL_FLOAT, false, 0, mPosBuffer);
        GLES30.glEnableVertexAttribArray(mWaterTexHandle);
        GLES30.glVertexAttribPointer(mWaterTexHandle, 2, GLES30.GL_FLOAT, false, 0, mTexBuffer);

        GLES30.glDrawElements(
                GLES30.GL_TRIANGLES, mIndexBuffer.limit(), GLES30.GL_UNSIGNED_SHORT, mIndexBuffer);

        GLES30.glDisableVertexAttribArray(mWaterPosHandle);
        GLES30.glDisableVertexAttribArray(mWaterTexHandle);
    }

    private void drawLeaves(float frameScale) {
        GLES30.glUseProgram(mLeafProgram);
        GLES30.glBlendFunc(GLES30.GL_SRC_ALPHA, GLES30.GL_ONE_MINUS_SRC_ALPHA);
        GLES30.glUniform1i(mLeafSamplerHandle, 0);
        GLES30.glActiveTexture(GLES30.GL_TEXTURE0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, mLeavesTex);

        for (int i = 0; i < LEAVES_COUNT; i++) {
            drawLeaf(i, frameScale);
        }
    }

    private void drawLeaf(int i, float frameScale) {
        float x = mLeafX[i];
        float y = mLeafY[i];
        float scale = mLeafScale[i];
        float altitude = mLeafAltitude[i];
        float angle = mLeafAngle[i];
        float u1 = mLeafU1[i];
        float u2 = mLeafU2[i];

        if (altitude > 0f) {
            drawLeafQuad(x, y, scale, angle, 0f, u1, u2, 0f, 0f, 0f, 0.15f);
        }
        float alpha = 1f;
        if (altitude >= 0.4f) {
            alpha = 1f - (altitude - 0.5f) / 0.1f;
            alpha = Math.max(0f, Math.min(1f, alpha));
        }
        drawLeafQuad(x, y, scale, angle, -Math.max(0f, altitude), u1, u2, 1f, 1f, 1f, alpha);

        if (altitude <= 0f) {
            if (mLeafRippled[i] < 0f) {
                genLeafDrop(i, 1.5f);
                mLeafSpin[i] *= 0.25f;
                mLeafRippled[i] = 1f;
            }
            mLeafX[i] = x + mLeafDx[i] * frameScale;
            mLeafY[i] = y + mLeafDy[i] * frameScale;
            mLeafAngle[i] = angle + mLeafSpin[i] * frameScale;
        } else {
            altitude -= LEAF_FALL_STEP * frameScale;
            mLeafAltitude[i] = altitude;
            mLeafAngle[i] = angle + mLeafSpin[i] * 2f * frameScale;
        }

        if (-LEAF_SIZE * scale + x > GL_WIDTH
                || LEAF_SIZE * scale + x < -GL_WIDTH
                || LEAF_SIZE * scale + y < -mGlHeight * 0.5f) {
            respawnLeaf(i);
        }
    }

    private void drawLeafQuad(
            float x,
            float y,
            float scale,
            float rotation,
            float tz,
            float u1,
            float u2,
            float r,
            float g,
            float b,
            float alpha) {
        Matrix.setIdentityM(mLeafModel, 0);
        if (mRotate) {
            Matrix.rotateM(mLeafModel, 0, 90f, 0f, 0f, 1f);
        }
        Matrix.translateM(mLeafModel, 0, x - mXOffset * 2f, y, tz);
        Matrix.scaleM(mLeafModel, 0, scale, scale, 1f);
        Matrix.rotateM(mLeafModel, 0, rotation, 0f, 0f, 1f);
        Matrix.multiplyMM(mMvp, 0, mProj, 0, mLeafModel, 0);

        mLeafVerts[0] = -LEAF_SIZE;
        mLeafVerts[1] = -LEAF_SIZE;
        mLeafVerts[2] = 0f;
        mLeafVerts[3] = u1;
        mLeafVerts[4] = 1f;
        mLeafVerts[5] = LEAF_SIZE;
        mLeafVerts[6] = -LEAF_SIZE;
        mLeafVerts[7] = 0f;
        mLeafVerts[8] = u2;
        mLeafVerts[9] = 1f;
        mLeafVerts[10] = LEAF_SIZE;
        mLeafVerts[11] = LEAF_SIZE;
        mLeafVerts[12] = 0f;
        mLeafVerts[13] = u2;
        mLeafVerts[14] = 0f;
        mLeafVerts[15] = -LEAF_SIZE;
        mLeafVerts[16] = LEAF_SIZE;
        mLeafVerts[17] = 0f;
        mLeafVerts[18] = u1;
        mLeafVerts[19] = 0f;

        mLeafQuad.position(0);
        mLeafQuad.put(mLeafVerts);
        mLeafQuad.position(0);

        GLES30.glUniformMatrix4fv(mLeafMvpHandle, 1, false, mMvp, 0);
        GLES30.glUniform4f(mLeafColorHandle, r, g, b, alpha);

        GLES30.glEnableVertexAttribArray(mLeafPosHandle);
        GLES30.glVertexAttribPointer(mLeafPosHandle, 3, GLES30.GL_FLOAT, false, 20, mLeafQuad);
        mLeafQuad.position(3);
        GLES30.glEnableVertexAttribArray(mLeafTexHandle);
        GLES30.glVertexAttribPointer(mLeafTexHandle, 2, GLES30.GL_FLOAT, false, 20, mLeafQuad);

        GLES30.glDrawArrays(GLES30.GL_TRIANGLE_FAN, 0, 4);

        GLES30.glDisableVertexAttribArray(mLeafPosHandle);
        GLES30.glDisableVertexAttribArray(mLeafTexHandle);
    }

    private void respawnLeaf(int i) {
        int sprite = mRandom.nextInt(LEAVES_TEXTURES);
        mLeafX[i] = random(-GL_WIDTH, GL_WIDTH);
        mLeafY[i] = random(-mGlHeight * 0.5f, mGlHeight * 0.5f);
        mLeafScale[i] = random(0.4f, 0.5f);
        mLeafSpin[i] = (float) Math.toDegrees(random(-0.02f, 0.02f)) * 0.25f;
        mLeafU1[i] = sprite / (float) LEAVES_TEXTURES;
        mLeafU2[i] = (sprite + 1f) / LEAVES_TEXTURES;
        mLeafAltitude[i] = 0.6f;
        mLeafRippled[i] = -1f;
        mLeafDx[i] = random(-0.02f, 0.02f) / 60f;
        mLeafDy[i] = -0.08f * random(0.9f, 1.1f) / 60f;
    }

    private int loadTexture(String path) {
        Bitmap bitmap = AssetLoader.decodeBitmap(mContext, path);
        int[] tex = new int[1];
        GLES30.glGenTextures(1, tex, 0);
        GLES30.glBindTexture(GLES30.GL_TEXTURE_2D, tex[0]);
        GLES30.glTexParameteri(
                GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MIN_FILTER, GLES30.GL_LINEAR);
        GLES30.glTexParameteri(
                GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_MAG_FILTER, GLES30.GL_LINEAR);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_S, GLES30.GL_REPEAT);
        GLES30.glTexParameteri(GLES30.GL_TEXTURE_2D, GLES30.GL_TEXTURE_WRAP_T, GLES30.GL_REPEAT);
        GLUtils.texImage2D(GLES30.GL_TEXTURE_2D, 0, bitmap, 0);
        bitmap.recycle();
        return tex[0];
    }

    private float random(float min, float max) {
        return min + mRandom.nextFloat() * (max - min);
    }
}
