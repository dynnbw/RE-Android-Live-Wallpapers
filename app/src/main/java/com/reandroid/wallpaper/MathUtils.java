package com.reandroid.wallpaper;

import java.util.Random;

/* loaded from: classes.dex */
public final class MathUtils {
    private static final float DEG_TO_RAD = 0.017453292f;
    private static final float RAD_TO_DEG = 57.29578f;
    private static final Random sRandom = new Random();

    public static float abs(float f) {
        return f >= 0.0f ? f : -f;
    }

    public static float constrain(float f, float f2, float f3) {
        return f < f2 ? f2 : f > f3 ? f3 : f;
    }

    public static int constrain(int i, int i2, int i3) {
        return i < i2 ? i2 : i > i3 ? i3 : i;
    }

    public static long constrain(long j, long j2, long j3) {
        return j < j2 ? j2 : j > j3 ? j3 : j;
    }

    public static float degrees(float f) {
        return f * RAD_TO_DEG;
    }

    public static float dotProduct(float f, float f2, float f3, float f4) {
        return (f * f3) + (f2 * f4);
    }

    public static float dotProduct(float f, float f2, float f3, float f4, float f5, float f6) {
        return (f * f4) + (f2 * f5) + (f3 * f6);
    }

    public static boolean isInRange(float f, float f2, float f3) {
        return f >= f2 && f <= f3;
    }

    public static boolean isInRange(int i, int i2, int i3) {
        return i >= i2 && i <= i3;
    }

    public static float lerp(float f, float f2, float f3) {
        return f + ((f2 - f) * f3);
    }

    public static float max(float f, float f2) {
        return f > f2 ? f : f2;
    }

    public static float max(float f, float f2, float f3) {
        if (f > f2) {
            if (f > f3) {
                return f;
            }
        } else if (f2 > f3) {
            return f2;
        }
        return f3;
    }

    public static int max(int i, int i2) {
        return i > i2 ? i : i2;
    }

    public static int max(int i, int i2, int i3) {
        return i > i2 ? i > i3 ? i : i3 : i2 > i3 ? i2 : i3;
    }

    public static float min(float f, float f2) {
        return f < f2 ? f : f2;
    }

    public static float min(float f, float f2, float f3) {
        if (f < f2) {
            if (f < f3) {
                return f;
            }
        } else if (f2 < f3) {
            return f2;
        }
        return f3;
    }

    public static int min(int i, int i2) {
        return i < i2 ? i : i2;
    }

    public static int min(int i, int i2, int i3) {
        return i < i2 ? i < i3 ? i : i3 : i2 < i3 ? i2 : i3;
    }

    public static float radians(float f) {
        return f * DEG_TO_RAD;
    }

    public static float smoothStep(float f, float f2, float f3) {
        if (f3 <= f) {
            return 0.0f;
        }
        if (f3 >= f2) {
            return 1.0f;
        }
        float f4 = (f3 - f) / (f2 - f);
        return f4 * f4 * (3.0f - (f4 * 2.0f));
    }

    public static float square(float f) {
        return f * f;
    }

    private MathUtils() {
    }

    public static float log(float f) {
        return (float) Math.log(f);
    }

    public static float exp(float f) {
        return (float) Math.exp(f);
    }

    public static float pow(float f, float f2) {
        return (float) Math.pow(f, f2);
    }

    public static float dist(float f, float f2, float f3, float f4) {
        float f5 = f3 - f;
        float f6 = f4 - f2;
        return (float) Math.sqrt((f5 * f5) + (f6 * f6));
    }

    public static float dist(float f, float f2, float f3, float f4, float f5, float f6) {
        float f7 = f4 - f;
        float f8 = f5 - f2;
        float f9 = f6 - f3;
        return (float) Math.sqrt((f7 * f7) + (f8 * f8) + (f9 * f9));
    }

    public static float magnitude(float f, float f2) {
        return (float) Math.sqrt((f * f) + (f2 * f2));
    }

    public static float magnitude(float f, float f2, float f3) {
        return (float) Math.sqrt((f * f) + (f2 * f2) + (f3 * f3));
    }

    public static float mag(float f, float f2) {
        return magnitude(f, f2);
    }

    public static float mag(float f, float f2, float f3) {
        return magnitude(f, f2, f3);
    }

    public static float sq(float f) {
        return square(f);
    }

    public static float acos(float f) {
        return (float) Math.acos(f);
    }

    public static float asin(float f) {
        return (float) Math.asin(f);
    }

    public static float atan(float f) {
        return (float) Math.atan(f);
    }

    public static float atan2(float f, float f2) {
        return (float) Math.atan2(f, f2);
    }

    public static float tan(float f) {
        return (float) Math.tan(f);
    }

    public static float normalize(float f, float f2, float f3) {
        float f4 = f3 - f2;
        if (Math.abs(f4) < Float.MIN_VALUE) {
            return 0.0f;
        }
        return (f - f2) / f4;
    }

    public static float norm(float f, float f2, float f3) {
        return normalize(f3, f, f2);
    }

    public static float map(float f, float f2, float f3, float f4, float f5) {
        return lerp(f4, f5, normalize(f, f2, f3));
    }

    public static int randomInt(int i) {
        if (i > 0) {
            return (int) (sRandom.nextFloat() * i);
        }
        return 0;
    }

    public static int random(int i) {
        return randomInt(i);
    }

    public static int randomInt(int i, int i2) {
        return i >= i2 ? i : i + ((int) (sRandom.nextFloat() * (i2 - i)));
    }

    public static int random(int i, int i2) {
        return randomInt(i, i2);
    }

    public static float randomFloat(float f) {
        if (f > 0.0f) {
            return sRandom.nextFloat() * f;
        }
        return 0.0f;
    }

    public static float random(float f) {
        return randomFloat(f);
    }

    public static float randomFloat(float f, float f2) {
        return f >= f2 ? f : f + (sRandom.nextFloat() * (f2 - f));
    }

    public static float random(float f, float f2) {
        return randomFloat(f, f2);
    }

    public static void setRandomSeed(long j) {
        sRandom.setSeed(j);
    }

    public static void randomSeed(long j) {
        setRandomSeed(j);
    }

    public static float clamp(float f, float f2, float f3) {
        return constrain(f, f2, f3);
    }

    public static int clamp(int i, int i2, int i3) {
        return constrain(i, i2, i3);
    }

    public static long clamp(long j, long j2, long j3) {
        return constrain(j, j2, j3);
    }

    public static float floor(float f) {
        return (float) Math.floor(f);
    }

    public static float ceil(float f) {
        return (float) Math.ceil(f);
    }

    public static float round(float f) {
        return Math.round(f);
    }

    public static float sqrt(float f) {
        return (float) Math.sqrt(f);
    }

    public static float sin(float f) {
        return (float) Math.sin(f);
    }

    public static float cos(float f) {
        return (float) Math.cos(f);
    }

    public static float angleBetween(float f, float f2, float f3, float f4) {
        return (float) Math.atan2(f4 - f2, f3 - f);
    }
}
