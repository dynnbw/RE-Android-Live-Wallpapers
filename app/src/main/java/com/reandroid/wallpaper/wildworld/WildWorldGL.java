package com.reandroid.wallpaper.wildworld;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.os.SystemClock;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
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

    public WildWorldGL(int i, int i2) {
        super(i, i2);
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

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        initState();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        GLES20.glDeleteTextures(17, new int[]{this.mTexBgDay, this.mTexBgDay1, this.mTexBgNight, this.mTexBgNight1, this.mTexLayer5, this.mTexLayer51, this.mTexLayer4, this.mTexLayer41, this.mTexLayer3, this.mTexLayer31, this.mTexLayer2, this.mTexLayer21, this.mTexLayer1, this.mTexLayer11, this.mTexPterosaur, this.mTexDinosaur, this.mTexFireball}, 0);
        this.mTexBgDay = 0;
        this.mTexBgDay1 = 0;
        this.mTexBgNight = 0;
        this.mTexBgNight1 = 0;
        this.mTexLayer5 = 0;
        this.mTexLayer51 = 0;
        this.mTexLayer4 = 0;
        this.mTexLayer41 = 0;
        this.mTexLayer3 = 0;
        this.mTexLayer31 = 0;
        this.mTexLayer2 = 0;
        this.mTexLayer21 = 0;
        this.mTexLayer1 = 0;
        this.mTexLayer11 = 0;
        this.mTexPterosaur = 0;
        this.mTexDinosaur = 0;
        this.mTexFireball = 0;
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
        initState();
        if (this.mGLInitialized) {
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        this.mXOffsetPixels = i;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void onCommand(String str, int i, int i2, int i3) {
        if ("android.wallpaper.tap".equals(str)) {
            this.mTouchX = i;
            this.mTouchY = i2;
            this.mTouchPending = true;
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
            this.gXOffset = this.mXOffsetPixels - (this.screenWidth / 2.0f);
            float uptimeMillis = SystemClock.uptimeMillis();
            this.gCurTime = uptimeMillis;
            if (this.gOldTime == 0.0f) {
                this.gOldTime = uptimeMillis;
            }
            float f = (uptimeMillis - this.gOldTime) / 1000.0f;
            this.gDT = f;
            if (f > 0.2f) {
                this.gDT = 0.2f;
            }
            this.gOldTime = uptimeMillis;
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
        if (i > 240 || this.screenHeight > 400) {
            return (i > 320 || this.screenHeight > 480) ? 4 : 3;
        }
        return 2;
    }

    /* JADX WARN: Removed duplicated region for block: B:10:0x0053  */
    /* JADX WARN: Removed duplicated region for block: B:13:0x01fd  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void setDensity(int r23) {
        /*
            Method dump skipped, instructions count: 1840
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.wildworld.WildWorldGL.setDensity(int):void");
    }

    private void initLayer(Layer[] layerArr, float f, float f2, float f3, float f4, float f5, float f6) {
        layerArr[0].x = this.mScaleX * f;
        layerArr[0].y = f2 * this.mScaleY;
        layerArr[0].w = f3;
        layerArr[0].h = f4 * this.mScaleY;
        layerArr[1].x = f * this.mScaleX;
        layerArr[1].y = f5 * this.mScaleY;
        layerArr[1].w = f3;
        layerArr[1].h = f6 * this.mScaleY;
    }

    private void update() {
        float f = this.gDayAndNightSpeed * (this.gDT / 0.025f);
        if (this.gDayNight > 0) {
            if (this.gAnimation == 0) {
                this.gNight[0].y -= f;
                this.gNight[1].y -= f;
                if (this.gNight[1].y + this.gNight[1].h <= 0.0f) {
                    this.gAnimation = 1;
                }
            }
        } else if (this.gAnimation == 1) {
            this.gNight[0].y += f;
            this.gNight[1].y += f;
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
        float f2 = this.gCurTime;
        if (f2 - this.gGenTime > 4000.0f) {
            this.gGenTime = f2;
            float randf = randf(GEN_RANDOM);
            if (this.gPterosaur.alive == 0 && randf > 0.04f && randf < 0.14f) {
                this.gPterosaur.time = uptimeMillis();
                this.gPterosaur.alive = 1;
                this.gPterosaur.x = -this.screenWidth;
                this.gPterosaur.y = (this.screenHeight * randf(0.2f)) + 32.0f;
            }
            if (randf < 0.1f) {
                if (this.gDinosaur[0].alive == 0) {
                    this.gDinosaur[0].time = uptimeMillis();
                    this.gDinosaur[0].alive = 1;
                    this.gDinosaur[0].x = this.screenWidth * 3;
                    this.gDinosaur[0].stepY = 0.0f;
                    return;
                }
                return;
            }
            if (randf >= 0.18f || this.gDinosaur[1].alive != 0) {
                return;
            }
            this.gDinosaur[0].time = uptimeMillis();
            this.gDinosaur[1].alive = 1;
            this.gDinosaur[1].x = this.screenWidth * 3;
            this.gDinosaur[1].stepY = 0.0f;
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

    private void updateDinosaur(int i) {
        Dinosaur dinosaur = this.gDinosaur[i];
        if (dinosaur.alive != 0) {
            if (this.gCurTime - dinosaur.time > 1000.0f) {
                dinosaur.time = this.gCurTime;
                dinosaur.stepY = 0.0f;
            } else {
                dinosaur.stepY += this.gDinosaurSpeedY * (1.7f - dinosaur.distance) * this.gDT;
            }
            dinosaur.x -= (this.gDinosaurSpeedX * (1.7f - dinosaur.distance)) * this.gDT;
        }
    }

    private void updateFireballs() {
        if (this.gFireballsShow != 0) {
            int i = 0;
            for (int i2 = 0; i2 < 6; i2++) {
                Fireball fireball = this.fbs[i2];
                if (fireball.steps > 0) {
                    if (this.gCurTime > fireball.startTime) {
                        fireball.x += (this.gBgSpeed * this.gDT * 0.04000002f) + (fireball.dir * fireball.speed * FIREBALL_DISTANCE * this.gDT);
                        fireball.y -= (fireball.speed * FIREBALL_DISTANCE) * this.gDT;
                        fireball.steps--;
                        fireball.angle = 120.0f;
                    } else {
                        fireball.x += this.gBgSpeed * this.gDT * 0.04000002f;
                    }
                    if (fireball.steps > 0) {
                        i++;
                    }
                }
            }
            if (i == 0) {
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
                Fireball fireball = this.fbs[i];
                if (this.gCurTime > fireball.startTime && fireball.steps > 0) {
                    float f = fireball.x + this.gXOffset;
                    drawRect(this.mTexFireball, f, fireball.y, f + fireball.w, fireball.y + fireball.h);
                }
            }
        }
        float f2 = this.gVcnLayer[0].x;
        float f3 = this.gXOffset;
        while (true) {
            f2 += f3;
            if (f2 >= 0.0f) {
                break;
            } else {
                f3 = this.gVcnLayer[0].w;
            }
        }
        drawRect(this.mTexLayer5, f2, this.gVcnLayer[0].y, f2 + this.gVcnLayer[0].w, this.gVcnLayer[0].y + this.gVcnLayer[0].h);
        drawRect(this.mTexLayer5, f2 - this.gVcnLayer[0].w, this.gVcnLayer[0].y, f2, this.gVcnLayer[0].y + this.gVcnLayer[0].h);
        drawLayer(this.mTexLayer51, this.gVcnLayer[1]);
        drawPterosaur();
        float f4 = this.gLayer4[0].x;
        float f5 = this.gXOffset;
        while (true) {
            f4 += f5;
            if (f4 >= 0.0f) {
                break;
            } else {
                f5 = this.gLayer4[0].w;
            }
        }
        drawRect(this.mTexLayer4, f4, this.gLayer4[0].y, f4 + this.gLayer4[0].w, this.gLayer4[0].y + this.gLayer4[0].h);
        drawRect(this.mTexLayer4, f4 - this.gLayer4[0].w, this.gLayer4[0].y, f4, this.gLayer4[0].y + this.gLayer4[0].h);
        drawLayer(this.mTexLayer41, this.gLayer4[1]);
        drawDinosaur(0);
        float f6 = this.gLayer3[0].x;
        float f7 = this.gXOffset;
        while (true) {
            f6 += f7;
            if (f6 >= 0.0f) {
                break;
            } else {
                f7 = this.gLayer3[0].w;
            }
        }
        drawRect(this.mTexLayer3, f6, this.gLayer3[0].y, f6 + this.gLayer3[0].w, this.gLayer3[0].y + this.gLayer3[0].h);
        drawRect(this.mTexLayer3, f6 - this.gLayer3[0].w, this.gLayer3[0].y, f6, this.gLayer3[0].y + this.gLayer3[0].h);
        drawLayer(this.mTexLayer31, this.gLayer3[1]);
        drawDinosaur(1);
        float f8 = this.gLayer2[0].x;
        float f9 = this.gXOffset;
        while (true) {
            f8 += f9;
            if (f8 >= 0.0f) {
                break;
            } else {
                f9 = this.gLayer2[0].w;
            }
        }
        drawRect(this.mTexLayer2, f8, this.gLayer2[0].y, f8 + this.gLayer2[0].w, this.gLayer2[0].y + this.gLayer2[0].h);
        drawRect(this.mTexLayer2, f8 - this.gLayer2[0].w, this.gLayer2[0].y, f8, this.gLayer2[0].y + this.gLayer2[0].h);
        drawLayer(this.mTexLayer21, this.gLayer2[1]);
        float f10 = this.gLayer1[0].x;
        float f11 = this.gXOffset;
        while (true) {
            f10 += f11;
            if (f10 < 0.0f) {
                f11 = this.gLayer1[0].w;
            } else {
                drawRect(this.mTexLayer1, f10, this.gLayer1[0].y, f10 + this.gLayer1[0].w, this.gLayer1[0].y + this.gLayer1[0].h);
                drawRect(this.mTexLayer1, f10 - this.gLayer1[0].w, this.gLayer1[0].y, f10, this.gLayer1[0].y + this.gLayer1[0].h);
                drawLayer(this.mTexLayer11, this.gLayer1[1]);
                return;
            }
        }
    }

    private void drawPterosaur() {
        if (this.gPterosaur.alive != 0) {
            float f = this.gPterosaur.x + this.gXOffset;
            if (this.gPterosaur.w + f > 0.0f && f < this.screenWidth) {
                drawRect(this.mTexPterosaur, f, this.gPterosaur.y, f + this.gPterosaur.w, this.gPterosaur.y + this.gPterosaur.h);
            } else if (this.gPterosaur.x + this.gXOffset > this.screenWidth) {
                this.gPterosaur.alive = 0;
            }
        }
    }

    private void drawDinosaur(int i) {
        Dinosaur dinosaur = this.gDinosaur[i];
        if (dinosaur.alive != 0) {
            float f = dinosaur.x + this.gXOffset;
            if (dinosaur.w + f > 0.0f && f < this.screenWidth) {
                drawRect(this.mTexDinosaur, f, dinosaur.y - dinosaur.stepY, f + dinosaur.w, (dinosaur.y + dinosaur.h) - dinosaur.stepY);
            } else if (dinosaur.x + dinosaur.w + this.gXOffset < 0.0f) {
                dinosaur.alive = 0;
            }
        }
    }

    private void onTouchCommand() {
        float f = this.mTouchX;
        float f2 = this.mTouchY;
        if (f > this.gSunLeft && f < this.gSunRight && f2 > this.gSunTop && f2 < this.gSunBottom) {
            if (this.gDayNight <= 0 || this.gAnimation != 1) {
                return;
            }
            this.gDayNight = 0;
            return;
        }
        if (f > this.gMoonLeft && f < this.gMoonRight && f2 > this.gMoonTop && f2 < this.gMoonBottom) {
            if (this.gDayNight == 0 && this.gAnimation == 0) {
                this.gDayNight = 1;
                return;
            }
            return;
        }
        float f3 = this.gVcnLayer[0].x;
        float f4 = this.gXOffset;
        while (true) {
            f3 += f4;
            if (f3 >= 0.0f) {
                break;
            } else {
                f4 = this.screenWidth;
            }
        }
        int i = this.gVcnMouseW;
        float f5 = (f3 + this.gVcnMouseOffx) - (i / 2.0f);
        float f6 = i + f5;
        float f7 = f5 - this.screenWidth;
        float f8 = i + f7;
        if (f > f5 && f < f6 && f2 > this.gVcnLayer[0].y && f2 < this.gVcnLayer[0].y + this.gVcnLayer[0].h) {
            createFireballs((f5 + (this.gVcnMouseW / 2.0f)) - this.gXOffset);
        } else {
            if (f <= f7 || f >= f8 || f2 <= this.gVcnLayer[0].y || f2 >= this.gVcnLayer[0].y + this.gVcnLayer[0].h) {
                return;
            }
            createFireballs((f7 + (this.gVcnMouseW / 2.0f)) - this.gXOffset);
        }
    }

    private void createFireballs(float f) {
        for (int i = 0; i < 6; i++) {
            Fireball fireball = this.fbs[i];
            if (fireball.steps <= 0) {
                float randf = randf(0.3f);
                float f2 = randf + LAYER1_DISTANCE;
                fireball.w = this.gFireballW * f2;
                fireball.h = this.gFireballH * f2;
                fireball.x = f - (fireball.w / 2.0f);
                fireball.y = this.gVcnLayer[0].y + 8.0f;
                int i2 = this.gFireballBaseSpeed;
                fireball.speed = i2 + (i2 * randf);
                fireball.dir = 0.3f - randf(LAYER1_DISTANCE);
                fireball.steps = (int) ((randf * 40.0f) + 30.0f);
                fireball.startTime = uptimeMillis() + (randf(GEN_RANDOM) * 10000.0f);
            }
        }
        this.gFireballsShow = 1;
    }

    private float randf(float f) {
        return this.mRandom.nextFloat() * f;
    }

    private float uptimeMillis() {
        return SystemClock.uptimeMillis();
    }

    private void drawLayer(int i, Layer layer) {
        drawRect(i, layer.x, layer.y, layer.x + layer.w, layer.y + layer.h);
    }

    private void initGL(Resources resources) {
        this.mGLInitialized = true;
        GLES20.glDisable(2929);
        GLES20.glEnable(3042);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        int createProgram = createProgram(RawResourceLoader.readRawText(resources, R.raw.wildworld_vs), RawResourceLoader.readRawText(resources, R.raw.wildworld_fs));
        this.mProgram = createProgram;
        this.mPositionHandle = GLES20.glGetAttribLocation(createProgram, "aPosition");
        this.mTexHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mQuadBuffer = ByteBuffer.allocateDirect(64).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mTexBgDay = loadTexture(resources, R.drawable.ww_bgday);
        this.mTexBgDay1 = loadTexture(resources, R.drawable.ww_bgday1);
        this.mTexBgNight = loadTexture(resources, R.drawable.ww_bgnight);
        this.mTexBgNight1 = loadTexture(resources, R.drawable.ww_bgnight1);
        this.mTexLayer5 = loadTexture(resources, R.drawable.ww_layer5);
        this.mTexLayer51 = loadTexture(resources, R.drawable.ww_layer51);
        this.mTexLayer4 = loadTexture(resources, R.drawable.ww_layer4);
        this.mTexLayer41 = loadTexture(resources, R.drawable.ww_layer41);
        this.mTexLayer3 = loadTexture(resources, R.drawable.ww_layer3);
        this.mTexLayer31 = loadTexture(resources, R.drawable.ww_layer31);
        this.mTexLayer2 = loadTexture(resources, R.drawable.ww_layer2);
        this.mTexLayer21 = loadTexture(resources, R.drawable.ww_layer21);
        this.mTexLayer1 = loadTexture(resources, R.drawable.ww_layer1);
        this.mTexLayer11 = loadTexture(resources, R.drawable.ww_layer11);
        this.mTexPterosaur = loadTexture(resources, R.drawable.ww_pterosaur);
        this.mTexDinosaur = loadTexture(resources, R.drawable.ww_dinosaur);
        this.mTexFireball = loadTexture(resources, R.drawable.ww_fireball);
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
        GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexHandle);
    }

    private int loadTexture(Resources resources, int i) {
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
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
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
