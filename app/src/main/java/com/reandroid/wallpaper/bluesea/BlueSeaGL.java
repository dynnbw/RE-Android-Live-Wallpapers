package com.reandroid.wallpaper.bluesea;

import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import android.view.MotionEvent;
import androidx.recyclerview.widget.ItemTouchHelper;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class BlueSeaGL extends GLESScene {
    private static final int BASE_HEIGHT = 800;
    private static final int BASE_WIDTH = 480;
    private static final long GLOW_DURATION_MS = 550;
    private static final int JELLY_COUNT = 20;
    private static final float JELLY_SPEED_MAX = 46.0f;
    private static final float JELLY_SPEED_MIN = 18.0f;
    private static final long JELLY_TURN_INTERVAL_MAX_MS = 1800;
    private static final long JELLY_TURN_INTERVAL_MIN_MS = 700;
    private static final int PANE_COUNT = 5;
    private static final int PARTICLE_COUNT = 40;
    private static final String TAG = "BlueSeaGL";
    private Texture mBackground;
    private int mColorHandle;
    private boolean mGlReady;
    private boolean mInitialized;
    private JellyState[] mJellies;
    private long mLastTimeMs;
    private final float[] mModel;
    private final float[] mMvp;
    private int mMvpHandle;
    private Texture mParticle;
    private Particle[] mParticles;
    private int mPositionHandle;
    private int mProgram;
    private final float[] mProjection;
    private final Random mRandom;
    private int mSamplerHandle;
    private float mScale;
    private float mScaleX;
    private float mScaleY;
    private FloatBuffer mTexBuffer;
    private int mTexCoordHandle;
    private FloatBuffer mVertexBuffer;
    private float mXOffset;
    private static final int[] JELLY_X = {ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION, 300, 20, 120, 140, 240, 60, 160, 80, 380, 300, 400, 70, 170, 40, 340, 100, ItemTouchHelper.Callback.DEFAULT_SWIPE_ANIMATION_DURATION, 120, 220};
    private static final int[] JELLY_Y = {600, 100, 400, 600, 300, 500, ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION, 500, 400, 300, 400, 600, 300, 500, 100, 500, 500, ItemTouchHelper.Callback.DEFAULT_DRAG_ANIMATION_DURATION, 500, 100};
    private static final int[] JELLY_PANE_OFFSET = {0, 0, 1, 1, 2, 2, 3, 3, 4, 4, 0, 0, 1, 1, 2, 2, 0, 0, 1, 1};
    private static final JellyConfig[] JELLY_CONFIGS = {new JellyConfig(R.drawable.bluesea_bubble_1, R.drawable.bluesea_bubble_press, 180.0f, 1000.0f, 5.8f, 9.1f), new JellyConfig(R.drawable.bluesea_bubble_4, R.drawable.bluesea_bubble_press, 162.0f, 1300.0f, 7.7f, 5.6f), new JellyConfig(R.drawable.bluesea_bubble_1, R.drawable.bluesea_bubble_press, 170.0f, 1500.0f, 6.5f, 7.7f), new JellyConfig(R.drawable.bluesea_bubble_4, R.drawable.bluesea_bubble_press, 200.0f, 1100.0f, 8.2f, 7.4f), new JellyConfig(R.drawable.bluesea_bubble_1, R.drawable.bluesea_bubble_press, 180.0f, 1200.0f, 5.2f, 9.9f), new JellyConfig(R.drawable.bluesea_bubble_4, R.drawable.bluesea_bubble_press, 160.0f, 1600.0f, 7.9f, 5.8f), new JellyConfig(R.drawable.bluesea_bubble_1, R.drawable.bluesea_bubble_press, 200.0f, 1000.0f, 5.8f, 9.1f), new JellyConfig(R.drawable.bluesea_bubble_4, R.drawable.bluesea_bubble_press, 160.0f, 1300.0f, 7.7f, 5.6f), new JellyConfig(R.drawable.bluesea_bubble_1, R.drawable.bluesea_bubble_press, 170.0f, 1500.0f, 7.5f, 6.7f), new JellyConfig(R.drawable.bluesea_bubble_4, R.drawable.bluesea_bubble_press, 190.0f, 1100.0f, 8.4f, 7.2f), new JellyConfig(R.drawable.bluesea_bubble_1_blur1, R.drawable.bluesea_bubble_press_blur1, 150.0f, 1200.0f, 8.2f, 5.9f), new JellyConfig(R.drawable.bluesea_bubble_4_blur1, R.drawable.bluesea_bubble_press_blur1, 140.0f, 1600.0f, 7.9f, 8.4f), new JellyConfig(R.drawable.bluesea_bubble_1_blur1, R.drawable.bluesea_bubble_press_blur1, 140.0f, 1800.0f, 6.2f, 5.4f), new JellyConfig(R.drawable.bluesea_bubble_4_blur1, R.drawable.bluesea_bubble_press_blur1, 150.0f, 1600.0f, 5.7f, 8.2f), new JellyConfig(R.drawable.bluesea_bubble_1_blur1, R.drawable.bluesea_bubble_press_blur1, 130.0f, 1200.0f, 8.3f, 6.9f), new JellyConfig(R.drawable.bluesea_bubble_4_blur1, R.drawable.bluesea_bubble_press_blur1, 150.0f, 1500.0f, 6.2f, 7.5f), new JellyConfig(R.drawable.bluesea_bubble_1_blur2, R.drawable.bluesea_bubble_press_blur2, 120.0f, 1300.0f, 7.1f, 5.8f), new JellyConfig(R.drawable.bluesea_bubble_4_blur2, R.drawable.bluesea_bubble_press_blur2, 110.0f, 1700.0f, 5.9f, 7.1f), new JellyConfig(R.drawable.bluesea_bubble_1_blur2, R.drawable.bluesea_bubble_press_blur2, 100.0f, 1100.0f, 8.0f, 6.7f), new JellyConfig(R.drawable.bluesea_bubble_4_blur2, R.drawable.bluesea_bubble_press_blur2, 120.0f, 1000.0f, 6.8f, 5.8f)};

    private int getJellyPlane(int i) {
        if (i >= 16) {
            return 2;
        }
        return i >= 10 ? 1 : 0;
    }

    public BlueSeaGL(int i, int i2) {
        super(i, i2);
        this.mRandom = new Random();
        this.mProjection = new float[16];
        this.mModel = new float[16];
        this.mMvp = new float[16];
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mScale = 1.0f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mInitialized) {
            return;
        }
        if (this.mResources == null) {
            Log.w(TAG, "onCreate() called without resources");
            return;
        }
        this.mInitialized = true;
        initBuffers();
        initScene();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        float f = i;
        float f2 = f / 480.0f;
        this.mScaleX = f2;
        float f3 = i2;
        float f4 = f3 / 800.0f;
        this.mScaleY = f4;
        this.mScale = (f2 + f4) * 0.5f;
        Matrix.orthoM(this.mProjection, 0, 0.0f, f, f3, 0.0f, -1.0f, 1.0f);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (this.mInitialized) {
            if (!this.mGlReady) {
                initGlResources();
                if (!this.mGlReady) {
                    return;
                }
            }
            if (this.mLastTimeMs == 0) {
                this.mLastTimeMs = j;
            }
            float f = (j - this.mLastTimeMs) * 0.001f;
            this.mLastTimeMs = j;
            updateJellies(j, f);
            updateParticles(f);
            GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
            GLES20.glClear(16384);
            drawBackground();
            drawJellyPlane(2, j);
            drawJellyPlane(1, j);
            drawJellyPlane(0, j);
            drawParticles();
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffset = f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() == 0) {
            triggerNearestGlow(motionEvent.getX(), motionEvent.getY());
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        deleteTexture(this.mBackground);
        deleteTexture(this.mParticle);
        JellyState[] jellyStateArr = this.mJellies;
        if (jellyStateArr != null) {
            for (JellyState jellyState : jellyStateArr) {
                deleteTexture(jellyState.image);
                deleteTexture(jellyState.glow);
            }
        }
        this.mGlReady = false;
        this.mInitialized = false;
    }

    private void initBuffers() {
        this.mVertexBuffer = createBuffer(new float[]{-0.5f, -0.5f, 0.5f, -0.5f, -0.5f, 0.5f, 0.5f, 0.5f});
        this.mTexBuffer = createBuffer(new float[]{0.0f, 1.0f, 1.0f, 1.0f, 0.0f, 0.0f, 1.0f, 0.0f});
    }

    private void initProgram() {
        int createProgram = createProgram(RawResourceLoader.readRawText(this.mResources, R.raw.bluesea_sprite_vs), RawResourceLoader.readRawText(this.mResources, R.raw.bluesea_sprite_fs));
        this.mProgram = createProgram;
        if (createProgram == 0) {
            Log.e(TAG, "Failed to create sprite program");
        }
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMvpHandle = GLES20.glGetUniformLocation(this.mProgram, "uMvpMatrix");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uTexture");
    }

    private void initScene() {
        this.mJellies = new JellyState[20];
        for (int i = 0; i < 20; i++) {
            JellyConfig jellyConfig = JELLY_CONFIGS[i];
            JellyState jellyState = new JellyState();
            jellyState.config = jellyConfig;
            jellyState.x = JELLY_X[i] * this.mScaleX;
            jellyState.y = JELLY_Y[i] * this.mScaleY;
            jellyState.pane = JELLY_PANE_OFFSET[i];
            jellyState.swimPhase = this.mRandom.nextFloat();
            jellyState.driftPhaseX = this.mRandom.nextFloat();
            jellyState.driftPhaseY = this.mRandom.nextFloat();
            resetJellyVelocity(jellyState, 0L);
            this.mJellies[i] = jellyState;
        }
        this.mParticles = new Particle[40];
        for (int i2 = 0; i2 < 40; i2++) {
            this.mParticles[i2] = createParticle();
        }
    }

    private void initGlResources() {
        initProgram();
        if (this.mProgram == 0) {
            return;
        }
        this.mBackground = loadTexture(R.drawable.bluesea_bg);
        this.mParticle = loadTexture(R.drawable.bluesea_particle);
        JellyState[] jellyStateArr = this.mJellies;
        if (jellyStateArr != null) {
            for (JellyState jellyState : jellyStateArr) {
                jellyState.image = loadTexture(jellyState.config.imageResId);
                jellyState.glow = loadTexture(jellyState.config.glowResId);
            }
        }
        GLES20.glDisable(2929);
        GLES20.glDisable(2884);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        this.mGlReady = true;
    }

    private void updateJellies(long j, float f) {
        JellyState[] jellyStateArr = this.mJellies;
        if (jellyStateArr == null) {
            return;
        }
        for (JellyState jellyState : jellyStateArr) {
            if (j >= jellyState.nextTurnMs) {
                resetJellyVelocity(jellyState, j);
                jellyState.glowStartMs = j;
            }
            jellyState.x += jellyState.vx * f;
            jellyState.y += jellyState.vy * f;
            if (jellyState.x < 0.0f) {
                jellyState.x = 0.0f;
                jellyState.vx = Math.abs(jellyState.vx);
            } else if (jellyState.x > this.mWidth) {
                jellyState.x = this.mWidth;
                jellyState.vx = -Math.abs(jellyState.vx);
            }
            if (jellyState.y < 0.0f) {
                jellyState.y = 0.0f;
                jellyState.vy = Math.abs(jellyState.vy);
            } else if (jellyState.y > this.mHeight) {
                jellyState.y = this.mHeight;
                jellyState.vy = -Math.abs(jellyState.vy);
            }
        }
    }

    private void resetJellyVelocity(JellyState jellyState, long j) {
        float nextFloat = this.mRandom.nextFloat() * 6.2831855f;
        float nextFloat2 = ((this.mRandom.nextFloat() * 28.0f) + JELLY_SPEED_MIN) * this.mScale;
        double d = nextFloat;
        jellyState.vx = ((float) Math.cos(d)) * nextFloat2;
        jellyState.vy = ((float) Math.sin(d)) * nextFloat2;
        jellyState.nextTurnMs = j + this.mRandom.nextInt(1101) + JELLY_TURN_INTERVAL_MIN_MS;
    }

    private void updateParticles(float f) {
        float f2 = this.mWidth * 5.0f;
        for (Particle particle : this.mParticles) {
            particle.y -= particle.speed * f;
            if (particle.y < (-particle.size)) {
                particle.x = this.mRandom.nextFloat() * f2;
                particle.y = this.mHeight + particle.size + (this.mRandom.nextFloat() * this.mHeight);
                particle.speed = (this.mRandom.nextFloat() * 25.0f) + 15.0f;
                particle.size = (this.mRandom.nextFloat() * 40.0f) + 20.0f;
                particle.alpha = (this.mRandom.nextFloat() * 0.5f) + 0.3f;
            }
        }
    }

    private void drawBackground() {
        if (this.mBackground == null) {
            return;
        }
        float f = (-this.mXOffset) * this.mWidth * 1.5f;
        float f2 = this.mHeight > this.mWidth ? this.mHeight * 1.5f : 2.5f * this.mWidth;
        float f3 = this.mHeight > this.mWidth ? this.mHeight : (this.mWidth * 5.0f) / 3.0f;
        drawSprite(this.mBackground, f + (f2 / 2.0f), f3 / 2.0f, f2, f3, 1.0f);
    }

    private void drawJellyPlane(int i, long j) {
        float f;
        float f2 = (-this.mXOffset) * this.mWidth;
        if (i == 2) {
            f = this.mWidth > 600 ? 0.5f : 1.0f;
        } else if (i == 1) {
            f = this.mWidth > 600 ? 0.8f : 1.5f;
        } else {
            f = this.mWidth > 600 ? 1.2f : 2.5f;
        }
        float f3 = f2 * f;
        for (int i2 = 0; i2 < 20; i2++) {
            JellyState jellyState = this.mJellies[i2];
            if (getJellyPlane(i2) == i) {
                float f4 = jellyState.x + (jellyState.pane * this.mWidth);
                float computeDrift = computeDrift(jellyState.driftPhaseX, jellyState.config.driftDurX, j);
                float computeDrift2 = computeDrift(jellyState.driftPhaseY, jellyState.config.driftDurY, j);
                float f5 = jellyState.config.size * this.mScale;
                float computeSwimScale = computeSwimScale(jellyState, j);
                float f6 = f4 + f3 + computeDrift;
                float f7 = jellyState.y + computeDrift2;
                if (f6 + f5 >= 0.0f && f6 - f5 <= this.mWidth) {
                    float f8 = f5 * computeSwimScale;
                    drawSprite(jellyState.image, f6, f7, f8, f8, 1.0f);
                    float computeGlowAlpha = computeGlowAlpha(jellyState, j);
                    if (computeGlowAlpha > 0.0f) {
                        drawSprite(jellyState.glow, f6, f7, f8, f8, computeGlowAlpha);
                    }
                }
            }
        }
    }

    private void drawParticles() {
        if (this.mParticle == null) {
            return;
        }
        float f = (-this.mXOffset) * this.mWidth * 1.8f;
        for (Particle particle : this.mParticles) {
            float f2 = particle.x + f;
            if (particle.size + f2 >= 0.0f && f2 - particle.size <= this.mWidth) {
                drawSprite(this.mParticle, f2, particle.y, particle.size, particle.size, particle.alpha);
            }
        }
    }

    private float computeSwimScale(JellyState jellyState, long j) {
        double max = ((j * 0.001f) / (Math.max(300.0f, jellyState.config.swimTimeMs) * 0.001f)) + jellyState.swimPhase;
        Double.isNaN(max);
        return (((float) Math.sin(max * 3.141592653589793d * 2.0d)) * 0.1f) + 1.0f;
    }

    private float computeDrift(float f, float f2, long j) {
        float f3 = this.mScale * 20.0f;
        double max = ((j * 0.001f) / Math.max(2.0f, f2)) + f;
        Double.isNaN(max);
        return ((float) Math.sin(max * 3.141592653589793d * 2.0d)) * f3;
    }

    private float computeGlowAlpha(JellyState jellyState, long j) {
        if (jellyState.glowStartMs == 0) {
            return 0.0f;
        }
        float f = (j - jellyState.glowStartMs) / 550.0f;
        if (f >= 1.0f) {
            return 0.0f;
        }
        return (1.0f - Math.abs((f * 2.0f) - 1.0f)) * 0.8f;
    }

    private void triggerNearestGlow(float f, float f2) {
        float f3 = Float.MAX_VALUE;
        JellyState jellyState = null;
        for (int i = 0; i < 20; i++) {
            JellyState jellyState2 = this.mJellies[i];
            float f4 = jellyState2.x - f;
            float f5 = jellyState2.y - f2;
            float f6 = (f4 * f4) + (f5 * f5);
            if (f6 < f3) {
                jellyState = jellyState2;
                f3 = f6;
            }
        }
        if (jellyState != null) {
            jellyState.glowStartMs = this.mLastTimeMs;
        }
    }

    private void drawSprite(Texture texture, float f, float f2, float f3, float f4, float f5) {
        if (this.mProgram == 0 || texture == null || texture.id == 0) {
            return;
        }
        GLES20.glUseProgram(this.mProgram);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, texture.id);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glUniform4f(this.mColorHandle, 1.0f, 1.0f, 1.0f, f5);
        Matrix.setIdentityM(this.mModel, 0);
        Matrix.translateM(this.mModel, 0, f, f2, 0.0f);
        Matrix.scaleM(this.mModel, 0, f3, f4, 1.0f);
        Matrix.multiplyMM(this.mMvp, 0, this.mProjection, 0, this.mModel, 0);
        GLES20.glUniformMatrix4fv(this.mMvpHandle, 1, false, this.mMvp, 0);
        this.mVertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 2, 5126, false, 0, (Buffer) this.mVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        this.mTexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        GLES20.glDrawArrays(5, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    private Texture loadTexture(int i) {
        Bitmap decodeResource = BitmapFactory.decodeResource(this.mResources, i);
        if (decodeResource == null) {
            Log.e(TAG, "Failed to decode texture: " + i);
            return null;
        }
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        int i2 = iArr[0];
        GLES20.glBindTexture(3553, i2);
        GLES20.glTexParameteri(3553, 10241, 9729);
        GLES20.glTexParameteri(3553, 10240, 9729);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        decodeResource.recycle();
        return new Texture(i2);
    }

    private void deleteTexture(Texture texture) {
        if (texture == null || texture.id == 0) {
            return;
        }
        GLES20.glDeleteTextures(1, new int[]{texture.id}, 0);
        texture.id = 0;
    }

    private int createProgram(String str, String str2) {
        int compileShader = compileShader(35633, str);
        int compileShader2 = compileShader(35632, str2);
        int i = 0;
        if (compileShader != 0 && compileShader2 != 0) {
            int glCreateProgram = GLES20.glCreateProgram();
            GLES20.glAttachShader(glCreateProgram, compileShader);
            GLES20.glAttachShader(glCreateProgram, compileShader2);
            GLES20.glLinkProgram(glCreateProgram);
            int[] iArr = new int[1];
            GLES20.glGetProgramiv(glCreateProgram, 35714, iArr, 0);
            if (iArr[0] == 0) {
                Log.e(TAG, "Program link failed: " + GLES20.glGetProgramInfoLog(glCreateProgram));
                GLES20.glDeleteProgram(glCreateProgram);
            } else {
                i = glCreateProgram;
            }
            GLES20.glDeleteShader(compileShader);
            GLES20.glDeleteShader(compileShader2);
        }
        return i;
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
        Log.e(TAG, "Shader compile failed: " + GLES20.glGetShaderInfoLog(glCreateShader));
        Log.e(TAG, "Shader source:\n" + str);
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private FloatBuffer createBuffer(float[] fArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        asFloatBuffer.put(fArr);
        asFloatBuffer.position(0);
        return asFloatBuffer;
    }

    private Particle createParticle() {
        Particle particle = new Particle();
        particle.x = this.mRandom.nextFloat() * this.mWidth * 5.0f;
        particle.y = this.mRandom.nextFloat() * this.mHeight;
        particle.size = (this.mRandom.nextFloat() * 40.0f) + 20.0f;
        particle.speed = (this.mRandom.nextFloat() * 25.0f) + 15.0f;
        particle.alpha = (this.mRandom.nextFloat() * 0.5f) + 0.3f;
        return particle;
    }

    private static class JellyConfig {
        final float driftDurX;
        final float driftDurY;
        final int glowResId;
        final int imageResId;
        final float size;
        final float swimTimeMs;

        JellyConfig(int i, int i2, float f, float f2, float f3, float f4) {
            this.imageResId = i;
            this.glowResId = i2;
            this.size = f;
            this.swimTimeMs = f2;
            this.driftDurX = f3;
            this.driftDurY = f4;
        }
    }

    private static class JellyState {
        JellyConfig config;
        float driftPhaseX;
        float driftPhaseY;
        Texture glow;
        long glowStartMs;
        Texture image;
        long nextTurnMs;
        int pane;
        float swimPhase;
        float vx;
        float vy;
        float x;
        float y;

        private JellyState() {
        }
    }

    private static class Particle {
        float alpha;
        float size;
        float speed;
        float x;
        float y;

        private Particle() {
        }
    }

    private static class Texture {
        int id;

        Texture(int i) {
            this.id = i;
        }
    }
}
