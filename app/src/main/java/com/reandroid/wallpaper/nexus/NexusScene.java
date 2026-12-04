package com.reandroid.wallpaper.nexus;

import android.opengl.Matrix;

/**
 * Nexus 壁纸场景逻辑层（纯 Java，仅 Matrix.orthoM 用于投影矩阵）。
 * 负责脉冲状态管理、缩放适配、触摸注入。
 */
final class NexusScene {

    // 可配置参数（由 NexusSettings 提供）
    int MAX_PULSES;
    int MAX_EXTRAS;
    int PULSE_SIZE;
    int HALF_PULSE_SIZE;
    int GLOW_SIZE;
    int HALF_GLOW_SIZE;
    float SPEED;
    float SPEED_DELTA_MIN;
    float SPEED_DELTA_MAX;
    int TRAIL_SIZE;
    int MAX_DELAY;
    /** true = 脉冲尺寸随速度缩放（Nexus S）；false = 2009 原版固定尺寸。 */
    boolean PULSE_SCALING = true;

    // 背景网格适配：设置里的尺寸/速度按背景纹理像素理解，绘制前按背景在屏幕上的缩放换算。
    private int mBasePulseSize = 14;
    private int mBaseGlowSize = 64;
    private float mBaseSpeed = 0.2f;
    /** 背景纹理 1 像素对应多少模型单位。 */
    float GRID_SCALE = 1f;
    /** 背景网格一格（14 个纹理像素）对应的模型单位。 */
    float GRID_CELL = 14f;

    float GRID_OFFSET_X;
    float GRID_OFFSET_Y;

    // 纹理UV坐标数据（从raw加载）
    float[] mUv0;
    float[] mUv90;
    float[] mUv180;
    float[] mUv270;

    // 初始宽高（创建时的尺寸）
    int mInitialWidth;
    int mInitialHeight;
    // 世界坐标系X/Y轴缩放比例（适配屏幕尺寸）
    float mWorldScaleX = 1.0f;
    float mWorldScaleY = 1.0f;
    // 壁纸横向偏移量（多屏滑动时）
    float mXOffset;
    // 是否旋转（横屏/竖屏判断）
    boolean mRotate;
    // 壁纸显示模式（配色模式）
    int mMode;

    /** 配色模式:0 = 原版 4 色循环(默认);1-7 = 本项目加的单色;8 = 本项目加的 8 色"多彩"。 */
    static final int MODE_DEFAULT = 0;

    static final int MODE_MULTI = 8;

    // 投影矩阵（正交投影）
    final float[] mProjectionMatrix = new float[16];

    // 脉冲状态管理器
    final NexusPulseController mPulseController = new NexusPulseController();
    // 默认设置
    private final NexusSettings mDefaultSettings = NexusSettings.load(null);
    private android.content.SharedPreferences mPluginPrefs;

    void setPluginPrefs(android.content.SharedPreferences prefs) {
        mPluginPrefs = prefs;
    }

    NexusSettings loadSettings(android.content.res.Resources res) {
        return NexusSettings.load(res, mPluginPrefs);
    }

    /**
     * 构造方法
     * @param width 初始宽度
     * @param height 初始高度
     */
    NexusScene(int width, int height) {
        mInitialWidth = width;
        mInitialHeight = height;
    }

    /**
     * 应用设置
     * @param settings 设置对象
     */
    void applySettings(NexusSettings settings) {
        NexusSettings s = settings != null ? settings : mDefaultSettings;
        MAX_PULSES = s.maxPulses;
        MAX_EXTRAS = s.maxExtras;
        mBasePulseSize = s.pulseSize;
        mBaseGlowSize = s.glowSize;
        mBaseSpeed = s.speed;
        SPEED_DELTA_MIN = s.speedDeltaMin;
        SPEED_DELTA_MAX = s.speedDeltaMax;
        TRAIL_SIZE = s.trailSize;
        MAX_DELAY = s.maxDelay;
        PULSE_SCALING = s.pulseScaling;
        mPulseController.setPulseScaling(PULSE_SCALING);
        mMode = s.mode;
        // 默认模式沿用原版的 4 色循环;"多彩"(MODE_MULTI)是 8 色
        mPulseController.setPaletteSize(s.mode == MODE_MULTI ? 8 : 4);
        mPulseController.ensureCapacity(MAX_PULSES, MAX_EXTRAS);
        updateEffectiveMetrics();
    }

    /**
     * 背景网格信息由渲染器每帧算好后传进来：纹理像素到模型单位的比例，以及第一格相对
     * 绘制矩形原点的偏移。设置里的 14/64/40 都是背景纹理像素，乘上这个比例才能在
     * 高分屏上保持与背景格子同样大、且落在格线上。
     */
    void setBackgroundGrid(float cellScale, float offsetModelX, float offsetModelY) {
        if (cellScale <= 0f) {
            return;
        }
        GRID_SCALE = cellScale;
        GRID_CELL = 14f * cellScale;
        GRID_OFFSET_X = offsetModelX;
        GRID_OFFSET_Y = offsetModelY;
        updateEffectiveMetrics();
    }

    /** 把设置里的纹理像素尺寸/速度换算成模型单位。 */
    private void updateEffectiveMetrics() {
        PULSE_SIZE = Math.max(1, Math.round(mBasePulseSize * GRID_SCALE));
        HALF_PULSE_SIZE = PULSE_SIZE / 2;
        GLOW_SIZE = Math.max(1, Math.round(mBaseGlowSize * GRID_SCALE));
        HALF_GLOW_SIZE = GLOW_SIZE / 2;
        SPEED = mBaseSpeed * GRID_SCALE;
        mPulseController.setGrid(GRID_CELL, GRID_OFFSET_X, GRID_OFFSET_Y);
    }

    /**
     * 屏幕尺寸变化时更新缩放和投影
     * @param width 当前宽度
     * @param height 当前高度
     */
    void resize(int width, int height) {
        if (width > 0 && height > 0) {
            mWorldScaleX = (float) mInitialWidth / width;
            mWorldScaleY = (float) mInitialHeight / height;
            updateProjection(width, height);
        }
    }

    /**
     * 设置壁纸偏移量
     * @param xOffset 横向偏移比例
     */
    void setOffset(float xOffset) {
        mXOffset = xOffset;
    }

    /**
     * 更新正交投影矩阵
     * @param width 当前宽度
     * @param height 当前高度
     */
    void updateProjection(int width, int height) {
        if (width <= 0 || height <= 0) {
            return;
        }
        Matrix.orthoM(mProjectionMatrix, 0, 0, width, height, 0, -1f, 1f);
    }

    /**
     * 初始化脉冲数组
     * @param width 当前宽度
     * @param height 当前高度
     * @param nowMs 当前时间
     */
    void initPulses(int width, int height, long nowMs) {
        mPulseController.initPulses(
                MAX_PULSES,
                MAX_EXTRAS,
                width,
                height,
                PULSE_SIZE,
                SPEED_DELTA_MIN,
                SPEED_DELTA_MAX,
                MAX_DELAY,
                nowMs);
    }

    /**
     * 处理点击事件，添加额外脉冲
     * @param x 点击X坐标
     * @param y 点击Y坐标
     * @param nowMs 当前时间
     */
    void addTap(int x, int y, long nowMs) {
        mPulseController.addTap(x, y, MAX_EXTRAS, PULSE_SIZE, nowMs);
    }
}
