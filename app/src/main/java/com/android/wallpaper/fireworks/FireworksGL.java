package com.android.wallpaper.fireworks;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;
import com.android.wallpaper.R;
import com.android.wallpaper.gles.GLESScene;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.Random;

/* loaded from: classes.dex */
public class FireworksGL extends GLESScene {
    private static final int EXPLODE_FIREWORKS = 74;
    private static final int EXTRAS_FIREWORKS = 225;
    private static final float FADE = 3.33E-4f;
    private static final float FADE_MAGNIFY = 1.2f;
    private static final float FADE_VARIANCE = 0.2f;
    private static final int FLARE_DURATION = 200;
    private static final float GRAVITY = 4.0E-4f;
    private static final int MAX_DELAY = 10000;
    private static final int MAX_EXTRAS = 3;
    private static final int MAX_NORMAL = 2;
    private static final float MAX_RATIO = 0.0f;
    private static final int MAX_TAILS = 500;
    private static final int NORMAL_FIREWORKS = 150;
    private static final int PARTICLE_EXTRAS = 1;
    private static final int PARTICLE_NORMAL = 0;
    private static final float PARTICLE_SIZE = 50.0f;
    private static final float PI = 3.14f;
    private static final float RESISTANCE = 9.8E-4f;
    private static final float SPEED = 0.4f;
    private static final float SPEED_MAGNIFY = 2.0f;
    private static final float SPEED_VARIANCE = 0.2f;
    private static final int STRIDE = 75;
    private final FireworkParticle[] gExtras;
    private final FireworkParticle[] gNormal;
    private int gNow;
    private final TailParticle[] gTails;
    private int mAlphaHandle;
    private float mBackgroundAspect;
    private int mColorHandle;
    private boolean mGLInitialized;
    private boolean mInitialized;
    private int mMatrixHandle;
    private int mPositionHandle;
    private int mProgram;
    private final float[] mProjectionMatrix;
    private FloatBuffer mQuadBuffer;
    private final Random mRandom;
    private int mSamplerHandle;
    private boolean mTapPending;
    private int mTapX;
    private int mTapY;
    private int mTexBackground;
    private int mTexHandle;
    private int mTexStar;
    private float mXOffset;

    private static class FireworkParticle {
        boolean active;
        int b;
        int ds;
        float dx;
        float dy;
        float fade;
        int g;
        boolean hasTails;
        float life;
        float posX;
        float posY;
        int r;
        int time;
        int type;

        private FireworkParticle() {
        }
    }

    private static class TailParticle {
        float life;
        float posX;
        float posY;
        FireworkParticle root;
        int time;
        int type;

        private TailParticle() {
        }
    }

    public FireworksGL(int width, int height) {
        super(width, height);
        this.mRandom = new Random(System.currentTimeMillis());
        this.gNormal = new FireworkParticle[NORMAL_FIREWORKS];
        this.gExtras = new FireworkParticle[EXTRAS_FIREWORKS];
        this.gTails = new TailParticle[MAX_TAILS];
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mBackgroundAspect = 1.0f;
        this.mProjectionMatrix = new float[16];
        this.mXOffset = 0.0f;
        this.mTapPending = false;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        initialize();
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void resize(int width, int height) {
        super.resize(width, height);
        if (this.mGLInitialized) {
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        this.mXOffset = xOffset;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void onCommand(String action, int x, int y, int z) {
        if ("android.wallpaper.tap".equals(action)) {
            this.mTapX = x;
            this.mTapY = y;
            this.mTapPending = true;
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        if (this.mInitialized) {
            if (!this.mGLInitialized) {
                Resources res = getResources();
                if (res == null) {
                    return;
                } else {
                    initGL(res);
                }
            }
            this.gNow = (int) SystemClock.uptimeMillis();
            if (this.mTapPending) {
                this.mTapPending = false;
                float tapOffset = isPreview() ? 0.0f : this.mXOffset;
                int x = (int) (this.mTapX + (this.mWidth * tapOffset));
                addTap(x, this.mTapY);
            }
            float offset = isPreview() ? 0.0f : this.mXOffset;
            float offsetX = this.mWidth * offset;
            GLES20.glClear(16384);
            GLES20.glUseProgram(this.mProgram);
            GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mProjectionMatrix, 0);
            GLES20.glBlendFunc(770, 771);
            drawBackground(this.mWidth, this.mHeight, offsetX);
            update();
            GLES20.glBlendFunc(770, 1);
            draw(offsetX);
        }
    }

    private void initGL(Resources res) {
        this.mGLInitialized = true;
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec2 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uSampler;\nuniform float uAlpha;\nuniform vec3 uColor;\nvarying vec2 vTexCoord;\nvoid main() {\n  vec4 c = texture2D(uSampler, vTexCoord);\n  gl_FragColor = vec4(c.rgb * uColor, c.a * uAlpha);\n}\n");
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        this.mQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        BitmapFactory.Options bounds = new BitmapFactory.Options();
        bounds.inJustDecodeBounds = true;
        BitmapFactory.decodeResource(res, R.drawable.background, bounds);
        if (bounds.outWidth > 0 && bounds.outHeight > 0) {
            this.mBackgroundAspect = bounds.outWidth / bounds.outHeight;
        }
        this.mTexBackground = loadTexture(res, R.drawable.background, false);
        this.mTexStar = loadTexture(res, R.drawable.star, true);
    }

    private void initialize() {
        this.gNow = (int) SystemClock.uptimeMillis();
        int i = 0;
        while (true) {
            if (i >= NORMAL_FIREWORKS) {
                break;
            }
            this.gNormal[i] = new FireworkParticle();
            i++;
        }
        for (int i2 = 0; i2 < EXTRAS_FIREWORKS; i2++) {
            this.gExtras[i2] = new FireworkParticle();
        }
        for (int i3 = 0; i3 < MAX_TAILS; i3++) {
            this.gTails[i3] = new TailParticle();
            initTails(this.gTails[i3]);
        }
        for (int i4 = 0; i4 < 2; i4++) {
            int index = i4 * STRIDE;
            initFireworks(this.gNormal, index, 0);
        }
        for (int i5 = 0; i5 < 3; i5++) {
            int index2 = i5 * STRIDE;
            initFireworks(this.gExtras, index2, 1);
        }
    }

    private int signChanged(float last, float cur) {
        return last >= 0.0f ? cur >= 0.0f ? 0 : 1 : cur >= 0.0f ? 1 : 0;
    }

    private void normalize(float[] vec) {
        float x = vec[0];
        float y = vec[1];
        float v = (float) Math.sqrt((x * x) + (y * y));
        if (v < 1.0E-6f) {
            vec[0] = 0.0f;
            vec[1] = 0.0f;
        } else {
            vec[0] = x / v;
            vec[1] = y / v;
        }
    }

    private void resistance(float[] s) {
        normalize(s);
        s[0] = s[0] * (-9.8E-4f) * ((float) Math.sqrt((s[0] * s[0]) + (s[1] * s[1])));
        s[1] = s[1] * (-9.8E-4f) * ((float) Math.sqrt((s[0] * s[0]) + (s[1] * s[1])));
    }

    private void setColor(FireworkParticle fireworks, float life) {
        float r = fireworks.r / 255.0f;
        float g = fireworks.g / 255.0f;
        float b = fireworks.b / 255.0f;
        float a = (float) Math.sqrt(Math.abs(life));
        GLES20.glUniform1f(this.mAlphaHandle, a);
        GLES20.glUniform3f(this.mColorHandle, r, g, b);
    }

    private float getSize(float life) {
        return ((float) Math.sqrt(Math.abs(life))) * 50.0f;
    }

    private void initTails(TailParticle p) {
        p.root = null;
        p.time = this.gNow;
        p.type = 0;
        p.life = -1.0f;
        p.posX = 0.0f;
        p.posY = 0.0f;
    }

    private int genTails(FireworkParticle root) {
        if (root == null) {
            return -1;
        }
        boolean draw = true;
        float[] vec = {root.dx, root.dy};
        normalize(vec);
        float s = (float) Math.sqrt((vec[0] * vec[0]) + (vec[1] * vec[1]));
        float life = root.life * 0.8f * ((float) Math.sqrt(s));
        int indexInNormal = indexOf(this.gNormal, root);
        int indexInExtras = indexOf(this.gExtras, root);
        if ((indexInNormal != -1 && indexInNormal % STRIDE == 0) || (indexInExtras != -1 && indexInExtras % STRIDE == 0)) {
            life *= 0.3f;
        }
        float size = getSize(life) * 0.08f;
        if (size >= 3.0f && root.ds <= size) {
            draw = false;
        }
        if (!root.hasTails || !draw) {
            return -1;
        }
        for (int i = 0; i < MAX_TAILS; i++) {
            TailParticle p = this.gTails[i];
            if (p.life < 0.0f) {
                p.root = root;
                p.time = this.gNow;
                root.ds = 0;
                p.life = life;
                p.posX = root.posX;
                p.posY = root.posY;
                return i;
            }
        }
        return MAX_TAILS;
    }

    private void updateTails(TailParticle p) {
        if (p != null && p.root != null && p.life >= 0.0f && p.type == 0) {
            int delta = this.gNow - p.time;
            p.time = this.gNow;
            FireworkParticle root = p.root;
            p.life -= (root.fade * FADE_MAGNIFY) * delta;
            if (p.life < 0.0f) {
                initTails(p);
            }
        }
    }

    private void drawTails(TailParticle tail, float offsetX) {
        if (tail == null) {
            return;
        }
        FireworkParticle root = tail.root;
        if (tail.life < 0.0f) {
            return;
        }
        if (tail.type == 0) {
            float size = getSize(tail.life);
            float x = tail.posX - offsetX;
            float y = tail.posY;
            setParticleColor(root, tail.life);
            drawRect(this.mTexStar, x - (size * 0.5f), y - (size * 0.5f), x + (size * 0.5f), y + (0.5f * size));
            return;
        }
        if (tail.type == 1) {
            float x2 = tail.posX - offsetX;
            float y2 = tail.posY;
            setParticleColor(null, 1.0f);
            drawRect(this.mTexStar, x2 - (350.0f * 0.5f), y2 - (350.0f * 0.5f), x2 + (350.0f * 0.5f), y2 + (0.5f * 350.0f));
            initTails(tail);
        }
    }

    private int genFlares(FireworkParticle first) {
        if (first == null) {
            return -1;
        }
        float x = randf2(first.posX - 120.0f, first.posX + 120.0f);
        float y = randf2(first.posY - 120.0f, first.posY + 120.0f);
        for (int i = 0; i < MAX_TAILS; i++) {
            TailParticle p = this.gTails[i];
            if (p.life < 0.0f) {
                p.root = first;
                p.time = this.gNow;
                p.type = 1;
                first.ds = 0;
                p.life = 1.0f;
                p.posX = x;
                p.posY = y;
                return i;
            }
        }
        return MAX_TAILS;
    }

    private void initFireworks(FireworkParticle[] arr, int index, int type) {
        FireworkParticle p = arr[index];
        int r = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        int g = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        int b = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        float fade = randf2(0.8f, FADE_MAGNIFY) * FADE;
        int tailsCount = (int) (randf(0.0f) * 75.0f);
        int c = 0;
        for (int i = 0; i < STRIDE; i++) {
            p.time = this.gNow;
            p.active = false;
            if (c < tailsCount) {
                p.hasTails = true;
                c++;
            } else {
                p.hasTails = false;
            }
            p.ds = 50;
            p.life = -1.0f;
            p.fade = fade;
            p.type = type;
            p.r = r;
            p.g = g;
            p.b = b;
            p.posX = (int) randf(this.mWidth * SPEED_MAGNIFY);
            p.posY = this.mHeight;
            p.dx = 0.0f;
            p.dy = 0.0f;
            if (i < EXPLODE_FIREWORKS) {
                arr[index + i + 1] = new FireworkParticle();
                p = arr[index + i + 1];
            }
        }
        FireworkParticle first = arr[index];
        first.dy = (-randf2(1.0f, FADE_MAGNIFY)) * SPEED_MAGNIFY;
        first.r = 255;
        first.g = 255;
        first.b = 255;
        first.hasTails = true;
        if (type == 0) {
            first.active = true;
            first.life = 1.0f;
            first.time = this.gNow + ((int) randf(10000.0f));
        } else {
            first.active = false;
            first.life = -1.0f;
        }
    }

    private void explode(FireworkParticle[] arr, int index) {
        FireworkParticle p = arr[index];
        p.active = false;
        p.time = this.gNow;
        p.life = 1.0f;
        p.ds = 201;
        for (int i = 0; i < EXPLODE_FIREWORKS; i++) {
            FireworkParticle e = arr[index + i + 1];
            e.active = true;
            e.life = 1.0f;
            e.time = this.gNow;
            e.posX = p.posX;
            e.posY = p.posY;
            float theta = randf(6.28f);
            float threshold = randf(1.0f);
            double cos = Math.cos(theta);
            double d = threshold;
            Double.isNaN(d);
            e.dx = (float) (cos * d);
            double sin = Math.sin(theta);
            double d2 = threshold;
            Double.isNaN(d2);
            e.dy = (float) (sin * d2);
        }
    }

    private void updateFireworks(FireworkParticle[] arr, int index) {
        FireworkParticle p = arr[index];
        if (p == null) {
            return;
        }
        int delta = this.gNow - p.time;
        float[] vec = new float[2];
        char c = 0;
        vec[0] = p.dx;
        vec[1] = p.dy;
        resistance(vec);
        if (delta < 0 || p.life < 0.0f) {
            return;
        }
        boolean z = p.active;
        float f = 0.5f;
        float f2 = GRAVITY;
        float f3 = SPEED;
        if (z) {
            p.time = this.gNow;
            p.life = Math.abs(p.dy);
            float lastPos = p.posY;
            p.posY += (p.dy + ((vec[1] + GRAVITY) * delta * SPEED * 0.5f)) * delta * SPEED;
            float curPos = p.posY;
            p.ds += (int) Math.abs(curPos - lastPos);
            genTails(p);
            float lastSpeed = p.dy;
            p.dy += (vec[1] + GRAVITY) * delta;
            float curSpeed = p.dy;
            int changed = signChanged(lastSpeed, curSpeed);
            if (changed != 0) {
                explode(arr, index);
                return;
            }
            return;
        }
        p.ds += delta;
        if (p.ds > 200 && p.life > 0.2f) {
            genFlares(p);
        }
        p.posY += (p.dy + ((vec[1] + GRAVITY) * delta * SPEED * 0.5f)) * delta * SPEED;
        p.dy += (vec[1] + GRAVITY) * delta;
        p.time = this.gNow;
        p.life -= p.fade * delta;
        if (p.life < 0.0f) {
            initFireworks(arr, index, p.type);
            return;
        }
        int i = 0;
        while (i < EXPLODE_FIREWORKS) {
            FireworkParticle e = arr[index + i + 1];
            int delta2 = this.gNow - e.time;
            e.time = this.gNow;
            vec[c] = e.dx;
            vec[1] = e.dy;
            resistance(vec);
            float lastPos2 = (float) Math.sqrt((e.posX * e.posX) + (e.posY * e.posY));
            e.posX += (e.dx + (vec[c] * delta2 * f3 * f)) * delta2 * f3;
            e.posY += (e.dy + ((vec[1] + f2) * delta2 * f3 * f)) * delta2 * f3;
            float curPos2 = (float) Math.sqrt((e.posX * e.posX) + (e.posY * e.posY));
            e.ds += (int) Math.abs(curPos2 - lastPos2);
            genTails(e);
            float lastSpeed2 = e.dx;
            e.dx += vec[0] * delta2;
            float curSpeed2 = e.dx;
            if (signChanged(lastSpeed2, curSpeed2) == 1) {
                e.dx = lastSpeed2;
            }
            float lastSpeed3 = e.dy;
            float curSpeed3 = e.dy + (vec[1] * delta2);
            float curSpeed4 = e.dy;
            e.dy = curSpeed4 + ((vec[1] + GRAVITY) * delta2);
            if (signChanged(lastSpeed3, curSpeed3) == 1) {
                e.dy += delta2 * GRAVITY;
            }
            e.life -= e.fade * delta2;
            i++;
            c = 0;
            f = 0.5f;
            f2 = GRAVITY;
            f3 = SPEED;
        }
    }

    private void update() {
        for (int i = 0; i < 2; i++) {
            updateFireworks(this.gNormal, i * STRIDE);
        }
        for (int i2 = 0; i2 < 3; i2++) {
            updateFireworks(this.gExtras, i2 * STRIDE);
        }
        for (int i3 = 0; i3 < MAX_TAILS; i3++) {
            updateTails(this.gTails[i3]);
        }
    }

    private void drawBackground(int width, int height, float offsetX) {
        float bgWidth = height * this.mBackgroundAspect;
        float startX = -offsetX;
        drawRect(this.mTexBackground, startX, 0.0f, startX + bgWidth, height);
        drawRect(this.mTexBackground, startX + bgWidth, 0.0f, startX + (SPEED_MAGNIFY * bgWidth), height);
    }

    private void drawFireworks(FireworkParticle[] arr, int index, float offsetX) {
        for (int i = 0; i < STRIDE; i++) {
            FireworkParticle p = arr[index + i];
            int delta = this.gNow - p.time;
            if (p.active && delta >= 0) {
                setParticleColor(p, p.life);
                float size = getSize(p.life);
                float x = p.posX - offsetX;
                float y = p.posY;
                drawRect(this.mTexStar, x - (size * 0.5f), y - (size * 0.5f), (size * 0.5f) + x, y + (0.5f * size));
            }
        }
    }

    private void draw(float offsetX) {
        for (int i = 0; i < 2; i++) {
            drawFireworks(this.gNormal, i * STRIDE, offsetX);
        }
        for (int i2 = 0; i2 < 3; i2++) {
            drawFireworks(this.gExtras, i2 * STRIDE, offsetX);
        }
        for (int i3 = 0; i3 < MAX_TAILS; i3++) {
            drawTails(this.gTails[i3], offsetX);
        }
    }

    private void addTap(int x, int y) {
        for (int i = 0; i < 3; i++) {
            int index = i * STRIDE;
            if (this.gExtras[index].life < 0.0f) {
                initFireworks(this.gExtras, index, 1);
                FireworkParticle p = this.gExtras[index];
                p.posX = x;
                p.posY = y;
                p.dx = 0.0f;
                p.dy = 0.0f;
                p.life = 1.0f;
                p.active = true;
                explode(this.gExtras, index);
                return;
            }
        }
    }

    private float randf(float range) {
        return this.mRandom.nextFloat() * range;
    }

    private float randf2(float min, float max) {
        return (this.mRandom.nextFloat() * (max - min)) + min;
    }

    private void setParticleColor(FireworkParticle fireworks, float life) {
        float r = 1.0f;
        float g = 1.0f;
        float b = 1.0f;
        if (fireworks != null) {
            r = fireworks.r / 255.0f;
            g = fireworks.g / 255.0f;
            b = fireworks.b / 255.0f;
        }
        float a = (float) Math.sqrt(Math.abs(life));
        GLES20.glUniform1f(this.mAlphaHandle, a);
        GLES20.glUniform3f(this.mColorHandle, r, g, b);
    }

    private int indexOf(FireworkParticle[] arr, FireworkParticle target) {
        for (int i = 0; i < arr.length; i++) {
            if (arr[i] == target) {
                return i;
            }
        }
        return -1;
    }

    private void drawRect(int texture, float x0, float y0, float x1, float y1) {
        float[] verts = {x0, y0, 0.0f, 0.0f, x0, y1, 0.0f, 1.0f, x1, y1, 1.0f, 1.0f, x1, y0, 1.0f, 0.0f};
        this.mQuadBuffer.clear();
        this.mQuadBuffer.put(verts).position(0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 2, 5126, false, 16, (Buffer) this.mQuadBuffer);
        this.mQuadBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mTexHandle);
        GLES20.glVertexAttribPointer(this.mTexHandle, 2, 5126, false, 16, (Buffer) this.mQuadBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, texture);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        if (texture == this.mTexBackground) {
            GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
            GLES20.glUniform3f(this.mColorHandle, 1.0f, 1.0f, 1.0f);
        }
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexHandle);
    }

    private int loadTexture(Resources res, int resId, boolean repeat) {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inScaled = false;
        Bitmap bmp = BitmapFactory.decodeResource(res, resId, opts);
        if (bmp == null) {
            return 0;
        }
        int[] tex = new int[1];
        GLES20.glGenTextures(1, tex, 0);
        GLES20.glBindTexture(3553, tex[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, repeat ? 10497 : 33071);
        GLES20.glTexParameteri(3553, 10243, repeat ? 10497 : 33071);
        GLUtils.texImage2D(3553, 0, bmp, 0);
        bmp.recycle();
        return tex[0];
    }

    private int createProgram(String vs, String fs) {
        int v = loadShader(35633, vs);
        int f = loadShader(35632, fs);
        int program = GLES20.glCreateProgram();
        GLES20.glAttachShader(program, v);
        GLES20.glAttachShader(program, f);
        GLES20.glLinkProgram(program);
        return program;
    }

    private int loadShader(int type, String source) {
        int shader = GLES20.glCreateShader(type);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        return shader;
    }
}
