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

    protected int getRandomIntNum(int i, int i2) {
        return Double.valueOf((Math.random() * (i2 - i)) + i).intValue();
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

    public static float getdefaultalpha(long j, long j2, long j3, long j4, long j5, float f, float f2, float f3) {
        long j6 = ((float) j3) + ((((float) j3) + f3) - ((float) j2)) + f3;
        float f4 = ((float) (j - (j6 * (j / j6)))) * f2;
        long j7 = ((float) j3) * f2;
        long j8 = ((float) j2) * f2;
        if (((float) j7) > 0.0f && ((float) j7) + f3 < f4) {
            float f5 = ((f4 - (((float) j7) + f3)) / ((float) j5)) * f;
            return f5 > f ? f : f5;
        } else if (((float) j8) > 0.0f && ((float) j8) < f4) {
            float f6 = f * ((((float) j4) - (f4 - ((float) j8))) / ((float) j4));
            if (f6 <= 0.0f) {
                return 0.0f;
            }
            return f6;
        } else {
            return f;
        }
    }

    public static float getrandomalpha(long j, long j2, long j3, float f, float f2) {
        float f3 = ((float) j) * f2;
        float f4 = ((float) j3) * f2;
        if (((float) j2) > 0.0f && ((float) j2) < f3) {
            float f5 = ((f4 - (f3 - ((float) j2))) / f4) * f;
            if (f5 < 0.0f) {
                return 0.0f;
            }
            return f5;
        }
        if (j2 < 0.0d || ((float) j2) > f3) {
        }
        return 0.0f;
    }
}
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
