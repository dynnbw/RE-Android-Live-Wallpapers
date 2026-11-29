package com.reandroid.wallpaper.musicvis;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.Color;
import android.media.AudioManager;

import com.reandroid.plugin.ColorPrefs;

import java.util.function.BooleanSupplier;

/**
 * Abstract base for pure-logic music visualization scenes.
 * Contains shared AudioCapture lifecycle, HSL recolor state, and preference utilities.
 * Subclasses implement getAudioType() and getAudioCaptureSize().
 */
public abstract class AudioVisBase {

    protected Context mContext;
    protected int mWidth;
    protected int mHeight;

    // Audio
    protected AudioCapture mAudioCapture;
    protected int[] mVizData;
    protected int[] mAnalyzer;
    protected float[] mPcmSmoothed;
    protected int mFftSize = 512;
    protected boolean mFftSizeChanged;

    // Rendering mode
    protected boolean mUseTriangleStrip = true;
    protected boolean mHasPrefInit = false;
    /** 横向比例是否跟随屏幕短边（见 baseScale()）；false = AOSP 原版把“屏幕短边 = 480 行”写死。 */
    protected boolean mFitScreen = false;
    /** 幅度是否跟随系统音量；false = AOSP 的默认缩放模式，与加此设置之前的表现一致。 */
    protected boolean mFollowSystemVolume;

    // HSL recolor
    public boolean mRecolorEnabled;
    public boolean mRecolorDynamic;
    public float mHue;
    public float mSaturation = 1f;
    public float mBrightness = 1f;
    protected int mPrefHue;
    /** 取色器换算 HSV 的暂存数组(避免每帧分配,子类共用)。 */
    protected final float[] mHsvScratch = new float[3];

    public final float[] mBgColor = new float[3];

    // Shared prefs (injected by engine or read from default source)
    protected SharedPreferences mPluginPrefs;

    protected AudioVisBase(int width, int height, Context context) {
        mWidth = width;
        mHeight = height;
        mContext = context;
    }

    /**
     * Read common shared preferences into the HSL / render-mode fields.
     * Subclasses may call this from their own start() or readPrefs().
     */
    protected void readPrefs(SharedPreferences p) {
        mFftSize = safeParseInt(p.getString("musicvis_fft_size", "512"), 512);
        mUseTriangleStrip = p.getBoolean("musicvis_use_triangle_strip", true);
        mFitScreen = p.getBoolean("musicvis_fit_screen", false);
        mFollowSystemVolume = p.getBoolean(AudioCapture.PREF_FOLLOW_VOLUME, false);
        mRecolorEnabled = p.getBoolean("musicvis_recolor", false);
        mRecolorDynamic = "dynamic".equals(p.getString("musicvis_recolor_mode", "static"));
        // 取色器(颜色取代原来的 色调/饱和度/亮度 三个滑块):默认 #FF0000
        // 恰好等价于旧默认 hue=0 / saturation=1 / brightness=1,未设置该键时行为不变
        int recolorColor = ColorPrefs.getColor(p, "musicvis_recolor_color", 0xFFFF0000);
        Color.colorToHSV(recolorColor, mHsvScratch);
        mPrefHue = Math.round(mHsvScratch[0] / 360f * 255f);
        if (!mRecolorDynamic) {
            mHue = mHsvScratch[0] / 360f;
        }
        mSaturation = mHsvScratch[1];
        mBrightness = mHsvScratch[2];
        String hex = p.getString("musicvis_bg_color", "#000000");
        try {
            int c = Color.parseColor(hex);
            mBgColor[0] = Color.red(c) / 255f;
            mBgColor[1] = Color.green(c) / 255f;
            mBgColor[2] = Color.blue(c) / 255f;
        } catch (Exception e) {
            mBgColor[0] = mBgColor[1] = mBgColor[2] = 0f;
        }
    }

    // ---- utility methods ----

    protected static int safeParseInt(String s, int def) {
        try {
            return Integer.parseInt(s);
        } catch (Exception e) {
            return def;
        }
    }

    protected static int safeGetInt(SharedPreferences p, String k, int d) {
        try {
            return p.getInt(k, d);
        } catch (ClassCastException e) {
            return d;
        }
    }

    /** 字符串偏好读取: 旧版本可能把它存成了别的类型, 此时退回默认值。 */
    protected static String safeGetString(SharedPreferences p, String k, String d) {
        try {
            return p.getString(k, d);
        } catch (ClassCastException e) {
            Object stored = p.getAll().get(k);
            return stored != null ? String.valueOf(stored) : d;
        }
    }

    /**
     * 横向比例基准：每个模型单位占多少归一化宽度。
     *
     * <p>AOSP 原版把「屏幕短边 = 480 行」写死了：{@code 0.004165f ≈ 2/480}，于是竖屏恒有约 480 条可见，
     * 其余约 544 条落在视口外
     *
     * <p>打开「适应屏幕」后改成 {@code 2 / min(短边像素, 1024)}：每个采样约占 1 物理像素，
     * 屏幕上放得下多少采样就显示多少 —— 短边 ≥ 1024 的机型上 1024 条全部可见；
     * 短边 480 的屏仍等于原版（0.004165）；短边 < 1024 时每条仍 ≥ 1 像素，不会出现摩尔纹。
     */
    protected float baseScale() {
        if (!mFitScreen) {
            return 0.004165f;
        }
        return 2f / Math.min(Math.min(mWidth, mHeight), 1024);
    }

    // ---- lifecycle ----

    /**
     * 建采集并带上全部「共用的采集设置」。
     *
     * <p>各子类都在自己的 start() 里建采集，走这一个口子是为了新加采集项时只改这里，
     * 不必回头逐个补（漏掉的那个会静默地不生效）。
     */
    protected AudioCapture createAudioCapture(int type, int size) {
        AudioCapture capture = new AudioCapture(type, size);
        capture.setVolumeGainSource(volumeGainSource(mContext, () -> mFollowSystemVolume));
        return capture;
    }

    /**
     * 「跟随系统音量」的增益来源。关着（或拿不到 AudioManager）就恒返回 1，即不缩放。
     *
     * <p>映射走 {@link AudioCapture#gainForVolume} —— 关键是**档位比例**而非物理响度。
     */
    static AudioCapture.VolumeGainSource volumeGainSource(
            final Context context, final BooleanSupplier enabled) {
        return () -> {
            if (context == null || !enabled.getAsBoolean()) {
                return 1f;
            }
            AudioManager audio = (AudioManager) context.getSystemService(Context.AUDIO_SERVICE);
            if (audio == null) {
                return 1f;
            }
            return AudioCapture.gainForVolume(
                    audio.getStreamVolume(AudioManager.STREAM_MUSIC),
                    audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC));
        };
    }

    /**
     * 当前幅度增益（1 = 不缩放）。渲染端把它乘到**自己那个域**上 ——
     * 幅度驱动的画面乘在幅度上，平方过的分析值（{@code mAnalyzer}）乘在分析值上。
     */
    protected float volumeGain() {
        AudioCapture capture = mAudioCapture;
        if (capture == null) {
            return 1f;
        }
        // 采集也可能由别处直接 new 出来（换 FFT 尺寸那条路就是），那种绕开
        // createAudioCapture 的采集没有来源 —— 在这里现接上，免得设置静默失效。
        if (!capture.hasVolumeGainSource()) {
            capture.setVolumeGainSource(volumeGainSource(mContext, () -> mFollowSystemVolume));
        }
        return capture.getVolumeGain();
    }

    public void start() {}

    public void stop() {}

    public void release() {
        if (mAudioCapture != null) {
            mAudioCapture.release();
            mAudioCapture = null;
        }
    }

    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {}

    public void setPluginPrefs(SharedPreferences p) {
        mPluginPrefs = p;
        if (p != null) {
            readPrefs(p);
        }
    }

    // ---- abstract ----

    /** @return AudioCapture.TYPE_PCM or TYPE_FFT */
    protected abstract int getAudioType();

    /** @return desired capture size in samples */
    protected abstract int getAudioCaptureSize();
}
