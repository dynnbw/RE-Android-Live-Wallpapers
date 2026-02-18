package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.graphics.Bitmap;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.os.SystemClock;
import android.view.Display;
import android.view.WindowManager;
import java.util.ArrayList;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class DeepSeaContainer extends GLBaseView {
    private final int BATTERY_STATE_HIGHT;
    private final int BATTERY_STATE_LOW;
    private final int BATTERY_STATE_WARRING;
    private float mAlphaOfSunshine;
    private float mAlphaOfSunshine1;
    private float mAlphaOfSunshine2;
    private int mAppearingIndex;
    private String mBackgroundImagePath;
    private int mBatteryState;
    private int mBatteryTime;
    private Blur mBlur;
    private float mBlurAlpha;
    private float[] mBlurColor;
    private BlurEffect mBlurEffect;
    private BlurEffect2 mBlurEffect2;
    private float mBrightness;
    private Bitmap mCheckBitmap;
    private final float mCycleOfChaingDestination;
    private final float mCycleOfStartingRandomZMotion;
    private float mDefaultScale;
    private float mDestinationAlphaOfSunshine;
    private float mDestinationAlphaOfSunshine1;
    private float mDestinationAlphaOfSunshine2;
    private float mForce;
    private int mHeight;
    private final float mIntervalAlphaOfSunshine;
    private final float mIntervalAlphaOfSunshine1;
    IntervalManager mIntervalManager;
    private boolean mIsAfterShaking;
    private boolean mIsAllFinishedAppearing;
    private boolean mIsAllFinishedRemoving;
    private boolean mIsAppearingRemoved;
    private boolean mIsBackgroundChanged;
    private boolean mIsBluring;
    private boolean mIsRemoving;
    private boolean mIsSendedReceiver;
    private boolean mIsShaking;
    private Jellyfish mJellyfish;
    private Jellyfish2 mJellyfish2;
    private JellyfishVO mJellyfishVO;
    private float mLight;
    private float[] mMVPMatrix;
    private final float mMaxRotation;
    private final float mMaxSpeed;
    private final float mMinRotation;
    private final float mMinSpeed;
    private float[] mModelMatrix;
    private int mNumberOfParticles;
    private int mNumberOfParticles2;
    private int mNumberOfRemoving;
    private float[] mProjectionMatrix;
    private float mScale;
    private Sea mSea;
    private Sea2 mSea2;
    private SeaWaterDrops mSeaWaterDrops;
    private SeaWaterDrops2 mSeaWaterDrops2;
    private SeaWaterDrops3 mSeaWaterDrops3;
    private float mStartShakingTime;
    private Sunshine mSunshine;
    private Sunshine2 mSunshine2;
    private Sunshine3 mSunshine3;
    private int mTempBackImageCount;
    private float mTime;
    private int mUnitNumberVal;
    private int mUnitScaleVal;
    private float[] mViewMatrix;
    private JellyfishWaterDrops mWaterDropsInJellyfish;
    private JellyfishWaterDrops2 mWaterDropsInJellyfish2;
    private int mWidth;

    public DeepSeaContainer() {
        this.BATTERY_STATE_HIGHT = 0;
        this.BATTERY_STATE_LOW = 1;
        this.BATTERY_STATE_WARRING = 2;
        this.mBatteryState = 0;
        this.mModelMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mProjectionMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mTime = 0.0f;
        this.mMinSpeed = 0.004f;
        this.mMaxSpeed = 0.007f;
        this.mCycleOfChaingDestination = 800.0f;
        this.mCycleOfStartingRandomZMotion = 150.0f;
        this.mMaxRotation = 360.0f;
        this.mMinRotation = -360.0f;
        this.mAlphaOfSunshine = 1.0f;
        this.mAlphaOfSunshine1 = 1.0f;
        this.mAlphaOfSunshine2 = 0.0f;
        this.mIntervalAlphaOfSunshine = 0.2f;
        this.mIntervalAlphaOfSunshine1 = 0.0f;
        this.mDestinationAlphaOfSunshine = 0.2f;
        this.mDestinationAlphaOfSunshine1 = 0.0f;
        this.mDestinationAlphaOfSunshine2 = 1.0f;
        this.mBlurAlpha = 0.0f;
        this.mIsBluring = true;
        this.mLight = 0.0f;
        this.mBrightness = 0.0f;
        this.mScale = 1.0f;
        this.mDefaultScale = 1.0f;
        this.mUnitScaleVal = 0;
        this.mNumberOfParticles = 120;
        this.mNumberOfParticles2 = 50;
        this.mBlurColor = new float[]{0.0f, 0.0f, 0.0f};
        this.mIsBackgroundChanged = false;
        this.mIsShaking = false;
        this.mIsAfterShaking = false;
        this.mForce = 0.0f;
        this.mStartShakingTime = 0.0f;
        this.mIsAllFinishedAppearing = false;
        this.mAppearingIndex = 0;
        this.mIsAllFinishedRemoving = false;
        this.mNumberOfRemoving = 0;
        this.mIsRemoving = false;
        this.mIsAppearingRemoved = false;
        this.mUnitNumberVal = 0;
        this.mIsSendedReceiver = false;
        this.mBatteryTime = 0;
        this.mCheckBitmap = null;
        this.mTempBackImageCount = 0;
    }

    public DeepSeaContainer(Context context) {
        super(context);
        this.BATTERY_STATE_HIGHT = 0;
        this.BATTERY_STATE_LOW = 1;
        this.BATTERY_STATE_WARRING = 2;
        this.mBatteryState = 0;
        this.mModelMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mProjectionMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mTime = 0.0f;
        this.mMinSpeed = 0.004f;
        this.mMaxSpeed = 0.007f;
        this.mCycleOfChaingDestination = 800.0f;
        this.mCycleOfStartingRandomZMotion = 150.0f;
        this.mMaxRotation = 360.0f;
        this.mMinRotation = -360.0f;
        this.mAlphaOfSunshine = 1.0f;
        this.mAlphaOfSunshine1 = 1.0f;
        this.mAlphaOfSunshine2 = 0.0f;
        this.mIntervalAlphaOfSunshine = 0.2f;
        this.mIntervalAlphaOfSunshine1 = 0.0f;
        this.mDestinationAlphaOfSunshine = 0.2f;
        this.mDestinationAlphaOfSunshine1 = 0.0f;
        this.mDestinationAlphaOfSunshine2 = 1.0f;
        this.mBlurAlpha = 0.0f;
        this.mIsBluring = true;
        this.mLight = 0.0f;
        this.mBrightness = 0.0f;
        this.mScale = 1.0f;
        this.mDefaultScale = 1.0f;
        this.mUnitScaleVal = 0;
        this.mNumberOfParticles = 120;
        this.mNumberOfParticles2 = 50;
        this.mBlurColor = new float[]{0.0f, 0.0f, 0.0f};
        this.mIsBackgroundChanged = false;
        this.mIsShaking = false;
        this.mIsAfterShaking = false;
        this.mForce = 0.0f;
        this.mStartShakingTime = 0.0f;
        this.mIsAllFinishedAppearing = false;
        this.mAppearingIndex = 0;
        this.mIsAllFinishedRemoving = false;
        this.mNumberOfRemoving = 0;
        this.mIsRemoving = false;
        this.mIsAppearingRemoved = false;
        this.mUnitNumberVal = 0;
        this.mIsSendedReceiver = false;
        this.mBatteryTime = 0;
        this.mCheckBitmap = null;
        this.mTempBackImageCount = 0;
        this.mJellyfish = new Jellyfish(context);
        this.mJellyfish2 = new Jellyfish2(context);
        this.mBlur = new Blur(context);
        this.mSea = new Sea(context);
        this.mSea2 = new Sea2(context);
        this.mWaterDropsInJellyfish = new JellyfishWaterDrops(context);
        this.mWaterDropsInJellyfish2 = new JellyfishWaterDrops2(context);
        this.mIntervalManager = new IntervalManager();
        this.mJellyfishVO = new JellyfishVO();
        this.mSunshine = new Sunshine(context);
        this.mSunshine2 = new Sunshine2(context);
        this.mSunshine3 = new Sunshine3(context);
        this.mSeaWaterDrops = new SeaWaterDrops(context);
        this.mSeaWaterDrops2 = new SeaWaterDrops2(context);
        this.mSeaWaterDrops3 = new SeaWaterDrops3(context);
        this.mBlurEffect = new BlurEffect(context);
        this.mBlurEffect2 = new BlurEffect2(context);
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
        this.mJellyfish.remove();
        this.mJellyfish2.remove();
        this.mBlur.remove();
        this.mSea.remove();
        this.mSea2.remove();
        this.mWaterDropsInJellyfish.remove();
        this.mWaterDropsInJellyfish2.remove();
        this.mSunshine.remove();
        this.mSunshine2.remove();
        this.mSunshine3.remove();
        this.mSeaWaterDrops.remove();
        this.mSeaWaterDrops2.remove();
        this.mSeaWaterDrops3.remove();
        this.mBlurEffect.remove();
        this.mBlurEffect2.remove();
        this.mJellyfish = null;
        this.mJellyfish2 = null;
        this.mBlur = null;
        this.mSea = null;
        this.mSea2 = null;
        this.mWaterDropsInJellyfish = null;
        this.mWaterDropsInJellyfish2 = null;
        this.mSunshine = null;
        this.mSunshine2 = null;
        this.mSunshine3 = null;
        this.mSeaWaterDrops = null;
        this.mSeaWaterDrops2 = null;
        this.mSeaWaterDrops3 = null;
        this.mBlurEffect = null;
        this.mBlurEffect2 = null;
        super.remove();
        System.gc();
    }

    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        if (str == null) {
            this.mUnitScaleVal = readIntPreference(sharedPreferences, "unitscale", 0);
            int readIntPreference = readIntPreference(sharedPreferences, "unitnumber", 0);
            int readIntPreference2 = readIntPreference(sharedPreferences, "backgroundbrightness", 0);
            int readIntPreference3 = readIntPreference(sharedPreferences, "backgroundlighting", 0);
            int readIntPreference4 = readIntPreference(sharedPreferences, "particlecolor", 8);
            int parseInt = Integer.parseInt(sharedPreferences.getString(DeepSeaGL.KEY_BACKGROUND_IMAGE_TYPE, "0"));
            setScale();
            this.mUnitNumberVal = readIntPreference;
            setNumberOfUnit(readIntPreference);
            setBrightness(readIntPreference2);
            setLight(readIntPreference3);
            this.mNumberOfParticles = 35;
            this.mNumberOfParticles2 = 25;
            this.mWaterDropsInJellyfish.setNumberOfParticles(35);
            this.mWaterDropsInJellyfish2.setNumberOfParticles(this.mNumberOfParticles2);
            setColorByColorValue(readIntPreference4);
            setBackgroundImageType(parseInt);
            return;
        }
        if (str.equals("unitscale")) {
            this.mUnitScaleVal = readIntPreference(sharedPreferences, str, 0);
            setScale();
            return;
        }
        if (str.equals("unitnumber")) {
            int readIntPreference5 = readIntPreference(sharedPreferences, str, 0);
            this.mUnitNumberVal = readIntPreference5;
            setNumberOfUnit(readIntPreference5);
            return;
        }
        if (str.equals("backgroundbrightness")) {
            setBrightness(readIntPreference(sharedPreferences, str, 0));
            return;
        }
        if (str.equals("backgroundlighting")) {
            setLight(readIntPreference(sharedPreferences, str, 0));
            return;
        }
        if (str.equals("particlenumber")) {
            this.mNumberOfParticles = 35;
            this.mNumberOfParticles2 = 25;
            this.mWaterDropsInJellyfish.setNumberOfParticles(35);
            this.mWaterDropsInJellyfish2.setNumberOfParticles(this.mNumberOfParticles2);
            return;
        }
        if (str.equals("particlecolor")) {
            setColorByColorValue(readIntPreference(sharedPreferences, str, 8));
        } else if (str.equals(DeepSeaGL.KEY_BACKGROUND_IMAGE_TYPE)) {
            setBackgroundImageType(Integer.parseInt(sharedPreferences.getString(str, "0")));
        }
    }

    private static int readIntPreference(SharedPreferences sharedPreferences, String str, int i) {
        try {
            return sharedPreferences.getInt(str, i);
        } catch (ClassCastException unused) {
            String string = sharedPreferences.getString(str, null);
            if (string == null) {
                return i;
            }
            try {
                return Integer.parseInt(string);
            } catch (NumberFormatException unused2) {
                return i;
            }
        }
    }

    public void screenOn() {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.5f);
        GLES20.glClear(16640);
        setNumberOfUnit(this.mUnitNumberVal);
    }

    public void screenOff() {
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.5f);
        GLES20.glClear(16640);
    }

    private void setNumberOfUnit(int i) {
        int maxNumberOfJellyfish = this.mJellyfishVO.getMaxNumberOfJellyfish();
        this.mBlurAlpha = 0.0f;
        this.mIsBluring = true;
        this.mTime = 0.0f;
        this.mBatteryTime = 0;
        this.mIsSendedReceiver = false;
        this.mIntervalManager.initList();
        this.mIntervalManager.setNotOccupiedList();
        this.mJellyfishVO.setNumberOfJellyfish(maxNumberOfJellyfish + i);
        this.mJellyfishVO.initList();
        this.mWaterDropsInJellyfish.initTimeCounter();
        this.mWaterDropsInJellyfish2.initTimeCounter();
        initListVO();
        if (this.mIsAllFinishedRemoving) {
            setFinishRemoving();
        }
        checkBlur();
    }

    private void setScale() {
        this.mScale = (this.mUnitScaleVal * 0.1f) + this.mDefaultScale;
    }

    private void setBrightness(int i) {
        if (i < 0) {
            this.mBrightness = ((i * 0.2f) / 5.0f) - 0.1f;
        } else if (i == 0) {
            this.mBrightness = -0.1f;
        } else {
            this.mBrightness = ((i * 0.3f) / 5.0f) - 0.1f;
        }
    }

    private void setLight(int i) {
        if (i < 0) {
            this.mLight = ((i * 0.52f) / 5.0f) + 0.22f;
        } else if (i == 0) {
            this.mLight = 0.22f;
        } else {
            this.mLight = ((i * 0.65f) / 5.0f) + 0.22f;
        }
    }

    private void setBackgroundImageType(int i) {
        if (i == 0) {
            this.mSea2.removeBackgroundImage();
            DeepSeaSettings.deleteBitmap(this.mBackgroundImagePath);
            this.mIsBackgroundChanged = true;
            this.mTempBackImageCount = 0;
            return;
        }
        if (i == 1) {
            this.mIsBackgroundChanged = true;
            this.mTempBackImageCount = 0;
        }
    }

    private void changeBackground() {
        Bitmap bitmap = this.mCheckBitmap;
        if (bitmap == null) {
            this.mSea2.setBackgroundImage(DeepSeaSettings.loadBitmap(this.mBackgroundImagePath));
        } else {
            this.mSea2.setBackgroundImage(bitmap);
        }
        this.mSea2.changeTextureToBackground();
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initByteBuffer() {
        this.mJellyfish.initByteBuffer();
        this.mJellyfish2.initByteBuffer();
        this.mBlur.initByteBuffer();
        this.mWaterDropsInJellyfish.initByteBuffer();
        this.mWaterDropsInJellyfish2.initByteBuffer();
        this.mBlurEffect.initByteBuffer();
        this.mBlurEffect2.initByteBuffer();
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void initShader() {
        if (isInitShader()) {
            return;
        }
        this.mJellyfish.initShader();
        this.mJellyfish2.initShader();
        this.mBlur.initShader();
        this.mWaterDropsInJellyfish.initShader();
        this.mWaterDropsInJellyfish2.initShader();
        this.mBlurEffect.initShader();
        this.mBlurEffect2.initShader();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 0.5f);
        super.initShader();
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void draw() {
        int i = this.mTempBackImageCount;
        if (i == 0 && this.mIsBackgroundChanged) {
            this.mTempBackImageCount = i + 1;
            return;
        }
        GLES20.glClear(16640);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 1);
        if (this.mIsBackgroundChanged) {
            changeBackground();
            this.mIsBackgroundChanged = false;
            this.mTempBackImageCount++;
        }
        if (!this.mSea2.hasBackgroundImage()) {
            Matrix.setIdentityM(this.mModelMatrix, 0);
            this.mSea.setForDrawing();
            this.mSea.setBrightness(this.mBrightness);
            multiplyMVPMatrix();
            this.mSea.update(this.mMVPMatrix);
            this.mSea.draw();
            if (this.mBatteryState == 0) {
                float f = this.mAlphaOfSunshine;
                this.mAlphaOfSunshine = f + ((this.mDestinationAlphaOfSunshine - f) * 0.01f);
                float f2 = this.mAlphaOfSunshine1;
                this.mAlphaOfSunshine1 = f2 + ((this.mDestinationAlphaOfSunshine1 - f2) * 0.02f);
                float f3 = this.mAlphaOfSunshine2;
                this.mAlphaOfSunshine2 = f3 + ((this.mDestinationAlphaOfSunshine2 - f3) * 0.012f);
            } else {
                float f4 = this.mAlphaOfSunshine;
                this.mAlphaOfSunshine = f4 + ((this.mDestinationAlphaOfSunshine - f4) * 0.001f);
                float f5 = this.mAlphaOfSunshine1;
                this.mAlphaOfSunshine1 = f5 + ((this.mDestinationAlphaOfSunshine1 - f5) * 0.002f);
                float f6 = this.mAlphaOfSunshine2;
                this.mAlphaOfSunshine2 = f6 + ((this.mDestinationAlphaOfSunshine2 - f6) * 0.0012f);
            }
            if (this.mDestinationAlphaOfSunshine == 0.2f) {
                if (this.mAlphaOfSunshine < 0.78f) {
                    this.mDestinationAlphaOfSunshine = 1.0f;
                }
            } else if (this.mAlphaOfSunshine > 0.9f) {
                this.mDestinationAlphaOfSunshine = 0.2f;
            }
            if (this.mDestinationAlphaOfSunshine1 == 0.0f) {
                if (this.mAlphaOfSunshine1 < 0.4f) {
                    this.mDestinationAlphaOfSunshine1 = 1.0f;
                }
            } else if (this.mAlphaOfSunshine1 > 0.8f) {
                this.mDestinationAlphaOfSunshine1 = 0.0f;
            }
            if (this.mDestinationAlphaOfSunshine2 == 0.0f) {
                if (this.mAlphaOfSunshine2 < 0.4f) {
                    this.mDestinationAlphaOfSunshine2 = 1.0f;
                }
            } else if (this.mAlphaOfSunshine2 > 0.9f) {
                this.mDestinationAlphaOfSunshine2 = 0.0f;
            }
            this.mSunshine.setForDrawing();
            this.mSunshine.setAddAlpha(this.mAlphaOfSunshine - 1.0f);
            this.mSunshine.setLight(this.mLight);
            this.mSunshine.update(this.mMVPMatrix);
            this.mSunshine.draw();
            this.mSunshine2.setForDrawing();
            this.mSunshine2.setAddAlpha(this.mAlphaOfSunshine1 - 1.0f);
            this.mSunshine2.setLight(this.mLight);
            this.mSunshine2.update(this.mMVPMatrix);
            this.mSunshine2.draw();
            this.mSunshine3.setForDrawing();
            this.mSunshine3.setAddAlpha(this.mAlphaOfSunshine2 - 1.0f);
            this.mSunshine3.setLight(this.mLight);
            this.mSunshine3.update(this.mMVPMatrix);
            this.mSunshine3.draw();
        } else {
            Matrix.setIdentityM(this.mModelMatrix, 0);
            this.mSea2.setForDrawing();
            multiplyMVPMatrix();
            this.mSea2.update(this.mMVPMatrix);
            this.mSea2.draw();
        }
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, 0.0f, 0.0f, -2.0f);
        multiplyMVPMatrix();
        this.mSeaWaterDrops.setForDrawing();
        this.mSeaWaterDrops.update(this.mMVPMatrix);
        this.mSeaWaterDrops.draw();
        this.mSeaWaterDrops2.setForDrawing();
        this.mSeaWaterDrops2.update(this.mMVPMatrix);
        this.mSeaWaterDrops2.draw();
        if (this.mIsAfterShaking) {
            this.mSeaWaterDrops3.setForDrawing();
            this.mSeaWaterDrops3.update(this.mMVPMatrix);
            this.mSeaWaterDrops3.draw();
        }
        if (this.mTime % 1.0f == 0.0f && !this.mIsAllFinishedAppearing) {
            checkAppearing();
        }
        if (!this.mIsShaking) {
            updateForGoingToMove();
        } else {
            updateForGoingToMoveWhenShaking(this.mForce);
        }
        float f7 = this.mTime + 1.0f;
        this.mTime = f7;
        if (f7 % 150.0f == 0.0f && !this.mIsShaking) {
            startZMove();
        }
        if (this.mIsBluring) {
            float f8 = this.mBlurAlpha + 0.006f;
            this.mBlurAlpha = f8;
            if (f8 >= 1.0f) {
                this.mBlurAlpha = 1.0f;
                this.mIsBluring = false;
            }
        } else {
            float f9 = this.mBlurAlpha - 0.006f;
            this.mBlurAlpha = f9;
            if (this.mIsRemoving) {
                this.mBlurAlpha = f9 - 0.01f;
            }
            if (this.mBlurAlpha <= 0.0f) {
                this.mBlurAlpha = 0.0f;
                this.mIsBluring = true;
                checkBlur();
            }
        }
        drawForGoingToMove();
        changeDestination();
        if (this.mTime > 800.0f) {
            this.mTime = 0.0f;
        }
        if (this.mBatteryTime > 200 && this.mBatteryState == 2 && !this.mIsSendedReceiver) {
            Intent intent = new Intent();
            intent.setAction("deepsea.container.action.ALL_REMOVING");
            getContext().sendBroadcast(intent);
            this.mIsSendedReceiver = true;
        }
        this.mBatteryTime++;
    }

    @Override // com.reandroid.wallpaper.deepsea.GLBaseView
    public void update(float[] fArr) {
        this.mJellyfish.update(fArr);
        this.mJellyfish2.update(fArr);
        this.mBlur.update(fArr);
        this.mWaterDropsInJellyfish.update(fArr);
        this.mWaterDropsInJellyfish2.update(fArr);
        this.mSunshine.update(fArr);
        this.mSunshine2.update(fArr);
        this.mSunshine3.update(fArr);
        this.mSeaWaterDrops.update(fArr);
        this.mSeaWaterDrops2.update(fArr);
        this.mSeaWaterDrops3.update(fArr);
        this.mBlurEffect.update(fArr);
        this.mBlurEffect2.update(fArr);
    }

    public void setByShake(float f) {
        if (this.mIsAllFinishedAppearing) {
            this.mForce = f;
            this.mJellyfishVO.initMovingZ();
            this.mStartShakingTime = SystemClock.uptimeMillis();
            this.mSeaWaterDrops3.initTimeCounter();
            int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
            for (int i = 0; i < numberOfJellyfish; i++) {
                JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
                vOByIndex.setIsShaking(true);
                float positionX = vOByIndex.getPositionX();
                vOByIndex.setShakingX(positionX);
                float forceX = vOByIndex.getForceX();
                if (vOByIndex.getPositionY() > 2.0f) {
                    vOByIndex.setIsShakeUp(false);
                }
                if (vOByIndex.getPositionY() < -2.0f) {
                    vOByIndex.setIsShakeUp(true);
                }
                if (positionX < -2.0f) {
                    positionX = -2.0f;
                }
                if (positionX > 2.0f) {
                    positionX = 2.0f;
                }
                if (f > 0.0f) {
                    vOByIndex.setForceX(forceX + f);
                    vOByIndex.setForceY(f - (((-2.0f) - positionX) * 4.0f));
                } else {
                    vOByIndex.setForceX(forceX + f);
                    vOByIndex.setForceY(f - ((positionX + 2.0f) * 4.0f));
                }
                if (!this.mIsShaking) {
                    vOByIndex.setShakingO(0.0f);
                    vOByIndex.setShakingR(2.0f);
                    vOByIndex.setShakingAngle(0.0f);
                }
            }
            this.mIsShaking = true;
        }
    }

    public void setStateByBattery(int i) {
        this.mBatteryTime = 0;
        this.mIsSendedReceiver = false;
        if (i == 0) {
            this.mBatteryState = 0;
            if (this.mSeaWaterDrops.isSlow()) {
                this.mSeaWaterDrops.setIsSlow(false);
            }
            if (this.mSeaWaterDrops2.isSlow()) {
                this.mSeaWaterDrops2.setIsSlow(false);
            }
            if (this.mSeaWaterDrops3.isSlow()) {
                this.mSeaWaterDrops3.setIsSlow(false);
            }
            if (this.mWaterDropsInJellyfish.isSlow()) {
                this.mWaterDropsInJellyfish.setIsSlow(false);
            }
            if (this.mWaterDropsInJellyfish2.isSlow()) {
                this.mWaterDropsInJellyfish2.setIsSlow(false);
            }
            if (this.mIsAllFinishedRemoving || this.mIsRemoving) {
                setAppearingRemoved();
                return;
            }
            return;
        }
        if (i == 1 || i == 2) {
            this.mBatteryState = i;
            if (!this.mSeaWaterDrops.isSlow()) {
                this.mSeaWaterDrops.setIsSlow(true);
            }
            if (!this.mSeaWaterDrops2.isSlow()) {
                this.mSeaWaterDrops2.setIsSlow(true);
            }
            if (!this.mSeaWaterDrops3.isSlow()) {
                this.mSeaWaterDrops3.setIsSlow(true);
            }
            if (!this.mWaterDropsInJellyfish.isSlow()) {
                this.mWaterDropsInJellyfish.setIsSlow(true);
            }
            if (!this.mWaterDropsInJellyfish2.isSlow()) {
                this.mWaterDropsInJellyfish2.setIsSlow(true);
            }
            if (!this.mIsAllFinishedRemoving || this.mIsAppearingRemoved) {
                setRemoving();
            }
        }
    }

    private void setFinishRemoving() {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        double d = numberOfJellyfish;
        Double.isNaN(d);
        int i = (int) (d * 0.2d);
        for (int i2 = 0; i2 < i; i2++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex((numberOfJellyfish - 1) - i2);
            vOByIndex.setReverseAlpha(1.0f);
            vOByIndex.setIsFinishedRemoving(true);
        }
    }

    private void setRemoving() {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        double d = numberOfJellyfish;
        Double.isNaN(d);
        int i = (int) (d * 0.2d);
        this.mNumberOfRemoving = i;
        this.mIsAppearingRemoved = false;
        this.mIsRemoving = true;
        this.mIsBluring = false;
        for (int i2 = 0; i2 < i; i2++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex((numberOfJellyfish - 1) - i2);
            vOByIndex.setReverseAlpha(0.0f);
            vOByIndex.setIsRemoving(true);
            vOByIndex.setIsFinishedRemoving(false);
            vOByIndex.setIsFinishedAppearing(false);
        }
    }

    private void setAppearingRemoved() {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        this.mIsAppearingRemoved = true;
        this.mIsAllFinishedRemoving = false;
        for (int i = 0; i < numberOfJellyfish; i++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
            if (vOByIndex.isFinishedRemoving() || vOByIndex.isRemoving()) {
                vOByIndex.setIsAppearing(true);
                vOByIndex.setReverseAlpha(1.0f);
                vOByIndex.setIsFinishedAppearing(false);
                vOByIndex.setIsFinishedRemoving(false);
                vOByIndex.setIsRemoving(false);
            }
        }
    }

    public void setViewMatrix() {
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, -0.5f, 0.0f, 0.0f, -5.0f, 0.0f, 1.0f, 0.0f);
    }

    public void setProjectionMatrix(int i, int i2) {
        Display defaultDisplay = ((WindowManager) getContext().getSystemService("window")).getDefaultDisplay();
        this.mWidth = i;
        this.mHeight = i2;
        if (i <= 0 || i2 <= 0) {
            return;
        }
        this.mBatteryTime = 0;
        this.mIsSendedReceiver = false;
        GLES20.glViewport(0, 0, i, i2);
        DeepSeaSettings.setScale(i, i2);
        float f = i / i2;
        float f2 = -f;
        if (i > 720) {
            this.mDefaultScale = f;
        } else {
            this.mDefaultScale = 1.0f;
        }
        setScale();
        PositionVO.changePositions(defaultDisplay.getWidth(), defaultDisplay.getHeight());
        this.mIntervalManager.changeMove(defaultDisplay.getWidth(), defaultDisplay.getHeight());
        this.mIntervalManager.initList();
        this.mIntervalManager.setNotOccupiedList();
        this.mSea.changeDisplay(i, i2);
        this.mSea2.changeDisplay(i, i2);
        this.mSunshine.changeDisplay(i, i2);
        this.mSunshine2.changeDisplay(i, i2);
        this.mSunshine3.changeDisplay(i, i2);
        this.mSea.initByteBuffer();
        this.mSea2.initByteBuffer();
        this.mSunshine.initByteBuffer();
        this.mSunshine2.initByteBuffer();
        this.mSunshine3.initByteBuffer();
        this.mSea.initShader();
        this.mSea2.initShader();
        this.mSunshine.initShader();
        this.mSunshine2.initShader();
        this.mSunshine3.initShader();
        this.mSeaWaterDrops.initByteBuffer();
        this.mSeaWaterDrops2.initByteBuffer();
        this.mSeaWaterDrops3.initByteBuffer();
        this.mSeaWaterDrops.changeData(i, i2);
        this.mSeaWaterDrops2.changeData(i, i2);
        this.mSeaWaterDrops3.changeData(i, i2);
        this.mSeaWaterDrops.resetData();
        this.mSeaWaterDrops2.resetData();
        this.mSeaWaterDrops3.resetData();
        this.mSeaWaterDrops.initShader();
        this.mSeaWaterDrops2.initShader();
        this.mSeaWaterDrops3.initShader();
        Matrix.frustumM(this.mProjectionMatrix, 0, f2, f, -1.0f, 1.0f, 1.0f, 10.0f);
    }

    private void multiplyMVPMatrix() {
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        float[] fArr = this.mMVPMatrix;
        Matrix.multiplyMM(fArr, 0, this.mProjectionMatrix, 0, fArr, 0);
    }

    private void initListVO() {
        IntervalVO notOccupiedVOByZUp;
        this.mIsAllFinishedAppearing = false;
        this.mAppearingIndex = 0;
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        PositionVO.initRandomPositions();
        int numberOfZs = PositionVO.getNumberOfZs();
        for (int i = 0; i < numberOfJellyfish; i++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
            float zByIndex = PositionVO.getZByIndex(i % numberOfZs);
            if (zByIndex < -4.0f) {
                notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZDown();
            } else {
                notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZUp();
            }
            if (vOByIndex != null && notOccupiedVOByZUp != null) {
                vOByIndex.setIndexOfInterval(notOccupiedVOByZUp.getID());
                float randomFloat = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinX(), notOccupiedVOByZUp.getMaxX());
                float randomFloat2 = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinY(), notOccupiedVOByZUp.getMaxY());
                float randomFloat3 = MathHelper.getRandomFloat(0.004f, 0.007f);
                vOByIndex.setPosition(randomFloat, randomFloat2, zByIndex);
                vOByIndex.setStartPosition(randomFloat, randomFloat2, zByIndex);
                vOByIndex.setDestination(randomFloat, randomFloat2, zByIndex);
                vOByIndex.setDestinationRotate(((((float) Math.atan2(vOByIndex.getDestinationY() - vOByIndex.getStartPositionY(), vOByIndex.getDestinationX() - vOByIndex.getStartPositionX())) * 180.0f) / 3.1415927f) - 120.0f);
                vOByIndex.setSpeed(randomFloat3);
                vOByIndex.setStartTime(SystemClock.uptimeMillis());
                vOByIndex.setIsAppearing(false);
                vOByIndex.setIsFinishedAppearing(false);
                vOByIndex.setReverseAlpha(1.0f);
            }
        }
        this.mJellyfishVO.setABList();
    }

    private void changeDestination() {
        float destinationX;
        float destinationY;
        float destinationZ;
        IntervalVO notOccupiedVOByZUp;
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        for (int i = 0; i < numberOfJellyfish; i++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
            float positionX = vOByIndex.getPositionX();
            float positionY = vOByIndex.getPositionY();
            float positionZ = vOByIndex.getPositionZ();
            boolean isMovingZ = vOByIndex.isMovingZ();
            if (isMovingZ) {
                destinationX = vOByIndex.getMovingZDestinationX();
                destinationY = vOByIndex.getMovingZDestinationY();
                destinationZ = vOByIndex.getMovingZDestinationZ();
            } else {
                destinationX = vOByIndex.getDestinationX();
                destinationY = vOByIndex.getDestinationY();
                destinationZ = vOByIndex.getDestinationZ();
            }
            if (positionX <= destinationX + 0.3f && positionX >= destinationX - 0.3f && positionY <= destinationY + 0.3f && positionY >= destinationY - 0.3f && positionZ <= destinationZ + 0.3f && positionZ >= destinationZ - 0.3f) {
                if (isMovingZ) {
                    vOByIndex.setIsMovingZ(false);
                }
                float positionZ2 = vOByIndex.getPositionZ();
                if (positionZ2 < -4.0f) {
                    notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZDown();
                } else {
                    notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZUp();
                }
                if (notOccupiedVOByZUp != null) {
                    float randomFloat = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinX(), notOccupiedVOByZUp.getMaxX());
                    float randomFloat2 = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinY(), notOccupiedVOByZUp.getMaxY());
                    float randomFloat3 = MathHelper.getRandomFloat(0.004f, 0.007f);
                    vOByIndex.setStartPosition(vOByIndex.getPositionX(), vOByIndex.getPositionY(), vOByIndex.getPositionZ());
                    vOByIndex.setDestination(randomFloat, randomFloat2, positionZ2);
                    vOByIndex.setSpeed(randomFloat3);
                    vOByIndex.setDestinationRotate(((((float) Math.atan2(vOByIndex.getDestinationY() - vOByIndex.getStartPositionY(), vOByIndex.getDestinationX() - vOByIndex.getStartPositionX())) * 180.0f) / 3.1415927f) - 120.0f);
                    this.mIntervalManager.setIsOccupiedToFalseByIndex(vOByIndex.getIndexOfInterval());
                    vOByIndex.setIndexOfInterval(notOccupiedVOByZUp.getID());
                    vOByIndex.setStartTime(SystemClock.uptimeMillis());
                }
            }
        }
    }

    private void changeDestinationByIndex(int i) {
        IntervalVO notOccupiedVOByZUp;
        JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
        if (vOByIndex.isShaking()) {
            float positionZ = vOByIndex.getPositionZ();
            if (positionZ < -4.0f) {
                notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZDown();
            } else {
                notOccupiedVOByZUp = this.mIntervalManager.getNotOccupiedVOByZUp();
            }
            if (notOccupiedVOByZUp == null) {
                vOByIndex.setIsShaking(false);
                return;
            }
            float randomFloat = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinX(), notOccupiedVOByZUp.getMaxX());
            float randomFloat2 = MathHelper.getRandomFloat(notOccupiedVOByZUp.getMinY(), notOccupiedVOByZUp.getMaxY());
            float randomFloat3 = MathHelper.getRandomFloat(0.004f, 0.007f);
            vOByIndex.setStartPosition(vOByIndex.getPositionX(), vOByIndex.getPositionY(), vOByIndex.getPositionZ());
            vOByIndex.setDestination(randomFloat, randomFloat2, positionZ);
            vOByIndex.setSpeed(randomFloat3);
            this.mIntervalManager.setIsOccupiedToFalseByIndex(vOByIndex.getIndexOfInterval());
            vOByIndex.setIndexOfInterval(notOccupiedVOByZUp.getID());
            vOByIndex.setStartTime(SystemClock.uptimeMillis());
            vOByIndex.setIsShaking(false);
        }
    }

    private void drawForGoingToMove() {
        JellyfishVO jellyfishVO;
        boolean z;
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        ArrayList<JellyfishVO> aList = this.mJellyfishVO.getAList();
        ArrayList<JellyfishVO> bList = this.mJellyfishVO.getBList();
        int aBDivide = this.mJellyfishVO.getABDivide();
        for (int i = 0; i < numberOfJellyfish; i++) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
            if (i < aBDivide) {
                jellyfishVO = aList.get(MathHelper.getIndexForFragmentShader(i, aList.size()));
                z = false;
            } else {
                jellyfishVO = bList.get(MathHelper.getIndexForFragmentShader(i - aBDivide, bList.size()));
                z = true;
            }
            boolean isAppearing = jellyfishVO.isAppearing();
            boolean isFinishedAppearing = jellyfishVO.isFinishedAppearing();
            boolean isRemoving = jellyfishVO.isRemoving();
            boolean isFinishedRemoving = jellyfishVO.isFinishedRemoving();
            float reverseAlpha = jellyfishVO.getReverseAlpha();
            float f = 1.0f - (((-(jellyfishVO.getPositionZ() + 3.0f)) * 1.0f) / 7.0f);
            if (f < 0.0f) {
                f = 0.0f;
            }
            float f2 = 1.0f - f;
            if (isAppearing || isRemoving || isFinishedRemoving || !isFinishedAppearing) {
                f2 -= reverseAlpha;
                f -= reverseAlpha;
            }
            if (!z) {
                this.mJellyfish.setForDrawing();
                Matrix.setIdentityM(this.mModelMatrix, 0);
                Matrix.translateM(this.mModelMatrix, 0, vOByIndex.getPositionX(), vOByIndex.getPositionY(), vOByIndex.getPositionZ());
                Matrix.rotateM(this.mModelMatrix, 0, vOByIndex.getRotate(), 0.0f, 0.0f, 1.0f);
                multiplyMVPMatrix();
                this.mJellyfish.update(this.mMVPMatrix);
                this.mJellyfish.setAddAlpha(f - 1.0f);
                this.mJellyfish.setScale(this.mScale);
                this.mJellyfish.draw();
                this.mBlurEffect.setForDrawing();
                this.mBlurEffect.setAddAlpha(f2 - 1.0f);
                this.mBlurEffect.setScale(this.mScale);
                this.mBlurEffect.update(this.mMVPMatrix);
                this.mBlurEffect.draw();
            } else {
                this.mJellyfish2.setForDrawing();
                Matrix.setIdentityM(this.mModelMatrix, 0);
                Matrix.translateM(this.mModelMatrix, 0, vOByIndex.getPositionX(), vOByIndex.getPositionY(), vOByIndex.getPositionZ());
                Matrix.rotateM(this.mModelMatrix, 0, vOByIndex.getRotate(), 0.0f, 0.0f, 1.0f);
                multiplyMVPMatrix();
                this.mJellyfish2.update(this.mMVPMatrix);
                this.mJellyfish2.setAddAlpha(f - 1.0f);
                this.mJellyfish2.setScale(this.mScale);
                this.mJellyfish2.draw();
                this.mBlurEffect2.setForDrawing();
                this.mBlurEffect2.setAddAlpha(f2 - 1.0f);
                this.mBlurEffect2.setScale(this.mScale);
                this.mBlurEffect2.update(this.mMVPMatrix);
                this.mBlurEffect2.draw();
            }
            if (vOByIndex.hasBlur()) {
                this.mBlur.setForDrawing();
                this.mBlur.setAddAlpha(this.mBlurAlpha - 1.0f);
                this.mBlur.setScale(this.mScale);
                this.mBlur.update(this.mMVPMatrix);
                this.mBlur.draw();
            }
            JellyfishVO vOByIndex2 = this.mJellyfishVO.getVOByIndex(MathHelper.getIndexForFragmentShader(i, numberOfJellyfish));
            boolean isAppearing2 = vOByIndex2.isAppearing();
            boolean isFinishedAppearing2 = vOByIndex2.isFinishedAppearing();
            boolean isRemoving2 = vOByIndex2.isRemoving();
            boolean isFinishedRemoving2 = vOByIndex2.isFinishedRemoving();
            float positionZ = vOByIndex2.getPositionZ();
            float reverseAlpha2 = vOByIndex2.getReverseAlpha();
            float f3 = 1.0f - (((-(positionZ + 3.0f)) * 1.0f) / 7.0f);
            float f4 = f3 >= 0.0f ? f3 : 0.0f;
            if (isAppearing2 || isRemoving2 || isFinishedRemoving2 || !isFinishedAppearing2) {
                f4 -= reverseAlpha2 + 0.4f;
            }
            this.mWaterDropsInJellyfish.setForDrawing();
            float f5 = f4 - 1.0f;
            this.mWaterDropsInJellyfish.setAddAlpha(f5);
            this.mWaterDropsInJellyfish.setScale(this.mScale);
            this.mWaterDropsInJellyfish.update(this.mMVPMatrix);
            this.mWaterDropsInJellyfish.draw();
            this.mWaterDropsInJellyfish2.setForDrawing();
            this.mWaterDropsInJellyfish2.setAddAlpha(f5);
            this.mWaterDropsInJellyfish2.setScale(this.mScale);
            this.mWaterDropsInJellyfish2.update(this.mMVPMatrix);
            this.mWaterDropsInJellyfish2.draw();
        }
    }

    private void updateForGoingToMove() {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        for (int i = 0; i < numberOfJellyfish; i++) {
            updateForGoingToMoveByIndex(i);
        }
        if (this.mIsRemoving) {
            boolean isAllFinishedRemoving = this.mJellyfishVO.isAllFinishedRemoving(this.mNumberOfRemoving);
            this.mIsAllFinishedRemoving = isAllFinishedRemoving;
            if (isAllFinishedRemoving) {
                this.mIsRemoving = false;
            }
        }
        if (this.mIsAppearingRemoved && this.mJellyfishVO.isAllFinishedAppearing()) {
            this.mIsAppearingRemoved = false;
        }
    }

    private void updateForGoingToMoveByIndex(int i) {
        float destinationX;
        float destinationY;
        float destinationZ;
        float f;
        JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(i);
        float rotate = vOByIndex.getRotate();
        float destinationRotate = vOByIndex.getDestinationRotate();
        int i2 = this.mBatteryState;
        float f2 = 8.0E-4f;
        vOByIndex.setRotate(((i2 == 0 ? 0.02f : i2 == 1 ? 0.002f : 8.0E-4f) * (destinationRotate - rotate)) + rotate);
        if (vOByIndex.isMovingZ()) {
            float positionX = vOByIndex.getPositionX();
            float positionY = vOByIndex.getPositionY();
            float positionZ = vOByIndex.getPositionZ();
            float movingZDestinationX = vOByIndex.getMovingZDestinationX();
            float movingZDestinationY = vOByIndex.getMovingZDestinationY();
            float movingZDestinationZ = vOByIndex.getMovingZDestinationZ();
            float movingZStartY = vOByIndex.getMovingZStartY();
            float f3 = ((positionY - movingZStartY) / (movingZDestinationY - movingZStartY)) + 0.01f;
            int i3 = this.mBatteryState;
            if (i3 == 0) {
                f = vOByIndex.getResistance();
            } else {
                f = i3 == 1 ? 600.0f : 300.0f;
            }
            destinationX = positionX + (((movingZDestinationX - positionX) / f) * f3);
            destinationY = (((movingZDestinationY - positionY) / f) * f3 * vOByIndex.getDisport()) + positionY;
            destinationZ = (((movingZDestinationZ - positionZ) / f) * f3) + positionZ;
        } else {
            int i4 = this.mBatteryState;
            if (i4 == 0) {
                f2 = vOByIndex.getSpeed();
            } else if (i4 == 1) {
                f2 = vOByIndex.getLowBatterySpeed();
            }
            float positionX2 = vOByIndex.getPositionX();
            float positionY2 = vOByIndex.getPositionY();
            float positionZ2 = vOByIndex.getPositionZ();
            destinationX = positionX2 + (f2 * (vOByIndex.getDestinationX() - positionX2));
            destinationY = positionY2 + ((vOByIndex.getDestinationY() - positionY2) * f2);
            destinationZ = positionZ2 + ((vOByIndex.getDestinationZ() - positionZ2) * f2);
        }
        vOByIndex.setPosition(destinationX, destinationY, destinationZ);
        boolean isAppearing = vOByIndex.isAppearing();
        boolean isRemoving = vOByIndex.isRemoving();
        float reverseAlpha = vOByIndex.getReverseAlpha();
        if (isAppearing) {
            reverseAlpha += (0.0f - reverseAlpha) * 0.1f;
            if (reverseAlpha < 0.1f) {
                vOByIndex.setIsAppearing(false);
                vOByIndex.setIsFinishedAppearing(true);
                reverseAlpha = 0.0f;
            }
            vOByIndex.setReverseAlpha(reverseAlpha);
        }
        if (isRemoving) {
            float f4 = 1.0f;
            float f5 = reverseAlpha + ((1.0f - reverseAlpha) * 0.1f);
            if (f5 > 0.92f) {
                vOByIndex.setIsRemoving(false);
                vOByIndex.setIsFinishedRemoving(true);
            } else {
                f4 = f5;
            }
            vOByIndex.setReverseAlpha(f4);
        }
    }

    private void updateForGoingToMoveWhenShaking(float f) {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        float uptimeMillis = (SystemClock.uptimeMillis() - this.mStartShakingTime) * 0.001f;
        if (uptimeMillis > 1.0f) {
            this.mIsAfterShaking = true;
        }
        for (int i = 0; i < numberOfJellyfish; i++) {
            if (uptimeMillis < (i * 0.6f) + 5.0f) {
                updateWhenShakingByIndex(i, f, uptimeMillis);
            } else {
                changeDestinationByIndex(i);
                updateForGoingToMoveByIndex(i);
            }
        }
        if (uptimeMillis > (numberOfJellyfish * 0.6f) + 5.0f) {
            this.mIsShaking = false;
            this.mIsAfterShaking = false;
        }
    }

    /* JADX WARN: Code restructure failed: missing block: B:30:0x007b, code lost:
    
        if (r0 < (r14 - 0.3f)) goto L23;
     */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    private void updateWhenShakingByIndex(int r13, float r14, float r15) {
        /*
            Method dump skipped, instructions count: 262
            To view this dump add '--comments-level debug' option
        */
        throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.deepsea.DeepSeaContainer.updateWhenShakingByIndex(int, float, float):void");
    }

    private void startZMove() {
        float destinationX;
        float destinationY;
        float destinationZ;
        float destinationY2;
        float destinationZ2;
        float f;
        float f2;
        float randomFloat = MathHelper.getRandomFloat(-360.0f, 360.0f);
        JellyfishVO randomVOByZDown = this.mJellyfishVO.getRandomVOByZDown();
        JellyfishVO randomVOByZUp = this.mJellyfishVO.getRandomVOByZUp();
        float f3 = 0.0f;
        if (randomVOByZDown == null) {
            randomVOByZDown = this.mJellyfishVO.getRandomVOByZUp();
            if (randomVOByZDown != null) {
                destinationX = randomVOByZDown.getDestinationX();
                destinationY = randomVOByZDown.getDestinationY();
            } else {
                destinationX = 0.0f;
                destinationY = 0.0f;
            }
            destinationZ = -8.0f;
        } else {
            destinationX = randomVOByZDown.getDestinationX();
            destinationY = randomVOByZDown.getDestinationY();
            destinationZ = randomVOByZDown.getDestinationZ();
        }
        if (randomVOByZUp == null) {
            randomVOByZUp = this.mJellyfishVO.getRandomVOByZDown();
            if (randomVOByZUp != null) {
                f2 = randomVOByZUp.getDestinationX();
                f3 = randomVOByZUp.getDestinationY();
            } else {
                f2 = 0.0f;
            }
            destinationY2 = f3;
            f = f2;
            destinationZ2 = -4.0f;
        } else {
            float destinationX2 = randomVOByZUp.getDestinationX();
            destinationY2 = randomVOByZUp.getDestinationY();
            destinationZ2 = randomVOByZUp.getDestinationZ();
            f = destinationX2;
        }
        JellyfishVO jellyfishVO = randomVOByZUp;
        if (randomVOByZDown.isMovingZ() || jellyfishVO.isMovingZ()) {
            return;
        }
        updateMoveingZInfoByVO(jellyfishVO, destinationX, destinationY, destinationZ, randomFloat);
        updateMoveingZInfoByVO(randomVOByZDown, f, destinationY2, destinationZ2, randomFloat);
    }

    private void checkBlur() {
        int numberOfJellyfish = this.mJellyfishVO.getNumberOfJellyfish();
        for (int i = 0; i < numberOfJellyfish; i++) {
            this.mJellyfishVO.getVOByIndex(i).setHasBlur(false);
        }
        double random = Math.random();
        double numberOfJellyfish2 = this.mJellyfishVO.getNumberOfJellyfish();
        Double.isNaN(numberOfJellyfish2);
        int i2 = (int) (random * numberOfJellyfish2);
        JellyfishVO jellyfishVO = this.mJellyfishVO;
        double random2 = Math.random();
        double numberOfJellyfish3 = this.mJellyfishVO.getNumberOfJellyfish();
        Double.isNaN(numberOfJellyfish3);
        JellyfishVO vOByIndex = jellyfishVO.getVOByIndex((int) (random2 * numberOfJellyfish3));
        JellyfishVO vOByIndex2 = this.mJellyfishVO.getVOByIndex(i2);
        if (!vOByIndex.isRemoving() && !vOByIndex.isFinishedRemoving()) {
            vOByIndex.setHasBlur(true);
        }
        if (vOByIndex2.isRemoving() || vOByIndex2.isFinishedRemoving()) {
            return;
        }
        vOByIndex2.setHasBlur(true);
    }

    private void updateMoveingZInfoByVO(JellyfishVO jellyfishVO, float f, float f2, float f3, float f4) {
        jellyfishVO.setIsMovingZ(true);
        jellyfishVO.setMovingZStartPosition(jellyfishVO.getPositionX(), jellyfishVO.getPositionY(), jellyfishVO.getPositionZ());
        jellyfishVO.setMovingZDestination(f, f2, f3);
        jellyfishVO.setDestinationRotate(((((float) Math.atan2(jellyfishVO.getMovingZDestinationY() - jellyfishVO.getMovingZStartY(), jellyfishVO.getMovingZDestinationX() - jellyfishVO.getMovingZStartX())) * 180.0f) / 3.1415927f) - 120.0f);
    }

    private void setColorByColorValue(int i) {
        float[] rgb = MathHelper.getRGB(Palette.mValuesOfColor[i]);
        float[] rgb2 = MathHelper.getRGB(-5789785);
        float[] fArr = this.mBlurColor;
        float f = rgb[0] - rgb2[0];
        fArr[0] = f;
        float f2 = rgb[1] - rgb2[1];
        fArr[1] = f2;
        float f3 = rgb[2] - rgb2[2];
        fArr[2] = f3;
        this.mBlur.setAddColor(f, f2, f3, 0.0f);
    }

    public void setBackgroundImagePath(String str) {
        this.mBackgroundImagePath = str;
    }

    private void checkAppearing() {
        this.mIsAllFinishedAppearing = this.mJellyfishVO.isAllFinishedAppearing();
        if (this.mAppearingIndex < this.mJellyfishVO.getNumberOfJellyfish()) {
            JellyfishVO vOByIndex = this.mJellyfishVO.getVOByIndex(this.mAppearingIndex);
            if (!vOByIndex.isRemoving() && !vOByIndex.isFinishedRemoving()) {
                vOByIndex.setIsAppearing(true);
            }
            this.mAppearingIndex++;
        }
    }

    public int getStateByBattery() {
        return this.mBatteryState;
    }

    public void setCheckBitmap(Bitmap bitmap) {
        this.mCheckBitmap = bitmap;
    }
}
