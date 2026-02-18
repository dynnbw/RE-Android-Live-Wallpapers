package com.reandroid.wallpaper.weather;

/* loaded from: classes.dex */
public final class WeatherState {
    public final WeatherCondition condition;
    public final boolean isNight;
    public final long sunriseUtc;
    public final long sunsetUtc;
    public final float tempMaxC;
    public final float tempMinC;
    public final long updateUtc;

    public WeatherState(WeatherCondition weatherCondition, boolean z, float f, float f2, long j, long j2, long j3) {
        this.condition = weatherCondition;
        this.isNight = z;
        this.tempMinC = f;
        this.tempMaxC = f2;
        this.sunriseUtc = j;
        this.sunsetUtc = j2;
        this.updateUtc = j3;
    }
}
