package com.android.wallpaper.grass;

import android.location.Location;
import android.util.Log;
import java.util.Calendar;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class SunCalculator {
    private static final String TAG = "SunCalculator";
    public static final double ZENITH_OFFICIAL = 90.83d;
    private double mLatitude;
    private double mLongitude;
    private TimeZone mTimeZone;

    public SunCalculator(Location location, String timeZoneId) {
        this.mLatitude = location.getLatitude();
        this.mLongitude = location.getLongitude();
        TimeZone timeZone = TimeZone.getTimeZone(timeZoneId);
        this.mTimeZone = timeZone;
        if (timeZone == null) {
            this.mTimeZone = TimeZone.getDefault();
        }
    }

    public double computeSunriseTime(double zenith, Calendar calendar) {
        return calculateSunTime(zenith, calendar, true);
    }

    public double computeSunsetTime(double zenith, Calendar calendar) {
        return calculateSunTime(zenith, calendar, false);
    }

    private double calculateSunTime(double zenith, Calendar calendar, boolean isRise) {
        int year = calendar.get(1);
        int month = calendar.get(2) + 1;
        int day = calendar.get(5);
        double d = month * 275;
        Double.isNaN(d);
        double floor = Math.floor(d / 9.0d);
        double d2 = month + 9;
        Double.isNaN(d2);
        double floor2 = Math.floor(d2 / 12.0d);
        double d3 = year;
        double d4 = year;
        Double.isNaN(d4);
        double floor3 = Math.floor(d4 / 4.0d) * 4.0d;
        Double.isNaN(d3);
        double floor4 = floor - (floor2 * (Math.floor(((d3 - floor3) + 2.0d) / 3.0d) + 1.0d));
        double d5 = day;
        Double.isNaN(d5);
        double n = (floor4 + d5) - 30.0d;
        double lng = ((0.98564736232d * n) + 280.46646d) % 360.0d;
        if (lng < 0.0d) {
            lng += 360.0d;
        }
        double m = (0.98560025851d * n) + 357.52911d;
        double lambda = lng + (Math.sin(Math.toRadians(m)) * 1.914602d) + (Math.sin(Math.toRadians(2.0d * m)) * 0.019993d) + (Math.sin(Math.toRadians(3.0d * m)) * 2.89E-4d);
        double sinDec = Math.sin(Math.toRadians(lambda)) * Math.sin(Math.toRadians(23.4397d));
        double cosDec = Math.cos(Math.asin(sinDec));
        double cosH = (Math.cos(Math.toRadians(zenith)) - (Math.sin(Math.toRadians(this.mLatitude)) * sinDec)) / (Math.cos(Math.toRadians(this.mLatitude)) * cosDec);
        if (cosH > 1.0d) {
            Log.w(TAG, "Sun never rises");
            return 0.0d;
        }
        if (cosH < -1.0d) {
            Log.w(TAG, "Sun never sets");
            return 24.0d;
        }
        double h = Math.toDegrees(Math.acos(cosH));
        if (isRise) {
            h = 360.0d - h;
        }
        double ra = Math.toDegrees(Math.atan2(Math.cos(Math.toRadians(lambda)) * Math.sin(Math.toRadians(23.4397d)), Math.cos(Math.toRadians(lambda))));
        double lst = (((lng / 15.0d) + (h / 15.0d)) - (ra / 15.0d)) % 24.0d;
        double ra2 = this.mLongitude;
        double localTime = lst - (ra2 / 15.0d);
        double rawOffset = this.mTimeZone.getRawOffset();
        Double.isNaN(rawOffset);
        double utcOffset = rawOffset / 3600000.0d;
        double localTimeZone = localTime + utcOffset;
        return localTimeZone % 24.0d;
    }
}
