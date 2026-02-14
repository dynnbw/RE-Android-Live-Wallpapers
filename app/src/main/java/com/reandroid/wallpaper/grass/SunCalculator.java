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

    public static float timeToDayFraction(double time) {
        int hour = (int) Math.floor(time);
        double d = hour;
        Double.isNaN(d);
        int minute = (int) Math.round((time - d) * 60.0d);
        if (minute == 60) {
            minute = 0;
            hour++;
        }
        return ((hour * 60) + minute) / 1440.0f;
    }

    public double computeSunAltitude(Calendar calendar) {
        long millis = calendar.getTimeInMillis();
        double d = millis;
        Double.isNaN(d);
        double t = (((d / 8.64E7d) + 2440587.5d) - 2451545.0d) / 36525.0d;
        double l0 = (((36000.76983d * t) + 280.46646d) + ((3.032E-4d * t) * t)) % 360.0d;
        if (l0 < 0.0d) {
            l0 += 360.0d;
        }
        double m = ((35999.05029d * t) + 357.52911d) - ((1.537E-4d * t) * t);
        double e = (0.016708634d - (4.2037E-5d * t)) - ((1.267E-7d * t) * t);
        double c = (((1.914602d - (0.004817d * t)) - ((1.4E-5d * t) * t)) * Math.sin(Math.toRadians(m))) + ((0.019993d - (1.01E-4d * t)) * Math.sin(Math.toRadians(m * 2.0d))) + (Math.sin(Math.toRadians(3.0d * m)) * 2.89E-4d);
        double trueLong = l0 + c;
        double omega = 125.04d - (1934.136d * t);
        double lambda = (trueLong - 0.00569d) - (Math.sin(Math.toRadians(omega)) * 0.00478d);
        double epsilon0 = 23.439291d - (0.0130042d * t);
        double epsilon = epsilon0 + (Math.cos(Math.toRadians(omega)) * 0.00256d);
        double sinDecl = Math.sin(Math.toRadians(epsilon)) * Math.sin(Math.toRadians(lambda));
        double decl = Math.toDegrees(Math.asin(sinDecl));
        double y = Math.tan(Math.toRadians(epsilon / 2.0d));
        double y2 = y * y;
        double eqTime = Math.toDegrees(((((Math.sin(Math.toRadians(l0) * 2.0d) * y2) - ((e * 2.0d) * Math.sin(Math.toRadians(m)))) + ((((e * 4.0d) * y2) * Math.sin(Math.toRadians(m))) * Math.cos(Math.toRadians(l0) * 2.0d))) - (((0.5d * y2) * y2) * Math.sin(Math.toRadians(l0) * 4.0d))) - (((1.25d * e) * e) * Math.sin(Math.toRadians(m) * 2.0d))) * 4.0d;
        int hour = calendar.get(11);
        int minute = calendar.get(12);
        int second = calendar.get(13);
        double jd = hour;
        Double.isNaN(jd);
        double t2 = minute;
        Double.isNaN(t2);
        double d2 = (jd * 60.0d) + t2;
        double d3 = second;
        Double.isNaN(d3);
        double localMinutes = d2 + (d3 / 60.0d);
        double offset = this.mTimeZone.getOffset(millis);
        Double.isNaN(offset);
        double tzOffsetHours = offset / 3600000.0d;
        double trueSolarTime = (((localMinutes + eqTime) + (this.mLongitude * 4.0d)) - (60.0d * tzOffsetHours)) % 1440.0d;
        if (trueSolarTime < 0.0d) {
            trueSolarTime += 1440.0d;
        }
        double hourAngle = (trueSolarTime / 4.0d) - 180.0d;
        if (hourAngle < -180.0d) {
            hourAngle += 360.0d;
        }
        double latRad = Math.toRadians(this.mLatitude);
        double declRad = Math.toRadians(decl);
        double haRad = Math.toRadians(hourAngle);
        double cosZenith = (Math.sin(latRad) * Math.sin(declRad)) + (Math.cos(latRad) * Math.cos(declRad) * Math.cos(haRad));
        double zenith = Math.toDegrees(Math.acos(Math.max(-1.0d, Math.min(1.0d, cosZenith))));
        return 90.0d - zenith;
    }

    public double computeHourAngle(Calendar calendar) {
        long millis = calendar.getTimeInMillis();
        double d = millis;
        Double.isNaN(d);
        double t = (((d / 8.64E7d) + 2440587.5d) - 2451545.0d) / 36525.0d;
        double l0 = (((36000.76983d * t) + 280.46646d) + ((3.032E-4d * t) * t)) % 360.0d;
        if (l0 < 0.0d) {
            l0 += 360.0d;
        }
        double m = ((35999.05029d * t) + 357.52911d) - ((1.537E-4d * t) * t);
        double e = (0.016708634d - (4.2037E-5d * t)) - ((1.267E-7d * t) * t);
        double y = Math.tan(Math.toRadians(11.7196455d));
        double y2 = y * y;
        double eqTime = Math.toDegrees(((((Math.sin(Math.toRadians(l0) * 2.0d) * y2) - ((e * 2.0d) * Math.sin(Math.toRadians(m)))) + ((((e * 4.0d) * y2) * Math.sin(Math.toRadians(m))) * Math.cos(Math.toRadians(l0) * 2.0d))) - (((0.5d * y2) * y2) * Math.sin(Math.toRadians(l0) * 4.0d))) - (((1.25d * e) * e) * Math.sin(Math.toRadians(m) * 2.0d))) * 4.0d;
        int hour = calendar.get(11);
        int minute = calendar.get(12);
        int second = calendar.get(13);
        double jd = hour;
        Double.isNaN(jd);
        double t2 = minute;
        Double.isNaN(t2);
        double d2 = (jd * 60.0d) + t2;
        double d3 = second;
        Double.isNaN(d3);
        double localMinutes = d2 + (d3 / 60.0d);
        double offset = this.mTimeZone.getOffset(millis);
        Double.isNaN(offset);
        double tzOffsetHours = offset / 3600000.0d;
        double trueSolarTime = (((localMinutes + eqTime) + (this.mLongitude * 4.0d)) - (60.0d * tzOffsetHours)) % 1440.0d;
        if (trueSolarTime < 0.0d) {
            trueSolarTime += 1440.0d;
        }
        double hourAngle = (trueSolarTime / 4.0d) - 180.0d;
        return hourAngle < -180.0d ? hourAngle + 360.0d : hourAngle;
    }

    public boolean isSunRising(Calendar calendar) {
        Calendar prev = (Calendar) calendar.clone();
        prev.add(12, -1);
        double hNow = computeSunAltitude(calendar);
        double hPrev = computeSunAltitude(prev);
        return hNow >= hPrev;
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
        double offset = this.mTimeZone.getOffset(calendar.getTimeInMillis());
        Double.isNaN(offset);
        double utcOffset = offset / 3600000.0d;
        double localTimeZone = (localTime + utcOffset) % 24.0d;
        if (localTimeZone < 0.0d) {
            return localTimeZone + 24.0d;
        }
        return localTimeZone;
    }
}
