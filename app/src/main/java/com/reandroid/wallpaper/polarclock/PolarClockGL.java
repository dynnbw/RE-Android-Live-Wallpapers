package com.reandroid.wallpaper.polarclock;

import android.content.Context;
import android.content.SharedPreferences;
import android.content.res.XmlResourceParser;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.text.format.Time;
import android.util.Log;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.GLESWallpaper;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import com.reandroid.wallpaper.polarclock.PolarClockWallpaper;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.TimeZone;

/* loaded from: classes.dex */
public class PolarClockGL extends GLESScene implements SharedPreferences.OnSharedPreferenceChangeListener {
    private static final int CAP_SEGMENTS = 16;
    private static final float DEFAULT_RING_THICKNESS = 24.0f;
    private static final float LARGE_GAP = 38.0f;
    private static final float LARGE_RING_THICKNESS = 32.0f;
    private static final float MEDIUM_RING_THICKNESS = 16.0f;
    private static final float SMALL_GAP = 14.0f;
    private static final float SMALL_RING_THICKNESS = 8.0f;
    private static final String TAG = "PolarClockGL";
    private Time mCalendar;
    private int mColorHandle;
    private boolean mGlInitialized;
    private int mMatrixHandle;
    private final float[] mModelMatrix;
    private final float[] mMvpMatrix;
    private float mOffsetX;
    private PolarClockWallpaper.ClockPalette mPalette;
    private final HashMap<String, PolarClockWallpaper.ClockPalette> mPalettes;
    private int mPositionHandle;
    private SharedPreferences mPrefs;
    private int mProgram;
    private final float[] mProjectionMatrix;
    private boolean mShowSeconds;
    private boolean mVariableLineWidth;

    private float[] colorToRgba(int i) {
        return new float[]{((i >> 16) & 255) / 255.0f, ((i >> 8) & 255) / 255.0f, (i & 255) / 255.0f, ((i >> 24) & 255) / 255.0f};
    }

    public PolarClockGL(int i, int i2) {
        super(i, i2);
        this.mPalettes = new HashMap<>();
        this.mShowSeconds = true;
        this.mVariableLineWidth = true;
        this.mOffsetX = 0.0f;
        this.mProjectionMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMvpMatrix = new float[16];
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
        if (this.mResources == null) {
            return;
        }
        this.mGlInitialized = false;
        loadPalettes();
        if (this.mPalette == null) {
            this.mPalette = PolarClockWallpaper.CyclingClockPalette.getFallback();
        }
        Context appContext = GLESWallpaper.getAppContext();
        if (appContext != null) {
            SharedPreferences sharedPreferences = appContext.getSharedPreferences(PolarClockWallpaper.SHARED_PREFS_NAME, 0);
            this.mPrefs = sharedPreferences;
            onSharedPreferenceChanged(sharedPreferences, null);
        }
        Time time = new Time(TimeZone.getDefault().getID());
        this.mCalendar = time;
        time.setToNow();
        if (this.mPreview) {
            this.mOffsetX = 0.5f;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        SharedPreferences sharedPreferences = this.mPrefs;
        if (sharedPreferences != null) {
            sharedPreferences.registerOnSharedPreferenceChangeListener(this);
            onSharedPreferenceChanged(this.mPrefs, null);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        SharedPreferences sharedPreferences = this.mPrefs;
        if (sharedPreferences != null) {
            sharedPreferences.unregisterOnSharedPreferenceChangeListener(this);
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        this.mGlInitialized = false;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        GLES20.glViewport(0, 0, i, i2);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void setOffset(float f, float f2, int i, int i2) {
        if (this.mPreview) {
            return;
        }
        this.mOffsetX = f;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        if (this.mPalette == null) {
            return;
        }
        if (!this.mGlInitialized) {
            setupProgram();
            this.mGlInitialized = true;
        }
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        float[] colorToRgba = colorToRgba(this.mPalette.getBackgroundColor());
        GLES20.glClearColor(colorToRgba[0], colorToRgba[1], colorToRgba[2], colorToRgba[3]);
        GLES20.glClear(16384);
        GLES20.glUseProgram(this.mProgram);
        GLES20.glDisable(2929);
        GLES20.glDisable(2884);
        GLES20.glEnable(3042);
        GLES20.glBlendFunc(770, 771);
        Matrix.orthoM(this.mProjectionMatrix, 0, 0.0f, this.mWidth, this.mHeight, 0.0f, -1.0f, 1.0f);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, this.mWidth * (1.0f - (this.mPreview ? 0.5f : this.mOffsetX)), this.mHeight * 0.5f, 0.0f);
        Matrix.rotateM(this.mModelMatrix, 0, -90.0f, 0.0f, 0.0f, 1.0f);
        if (this.mHeight < this.mWidth) {
            Matrix.scaleM(this.mModelMatrix, 0, 0.9f, 0.9f, 1.0f);
        }
        Matrix.multiplyMM(this.mMvpMatrix, 0, this.mProjectionMatrix, 0, this.mModelMatrix, 0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMvpMatrix, 0);
        this.mCalendar.set(j);
        this.mCalendar.normalize(false);
        float f = DEFAULT_RING_THICKNESS;
        float min = (Math.min(this.mWidth, this.mHeight) * 0.5f) - DEFAULT_RING_THICKNESS;
        if (this.mShowSeconds) {
            float f2 = (j % 60000) / 60000.0f;
            setColor(this.mPalette.getSecondColor(f2));
            if (this.mVariableLineWidth) {
                f = SMALL_RING_THICKNESS;
            }
            drawRingArc(min, f, f2);
        }
        float f3 = min - (f + SMALL_GAP);
        float f4 = (((this.mCalendar.minute * 60.0f) + this.mCalendar.second) % 3600.0f) / 3600.0f;
        setColor(this.mPalette.getMinuteColor(f4));
        boolean z = this.mVariableLineWidth;
        float f5 = MEDIUM_RING_THICKNESS;
        if (z) {
            f = MEDIUM_RING_THICKNESS;
        }
        drawRingArc(f3, f, f4);
        float f6 = f3 - (f + SMALL_GAP);
        float f7 = (((this.mCalendar.hour * 60.0f) + this.mCalendar.minute) % 1440.0f) / 1440.0f;
        setColor(this.mPalette.getHourColor(f7));
        boolean z2 = this.mVariableLineWidth;
        float f8 = LARGE_RING_THICKNESS;
        if (z2) {
            f = LARGE_RING_THICKNESS;
        }
        drawRingArc(f6, f, f7);
        float f9 = f6 - (LARGE_GAP + f);
        float actualMaximum = (this.mCalendar.monthDay - 1) / (this.mCalendar.getActualMaximum(4) - 1);
        setColor(this.mPalette.getDayColor(actualMaximum));
        if (!this.mVariableLineWidth) {
            f5 = f;
        }
        drawRingArc(f9, f5, actualMaximum);
        float f10 = f9 - (SMALL_GAP + f5);
        float f11 = this.mCalendar.month / 11.0f;
        setColor(this.mPalette.getMonthColor(f11));
        if (!this.mVariableLineWidth) {
            f8 = f5;
        }
        drawRingArc(f10, f8, f11);
    }

    @Override // android.content.SharedPreferences.OnSharedPreferenceChangeListener
    public void onSharedPreferenceChanged(SharedPreferences sharedPreferences, String str) {
        if (this.mPalettes.isEmpty()) {
            loadPalettes();
        }
        if (str == null || "show_seconds".equals(str)) {
            this.mShowSeconds = sharedPreferences.getBoolean("show_seconds", true);
        }
        if (str == null || "variable_line_width".equals(str)) {
            this.mVariableLineWidth = sharedPreferences.getBoolean("variable_line_width", true);
        }
        if (str == null || "palette".equals(str)) {
            PolarClockWallpaper.ClockPalette clockPalette = this.mPalettes.get(sharedPreferences.getString("palette", ""));
            if (clockPalette != null) {
                this.mPalette = clockPalette;
            } else if (this.mPalette == null) {
                this.mPalette = PolarClockWallpaper.CyclingClockPalette.getFallback();
            }
        }
    }

    private void loadPalettes() {
        PolarClockWallpaper.ClockPalette parseXmlPaletteTag;
        if (this.mResources == null) {
            return;
        }
        XmlResourceParser xml = this.mResources.getXml(R.xml.polar_clock_palettes);
        try {
            try {
                for (int eventType = xml.getEventType(); eventType != 1; eventType = xml.next()) {
                    if (eventType == 2) {
                        if ("palette".equals(xml.getName()) && (parseXmlPaletteTag = PolarClockWallpaper.ClockPalette.parseXmlPaletteTag(xml)) != null && parseXmlPaletteTag.getId() != null) {
                            this.mPalettes.put(parseXmlPaletteTag.getId(), parseXmlPaletteTag);
                        }
                    }
                }
            } catch (Exception e) {
                Log.e(TAG, "加载调色板失败", e);
            }
        } finally {
            xml.close();
        }
    }

    private void setupProgram() {
        String readRawText = RawResourceLoader.readRawText(this.mResources, R.raw.polarclock_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mResources, R.raw.polarclock_fs);
        int loadShader = loadShader(35633, readRawText);
        int loadShader2 = loadShader(35632, readRawText2);
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(this.mProgram, loadShader2);
        GLES20.glLinkProgram(this.mProgram);
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
    }

    private int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        return glCreateShader;
    }

    private void setColor(int i) {
        float[] colorToRgba = colorToRgba(i);
        GLES20.glUniform4f(this.mColorHandle, colorToRgba[0], colorToRgba[1], colorToRgba[2], colorToRgba[3]);
    }

    private void drawRingArc(float f, float f2, float f3) {
        if (f3 <= 0.0f) {
            return;
        }
        float min = Math.min(1.0f, f3);
        int max = Math.max(2, (int) (360.0f * min));
        float f4 = 0.5f * f2;
        float f5 = f + f4;
        float f6 = f - f4;
        int i = (max + 1) * 2;
        FloatBuffer createBuffer = createBuffer(i * 2);
        double d = min;
        Double.isNaN(d);
        float f7 = (float) (d * 6.283185307179586d);
        int i2 = 0;
        while (i2 <= max) {
            double d2 = (i2 / max) * f7;
            int i3 = max;
            float cos = (float) Math.cos(d2);
            float sin = (float) Math.sin(d2);
            createBuffer.put(f5 * cos);
            createBuffer.put(f5 * sin);
            createBuffer.put(cos * f6);
            createBuffer.put(sin * f6);
            i2++;
            max = i3;
        }
        createBuffer.position(0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 2, 5126, false, 0, (Buffer) createBuffer);
        GLES20.glDrawArrays(5, 0, i);
        if (min < 0.999f) {
            drawCap(f, f2, 0.0f);
            drawCap(f, f2, f7);
        }
    }

    private void drawCap(float f, float f2, float f3) {
        float f4 = f2 * 0.5f;
        double d = f3;
        float cos = ((float) Math.cos(d)) * f;
        float sin = ((float) Math.sin(d)) * f;
        FloatBuffer createBuffer = createBuffer(36);
        createBuffer.put(cos);
        createBuffer.put(sin);
        for (int i = 0; i <= 16; i++) {
            double d2 = i / MEDIUM_RING_THICKNESS;
            Double.isNaN(d2);
            double d3 = (float) (d2 * 6.283185307179586d);
            createBuffer.put((((float) Math.cos(d3)) * f4) + cos);
            createBuffer.put((((float) Math.sin(d3)) * f4) + sin);
        }
        createBuffer.position(0);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 2, 5126, false, 0, (Buffer) createBuffer);
        GLES20.glDrawArrays(6, 0, 18);
    }

    private FloatBuffer createBuffer(int i) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(i * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        return allocateDirect.asFloatBuffer();
    }
}
