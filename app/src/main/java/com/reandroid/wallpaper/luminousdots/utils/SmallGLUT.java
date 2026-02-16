package com.reandroid.wallpaper.luminousdots.utils;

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
        return Double.valueOf((Math.random() * (f2 - f)) + f).floatValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public int getRandomIntNum(int i, int i2) {
        return Double.valueOf((Math.random() * (i2 - i)) + i).intValue();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    public float getLevAlpha(int i) {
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

    public static float getdefaultalpha(long j, float j2, float j3, float j4, float j5, float f, float f2, float f3) {
        float cycle = j3 + ((j3 + f3) - j2) + f3;
        if (cycle <= 0.0f) {
            return f;
        }
        float f4 = (((float) (j % ((long) Math.max(1.0f, cycle))))) * f2;
        float j7 = j3 * f2;
        float j8 = j2 * f2;
        if (j7 > 0.0f && j7 + f3 < f4) {
            float f5 = ((f4 - (j7 + f3)) / j5) * f;
            return f5 > f ? f : f5;
        } else if (j8 > 0.0f && j8 < f4) {
            float f6 = f * ((j4 - (f4 - j8)) / j4);
            if (f6 <= 0.0f) {
                return 0.0f;
            }
            return f6;
        } else {
            return f;
        }
    }

    public static float getrandomalpha(long j, float j2, float j3, float f, float f2) {
        float f3 = ((float) j) * f2;
        float f4 = j3 * f2;
        if (j2 > 0.0f && j2 < f3) {
            float f5 = ((f4 - (f3 - j2)) / f4) * f;
            if (f5 < 0.0f) {
                return 0.0f;
            }
            return f5;
        }
        if (j2 < 0.0f || j2 > f3) {
        }
        return 0.0f;
    }
}
