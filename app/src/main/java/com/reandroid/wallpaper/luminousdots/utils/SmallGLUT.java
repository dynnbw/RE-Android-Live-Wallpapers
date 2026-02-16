package com.reandroid.wallpaper.LuminousDots.utils;

public abstract class SmallGLUT {
    public static int mAlphaLoc;
    public static int mBatteryAlphaLoc;
    public static int mColorLoc;
    public static int mGradiantDownStartLoc;
    public static int mGradiantGapDownLoc;
    public static int mGradiantGapUpLoc;
    public static int mGradiantUpStartLoc;
    public static int mHeight;
    public static int mIsGradiantLoc;
    public static int mMVPLoc;
    public static int mObjTexLoc;
    public static float[] mProjMatrix = new float[16];
    public static int mWidth;
    public static int maAlphaHandle;
    public static int maColorHandle;
    public static int maPositionHandle;
    public static int maTextureHandle;
    protected int mGlowTexId0;
    protected int mGlowTexId1;
    protected int mGlowTexId2;
    protected int mObjTexId0;
    protected int mObjTexId0_1;
    protected int mObjTexId1;
    protected int mObjTexId2;
    protected int mProgramObject;
    protected int mColorState = -1;
    public long mNoViewedTimerGap = 0;
    public long mSetBatteryRowLvTimer = 0;

    protected float getRandomFloatNum(float f, float f2) {
        return (float) ((Math.random() * (f2 - f)) + f);
    }

    protected int getRandomIntNum(int i, int i2) {
        return (int) ((Math.random() * (i2 - i)) + i);
    }

    protected float getLevAlpha(int i) {
        switch (i) {
            case 0:
                return getRandomFloatNum(0.4f, 0.8f);
            case 1:
                return getRandomFloatNum(0.5f, 1.0f);
            case 2:
                return getRandomFloatNum(1.0f, 1.2f);
            case 3:
                return getRandomFloatNum(1.2f, 1.5f);
            case 4:
                return getRandomFloatNum(1.5f, 1.8f);
            case 5:
                return 4.5f;
            default:
                return 0.5f;
        }
    }
}
