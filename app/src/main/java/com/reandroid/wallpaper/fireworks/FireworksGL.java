package com.reandroid.wallpaper.fireworks;

import android.content.Context;
import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.net.Uri;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.io.InputStream;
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
    private static final float PI = 3.1415927f;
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
    private String mLastBackgroundUri;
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

    private int signChanged(float f, float f2) {
        return f >= 0.0f ? f2 >= 0.0f ? 0 : 1 : f2 >= 0.0f ? 1 : 0;
    }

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

    public FireworksGL(int i, int i2) {
        super(i, i2);
        this.mRandom = new Random(System.currentTimeMillis());
        this.gNormal = new FireworkParticle[NORMAL_FIREWORKS];
        this.gExtras = new FireworkParticle[EXTRAS_FIREWORKS];
        this.gTails = new TailParticle[MAX_TAILS];
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mBackgroundAspect = 1.0f;
        this.mLastBackgroundUri = null;
        this.mProjectionMatrix = new float[16];
        this.mXOffset = 0.0f;
        this.mTapPending = false;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        initialize();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(2, new int[]{this.mTexBackground, this.mTexStar}, 0);
        this.mTexBackground = 0;
        this.mTexStar = 0;
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        this.mGLInitialized = false;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        if (this.mGLInitialized) {
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffset = f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void onCommand(String str, int i, int i2, int i3) {
        if ("android.wallpaper.tap".equals(str)) {
            this.mTapX = i;
            this.mTapY = i2;
            this.mTapPending = true;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (this.mInitialized) {
            if (!this.mGLInitialized) {
                Resources resources = getResources();
                if (resources == null) {
                    return;
                } else {
                    initGL(resources);
                }
            }
            checkAndReloadBackground();
            this.gNow = (int) SystemClock.uptimeMillis();
            if (this.mTapPending) {
                this.mTapPending = false;
                addTap((int) (this.mTapX + ((isPreview() ? 0.0f : this.mXOffset) * this.mWidth)), this.mTapY);
            }
            float f = (isPreview() ? 0.0f : this.mXOffset) * this.mWidth;
            GLES20.glClear(16384);
            GLES20.glUseProgram(this.mProgram);
            GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mProjectionMatrix, 0);
            GLES20.glBlendFunc(770, 771);
            drawBackground(this.mWidth, this.mHeight, f);
            update();
            GLES20.glBlendFunc(770, 1);
            draw(f);
        }
    }

    private void initGL(Resources resources) {
        this.mGLInitialized = true;
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        int createProgram = createProgram(RawResourceLoader.readRawText(resources, R.raw.fireworks_vs), RawResourceLoader.readRawText(resources, R.raw.fireworks_fs));
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        this.mQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext != null) {
            this.mTexBackground = loadCustomBackgroundTexture(appContext, resources);
        }
        if (this.mTexBackground == 0) {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            options.inScaled = false;
            BitmapFactory.decodeResource(resources, R.drawable.background, options);
            if (options.outWidth > 0 && options.outHeight > 0) {
                this.mBackgroundAspect = options.outWidth / options.outHeight;
            }
            this.mTexBackground = loadTexture(resources, R.drawable.background, false);
        }
        this.mTexStar = loadTexture(resources, R.drawable.star, true);
    }

    private void checkAndReloadBackground() {
        try {
            Context appContext = GLESWallpaper.getAppContext();
            if (appContext == null) {
                return;
            }
            String string = appContext.getSharedPreferences("wallpaper_prefs", 0).getString("fireworks_custom_background_uri", null);
            String str = this.mLastBackgroundUri;
            if ((str != null || string == null) && (str == null || str.equals(string))) {
                return;
            }
            Log.d("FireworksGL", "背景URI变化: " + this.mLastBackgroundUri + " -> " + string);
            int i = this.mTexBackground;
            if (i != 0) {
                GLES20.glDeleteTextures(1, new int[]{i}, 0);
                this.mTexBackground = 0;
            }
            Resources resources = getResources();
            if (resources != null) {
                int loadCustomBackgroundTexture = loadCustomBackgroundTexture(appContext, resources);
                this.mTexBackground = loadCustomBackgroundTexture;
                if (loadCustomBackgroundTexture == 0) {
                    Log.d("FireworksGL", "自定义背景加载失败，使用默认背景");
                    BitmapFactory.Options options = new BitmapFactory.Options();
                    options.inJustDecodeBounds = true;
                    options.inScaled = false;
                    BitmapFactory.decodeResource(resources, R.drawable.background, options);
                    if (options.outWidth > 0 && options.outHeight > 0) {
                        this.mBackgroundAspect = options.outWidth / options.outHeight;
                    }
                    this.mTexBackground = loadTexture(resources, R.drawable.background, false);
                } else {
                    Log.d("FireworksGL", "自定义背景加载成功");
                }
            }
            this.mLastBackgroundUri = string;
        } catch (Exception e) {
            Log.e("FireworksGL", "背景检查/重新加载异常", e);
            e.printStackTrace();
        }
    }

    private int loadCustomBackgroundTexture(Context context, Resources resources) {
        try {
            if (context == null) {
                Log.e("FireworksGL", "上下文为空");
                return 0;
            }
            String string = context.getSharedPreferences("wallpaper_prefs", 0).getString("fireworks_custom_background_uri", null);
            this.mLastBackgroundUri = string;
            if (string == null) {
                Log.d("FireworksGL", "未找到自定义背景URI");
                return 0;
            }
            Log.d("FireworksGL", "加载自定义背景: " + string);
            Uri parse = Uri.parse(string);
            InputStream openInputStream = context.getContentResolver().openInputStream(parse);
            if (openInputStream == null) {
                Log.e("FireworksGL", "无法打开URI输入流: " + string);
                return 0;
            }
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            options.inScaled = false;
            BitmapFactory.decodeStream(openInputStream, null, options);
            openInputStream.close();
            if (options.outWidth > 0 && options.outHeight > 0) {
                this.mBackgroundAspect = options.outWidth / options.outHeight;
            }
            InputStream openInputStream2 = context.getContentResolver().openInputStream(parse);
            Bitmap decodeStream = BitmapFactory.decodeStream(openInputStream2);
            openInputStream2.close();
            if (decodeStream == null) {
                return 0;
            }
            int[] iArr = new int[1];
            GLES20.glGenTextures(1, iArr, 0);
            GLES20.glBindTexture(3553, iArr[0]);
            GLES20.glTexParameteri(3553, 10241, 9729);
            GLES20.glTexParameteri(3553, 10240, 9729);
            GLES20.glTexParameteri(3553, 10242, 33071);
            GLES20.glTexParameteri(3553, 10243, 33071);
            GLUtils.texImage2D(3553, 0, decodeStream, 0);
            decodeStream.recycle();
            return iArr[0];
        } catch (Exception e) {
            e.printStackTrace();
            return 0;
        }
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
            initFireworks(this.gNormal, i4 * STRIDE, 0);
        }
        for (int i5 = 0; i5 < 3; i5++) {
            initFireworks(this.gExtras, i5 * STRIDE, 1);
        }
    }

    private void normalize(float[] fArr) {
        float f = fArr[0];
        float f2 = fArr[1];
        float sqrt = (float) Math.sqrt((f * f) + (f2 * f2));
        if (sqrt < 1.0E-6f) {
            fArr[0] = 0.0f;
            fArr[1] = 0.0f;
        } else {
            fArr[0] = f / sqrt;
            fArr[1] = f2 / sqrt;
        }
    }

    private void resistance(float[] fArr) {
        normalize(fArr);
        float f = fArr[0];
        float f2 = fArr[1];
        fArr[0] = f * (-9.8E-4f) * ((float) Math.sqrt((f * f) + (f2 * f2)));
        fArr[1] = (-9.8E-4f) * fArr[1] * ((float) Math.sqrt((f * f) + (f2 * f2)));
    }

    private void setColor(FireworkParticle fireworkParticle, float f) {
        GLES20.glUniform1f(this.mAlphaHandle, (float) Math.sqrt(Math.abs(f)));
        GLES20.glUniform3f(this.mColorHandle, fireworkParticle.r / 255.0f, fireworkParticle.g / 255.0f, fireworkParticle.b / 255.0f);
    }

    private float getSize(float f) {
        return ((float) Math.sqrt(Math.abs(f))) * 50.0f;
    }

    private void initTails(TailParticle tailParticle) {
        tailParticle.root = null;
        tailParticle.time = this.gNow;
        tailParticle.type = 0;
        tailParticle.life = -1.0f;
        tailParticle.posX = 0.0f;
        tailParticle.posY = 0.0f;
    }

    private int genTails(FireworkParticle fireworkParticle) {
        if (fireworkParticle == null) {
            return -1;
        }
        boolean z = true;
        float[] fArr = {fireworkParticle.dx, fireworkParticle.dy};
        normalize(fArr);
        float f = fArr[0];
        float f2 = fArr[1];
        float sqrt = fireworkParticle.life * 0.8f * ((float) Math.sqrt((float) Math.sqrt((f * f) + (f2 * f2))));
        int indexOf = indexOf(this.gNormal, fireworkParticle);
        int indexOf2 = indexOf(this.gExtras, fireworkParticle);
        if ((indexOf != -1 && indexOf % STRIDE == 0) || (indexOf2 != -1 && indexOf2 % STRIDE == 0)) {
            sqrt *= 0.3f;
        }
        float size = getSize(sqrt) * 0.08f;
        if (size >= 3.0f && fireworkParticle.ds <= size) {
            z = false;
        }
        if (!fireworkParticle.hasTails || !z) {
            return -1;
        }
        for (int i = 0; i < MAX_TAILS; i++) {
            TailParticle tailParticle = this.gTails[i];
            if (tailParticle.life < 0.0f) {
                tailParticle.root = fireworkParticle;
                tailParticle.time = this.gNow;
                fireworkParticle.ds = 0;
                tailParticle.life = sqrt;
                tailParticle.posX = fireworkParticle.posX;
                tailParticle.posY = fireworkParticle.posY;
                return i;
            }
        }
        return MAX_TAILS;
    }

    private void updateTails(TailParticle tailParticle) {
        if (tailParticle != null && tailParticle.root != null && tailParticle.life >= 0.0f && tailParticle.type == 0) {
            int i = this.gNow - tailParticle.time;
            tailParticle.time = this.gNow;
            tailParticle.life -= (tailParticle.root.fade * FADE_MAGNIFY) * i;
            if (tailParticle.life < 0.0f) {
                initTails(tailParticle);
            }
        }
    }

    private void drawTails(TailParticle tailParticle, float f) {
        if (tailParticle == null) {
            return;
        }
        FireworkParticle fireworkParticle = tailParticle.root;
        if (tailParticle.life < 0.0f) {
            return;
        }
        if (tailParticle.type == 0) {
            float size = getSize(tailParticle.life);
            float f2 = tailParticle.posX - f;
            float f3 = tailParticle.posY;
            setParticleColor(fireworkParticle, tailParticle.life);
            float f4 = size * 0.5f;
            drawRect(this.mTexStar, f2 - f4, f3 - f4, f2 + f4, f3 + f4);
            return;
        }
        if (tailParticle.type == 1) {
            float f5 = tailParticle.posX - f;
            float f6 = tailParticle.posY;
            setParticleColor(null, 1.0f);
            drawRect(this.mTexStar, f5 - 175.0f, f6 - 175.0f, f5 + 175.0f, f6 + 175.0f);
            initTails(tailParticle);
        }
    }

    private int genFlares(FireworkParticle fireworkParticle) {
        if (fireworkParticle == null) {
            return -1;
        }
        float randf2 = randf2(fireworkParticle.posX - 120.0f, fireworkParticle.posX + 120.0f);
        float randf22 = randf2(fireworkParticle.posY - 120.0f, fireworkParticle.posY + 120.0f);
        for (int i = 0; i < MAX_TAILS; i++) {
            TailParticle tailParticle = this.gTails[i];
            if (tailParticle.life < 0.0f) {
                tailParticle.root = fireworkParticle;
                tailParticle.time = this.gNow;
                tailParticle.type = 1;
                fireworkParticle.ds = 0;
                tailParticle.life = 1.0f;
                tailParticle.posX = randf2;
                tailParticle.posY = randf22;
                return i;
            }
        }
        return MAX_TAILS;
    }

    private void initFireworks(FireworkParticle[] fireworkParticleArr, int i, int i2) {
        FireworkParticle fireworkParticle = fireworkParticleArr[i];
        int randf = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        int randf2 = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        int randf3 = (int) ((randf(0.5f) + 0.5f) * 255.0f);
        float randf22 = randf2(0.8f, FADE_MAGNIFY) * FADE;
        int randf4 = (int) (randf(0.0f) * 75.0f);
        int i3 = 0;
        for (int i4 = 0; i4 < STRIDE; i4++) {
            fireworkParticle.time = this.gNow;
            fireworkParticle.active = false;
            if (i3 < randf4) {
                fireworkParticle.hasTails = true;
                i3++;
            } else {
                fireworkParticle.hasTails = false;
            }
            fireworkParticle.ds = 50;
            fireworkParticle.life = -1.0f;
            fireworkParticle.fade = randf22;
            fireworkParticle.type = i2;
            fireworkParticle.r = randf;
            fireworkParticle.g = randf2;
            fireworkParticle.b = randf3;
            fireworkParticle.posX = (int) randf(this.mWidth * SPEED_MAGNIFY);
            fireworkParticle.posY = this.mHeight;
            fireworkParticle.dx = 0.0f;
            fireworkParticle.dy = 0.0f;
            if (i4 < EXPLODE_FIREWORKS) {
                FireworkParticle fireworkParticle2 = new FireworkParticle();
                fireworkParticleArr[i + i4 + 1] = fireworkParticle2;
                fireworkParticle = fireworkParticle2;
            }
        }
        FireworkParticle fireworkParticle3 = fireworkParticleArr[i];
        fireworkParticle3.dy = (-randf2(1.0f, FADE_MAGNIFY)) * SPEED_MAGNIFY;
        fireworkParticle3.r = 255;
        fireworkParticle3.g = 255;
        fireworkParticle3.b = 255;
        fireworkParticle3.hasTails = true;
        if (i2 == 0) {
            fireworkParticle3.active = true;
            fireworkParticle3.life = 1.0f;
            fireworkParticle3.time = this.gNow + ((int) randf(10000.0f));
        } else {
            fireworkParticle3.active = false;
            fireworkParticle3.life = -1.0f;
        }
    }

    private void explode(FireworkParticle[] fireworkParticleArr, int i) {
        FireworkParticle fireworkParticle = fireworkParticleArr[i];
        fireworkParticle.active = false;
        fireworkParticle.time = this.gNow;
        fireworkParticle.life = 1.0f;
        fireworkParticle.ds = 201;
        for (int i2 = 0; i2 < EXPLODE_FIREWORKS; i2++) {
            FireworkParticle fireworkParticle2 = fireworkParticleArr[i + i2 + 1];
            fireworkParticle2.active = true;
            fireworkParticle2.life = 1.0f;
            fireworkParticle2.time = this.gNow;
            fireworkParticle2.posX = fireworkParticle.posX;
            fireworkParticle2.posY = fireworkParticle.posY;
            float randf = randf(6.2831855f);
            float randf2 = randf(1.0f);
            double d = randf;
            double cos = Math.cos(d);
            double d2 = randf2;
            Double.isNaN(d2);
            fireworkParticle2.dx = (float) (cos * d2);
            double sin = Math.sin(d);
            Double.isNaN(d2);
            fireworkParticle2.dy = (float) (sin * d2);
        }
    }

    private void updateFireworks(FireworkParticle[] fireworkParticleArr, int i) {
        FireworkParticle fireworkParticle = fireworkParticleArr[i];
        if (fireworkParticle == null) {
            return;
        }
        int i2 = this.gNow - fireworkParticle.time;
        float[] fArr = {fireworkParticle.dx, fireworkParticle.dy};
        resistance(fArr);
        if (i2 < 0 || fireworkParticle.life < 0.0f) {
            return;
        }
        if (fireworkParticle.active) {
            fireworkParticle.time = this.gNow;
            fireworkParticle.life = Math.abs(fireworkParticle.dy);
            float f = fireworkParticle.posY;
            float f2 = i2;
            fireworkParticle.posY += (fireworkParticle.dy + ((fArr[1] + GRAVITY) * f2 * SPEED * 0.5f)) * f2 * SPEED;
            fireworkParticle.ds += (int) Math.abs(fireworkParticle.posY - f);
            genTails(fireworkParticle);
            float f3 = fireworkParticle.dy;
            fireworkParticle.dy += (fArr[1] + GRAVITY) * f2;
            if (signChanged(f3, fireworkParticle.dy) != 0) {
                explode(fireworkParticleArr, i);
                return;
            }
            return;
        }
        fireworkParticle.ds += i2;
        if (fireworkParticle.ds > 200 && fireworkParticle.life > 0.2f) {
            genFlares(fireworkParticle);
        }
        float f4 = i2;
        fireworkParticle.posY += (fireworkParticle.dy + ((fArr[1] + GRAVITY) * f4 * SPEED * 0.5f)) * f4 * SPEED;
        fireworkParticle.dy += (fArr[1] + GRAVITY) * f4;
        fireworkParticle.time = this.gNow;
        fireworkParticle.life -= fireworkParticle.fade * f4;
        if (fireworkParticle.life < 0.0f) {
            initFireworks(fireworkParticleArr, i, fireworkParticle.type);
            return;
        }
        for (int i3 = 0; i3 < EXPLODE_FIREWORKS; i3++) {
            FireworkParticle fireworkParticle2 = fireworkParticleArr[i + i3 + 1];
            int i4 = this.gNow - fireworkParticle2.time;
            fireworkParticle2.time = this.gNow;
            fArr[0] = fireworkParticle2.dx;
            fArr[1] = fireworkParticle2.dy;
            resistance(fArr);
            float sqrt = (float) Math.sqrt((fireworkParticle2.posX * fireworkParticle2.posX) + (fireworkParticle2.posY * fireworkParticle2.posY));
            float f5 = i4;
            fireworkParticle2.posX += (fireworkParticle2.dx + (fArr[0] * f5 * SPEED * 0.5f)) * f5 * SPEED;
            fireworkParticle2.posY += (fireworkParticle2.dy + ((fArr[1] + GRAVITY) * f5 * SPEED * 0.5f)) * f5 * SPEED;
            fireworkParticle2.ds += (int) Math.abs(((float) Math.sqrt((fireworkParticle2.posX * fireworkParticle2.posX) + (fireworkParticle2.posY * fireworkParticle2.posY))) - sqrt);
            genTails(fireworkParticle2);
            float f6 = fireworkParticle2.dx;
            fireworkParticle2.dx += fArr[0] * f5;
            if (signChanged(f6, fireworkParticle2.dx) == 1) {
                fireworkParticle2.dx = f6;
            }
            float f7 = fireworkParticle2.dy;
            float f8 = fireworkParticle2.dy + (fArr[1] * f5);
            fireworkParticle2.dy += (fArr[1] + GRAVITY) * f5;
            if (signChanged(f7, f8) == 1) {
                fireworkParticle2.dy += f5 * GRAVITY;
            }
            fireworkParticle2.life -= fireworkParticle2.fade * f5;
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

    private void drawBackground(int i, int i2, float f) {
        float f2 = i2;
        float f3 = this.mBackgroundAspect * f2;
        float f4 = -f;
        float f5 = f4 + f3;
        drawRect(this.mTexBackground, f4, 0.0f, f5, f2);
        drawRect(this.mTexBackground, f5, 0.0f, f4 + (f3 * SPEED_MAGNIFY), f2);
    }

    private void drawFireworks(FireworkParticle[] fireworkParticleArr, int i, float f) {
        for (int i2 = 0; i2 < STRIDE; i2++) {
            FireworkParticle fireworkParticle = fireworkParticleArr[i + i2];
            int i3 = this.gNow - fireworkParticle.time;
            if (fireworkParticle.active && i3 >= 0) {
                setParticleColor(fireworkParticle, fireworkParticle.life);
                float size = getSize(fireworkParticle.life);
                float f2 = fireworkParticle.posX - f;
                float f3 = fireworkParticle.posY;
                float f4 = size * 0.5f;
                drawRect(this.mTexStar, f2 - f4, f3 - f4, f2 + f4, f3 + f4);
            }
        }
    }

    private void draw(float f) {
        for (int i = 0; i < 2; i++) {
            drawFireworks(this.gNormal, i * STRIDE, f);
        }
        for (int i2 = 0; i2 < 3; i2++) {
            drawFireworks(this.gExtras, i2 * STRIDE, f);
        }
        for (int i3 = 0; i3 < MAX_TAILS; i3++) {
            drawTails(this.gTails[i3], f);
        }
    }

    private void addTap(int i, int i2) {
        for (int i3 = 0; i3 < 3; i3++) {
            int i4 = i3 * STRIDE;
            if (this.gExtras[i4].life < 0.0f) {
                initFireworks(this.gExtras, i4, 1);
                FireworkParticle fireworkParticle = this.gExtras[i4];
                fireworkParticle.posX = i;
                fireworkParticle.posY = i2;
                fireworkParticle.dx = 0.0f;
                fireworkParticle.dy = 0.0f;
                fireworkParticle.life = 1.0f;
                fireworkParticle.active = true;
                explode(this.gExtras, i4);
                return;
            }
        }
    }

    private float randf(float f) {
        return this.mRandom.nextFloat() * f;
    }

    private float randf2(float f, float f2) {
        return f + (this.mRandom.nextFloat() * (f2 - f));
    }

    private void setParticleColor(FireworkParticle fireworkParticle, float f) {
        float f2;
        float f3;
        float f4;
        if (fireworkParticle != null) {
            f2 = fireworkParticle.r / 255.0f;
            f4 = fireworkParticle.g / 255.0f;
            f3 = fireworkParticle.b / 255.0f;
        } else {
            f2 = 1.0f;
            f3 = 1.0f;
            f4 = 1.0f;
        }
        GLES20.glUniform1f(this.mAlphaHandle, (float) Math.sqrt(Math.abs(f)));
        GLES20.glUniform3f(this.mColorHandle, f2, f4, f3);
    }

    private int indexOf(FireworkParticle[] fireworkParticleArr, FireworkParticle fireworkParticle) {
        for (int i = 0; i < fireworkParticleArr.length; i++) {
            if (fireworkParticleArr[i] == fireworkParticle) {
                return i;
            }
        }
        return -1;
    }

    private void drawRect(int i, float f, float f2, float f3, float f4) {
        this.mQuadBuffer.clear();
        this.mQuadBuffer.put(new float[]{f, f2, 0.0f, 0.0f, f, f4, 0.0f, 1.0f, f3, f4, 1.0f, 1.0f, f3, f2, 1.0f, 0.0f}).position(0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 2, 5126, false, 16, (Buffer) this.mQuadBuffer);
        this.mQuadBuffer.position(2);
        GLES20.glEnableVertexAttribArray(this.mTexHandle);
        GLES20.glVertexAttribPointer(this.mTexHandle, 2, 5126, false, 16, (Buffer) this.mQuadBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, i);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        if (i == this.mTexBackground) {
            GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
            GLES20.glUniform3f(this.mColorHandle, 1.0f, 1.0f, 1.0f);
        }
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexHandle);
    }

    private int loadTexture(Resources resources, int i, boolean z) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap decodeResource = BitmapFactory.decodeResource(resources, i, options);
        if (decodeResource == null) {
            return 0;
        }
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, z ? 10497 : 33071);
        GLES20.glTexParameteri(3553, 10243, z ? 10497 : 33071);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        decodeResource.recycle();
        return iArr[0];
    }

    private int createProgram(String str, String str2) {
        int loadShader = loadShader(35633, str);
        int loadShader2 = loadShader(35632, str2);
        int glCreateProgram = GLES20.glCreateProgram();
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(glCreateProgram, loadShader2);
        GLES20.glLinkProgram(glCreateProgram);
        return glCreateProgram;
    }

    private int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        return glCreateShader;
    }
}
