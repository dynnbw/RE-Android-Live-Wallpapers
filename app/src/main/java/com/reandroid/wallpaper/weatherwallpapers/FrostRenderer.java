package com.reandroid.wallpaper.weatherwallpapers;

import com.reandroid.weather.WeatherCondition;

public class FrostRenderer {
    public interface Drawer extends ScreenSprite.Drawer {}

    public void drawFrost(
            Drawer drawer,
            WeatherCondition condition,
            float landscape,
            int frostC,
            int frostE,
            int frostF) {
        if (condition == WeatherCondition.D5_RAIN_SHOWERS
                || condition == WeatherCondition.D7_FLURRIES_SNOW
                || condition == WeatherCondition.D9_SLEET) {
            if (condition == WeatherCondition.D9_SLEET) {
                ScreenSprite.drawCover(
                        drawer, frostF, -0.1f, -0.5f, -20.3f, 0.65f, 1.05f, 1.0f, landscape);
            } else if (condition == WeatherCondition.D5_RAIN_SHOWERS) {
                ScreenSprite.drawCover(
                        drawer, frostC, 0.0f, -0.5f, -20.3f, 0.63f, 1.05f, 1.0f, landscape);
            } else {
                ScreenSprite.drawCover(
                        drawer, frostE, 0.0f, -0.5f, -20.3f, 0.63f, 1.05f, 1.0f, landscape);
            }
        }
    }
}
