package com.reandroid.wallpaper.polarclock;

import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.SharedPreferences;
import android.content.res.XmlResourceParser;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.os.Handler;
import android.service.wallpaper.WallpaperService;
import android.text.format.Time;
import android.util.Log;
import android.view.SurfaceHolder;
import androidx.core.view.ViewCompat;
import com.reandroid.wallpaper.R;
import java.io.IOException;
import java.util.HashMap;
import java.util.TimeZone;
import org.xmlpull.v1.XmlPullParserException;

/* loaded from: classes.dex */
public class PolarClockWallpaper extends WallpaperService {
    static final int BACKGROUND_COLOR = -1;
    private static final String LOG_TAG = "PolarClock";
    static final String PREF_PALETTE = "palette";
    static final String PREF_SHOW_SECONDS = "show_seconds";
    static final String PREF_VARIABLE_LINE_WIDTH = "variable_line_width";
    static final String SHARED_PREFS_NAME = "polar_clock_settings";
    private IntentFilter mFilter;
    private final Handler mHandler = new Handler();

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

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xrp) {
            String kind = xrp.getAttributeValue(null, "kind");
            if ("cycling".equals(kind)) {
                return CyclingClockPalette.parseXmlPaletteTag(xrp);
            }
            return FixedClockPalette.parseXmlPaletteTag(xrp);
        }
    }

    static class FixedClockPalette extends ClockPalette {
        private static FixedClockPalette sFallbackPalette = null;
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

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xrp) {
            FixedClockPalette pal = new FixedClockPalette();
            pal.mId = xrp.getAttributeValue(null, "id");
            String val = xrp.getAttributeValue(null, "background");
            if (val != null) {
                pal.mBackgroundColor = Color.parseColor(val);
            }
            String val2 = xrp.getAttributeValue(null, "second");
            if (val2 != null) {
                pal.mSecondColor = Color.parseColor(val2);
            }
            String val3 = xrp.getAttributeValue(null, "minute");
            if (val3 != null) {
                pal.mMinuteColor = Color.parseColor(val3);
            }
            String val4 = xrp.getAttributeValue(null, "hour");
            if (val4 != null) {
                pal.mHourColor = Color.parseColor(val4);
            }
            String val5 = xrp.getAttributeValue(null, "day");
            if (val5 != null) {
                pal.mDayColor = Color.parseColor(val5);
            }
            String val6 = xrp.getAttributeValue(null, "month");
            if (val6 != null) {
                pal.mMonthColor = Color.parseColor(val6);
            }
            if (pal.mId == null) {
                return null;
            }
            return pal;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getBackgroundColor() {
            return this.mBackgroundColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getSecondColor(float forAngle) {
            return this.mSecondColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMinuteColor(float forAngle) {
            return this.mMinuteColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getHourColor(float forAngle) {
            return this.mHourColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getDayColor(float forAngle) {
            return this.mDayColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMonthColor(float forAngle) {
            return this.mMonthColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public String getId() {
            return this.mId;
        }
    }

    static class CyclingClockPalette extends ClockPalette {
        private static final int COLORS_CACHE_COUNT = 720;
        private static CyclingClockPalette sFallbackPalette = null;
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
            int[] colors = this.mColors;
            int count = colors.length;
            float[] hsb = new float[3];
            for (int i = 0; i < count; i++) {
                hsb[0] = i * 0.0013888889f * 360.0f;
                hsb[1] = this.mSaturation;
                hsb[2] = this.mBrightness;
                colors[i] = Color.HSVToColor(hsb);
            }
        }

        public static ClockPalette parseXmlPaletteTag(XmlResourceParser xrp) {
            CyclingClockPalette pal = new CyclingClockPalette();
            pal.mId = xrp.getAttributeValue(null, "id");
            String val = xrp.getAttributeValue(null, "background");
            if (val != null) {
                pal.mBackgroundColor = Color.parseColor(val);
            }
            String val2 = xrp.getAttributeValue(null, "saturation");
            if (val2 != null) {
                pal.mSaturation = Float.parseFloat(val2);
            }
            String val3 = xrp.getAttributeValue(null, "brightness");
            if (val3 != null) {
                pal.mBrightness = Float.parseFloat(val3);
            }
            if (pal.mId == null) {
                return null;
            }
            pal.computeIntermediateColors();
            return pal;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getBackgroundColor() {
            return this.mBackgroundColor;
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getSecondColor(float forAngle) {
            if (forAngle >= 1.0f || forAngle < 0.0f) {
                forAngle = 0.0f;
            }
            return this.mColors[(int) (720.0f * forAngle)];
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMinuteColor(float forAngle) {
            if (forAngle >= 1.0f || forAngle < 0.0f) {
                forAngle = 0.0f;
            }
            return this.mColors[(int) (720.0f * forAngle)];
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getHourColor(float forAngle) {
            if (forAngle >= 1.0f || forAngle < 0.0f) {
                forAngle = 0.0f;
            }
            return this.mColors[(int) (720.0f * forAngle)];
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getDayColor(float forAngle) {
            if (forAngle >= 1.0f || forAngle < 0.0f) {
                forAngle = 0.0f;
            }
            return this.mColors[(int) (720.0f * forAngle)];
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public int getMonthColor(float forAngle) {
            if (forAngle >= 1.0f || forAngle < 0.0f) {
                forAngle = 0.0f;
            }
            return this.mColors[(int) (720.0f * forAngle)];
        }

        @Override // com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockPalette
        public String getId() {
            return this.mId;
        }
    }

    @Override // android.service.wallpaper.WallpaperService, android.app.Service
    public void onCreate() {
        super.onCreate();
        IntentFilter intentFilter = new IntentFilter();
        this.mFilter = intentFilter;
        intentFilter.addAction("android.intent.action.TIMEZONE_CHANGED");
    }

    @Override // android.service.wallpaper.WallpaperService, android.app.Service
    public void onDestroy() {
        super.onDestroy();
    }

    @Override // android.service.wallpaper.WallpaperService
    public WallpaperService.Engine onCreateEngine() {
        return new ClockEngine();
    }

    class ClockEngine extends WallpaperService.Engine implements SharedPreferences.OnSharedPreferenceChangeListener {
        private static final float DEFAULT_RING_THICKNESS = 24.0f;
        private static final float LARGE_GAP = 38.0f;
        private static final float LARGE_RING_THICKNESS = 32.0f;
        private static final float MEDIUM_RING_THICKNESS = 16.0f;
        private static final float SMALL_GAP = 14.0f;
        private static final float SMALL_RING_THICKNESS = 8.0f;
        private Time mCalendar;
        private final Runnable mDrawClock;
        private float mOffsetX;
        private final Paint mPaint;
        private ClockPalette mPalette;
        private final HashMap<String, ClockPalette> mPalettes;
        private SharedPreferences mPrefs;
        private final RectF mRect;
        private boolean mShowSeconds;
        private boolean mVariableLineWidth;
        private boolean mVisible;
        private final BroadcastReceiver mWatcher;
        private boolean mWatcherRegistered;

        ClockEngine() {
            super();
            this.mPalettes = new HashMap<>();
            this.mPaint = new Paint();
            this.mRect = new RectF();
            this.mWatcher = new BroadcastReceiver() { // from class: com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockEngine.1
                @Override // android.content.BroadcastReceiver
                public void onReceive(Context context, Intent intent) {
                    String timeZone = intent.getStringExtra("time-zone");
                    ClockEngine.this.mCalendar = new Time(TimeZone.getTimeZone(timeZone).getID());
                    ClockEngine.this.drawFrame();
                }
            };
            this.mDrawClock = new Runnable() { // from class: com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockEngine.2
                @Override // java.lang.Runnable
                public void run() {
                    ClockEngine.this.drawFrame();
                }
            };
            XmlResourceParser xrp = PolarClockWallpaper.this.getResources().getXml(R.xml.polar_clock_palettes);
            try {
                try {
                    for (int what = xrp.getEventType(); what != 1; what = xrp.next()) {
                        if (what == 2) {
                            if (PolarClockWallpaper.PREF_PALETTE.equals(xrp.getName())) {
                                ClockPalette pal = ClockPalette.parseXmlPaletteTag(xrp);
                                if (pal.getId() != null) {
                                    this.mPalettes.put(pal.getId(), pal);
                                }
                            }
                        }
                    }
                } catch (IOException e) {
                    Log.e(PolarClockWallpaper.LOG_TAG, "An error occured during wallpaper configuration:", e);
                } catch (XmlPullParserException e2) {
                    Log.e(PolarClockWallpaper.LOG_TAG, "An error occured during wallpaper configuration:", e2);
                }
                this.mPalette = CyclingClockPalette.getFallback();
            } finally {
                xrp.close();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onCreate(SurfaceHolder surfaceHolder) {
            super.onCreate(surfaceHolder);
            SharedPreferences sharedPreferences = PolarClockWallpaper.this.getSharedPreferences(PolarClockWallpaper.SHARED_PREFS_NAME, 0);
            this.mPrefs = sharedPreferences;
            sharedPreferences.registerOnSharedPreferenceChangeListener(this);
            onSharedPreferenceChanged(this.mPrefs, null);
            Time time = new Time();
            this.mCalendar = time;
            time.setToNow();
            Paint paint = this.mPaint;
            paint.setAntiAlias(true);
            paint.setStrokeWidth(DEFAULT_RING_THICKNESS);
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStyle(Paint.Style.STROKE);
            if (isPreview()) {
                this.mOffsetX = 0.5f;
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onDestroy() {
            super.onDestroy();
            if (this.mWatcherRegistered) {
                this.mWatcherRegistered = false;
                PolarClockWallpaper.this.unregisterReceiver(this.mWatcher);
            }
            PolarClockWallpaper.this.mHandler.removeCallbacks(this.mDrawClock);
        }

        @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
        public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String key) {
            boolean changed = false;
            if (key == null || PolarClockWallpaper.PREF_SHOW_SECONDS.equals(key)) {
                this.mShowSeconds = sharedPreferences.getBoolean(PolarClockWallpaper.PREF_SHOW_SECONDS, true);
                changed = true;
            }
            if (key == null || PolarClockWallpaper.PREF_VARIABLE_LINE_WIDTH.equals(key)) {
                this.mVariableLineWidth = sharedPreferences.getBoolean(PolarClockWallpaper.PREF_VARIABLE_LINE_WIDTH, true);
                changed = true;
            }
            if (key == null || PolarClockWallpaper.PREF_PALETTE.equals(key)) {
                String paletteId = sharedPreferences.getString(PolarClockWallpaper.PREF_PALETTE, "");
                ClockPalette pal = this.mPalettes.get(paletteId);
                if (pal != null) {
                    this.mPalette = pal;
                    changed = true;
                }
            }
            if (this.mVisible && changed) {
                drawFrame();
            }
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onVisibilityChanged(boolean visible) {
            this.mVisible = visible;
            if (visible) {
                if (!this.mWatcherRegistered) {
                    this.mWatcherRegistered = true;
                    PolarClockWallpaper polarClockWallpaper = PolarClockWallpaper.this;
                    polarClockWallpaper.registerReceiver(this.mWatcher, polarClockWallpaper.mFilter, null, PolarClockWallpaper.this.mHandler);
                }
                Time time = new Time();
                this.mCalendar = time;
                time.setToNow();
            } else {
                if (this.mWatcherRegistered) {
                    this.mWatcherRegistered = false;
                    PolarClockWallpaper.this.unregisterReceiver(this.mWatcher);
                }
                PolarClockWallpaper.this.mHandler.removeCallbacks(this.mDrawClock);
            }
            drawFrame();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceChanged(SurfaceHolder holder, int format, int width, int height) {
            super.onSurfaceChanged(holder, format, width, height);
            drawFrame();
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceCreated(SurfaceHolder holder) {
            super.onSurfaceCreated(holder);
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onSurfaceDestroyed(SurfaceHolder holder) {
            super.onSurfaceDestroyed(holder);
            this.mVisible = false;
            PolarClockWallpaper.this.mHandler.removeCallbacks(this.mDrawClock);
        }

        @Override // android.service.wallpaper.WallpaperService.Engine
        public void onOffsetsChanged(float xOffset, float yOffset, float xStep, float yStep, int xPixels, int yPixels) {
            if (isPreview()) {
                return;
            }
            this.mOffsetX = xOffset;
            drawFrame();
        }

        /* JADX WARN: Removed duplicated region for block: B:19:0x01fe  */
        /*
            Code decompiled incorrectly, please refer to instructions dump.
            To view partially-correct add '--show-bad-code' argument
        */
        void drawFrame() {
            /*
                Method dump skipped, instructions count: 514
                To view this dump add '--comments-level debug' option
            */
            throw new UnsupportedOperationException("Method not decompiled: com.reandroid.wallpaper.polarclock.PolarClockWallpaper.ClockEngine.drawFrame():void");
        }
    }
}
