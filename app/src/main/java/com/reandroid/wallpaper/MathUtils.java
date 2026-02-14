package com.reandroid.wallpaper;

import java.util.Random;

/* loaded from: classes.dex */
public final class MathUtils {
    private static final float DEG_TO_RAD = 0.017453292f;
    private static final float RAD_TO_DEG = 57.29578f;
    private static final Random sRandom = new Random();

    private MathUtils() {
    }

    public static float abs(float value) {
        return value >= 0.0f ? value : -value;
    }

    public static int constrain(int value, int min, int max) {
        return value < min ? min : value > max ? max : value;
    }

    public static long constrain(long value, long min, long max) {
        return value < min ? min : value > max ? max : value;
    }

    public static float constrain(float value, float min, float max) {
        return value < min ? min : value > max ? max : value;
    }

    public static float log(float value) {
        return (float) Math.log(value);
    }

    public static float exp(float value) {
        return (float) Math.exp(value);
    }

    public static float pow(float base, float exponent) {
        return (float) Math.pow(base, exponent);
    }

    public static float max(float a, float b) {
        return a > b ? a : b;
    }

    public static int max(int a, int b) {
        return a > b ? a : b;
    }

    public static float max(float a, float b, float c) {
        if (a > b) {
            if (a > c) {
                return a;
            }
        } else if (b > c) {
            return b;
        }
        return c;
    }

    public static int max(int a, int b, int c) {
        return a > b ? a > c ? a : c : b > c ? b : c;
    }

    public static float min(float a, float b) {
        return a < b ? a : b;
    }

    public static int min(int a, int b) {
        return a < b ? a : b;
    }

    public static float min(float a, float b, float c) {
        if (a < b) {
            if (a < c) {
                return a;
            }
        } else if (b < c) {
            return b;
        }
        return c;
    }

    public static int min(int a, int b, int c) {
        return a < b ? a < c ? a : c : b < c ? b : c;
    }

    public static float dist(float x1, float y1, float x2, float y2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        return (float) Math.sqrt((dx * dx) + (dy * dy));
    }

    public static float dist(float x1, float y1, float z1, float x2, float y2, float z2) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float dz = z2 - z1;
        return (float) Math.sqrt((dx * dx) + (dy * dy) + (dz * dz));
    }

    public static float magnitude(float x, float y) {
        return (float) Math.sqrt((x * x) + (y * y));
    }

    public static float magnitude(float x, float y, float z) {
        return (float) Math.sqrt((x * x) + (y * y) + (z * z));
    }

    public static float mag(float a, float b) {
        return magnitude(a, b);
    }

    public static float mag(float a, float b, float c) {
        return magnitude(a, b, c);
    }

    public static float square(float value) {
        return value * value;
    }

    public static float sq(float value) {
        return square(value);
    }

    public static float radians(float degrees) {
        return 0.017453292f * degrees;
    }

    public static float degrees(float radians) {
        return RAD_TO_DEG * radians;
    }

    public static float acos(float value) {
        return (float) Math.acos(value);
    }

    public static float asin(float value) {
        return (float) Math.asin(value);
    }

    public static float atan(float value) {
        return (float) Math.atan(value);
    }

    public static float atan2(float y, float x) {
        return (float) Math.atan2(y, x);
    }

    public static float tan(float angle) {
        return (float) Math.tan(angle);
    }

    public static float lerp(float start, float end, float t) {
        return ((end - start) * t) + start;
    }

    public static float normalize(float value, float start, float stop) {
        if (Math.abs(stop - start) < Float.MIN_VALUE) {
            return 0.0f;
        }
        return (value - start) / (stop - start);
    }

    public static float norm(float start, float stop, float value) {
        return normalize(value, start, stop);
    }

    public static float map(float value, float fromStart, float fromEnd, float toStart, float toEnd) {
        float normalized = normalize(value, fromStart, fromEnd);
        return lerp(toStart, toEnd, normalized);
    }

    public static int randomInt(int bound) {
        if (bound > 0) {
            return (int) (sRandom.nextFloat() * bound);
        }
        return 0;
    }

    public static int random(int bound) {
        return randomInt(bound);
    }

    public static int randomInt(int min, int max) {
        return min >= max ? min : ((int) (sRandom.nextFloat() * (max - min))) + min;
    }

    public static int random(int min, int max) {
        return randomInt(min, max);
    }

    public static float randomFloat(float bound) {
        if (bound > 0.0f) {
            return sRandom.nextFloat() * bound;
        }
        return 0.0f;
    }

    public static float random(float bound) {
        return randomFloat(bound);
    }

    public static float randomFloat(float min, float max) {
        return min >= max ? min : (sRandom.nextFloat() * (max - min)) + min;
    }

    public static float random(float min, float max) {
        return randomFloat(min, max);
    }

    public static void setRandomSeed(long seed) {
        sRandom.setSeed(seed);
    }

    public static void randomSeed(long seed) {
        setRandomSeed(seed);
    }

    public static float clamp(float value, float min, float max) {
        return constrain(value, min, max);
    }

    public static int clamp(int value, int min, int max) {
        return constrain(value, min, max);
    }

    public static long clamp(long value, long min, long max) {
        return constrain(value, min, max);
    }

    public static boolean isInRange(float value, float min, float max) {
        return value >= min && value <= max;
    }

    public static boolean isInRange(int value, int min, int max) {
        return value >= min && value <= max;
    }

    public static float smoothStep(float edge0, float edge1, float x) {
        if (x <= edge0) {
            return 0.0f;
        }
        if (x >= edge1) {
            return 1.0f;
        }
        float x2 = (x - edge0) / (edge1 - edge0);
        return x2 * x2 * (3.0f - (2.0f * x2));
    }

    public static float floor(float value) {
        return (float) Math.floor(value);
    }

    public static float ceil(float value) {
        return (float) Math.ceil(value);
    }

    public static float round(float value) {
        return Math.round(value);
    }

    public static float sqrt(float value) {
        return (float) Math.sqrt(value);
    }

    public static float sin(float angle) {
        return (float) Math.sin(angle);
    }

    public static float cos(float angle) {
        return (float) Math.cos(angle);
    }

    public static float angleBetween(float x1, float y1, float x2, float y2) {
        return (float) Math.atan2(y2 - y1, x2 - x1);
    }

    public static float dotProduct(float x1, float y1, float x2, float y2) {
        return (x1 * x2) + (y1 * y2);
    }

    public static float dotProduct(float x1, float y1, float z1, float x2, float y2, float z2) {
        return (x1 * x2) + (y1 * y2) + (z1 * z2);
    }
}
