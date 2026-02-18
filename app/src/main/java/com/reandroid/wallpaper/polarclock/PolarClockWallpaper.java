package com.reandroid.wallpaper.polarclock;

import android.content.res.XmlResourceParser;
import android.graphics.Color;
import androidx.core.view.ViewCompat;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.phasebeam.PhaseBeamGL;

/* loaded from: classes.dex */
public class PolarClockWallpaper extends GLESWallpaper {
    static final String PREF_PALETTE = "palette";
    static final String PREF_SHOW_SECONDS = "show_seconds";
    static final String PREF_VARIABLE_LINE_WIDTH = "variable_line_width";
    public static final String SHARED_PREFS_NAME = "polar_clock_settings";

    @Override // com.reandroid.wallpaper.gles.GLESWallpaper
    protected GLESScene createScene(int i, int i2) {
        return new PolarClockGL(i, i2);
    }

    static abstract class ClockPalette {
        public abstract int getBackgroundColor();

        public abstract int getDayColor(float f);

        public abstract int getHourColor(float f);

        public abstract String getId();

        public abstract int getMinuteColor(float f);

        public abstract int getMonthColor(float f);

        public abstract int getSecondColor(float f);

        ClockPalette() {
        }

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xmlResourceParser) {
            if ("cycling".equals(xmlResourceParser.getAttributeValue(null, "kind"))) {
                return CyclingClockPalette.parseXmlPaletteTag(xmlResourceParser);
            }
            return FixedClockPalette.parseXmlPaletteTag(xmlResourceParser);
        }
    }

    static class FixedClockPalette extends ClockPalette {
        private static FixedClockPalette sFallbackPalette;
        protected int mBackgroundColor;
        protected int mDayColor;
        protected int mHourColor;
        protected String mId;
        protected int mMinuteColor;
        protected int mMonthColor;
        protected int mSecondColor;

        public static FixedClockPalette getFallback() {
            if (sFallbackPalette == null) {
                FixedClockPalette fixedClockPalette = new FixedClockPalette();
                sFallbackPalette = fixedClockPalette;
                fixedClockPalette.mId = "default";
                fixedClockPalette.mBackgroundColor = -1;
                fixedClockPalette.mMonthColor = ViewCompat.MEASURED_STATE_MASK;
                fixedClockPalette.mDayColor = ViewCompat.MEASURED_STATE_MASK;
                fixedClockPalette.mHourColor = ViewCompat.MEASURED_STATE_MASK;
                fixedClockPalette.mMinuteColor = ViewCompat.MEASURED_STATE_MASK;
                fixedClockPalette.mSecondColor = ViewCompat.MEASURED_STATE_MASK;
            }
            return sFallbackPalette;
        }

        private FixedClockPalette() {
        }

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xmlResourceParser) {
            FixedClockPalette fixedClockPalette = new FixedClockPalette();
            fixedClockPalette.mId = xmlResourceParser.getAttributeValue(null, "id");
            String attributeValue = xmlResourceParser.getAttributeValue(null, "background");
            if (attributeValue != null) {
                fixedClockPalette.mBackgroundColor = Color.parseColor(attributeValue);
            }
            String attributeValue2 = xmlResourceParser.getAttributeValue(null, "second");
            if (attributeValue2 != null) {
                fixedClockPalette.mSecondColor = Color.parseColor(attributeValue2);
            }
            String attributeValue3 = xmlResourceParser.getAttributeValue(null, "minute");
            if (attributeValue3 != null) {
                fixedClockPalette.mMinuteColor = Color.parseColor(attributeValue3);
            }
            String attributeValue4 = xmlResourceParser.getAttributeValue(null, "hour");
            if (attributeValue4 != null) {
                fixedClockPalette.mHourColor = Color.parseColor(attributeValue4);
            }
            String attributeValue5 = xmlResourceParser.getAttributeValue(null, "day");
            if (attributeValue5 != null) {
                fixedClockPalette.mDayColor = Color.parseColor(attributeValue5);
            }
            String attributeValue6 = xmlResourceParser.getAttributeValue(null, "month");
            if (attributeValue6 != null) {
                fixedClockPalette.mMonthColor = Color.parseColor(attributeValue6);
            }
            if (fixedClockPalette.mId == null) {
                return null;
            }
            return fixedClockPalette;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getBackgroundColor() {
            return this.mBackgroundColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getSecondColor(float f) {
            return this.mSecondColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMinuteColor(float f) {
            return this.mMinuteColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getHourColor(float f) {
            return this.mHourColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getDayColor(float f) {
            return this.mDayColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMonthColor(float f) {
            return this.mMonthColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public String getId() {
            return this.mId;
        }
    }

    static class CyclingClockPalette extends ClockPalette {
        private static final int COLORS_CACHE_COUNT = 720;
        private static CyclingClockPalette sFallbackPalette;
        protected int mBackgroundColor;
        protected float mBrightness;
        private final int[] mColors = new int[COLORS_CACHE_COUNT];
        protected String mId;
        protected float mSaturation;

        public static CyclingClockPalette getFallback() {
            if (sFallbackPalette == null) {
                CyclingClockPalette cyclingClockPalette = new CyclingClockPalette();
                sFallbackPalette = cyclingClockPalette;
                cyclingClockPalette.mId = "default_c";
                cyclingClockPalette.mBackgroundColor = -1;
                cyclingClockPalette.mSaturation = 0.8f;
                cyclingClockPalette.mBrightness = 0.9f;
                cyclingClockPalette.computeIntermediateColors();
            }
            return sFallbackPalette;
        }

        private CyclingClockPalette() {
        }

        private void computeIntermediateColors() {
            int[] iArr = this.mColors;
            int length = iArr.length;
            float[] fArr = new float[3];
            for (int i = 0; i < length; i++) {
                fArr[0] = i * 0.0013888889f * 360.0f;
                fArr[1] = this.mSaturation;
                fArr[2] = this.mBrightness;
                iArr[i] = Color.HSVToColor(fArr);
            }
        }

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xmlResourceParser) {
            CyclingClockPalette cyclingClockPalette = new CyclingClockPalette();
            cyclingClockPalette.mId = xmlResourceParser.getAttributeValue(null, "id");
            String attributeValue = xmlResourceParser.getAttributeValue(null, "background");
            if (attributeValue != null) {
                cyclingClockPalette.mBackgroundColor = Color.parseColor(attributeValue);
            }
            String attributeValue2 = xmlResourceParser.getAttributeValue(null, PhaseBeamGL.KEY_SATURATION);
            if (attributeValue2 != null) {
                cyclingClockPalette.mSaturation = Float.parseFloat(attributeValue2);
            }
            String attributeValue3 = xmlResourceParser.getAttributeValue(null, PhaseBeamGL.KEY_BRIGHTNESS);
            if (attributeValue3 != null) {
                cyclingClockPalette.mBrightness = Float.parseFloat(attributeValue3);
            }
            cyclingClockPalette.computeIntermediateColors();
            if (cyclingClockPalette.mId == null) {
                return null;
            }
            return cyclingClockPalette;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getBackgroundColor() {
            return this.mBackgroundColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getSecondColor(float f) {
            return getCyclingColor(f);
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMinuteColor(float f) {
            return getCyclingColor(f);
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getHourColor(float f) {
            return getCyclingColor(f);
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getDayColor(float f) {
            return getCyclingColor(f);
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMonthColor(float f) {
            return getCyclingColor(f);
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public String getId() {
            return this.mId;
        }

        private int getCyclingColor(float f) {
            if (f >= 1.0f || f < 0.0f) {
                f = 0.0f;
            }
            int i = (int) (f * 720.0f);
            if (i < 0) {
                i = 0;
            }
            if (i >= COLORS_CACHE_COUNT) {
                i = 719;
            }
            return this.mColors[i];
        }
    }
}
