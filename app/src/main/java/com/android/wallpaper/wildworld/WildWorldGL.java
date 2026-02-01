package com.android.wallpaper.wildworld;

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
public class WildWorldGL extends GLESScene {
    private static final int DENSITY_240X320 = 1;
    private static final int DENSITY_240X400 = 2;
    private static final int DENSITY_320X480 = 3;
    private static final int DENSITY_480X800 = 4;
    private static final float DINOSAUR1_DISTANCE = 0.85f;
    private static final float DINOSAUR2_DISTANCE = 0.75f;
    private static final long DINO_DT = 1000;
    private static final int DOWN = 1;
    private static final int FIREBALL_COUNT = 6;
    private static final float FIREBALL_DISTANCE = 0.96f;
    private static final float GEN_RANDOM = 0.4f;
    private static final long GEN_TIME = 4000;
    private static final float LAYER1_DISTANCE = 0.6f;
    private static final float LAYER2_DISTANCE = 0.7f;
    private static final float LAYER3_DISTANCE = 0.8f;
    private static final float LAYER4_DISTANCE = 0.9f;
    private static final float MIN_DT = 0.2f;
    private static final float PTEROSAUR_DISTANCE = 0.85f;
    private static final long PTERO_DT = 2400;
    private static final int UP = 0;
    private static final float VCN_DISTANCE = 0.95f;
    private final Fireball[] fbs;
    private int gAnimation;
    private int gBgSpeed;
    private float gCurTime;
    private float gDT;
    private final Layer[] gDay;
    private int gDayAndNightSpeed;
    private int gDayNight;
    private int gDensity;
    private final Dinosaur[] gDinosaur;
    private int gDinosaurSpeedX;
    private int gDinosaurSpeedY;
    private int gFireballBaseSpeed;
    private int gFireballH;
    private int gFireballW;
    private int gFireballsShow;
    private float gGenTime;
    private final Layer[] gLayer1;
    private final Layer[] gLayer2;
    private final Layer[] gLayer3;
    private final Layer[] gLayer4;
    private int gMoonBottom;
    private int gMoonLeft;
    private int gMoonRight;
    private int gMoonTop;
    private final Layer[] gNight;
    private float gOldTime;
    private final Pterosaur gPterosaur;
    private int gPterosaurH;
    private int gPterosaurSpeed;
    private int gPterosaurW;
    private int gSunBottom;
    private int gSunLeft;
    private int gSunRight;
    private int gSunTop;
    private final Layer[] gVcnLayer;
    private int gVcnMouseOffx;
    private int gVcnMouseW;
    private float gXOffset;
    private int mAlphaHandle;
    private boolean mGLInitialized;
    private boolean mInitialized;
    private int mMatrixHandle;
    private int mPositionHandle;
    private int mProgram;
    private final float[] mProjectionMatrix;
    private FloatBuffer mQuadBuffer;
    private final Random mRandom;
    private int mSamplerHandle;
    private float mScaleX;
    private float mScaleY;
    private int mTexBgDay;
    private int mTexBgDay1;
    private int mTexBgNight;
    private int mTexBgNight1;
    private int mTexDinosaur;
    private int mTexFireball;
    private int mTexHandle;
    private int mTexLayer1;
    private int mTexLayer11;
    private int mTexLayer2;
    private int mTexLayer21;
    private int mTexLayer3;
    private int mTexLayer31;
    private int mTexLayer4;
    private int mTexLayer41;
    private int mTexLayer5;
    private int mTexLayer51;
    private int mTexPterosaur;
    private boolean mTouchPending;
    private float mTouchX;
    private float mTouchY;
    private float mXOffsetPixels;
    private int screenHeight;
    private int screenWidth;

    private static class Layer {
        float h;
        float w;
        float x;
        float y;

        private Layer() {
        }
    }

    private static class Pterosaur {
        int alive;
        int duration;
        float h;
        float scale;
        float time;
        float w;
        float x;
        float y;

        private Pterosaur() {
        }
    }

    private static class Dinosaur {
        int alive;
        float distance;
        float h;
        float stepY;
        float time;
        float w;
        float x;
        float y;

        private Dinosaur() {
        }
    }

    private static class Fireball {
        float angle;
        float dir;
        float h;
        float speed;
        float startTime;
        int steps;
        float w;
        float x;
        float y;

        private Fireball() {
        }
    }

    public WildWorldGL(int width, int height) {
        super(width, height);
        this.mRandom = new Random(System.currentTimeMillis());
        this.gDay = new Layer[]{new Layer(), new Layer()};
        this.gNight = new Layer[]{new Layer(), new Layer()};
        this.gVcnLayer = new Layer[]{new Layer(), new Layer()};
        this.gLayer4 = new Layer[]{new Layer(), new Layer()};
        this.gLayer3 = new Layer[]{new Layer(), new Layer()};
        this.gLayer2 = new Layer[]{new Layer(), new Layer()};
        this.gLayer1 = new Layer[]{new Layer(), new Layer()};
        this.gPterosaur = new Pterosaur();
        this.gDinosaur = new Dinosaur[]{new Dinosaur(), new Dinosaur()};
        this.fbs = new Fireball[6];
        this.mScaleX = 1.0f;
        this.mScaleY = 1.0f;
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mProjectionMatrix = new float[16];
        this.mXOffsetPixels = 0.0f;
        this.mTouchPending = false;
        this.mTouchX = -1.0f;
        this.mTouchY = -1.0f;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (!this.mInitialized) {
            this.mInitialized = true;
            initState();
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void resize(int width, int height) {
        super.resize(width, height);
        initState();
        if (this.mGLInitialized) {
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        this.mXOffsetPixels = xPixels;
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void onCommand(String action, int x, int y, int z) {
        if ("android.wallpaper.tap".equals(action)) {
            this.mTouchX = x;
            this.mTouchY = y;
            this.mTouchPending = true;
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
            this.gXOffset = this.mXOffsetPixels - (this.screenWidth / 2.0f);
            long now = SystemClock.uptimeMillis();
            float f = now;
            this.gCurTime = f;
            if (this.gOldTime == 0.0f) {
                this.gOldTime = f;
            }
            float f2 = (f - this.gOldTime) / 1000.0f;
            this.gDT = f2;
            if (f2 > 0.2f) {
                this.gDT = 0.2f;
            }
            this.gOldTime = f;
            if (this.mTouchPending) {
                this.mTouchPending = false;
                onTouchCommand();
            }
            update();
            GLES20.glClear(16384);
            GLES20.glUseProgram(this.mProgram);
            GLES20.glBlendFunc(770, 771);
            GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mProjectionMatrix, 0);
            draw();
        }
    }

    private void initState() {
        this.screenWidth = Math.min(this.mWidth, this.mHeight);
        this.screenHeight = Math.max(this.mWidth, this.mHeight);
        this.gDensity = 0;
        this.gAnimation = 1;
        this.gDayNight = 1;
        this.gGenTime = 0.0f;
        this.gOldTime = 0.0f;
        this.gFireballsShow = 0;
        this.gPterosaur.alive = 0;
        this.gPterosaur.duration = 0;
        this.gDinosaur[0].alive = 0;
        this.gDinosaur[1].alive = 0;
        for (int i = 0; i < 6; i++) {
            this.fbs[i] = new Fireball();
            this.fbs[i].steps = 0;
        }
        setDensity(getDensity());
        if (isPreview()) {
            this.mXOffsetPixels = 0.5f;
        }
    }

    private int getDensity() {
        int i = this.screenWidth;
        if (i <= 240 && this.screenHeight <= 320) {
            return 1;
        }
        if (i <= 240 && this.screenHeight <= 400) {
            return 2;
        }
        if (i > 320 || this.screenHeight > 480) {
            return 4;
        }
        return 3;
    }

    private void setDensity(int den) {
        float baseW;
        float baseH;
        int i = den == 0 ? 4 : den;
        this.gDensity = i;
        if (i == 1) {
            baseW = 240.0f;
            baseH = 320.0f;
        } else if (i == 2) {
            baseW = 240.0f;
            baseH = 400.0f;
        } else if (i == 3) {
            baseW = 320.0f;
            baseH = 480.0f;
        } else {
            baseW = 480.0f;
            baseH = 800.0f;
        }
        float f = this.screenWidth / baseW;
        this.mScaleX = f;
        this.mScaleY = this.screenHeight / baseH;
        if (i == 1) {
            this.gBgSpeed = 24;
            this.gDayAndNightSpeed = 16;
            this.gFireballBaseSpeed = 80;
            this.gFireballW = Math.round(f * 32.0f);
            this.gFireballH = Math.round(this.mScaleY * 40.0f);
            initLayer(this.gDay, 0.0f, 0.0f, this.screenWidth, 222.0f, 222.0f, 14.0f);
            initLayer(this.gNight, 0.0f, -237.0f, this.screenWidth, 222.0f, -15.0f, 15.0f);
            initLayer(this.gVcnLayer, 0.0f, 121.0f, this.screenWidth, 79.0f, 200.0f, 7.0f);
            this.gVcnMouseOffx = Math.round(this.mScaleX * 48.0f);
            this.gVcnMouseW = Math.round(this.mScaleX * 80.0f);
            initLayer(this.gLayer4, 0.0f, 197.0f, this.screenWidth, 12.0f, 209.0f, 6.0f);
            initLayer(this.gLayer3, 0.0f, 206.0f, this.screenWidth, 9.0f, 215.0f, 19.0f);
            initLayer(this.gLayer2, 0.0f, 213.0f, this.screenWidth, 17.0f, 230.0f, 40.0f);
            initLayer(this.gLayer1, 0.0f, 227.0f, this.screenWidth, 38.0f, 265.0f, 55.0f);
            this.gPterosaur.x = this.mScaleX * (-100.0f);
            this.gPterosaur.y = this.mScaleY * 72.0f * 0.5f;
            this.gPterosaurW = Math.round(this.mScaleX * 100.0f);
            this.gPterosaurH = Math.round(this.mScaleY * 72.0f);
            this.gPterosaur.scale = 1.0f;
            this.gPterosaurSpeed = 48;
            this.gDinosaur[0].distance = 0.85f;
            this.gDinosaur[0].x = this.screenWidth;
            this.gDinosaur[0].y = this.mScaleY * 129.6f;
            this.gDinosaur[0].w = this.mScaleX * 142.40001f;
            this.gDinosaur[0].h = this.mScaleY * 119.200005f;
            this.gDinosaur[1].distance = 0.75f;
            this.gDinosaur[1].x = this.screenWidth * 1.5f;
            this.gDinosaur[1].y = this.mScaleY * 119.8f;
            this.gDinosaur[1].w = this.mScaleX * 160.2f;
            this.gDinosaur[1].h = this.mScaleY * 134.09999f;
            this.gDinosaurSpeedX = 26;
            this.gDinosaurSpeedY = 6;
            this.gSunLeft = Math.round(this.mScaleX * 160.0f);
            this.gSunRight = Math.round(this.mScaleX * 240.0f);
            this.gSunTop = Math.round(this.mScaleY * 40.0f);
            this.gSunBottom = Math.round(this.mScaleY * 160.0f);
            this.gMoonLeft = Math.round(this.mScaleX * 20.0f);
            this.gMoonRight = Math.round(this.mScaleX * 120.0f);
            this.gMoonTop = Math.round(this.mScaleY * 60.0f);
            this.gMoonBottom = Math.round(this.mScaleY * 160.0f);
            return;
        }
        if (i == 2) {
            this.gBgSpeed = 24;
            this.gDayAndNightSpeed = 16;
            this.gFireballBaseSpeed = 80;
            this.gFireballW = Math.round(f * 32.0f);
            this.gFireballH = Math.round(this.mScaleY * 40.0f);
            initLayer(this.gDay, 0.0f, 0.0f, this.screenWidth, 288.0f, 288.0f, 18.0f);
            initLayer(this.gNight, 0.0f, -306.0f, this.screenWidth, 288.0f, -18.0f, 18.0f);
            initLayer(this.gVcnLayer, 0.0f, 177.0f, this.screenWidth, 81.0f, 258.0f, 14.0f);
            this.gVcnMouseOffx = Math.round(this.mScaleX * 48.0f);
            this.gVcnMouseW = Math.round(this.mScaleX * 80.0f);
            initLayer(this.gLayer4, 0.0f, 260.0f, this.screenWidth, 13.0f, 273.0f, 15.0f);
            initLayer(this.gLayer3, 0.0f, 270.0f, this.screenWidth, 10.0f, 280.0f, 26.0f);
            initLayer(this.gLayer2, 0.0f, 282.0f, this.screenWidth, 16.0f, 298.0f, 49.0f);
            initLayer(this.gLayer1, 0.0f, 296.0f, this.screenWidth, 39.0f, 335.0f, 65.0f);
            this.gPterosaur.x = this.mScaleX * (-134.0f);
            this.gPterosaur.y = this.mScaleY * 96.0f * 0.5f;
            this.gPterosaurW = Math.round(this.mScaleX * 134.0f);
            this.gPterosaurH = Math.round(this.mScaleY * 96.0f);
            this.gPterosaur.scale = 1.0f;
            this.gPterosaurSpeed = 48;
            this.gDinosaur[0].distance = 0.85f;
            this.gDinosaur[0].x = this.screenWidth;
            this.gDinosaur[0].y = this.mScaleY * 180.6f;
            this.gDinosaur[0].w = this.mScaleX * 170.40001f;
            this.gDinosaur[0].h = this.mScaleY * 142.40001f;
            this.gDinosaur[1].distance = 0.75f;
            this.gDinosaur[1].x = this.screenWidth * 1.5f;
            this.gDinosaur[1].y = this.mScaleY * 166.3f;
            this.gDinosaur[1].w = this.mScaleX * 191.7f;
            this.gDinosaur[1].h = this.mScaleY * 160.2f;
            this.gDinosaurSpeedX = 28;
            this.gDinosaurSpeedY = 6;
            this.gSunLeft = Math.round(this.mScaleX * 160.0f);
            this.gSunRight = Math.round(this.mScaleX * 240.0f);
            this.gSunTop = Math.round(this.mScaleY * 40.0f);
            this.gSunBottom = Math.round(this.mScaleY * 160.0f);
            this.gMoonLeft = Math.round(this.mScaleX * 20.0f);
            this.gMoonRight = Math.round(this.mScaleX * 120.0f);
            this.gMoonTop = Math.round(this.mScaleY * 60.0f);
            this.gMoonBottom = Math.round(this.mScaleY * 160.0f);
            return;
        }
        if (i == 3) {
            this.gBgSpeed = 30;
            this.gDayAndNightSpeed = 20;
            this.gFireballBaseSpeed = 90;
            this.gFireballW = Math.round(f * 40.0f);
            this.gFireballH = Math.round(this.mScaleY * 60.0f);
            initLayer(this.gDay, 0.0f, 0.0f, this.screenWidth, 339.0f, 339.0f, 21.0f);
            initLayer(this.gNight, 0.0f, -360.0f, this.screenWidth, 335.0f, -25.0f, 25.0f);
            initLayer(this.gVcnLayer, 0.0f, 206.0f, this.screenWidth, 104.0f, 310.0f, 11.0f);
            this.gVcnMouseOffx = Math.round(this.mScaleX * 78.0f);
            this.gVcnMouseW = Math.round(this.mScaleX * 100.0f);
            initLayer(this.gLayer4, 0.0f, 304.0f, this.screenWidth, 15.0f, 319.0f, 9.0f);
            initLayer(this.gLayer3, 0.0f, 315.0f, this.screenWidth, 11.0f, 326.0f, 27.0f);
            initLayer(this.gLayer2, 0.0f, 329.0f, this.screenWidth, 19.0f, 348.0f, 57.0f);
            initLayer(this.gLayer1, 0.0f, 355.0f, this.screenWidth, 48.0f, 403.0f, 76.0f);
            this.gPterosaur.x = this.mScaleX * (-179.0f);
            this.gPterosaur.y = this.mScaleY * 128.0f * 0.5f;
            this.gPterosaurW = Math.round(this.mScaleX * 179.0f);
            this.gPterosaurH = Math.round(this.mScaleY * 128.0f);
            this.gPterosaur.scale = 1.0f;
            this.gPterosaurSpeed = 64;
            this.gDinosaur[0].distance = 0.85f;
            this.gDinosaur[0].x = this.screenWidth;
            this.gDinosaur[0].y = this.mScaleY * 181.79999f;
            this.gDinosaur[0].w = this.mScaleX * 227.2f;
            this.gDinosaur[0].h = this.mScaleY * 190.40001f;
            this.gDinosaur[1].distance = 0.75f;
            this.gDinosaur[1].x = this.screenWidth * 1.5f;
            this.gDinosaur[1].y = this.mScaleY * 173.40001f;
            this.gDinosaur[1].w = this.mScaleX * 255.59999f;
            this.gDinosaur[1].h = this.mScaleY * 214.2f;
            this.gDinosaurSpeedX = 32;
            this.gDinosaurSpeedY = 8;
            this.gSunLeft = Math.round(this.mScaleX * 220.0f);
            this.gSunRight = Math.round(this.mScaleX * 320.0f);
            this.gSunTop = Math.round(this.mScaleY * 40.0f);
            this.gSunBottom = Math.round(this.mScaleY * 160.0f);
            this.gMoonLeft = Math.round(this.mScaleX * 30.0f);
            this.gMoonRight = Math.round(this.mScaleX * 130.0f);
            this.gMoonTop = Math.round(this.mScaleY * 80.0f);
            this.gMoonBottom = Math.round(this.mScaleY * 180.0f);
            return;
        }
        this.gBgSpeed = 36;
        this.gDayAndNightSpeed = 24;
        this.gFireballBaseSpeed = 100;
        this.gFireballW = Math.round(f * 60.0f);
        this.gFireballH = Math.round(this.mScaleY * 100.0f);
        initLayer(this.gDay, 0.0f, 0.0f, this.screenWidth, 565.0f, 565.0f, 35.0f);
        initLayer(this.gNight, 0.0f, -600.0f, this.screenWidth, 560.0f, -40.0f, 40.0f);
        initLayer(this.gVcnLayer, 0.0f, 333.0f, this.screenWidth, 175.0f, 508.0f, 20.0f);
        this.gVcnMouseOffx = Math.round(this.mScaleX * 124.0f);
        this.gVcnMouseW = Math.round(this.mScaleX * 150.0f);
        initLayer(this.gLayer4, 0.0f, 506.0f, this.screenWidth, 25.0f, 531.0f, 15.0f);
        initLayer(this.gLayer3, 0.0f, 525.0f, this.screenWidth, 18.0f, 543.0f, 45.0f);
        initLayer(this.gLayer2, 0.0f, 550.0f, this.screenWidth, 32.0f, 582.0f, 95.0f);
        initLayer(this.gLayer1, 0.0f, 595.0f, this.screenWidth, 80.0f, 675.0f, 128.0f);
        this.gPterosaur.x = this.mScaleX * (-270.0f);
        this.gPterosaur.y = this.mScaleY * 215.0f * 0.5f;
        this.gPterosaurW = Math.round(this.mScaleX * 270.0f);
        this.gPterosaurH = Math.round(this.mScaleY * 215.0f);
        this.gPterosaur.scale = 1.0f;
        this.gPterosaurSpeed = 64;
        this.gDinosaur[0].distance = 0.85f;
        this.gDinosaur[0].x = this.screenWidth;
        this.gDinosaur[0].y = this.mScaleY * 310.2f;
        this.gDinosaur[0].w = this.mScaleX * 340.80002f;
        this.gDinosaur[0].h = this.mScaleY * 312.0f;
        this.gDinosaur[1].distance = 0.75f;
        this.gDinosaur[1].x = this.screenWidth * 1.5f;
        this.gDinosaur[1].y = this.mScaleY * 298.6f;
        this.gDinosaur[1].w = this.mScaleX * 383.4f;
        this.gDinosaur[1].h = this.mScaleY * 351.0f;
        this.gDinosaurSpeedX = 32;
        this.gDinosaurSpeedY = 8;
        this.gSunLeft = Math.round(this.mScaleX * 320.0f);
        this.gSunRight = Math.round(this.mScaleX * 480.0f);
        this.gSunTop = Math.round(this.mScaleY * 60.0f);
        this.gSunBottom = Math.round(this.mScaleY * 240.0f);
        this.gMoonLeft = Math.round(this.mScaleX * 40.0f);
        this.gMoonRight = Math.round(this.mScaleX * 200.0f);
        this.gMoonTop = Math.round(this.mScaleY * 100.0f);
        this.gMoonBottom = Math.round(this.mScaleY * 300.0f);
    }

    private void initLayer(Layer[] layers, float x, float yUp, float w, float hUp, float yDown, float hDown) {
        layers[0].x = this.mScaleX * x;
        layers[0].y = this.mScaleY * yUp;
        layers[0].w = w;
        layers[0].h = this.mScaleY * hUp;
        layers[1].x = this.mScaleX * x;
        layers[1].y = this.mScaleY * yDown;
        layers[1].w = w;
        layers[1].h = this.mScaleY * hDown;
    }

    private void update() {
        float dayNightStep = this.gDayAndNightSpeed * (this.gDT / 0.025f);
        if (this.gDayNight > 0) {
            if (this.gAnimation == 0) {
                this.gNight[0].y -= dayNightStep;
                this.gNight[1].y -= dayNightStep;
                if (this.gNight[1].y + this.gNight[1].h <= 0.0f) {
                    this.gAnimation = 1;
                }
            }
        } else if (this.gAnimation == 1) {
            this.gNight[0].y += dayNightStep;
            this.gNight[1].y += dayNightStep;
            if (this.gNight[0].y >= 0.0f) {
                this.gAnimation = 0;
                this.gNight[0].y = 0.0f;
            }
        }
        updateLayers();
        updatePterosaur();
        updateDinosaur(0);
        updateDinosaur(1);
        updateFireballs();
        float f = this.gCurTime;
        if (f - this.gGenTime > 4000.0f) {
            this.gGenTime = f;
            float random = randf(GEN_RANDOM);
            if (this.gPterosaur.alive == 0 && random > 0.04f && random < 0.14f) {
                this.gPterosaur.time = uptimeMillis();
                this.gPterosaur.alive = 1;
                this.gPterosaur.x = -this.screenWidth;
                this.gPterosaur.y = (this.screenHeight * randf(0.2f)) + 32.0f;
            }
            if (random < 0.1f) {
                if (this.gDinosaur[0].alive == 0) {
                    this.gDinosaur[0].time = uptimeMillis();
                    this.gDinosaur[0].alive = 1;
                    this.gDinosaur[0].x = this.screenWidth * 3;
                    this.gDinosaur[0].stepY = 0.0f;
                    return;
                }
                return;
            }
            if (random < 0.18f && this.gDinosaur[1].alive == 0) {
                this.gDinosaur[0].time = uptimeMillis();
                this.gDinosaur[1].alive = 1;
                this.gDinosaur[1].x = this.screenWidth * 3;
                this.gDinosaur[1].stepY = 0.0f;
            }
        }
    }

    private void updateLayers() {
        this.gVcnLayer[0].x += this.gBgSpeed * this.gDT * 0.050000012f;
        float f = this.gVcnLayer[0].x;
        float f2 = this.gXOffset;
        if (f + f2 >= this.screenWidth) {
            this.gVcnLayer[0].x = -f2;
        }
        this.gLayer4[0].x += this.gBgSpeed * this.gDT * 0.100000024f;
        float f3 = this.gLayer4[0].x;
        float f4 = this.gXOffset;
        if (f3 + f4 >= this.screenWidth) {
            this.gLayer4[0].x = -f4;
        }
        this.gLayer3[0].x += this.gBgSpeed * this.gDT * 0.19999999f;
        float f5 = this.gLayer3[0].x;
        float f6 = this.gXOffset;
        if (f5 + f6 >= this.screenWidth) {
            this.gLayer3[0].x = -f6;
        }
        this.gLayer2[0].x += this.gBgSpeed * this.gDT * 0.3f;
        float f7 = this.gLayer2[0].x;
        float f8 = this.gXOffset;
        if (f7 + f8 >= this.screenWidth) {
            this.gLayer2[0].x = -f8;
        }
        this.gLayer1[0].x += this.gBgSpeed * this.gDT * 0.39999998f;
        float f9 = this.gLayer1[0].x;
        float f10 = this.gXOffset;
        if (f9 + f10 >= this.screenWidth) {
            this.gLayer1[0].x = -f10;
        }
    }

    private void updatePterosaur() {
        if (this.gPterosaur.alive != 0) {
            if (this.gCurTime - this.gPterosaur.time > 2400.0f) {
                this.gPterosaur.time = this.gCurTime;
                if (this.gPterosaur.duration != 0) {
                    if (this.gPterosaur.scale < 0.85f) {
                        this.gPterosaur.scale = 0.85f;
                    } else if (this.gPterosaur.scale == 0.85f) {
                        this.gPterosaur.scale = 0.91f;
                    } else {
                        this.gPterosaur.scale = 0.85f;
                        this.gPterosaur.duration = 0;
                    }
                } else if (this.gPterosaur.scale > 0.85f) {
                    this.gPterosaur.scale = 0.85f;
                } else if (this.gPterosaur.scale == 0.85f) {
                    this.gPterosaur.scale = 0.79f;
                } else {
                    this.gPterosaur.scale = 0.85f;
                    this.gPterosaur.duration = 1;
                }
                Pterosaur pterosaur = this.gPterosaur;
                pterosaur.w = this.gPterosaurW * pterosaur.scale;
                Pterosaur pterosaur2 = this.gPterosaur;
                pterosaur2.h = this.gPterosaurH * pterosaur2.scale;
            }
            this.gPterosaur.x += this.gPterosaurSpeed * this.gDT * this.gPterosaur.scale;
        }
    }

    private void updateDinosaur(int ud) {
        Dinosaur d = this.gDinosaur[ud];
        if (d.alive != 0) {
            if (this.gCurTime - d.time > 1000.0f) {
                d.time = this.gCurTime;
                d.stepY = 0.0f;
            } else {
                d.stepY += this.gDinosaurSpeedY * (1.7f - d.distance) * this.gDT;
            }
            d.x -= (this.gDinosaurSpeedX * (1.7f - d.distance)) * this.gDT;
        }
    }

    private void updateFireballs() {
        if (this.gFireballsShow != 0) {
            int count = 0;
            for (int i = 0; i < 6; i++) {
                Fireball f = this.fbs[i];
                if (f.steps > 0) {
                    if (this.gCurTime > f.startTime) {
                        f.x += (this.gBgSpeed * this.gDT * 0.04000002f) + (f.dir * f.speed * FIREBALL_DISTANCE * this.gDT);
                        f.y -= (f.speed * FIREBALL_DISTANCE) * this.gDT;
                        f.steps--;
                        f.angle = 120.0f;
                    } else {
                        f.x += this.gBgSpeed * this.gDT * 0.04000002f;
                    }
                    if (f.steps > 0) {
                        count++;
                    }
                }
            }
            if (count == 0) {
                this.gFireballsShow = 0;
            }
        }
    }

    private void draw() {
        drawDayAndNightLayer();
        drawLayers();
    }

    private void drawDayAndNightLayer() {
        if (this.gDayNight > 0) {
            drawLayer(this.mTexBgDay1, this.gDay[0]);
            drawLayer(this.mTexBgDay, this.gDay[1]);
            if (this.gAnimation == 0) {
                drawLayer(this.mTexBgNight1, this.gNight[0]);
                drawLayer(this.mTexBgNight, this.gNight[1]);
                return;
            }
            return;
        }
        if (this.gAnimation != 0) {
            drawLayer(this.mTexBgDay1, this.gDay[0]);
            drawLayer(this.mTexBgDay, this.gDay[1]);
        }
        drawLayer(this.mTexBgNight1, this.gNight[0]);
        drawLayer(this.mTexBgNight, this.gNight[1]);
    }

    private void drawLayers() {
        if (this.gFireballsShow != 0) {
            for (int i = 0; i < 6; i++) {
                Fireball f = this.fbs[i];
                if (this.gCurTime > f.startTime && f.steps > 0) {
                    float offX = f.x + this.gXOffset;
                    drawRect(this.mTexFireball, offX, f.y, offX + f.w, f.y + f.h);
                }
            }
        }
        float offX2 = this.gVcnLayer[0].x;
        float f2 = this.gXOffset;
        while (true) {
            offX2 += f2;
            if (offX2 >= 0.0f) {
                break;
            } else {
                f2 = this.gVcnLayer[0].w;
            }
        }
        drawRect(this.mTexLayer5, offX2, this.gVcnLayer[0].y, offX2 + this.gVcnLayer[0].w, this.gVcnLayer[0].y + this.gVcnLayer[0].h);
        drawRect(this.mTexLayer5, offX2 - this.gVcnLayer[0].w, this.gVcnLayer[0].y, offX2, this.gVcnLayer[0].y + this.gVcnLayer[0].h);
        drawLayer(this.mTexLayer51, this.gVcnLayer[1]);
        drawPterosaur();
        float offX3 = this.gLayer4[0].x + this.gXOffset;
        while (offX3 < 0.0f) {
            offX3 += this.gLayer4[0].w;
        }
        drawRect(this.mTexLayer4, offX3, this.gLayer4[0].y, offX3 + this.gLayer4[0].w, this.gLayer4[0].y + this.gLayer4[0].h);
        drawRect(this.mTexLayer4, offX3 - this.gLayer4[0].w, this.gLayer4[0].y, offX3, this.gLayer4[0].y + this.gLayer4[0].h);
        drawLayer(this.mTexLayer41, this.gLayer4[1]);
        drawDinosaur(0);
        float offX4 = this.gLayer3[0].x + this.gXOffset;
        while (offX4 < 0.0f) {
            offX4 += this.gLayer3[0].w;
        }
        drawRect(this.mTexLayer3, offX4, this.gLayer3[0].y, offX4 + this.gLayer3[0].w, this.gLayer3[0].y + this.gLayer3[0].h);
        drawRect(this.mTexLayer3, offX4 - this.gLayer3[0].w, this.gLayer3[0].y, offX4, this.gLayer3[0].y + this.gLayer3[0].h);
        drawLayer(this.mTexLayer31, this.gLayer3[1]);
        drawDinosaur(1);
        float offX5 = this.gLayer2[0].x + this.gXOffset;
        while (offX5 < 0.0f) {
            offX5 += this.gLayer2[0].w;
        }
        drawRect(this.mTexLayer2, offX5, this.gLayer2[0].y, offX5 + this.gLayer2[0].w, this.gLayer2[0].y + this.gLayer2[0].h);
        drawRect(this.mTexLayer2, offX5 - this.gLayer2[0].w, this.gLayer2[0].y, offX5, this.gLayer2[0].y + this.gLayer2[0].h);
        drawLayer(this.mTexLayer21, this.gLayer2[1]);
        float offX6 = this.gLayer1[0].x + this.gXOffset;
        while (offX6 < 0.0f) {
            offX6 += this.gLayer1[0].w;
        }
        drawRect(this.mTexLayer1, offX6, this.gLayer1[0].y, offX6 + this.gLayer1[0].w, this.gLayer1[0].y + this.gLayer1[0].h);
        drawRect(this.mTexLayer1, offX6 - this.gLayer1[0].w, this.gLayer1[0].y, offX6, this.gLayer1[0].y + this.gLayer1[0].h);
        drawLayer(this.mTexLayer11, this.gLayer1[1]);
    }

    private void drawPterosaur() {
        if (this.gPterosaur.alive != 0) {
            float offX = this.gPterosaur.x + this.gXOffset;
            if (this.gPterosaur.w + offX > 0.0f && offX < this.screenWidth) {
                drawRect(this.mTexPterosaur, offX, this.gPterosaur.y, offX + this.gPterosaur.w, this.gPterosaur.y + this.gPterosaur.h);
            } else if (this.gPterosaur.x + this.gXOffset > this.screenWidth) {
                this.gPterosaur.alive = 0;
            }
        }
    }

    private void drawDinosaur(int ud) {
        Dinosaur d = this.gDinosaur[ud];
        if (d.alive != 0) {
            float offX = d.x + this.gXOffset;
            if (d.w + offX > 0.0f && offX < this.screenWidth) {
                drawRect(this.mTexDinosaur, offX, d.y - d.stepY, offX + d.w, (d.y + d.h) - d.stepY);
            } else if (d.x + d.w + this.gXOffset < 0.0f) {
                d.alive = 0;
            }
        }
    }

    private void onTouchCommand() {
        float x = this.mTouchX;
        float y = this.mTouchY;
        if (x > this.gSunLeft && x < this.gSunRight && y > this.gSunTop && y < this.gSunBottom) {
            if (this.gDayNight > 0 && this.gAnimation == 1) {
                this.gDayNight = 0;
                return;
            }
            return;
        }
        if (x > this.gMoonLeft && x < this.gMoonRight && y > this.gMoonTop && y < this.gMoonBottom) {
            if (this.gDayNight == 0 && this.gAnimation == 0) {
                this.gDayNight = 1;
                return;
            }
            return;
        }
        float xPos = this.gVcnLayer[0].x;
        float f = this.gXOffset;
        while (true) {
            xPos += f;
            if (xPos >= 0.0f) {
                break;
            } else {
                f = this.screenWidth;
            }
        }
        int i = this.gVcnMouseW;
        float vcn1MouseLeft = (this.gVcnMouseOffx + xPos) - (i / 2.0f);
        float vcn1MouseRight = i + vcn1MouseLeft;
        float vcn2MouseLeft = vcn1MouseLeft - this.screenWidth;
        float vcn2MouseRight = i + vcn2MouseLeft;
        if (x > vcn1MouseLeft && x < vcn1MouseRight && y > this.gVcnLayer[0].y && y < this.gVcnLayer[0].y + this.gVcnLayer[0].h) {
            createFireballs(((this.gVcnMouseW / 2.0f) + vcn1MouseLeft) - this.gXOffset);
        } else if (x > vcn2MouseLeft && x < vcn2MouseRight && y > this.gVcnLayer[0].y && y < this.gVcnLayer[0].y + this.gVcnLayer[0].h) {
            createFireballs(((this.gVcnMouseW / 2.0f) + vcn2MouseLeft) - this.gXOffset);
        }
    }

    private void createFireballs(float xpos) {
        for (int i = 0; i < 6; i++) {
            Fireball f = this.fbs[i];
            if (f.steps <= 0) {
                float random = randf(0.3f);
                float scale = random + LAYER1_DISTANCE;
                f.w = this.gFireballW * scale;
                f.h = this.gFireballH * scale;
                f.x = xpos - (f.w / 2.0f);
                f.y = this.gVcnLayer[0].y + 8.0f;
                int i2 = this.gFireballBaseSpeed;
                f.speed = i2 + (i2 * random);
                f.dir = 0.3f - randf(LAYER1_DISTANCE);
                f.steps = (int) ((40.0f * random) + 30.0f);
                f.startTime = uptimeMillis() + (randf(GEN_RANDOM) * 10000.0f);
            }
        }
        this.gFireballsShow = 1;
    }

    private float randf(float range) {
        return this.mRandom.nextFloat() * range;
    }

    private float uptimeMillis() {
        return SystemClock.uptimeMillis();
    }

    private void drawLayer(int tex, Layer layer) {
        drawRect(tex, layer.x, layer.y, layer.x + layer.w, layer.y + layer.h);
    }

    private void initGL(Resources res) {
        this.mGLInitialized = true;
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        int createProgram = createProgram("uniform mat4 uMVPMatrix;\nattribute vec2 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * vec4(aPosition, 0.0, 1.0);\n  vTexCoord = aTexCoord;\n}\n", "precision mediump float;\nuniform sampler2D uSampler;\nuniform float uAlpha;\nvarying vec2 vTexCoord;\nvoid main() {\n  vec4 c = texture2D(uSampler, vTexCoord);\n  gl_FragColor = vec4(c.rgb, c.a * uAlpha);\n}\n");
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mTexBgDay = loadTexture(res, R.drawable.ww_bgday);
        this.mTexBgDay1 = loadTexture(res, R.drawable.ww_bgday1);
        this.mTexBgNight = loadTexture(res, R.drawable.ww_bgnight);
        this.mTexBgNight1 = loadTexture(res, R.drawable.ww_bgnight1);
        this.mTexLayer5 = loadTexture(res, R.drawable.ww_layer5);
        this.mTexLayer51 = loadTexture(res, R.drawable.ww_layer51);
        this.mTexLayer4 = loadTexture(res, R.drawable.ww_layer4);
        this.mTexLayer41 = loadTexture(res, R.drawable.ww_layer41);
        this.mTexLayer3 = loadTexture(res, R.drawable.ww_layer3);
        this.mTexLayer31 = loadTexture(res, R.drawable.ww_layer31);
        this.mTexLayer2 = loadTexture(res, R.drawable.ww_layer2);
        this.mTexLayer21 = loadTexture(res, R.drawable.ww_layer21);
        this.mTexLayer1 = loadTexture(res, R.drawable.ww_layer1);
        this.mTexLayer11 = loadTexture(res, R.drawable.ww_layer11);
        this.mTexPterosaur = loadTexture(res, R.drawable.ww_pterosaur);
        this.mTexDinosaur = loadTexture(res, R.drawable.ww_dinosaur);
        this.mTexFireball = loadTexture(res, R.drawable.ww_fireball);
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
        GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexHandle);
    }

    private int loadTexture(Resources res, int resId) {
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
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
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
