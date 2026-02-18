package com.reandroid.wallpaper.grass;

import android.location.Location;
import android.util.Log;
import java.util.Calendar;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class SunCalculator {
    private static final String TAG = "SunCalculator";
    public static final double ZENITH_CIVIL = 96.0d;
    public static final double ZENITH_OFFICIAL = 90.83d;
    private double mLatitude;
    private double mLongitude;
    private TimeZone mTimeZone;

    public SunCalculator(Location location, String str) {
        this.mLatitude = location.getLatitude();
        this.mLongitude = location.getLongitude();
        TimeZone timeZone = TimeZone.getTimeZone(str);
        this.mTimeZone = timeZone;
        if (timeZone == null) {
            this.mTimeZone = TimeZone.getDefault();
        }
    }

    public double computeSunriseTime(double d, Calendar calendar) {
        return calculateSunTime(d, calendar, true);
    }

    public double computeSunsetTime(double d, Calendar calendar) {
        return calculateSunTime(d, calendar, false);
    }

    public static float timeToDayFraction(double d) {
        int floor = (int) Math.floor(d);
        double d2 = floor;
        Double.isNaN(d2);
        int round = (int) Math.round((d - d2) * 60.0d);
        if (round == 60) {
            floor++;
            round = 0;
        }
        return ((floor * 60) + round) / 1440.0f;
    }

    public double computeSunAltitude(Calendar calendar) {
        long timeInMillis = calendar.getTimeInMillis();
        double d = timeInMillis;
        Double.isNaN(d);
        double d2 = (((d / 8.64E7d) + 2440587.5d) - 2451545.0d) / 36525.0d;
        double d3 = (((36000.76983d * d2) + 280.46646d) + ((3.032E-4d * d2) * d2)) % 360.0d;
        if (d3 < 0.0d) {
            d3 += 360.0d;
        }
        double d4 = ((35999.05029d * d2) + 357.52911d) - ((1.537E-4d * d2) * d2);
        double d5 = (0.016708634d - (4.2037E-5d * d2)) - ((1.267E-7d * d2) * d2);
        double d6 = 125.04d - (1934.136d * d2);
        double sin = ((d3 + (((((1.914602d - (0.004817d * d2)) - ((1.4E-5d * d2) * d2)) * Math.sin(Math.toRadians(d4))) + ((0.019993d - (1.01E-4d * d2)) * Math.sin(Math.toRadians(d4 * 2.0d)))) + (Math.sin(Math.toRadians(3.0d * d4)) * 2.89E-4d))) - 0.00569d) - (Math.sin(Math.toRadians(d6)) * 0.00478d);
        double cos = (23.439291d - (d2 * 0.0130042d)) + (Math.cos(Math.toRadians(d6)) * 0.00256d);
        double degrees = Math.toDegrees(Math.asin(Math.sin(Math.toRadians(cos)) * Math.sin(Math.toRadians(sin))));
        double tan = Math.tan(Math.toRadians(cos / 2.0d));
        double d7 = tan * tan;
        double degrees2 = Math.toDegrees(((((Math.sin(Math.toRadians(d3) * 2.0d) * d7) - ((d5 * 2.0d) * Math.sin(Math.toRadians(d4)))) + ((((d5 * 4.0d) * d7) * Math.sin(Math.toRadians(d4))) * Math.cos(Math.toRadians(d3) * 2.0d))) - (((0.5d * d7) * d7) * Math.sin(Math.toRadians(d3) * 4.0d))) - (((1.25d * d5) * d5) * Math.sin(Math.toRadians(d4) * 2.0d))) * 4.0d;
        int i = calendar.get(11);
        int i2 = calendar.get(12);
        int i3 = calendar.get(13);
        double d8 = i;
        Double.isNaN(d8);
        double d9 = i2;
        Double.isNaN(d9);
        double d10 = (d8 * 60.0d) + d9;
        double d11 = i3;
        Double.isNaN(d11);
        double offset = this.mTimeZone.getOffset(timeInMillis);
        Double.isNaN(offset);
        double d12 = ((((d10 + (d11 / 60.0d)) + degrees2) + (this.mLongitude * 4.0d)) - ((offset / 3600000.0d) * 60.0d)) % 1440.0d;
        if (d12 < 0.0d) {
            d12 += 1440.0d;
        }
        double d13 = (d12 / 4.0d) - 180.0d;
        if (d13 < -180.0d) {
            d13 += 360.0d;
        }
        double radians = Math.toRadians(this.mLatitude);
        double radians2 = Math.toRadians(degrees);
        return 90.0d - Math.toDegrees(Math.acos(Math.max(-1.0d, Math.min(1.0d, (Math.sin(radians) * Math.sin(radians2)) + ((Math.cos(radians) * Math.cos(radians2)) * Math.cos(Math.toRadians(d13)))))));
    }

    public double computeHourAngle(Calendar calendar) {
        long timeInMillis = calendar.getTimeInMillis();
        double d = timeInMillis;
        Double.isNaN(d);
        double d2 = (((d / 8.64E7d) + 2440587.5d) - 2451545.0d) / 36525.0d;
        double d3 = (((36000.76983d * d2) + 280.46646d) + ((3.032E-4d * d2) * d2)) % 360.0d;
        if (d3 < 0.0d) {
            d3 += 360.0d;
        }
        double d4 = ((35999.05029d * d2) + 357.52911d) - ((1.537E-4d * d2) * d2);
        double d5 = (0.016708634d - (4.2037E-5d * d2)) - ((1.267E-7d * d2) * d2);
        double tan = Math.tan(Math.toRadians(11.7196455d));
        double d6 = tan * tan;
        double degrees = Math.toDegrees(((((Math.sin(Math.toRadians(d3) * 2.0d) * d6) - ((d5 * 2.0d) * Math.sin(Math.toRadians(d4)))) + ((((d5 * 4.0d) * d6) * Math.sin(Math.toRadians(d4))) * Math.cos(Math.toRadians(d3) * 2.0d))) - (((0.5d * d6) * d6) * Math.sin(Math.toRadians(d3) * 4.0d))) - (((1.25d * d5) * d5) * Math.sin(Math.toRadians(d4) * 2.0d))) * 4.0d;
        int i = calendar.get(11);
        int i2 = calendar.get(12);
        int i3 = calendar.get(13);
        double d7 = i;
        Double.isNaN(d7);
        double d8 = i2;
        Double.isNaN(d8);
        double d9 = (d7 * 60.0d) + d8;
        double d10 = i3;
        Double.isNaN(d10);
        double offset = this.mTimeZone.getOffset(timeInMillis);
        Double.isNaN(offset);
        double d11 = ((((d9 + (d10 / 60.0d)) + degrees) + (this.mLongitude * 4.0d)) - ((offset / 3600000.0d) * 60.0d)) % 1440.0d;
        if (d11 < 0.0d) {
            d11 += 1440.0d;
        }
        double d12 = (d11 / 4.0d) - 180.0d;
        return d12 < -180.0d ? d12 + 360.0d : d12;
    }

    public boolean isSunRising(Calendar calendar) {
        Calendar calendar2 = (Calendar) calendar.clone();
        calendar2.add(12, -1);
        return computeSunAltitude(calendar) >= computeSunAltitude(calendar2);
    }

    private double calculateSunTime(double d, Calendar calendar, boolean z) {
        int i = calendar.get(1);
        int i2 = calendar.get(2) + 1;
        int i3 = calendar.get(5);
        double d2 = i2 * 275;
        Double.isNaN(d2);
        double floor = Math.floor(d2 / 9.0d);
        double d3 = i2 + 9;
        Double.isNaN(d3);
        double floor2 = Math.floor(d3 / 12.0d);
        double d4 = i;
        Double.isNaN(d4);
        double floor3 = Math.floor(d4 / 4.0d) * 4.0d;
        Double.isNaN(d4);
        double floor4 = floor - (floor2 * (Math.floor(((d4 - floor3) + 2.0d) / 3.0d) + 1.0d));
        double d5 = i3;
        Double.isNaN(d5);
        double d6 = (floor4 + d5) - 30.0d;
        double d7 = ((0.98564736232d * d6) + 280.46646d) % 360.0d;
        if (d7 < 0.0d) {
            d7 += 360.0d;
        }
        double d8 = (d6 * 0.98560025851d) + 357.52911d;
        double sin = d7 + (Math.sin(Math.toRadians(d8)) * 1.914602d) + (Math.sin(Math.toRadians(2.0d * d8)) * 0.019993d) + (Math.sin(Math.toRadians(d8 * 3.0d)) * 2.89E-4d);
        double sin2 = Math.sin(Math.toRadians(sin)) * Math.sin(Math.toRadians(23.4397d));
        double cos = (Math.cos(Math.toRadians(d)) - (sin2 * Math.sin(Math.toRadians(this.mLatitude)))) / (Math.cos(Math.asin(sin2)) * Math.cos(Math.toRadians(this.mLatitude)));
        if (cos > 1.0d) {
            Log.w(TAG, "Sun never rises");
            return 0.0d;
        }
        if (cos < -1.0d) {
            Log.w(TAG, "Sun never sets");
            return 24.0d;
        }
        double degrees = Math.toDegrees(Math.acos(cos));
        if (z) {
            degrees = 360.0d - degrees;
        }
        double degrees2 = ((((d7 / 15.0d) + (degrees / 15.0d)) - (Math.toDegrees(Math.atan2(Math.cos(Math.toRadians(sin)) * Math.sin(Math.toRadians(23.4397d)), Math.cos(Math.toRadians(sin)))) / 15.0d)) % 24.0d) - (this.mLongitude / 15.0d);
        double offset = this.mTimeZone.getOffset(calendar.getTimeInMillis());
        Double.isNaN(offset);
        double d9 = (degrees2 + (offset / 3600000.0d)) % 24.0d;
        return d9 < 0.0d ? d9 + 24.0d : d9;
    }
}
