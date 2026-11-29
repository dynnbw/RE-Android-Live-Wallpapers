/*
 * Copyright (C) 2009 The Android Open Source Project
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *      http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package com.reandroid.wallpaper.fall;

import android.content.SharedPreferences;
import android.opengl.Matrix;
import android.util.Log;

import com.reandroid.settings.WallpaperSettings;
import com.reandroid.utils.MathUtils;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

final class FallScene {
    private static final String TAG = "FallScene";

    static final int DEFAULT_LEAVES_COUNT = 14;
    static final int DEFAULT_RANDOM_DROPS = 10;
    static final float LEAF_SIZE = 0.55f;
    private static final int MESH_RESOLUTION = 48;

    /**
     * 世界尺寸：**定值**，不随屏幕变。
     *
     * <p>取自 AOSP 原版 {@code fall.rs} —— 真实尺寸被原作者注释掉了：
     * <pre>
     *   float width  = 2;      //g_glWidth;
     *   float height = 3.333;  //g_glHeight;
     * </pre>
     * 世界恒为 2 × 3.333（长宽比 0.6），屏幕差异靠"铺满 + 裁切"适配，**永不拉伸**。
     * 移植时这里被换成了 {@code 2*height/width}，世界形状跟着设备走，背景于是被拉伸。
     */
    private static final float WORLD_HEIGHT = 3.333f;

    /** 世界宽度恒为 ±1（即宽 2）。 */
    private static final float WORLD_HALF_WIDTH = 1.0f;

    private static final int DEFAULT_WATER_MESH_DROPS = 10;
    // Drop array sized dynamically — no hard limit

    static final class Leaf {
        float x;
        float y;
        float scale;
        float angle;
        float spin;
        float altitude;
        float deltaX;
        float deltaY;
        int leafTextureIndex;
        boolean rippled;

        void init(Random random, int leafTexCount, boolean startAboveWater, float glHeight) {
            leafTextureIndex = random.nextInt(Math.max(1, leafTexCount));
            // x 的参考空间恒为 ±1（正交投影的 left/right 不随屏幕变），所以 ±2 是对的；
            // y 会随屏幕变（glHeight = 2*h/w），必须用真值。
            x = (random.nextFloat() - 0.5f) * 4.0f;
            y = (random.nextFloat() - 0.5f) * glHeight;
            scale = 0.4f + random.nextFloat() * 0.1f;
            angle = random.nextFloat() * 360.0f;
            spin = (random.nextFloat() - 0.5f) * 0.016f;
            altitude = startAboveWater ? 0.7f : -1.0f;
            deltaX = (random.nextFloat() - 0.5f) * 0.02f;
            deltaY = -(0.036f + random.nextFloat() * 0.008f);
            rippled = !startAboveWater;
        }
    }

    static final class Drop {
        float ampS;
        float ampE;
        float spread;
        float x;
        float y;
        /**
         * 这次扰动的强度（0..1）。**只给蓝藻看，不影响波纹本身** ——
         * 波纹的振幅仍然是写死的，观感与加蓝藻之前逐像素一致。
         *
         * <p>它存在的理由：文献里甲藻是"过阈值才闪、亮度约 ∝ 强度^1.9"，
         * 而所有触摸原本都是同一个振幅，阈值就退化成开关。有了强度差异，那套才成立。
         */
        float power;

        void init() {
            ampS = 0.0f;
            ampE = 0.0f;
            spread = 1.0f;
            power = 0.0f;
        }

        void updateLegacy(float dt) {
            if (ampS > 0.0f) {
                spread += 30.0f * dt;
                ampE = ampS * (float) Math.exp(-0.02f * spread) / (1.0f + 0.01f * spread);
            }
        }

        void activateLegacy(float meshX, float meshY, float amplitude, float power) {
            x = meshX;
            y = meshY;
            ampS = amplitude;
            spread = 0.0f;
            ampE = amplitude;
            this.power = power;
        }
    }

    static final class SceneData {
        private final float[] projectionMatrix = new float[16];
        private final float[] viewMatrix = new float[16];
        private Leaf[] leaves;
        private float[] waterMeshVertices;
        private float[] waterMeshTexCoords;
        private short[] waterMeshIndices;
        private int waterMeshVertexCount;
        private int waterMeshIndexCount;
        private float xOffset = 0.5f;

        // GPU-computed ripple: per-drop (x, y, ampE, spread), dynamically sized
        private float[] dropData = new float[0];
        /** 每次扰动的强度，与 {@link #dropData} 一一对应（蓝藻用）。 */
        private float[] algaePower = new float[0];
        /**
         * 每个波纹在**世界**坐标里的位置，与 {@link #algaePower} 一一对应（每波纹 2 个）。
         *
         * <p>叶子用的是世界坐标，而 {@code u_drop} 存的是网格坐标 —— 这里先换好，
         * 免得着色器里再塞 meshScale / halfH / offset 四个 uniform。
         */
        private float[] algaeWorld = new float[0];

        private int activeDropCount;
        private float glHeight;
        private float bgScale;
        private float meshScaleX;
        private float meshScaleY;
        private float dxMul;
        private int rotate;

        float[] getProjectionMatrix() {
            return projectionMatrix;
        }

        float[] getViewMatrix() {
            return viewMatrix;
        }

        Leaf[] getLeaves() {
            return leaves;
        }

        float[] getWaterMeshVertices() {
            return waterMeshVertices;
        }

        float[] getWaterMeshTexCoords() {
            return waterMeshTexCoords;
        }

        short[] getWaterMeshIndices() {
            return waterMeshIndices;
        }

        int getWaterMeshVertexCount() {
            return waterMeshVertexCount;
        }

        int getWaterMeshIndexCount() {
            return waterMeshIndexCount;
        }

        float getXOffset() {
            return xOffset;
        }

        float[] getDropData() {
            return dropData;
        }

        float[] getAlgaePower() {
            return algaePower;
        }

        float[] getAlgaeWorld() {
            return algaeWorld;
        }

        int getActiveDropCount() {
            return activeDropCount;
        }

        float getGlHeight() {
            return glHeight;
        }

        float getBgScale() {
            return bgScale;
        }

        float getMeshScaleX() {
            return meshScaleX;
        }

        float getMeshScaleY() {
            return meshScaleY;
        }

        float getDxMul() {
            return dxMul;
        }

        int getRotate() {
            return rotate;
        }
    }

    private final Random mRandom = new Random();
    private final SceneData mSceneData = new SceneData();

    private int mWidth;
    private int mHeight;
    private long mLastTimeMs;
    private float mDeltaTime;
    private int mLeafCount = DEFAULT_LEAVES_COUNT;
    private int mLastLeafCount = DEFAULT_LEAVES_COUNT;
    private int mLeafTextureCount = DEFAULT_LEAVES_COUNT;
    private int mRotate = 0;
    private int mMeshWidth;
    private int mMeshHeight;
    /**
     * 可见高度（正交投影的上下跨度）。定值，见 {@link #worldHeight()}。
     *
     * <p>默认值只在 resize() 之前被读到，作用是不让初值为 0，
     * **不是可以照抄的目标值**。
     */
    private float mGlHeight = WORLD_HEIGHT;

    /** 当前屏幕上可见的世界半宽/半高。铺满+裁切之后它与世界半宽/半高不一定相等。 */
    private float mVisibleHalfW = WORLD_HALF_WIDTH;

    private float mVisibleHalfH = WORLD_HEIGHT * 0.5f;
    private float mBackgroundScale = 0.75f;
    private Drop[] mDrops;
    private Drop[] mWaterDrops;
    private int mWaterDropCount = DEFAULT_WATER_MESH_DROPS;
    private int mLastWaterDropCount = DEFAULT_WATER_MESH_DROPS;
    private boolean mInitialized = false;
    private boolean mMeshBuffersDirty = true;
    private boolean mWaterTexCoordsDirty = true;
    private float[] mVkLeafData = new float[0];
    private int mVkLeafFloatCount = 0;
    private volatile SharedPreferences mPrefs;

    /** 日夜变换：按当前时刻在四条天空色带之间插值。见 {@link FallDayNightSystem}。 */
    private final FallDayNightSystem mDayNightSystem = new FallDayNightSystem();
    /** 预览模式（把一天压进 {@link #PREVIEW_CYCLE_MS}）。 */
    private boolean mIsPreview;
    /**
     * 本帧天空发光体的权重（0 = 不画）。
     *
     * <p>GL 侧还要再乘一档峰值亮度（辉光开着是远大于 1 的 HDR 值，关着则压在 1 以下）。
     */
    private float mEmitterWeight;
    /** 本帧落叶的染色目标色。逐帧算一次，别每片叶子算一遍。 */
    private final float[] mLeafTint = {1.0f, 1.0f, 1.0f};
    /** 本帧落叶染色强度（0 = 原样）。 */
    private float mLeafTintAmount;
    /** 本帧落叶的明度缩放（1 = 原样）。夜里靠它变暗。 */
    private float mLeafTintValue = 1.0f;
    /** 本帧夜空星星的可见度（0 = 不画）。 */
    private float mStarAmount;
    /** 本帧蓝藻生物光的可见度（0 = 不画）。 */
    private float mAlgaeAmount;
    /**
     * 预览把一整天压进这么长。与 grass 取同一个值 —— 两款壁纸的预览节奏应当一致。
     */
    private static final long PREVIEW_CYCLE_MS = 30000L;

    FallScene(int width, int height) {
        mWidth = width;
        mHeight = height;
        mLastTimeMs = System.currentTimeMillis();
        // Defer prepareNonGLResources() to first update() so setPluginPrefs() is available
    }

    /** Called by FallGL.start() or first update() to initialize non-GL resources. */
    void ensureResources() {
        prepareNonGLResources();
    }

    /**
     * 预览模式（设置页里把一天压进 {@value #PREVIEW_CYCLE_MS} 毫秒）。
     *
     * <p>不这么做的话，设置页预览永远停在"现在"这一刻 —— 想看夜晚就得等到晚上。
     */
    void setPreview(boolean preview) {
        mIsPreview = preview;
        mDayNightSystem.setPreview(preview);
    }

    /**
     * 落叶落水那一下的扰动强度。
     *
     * <p>刚好在 {@link #ALGAE_THRESHOLD}（0.20）之上、远低于轻点（0.5）与快划（1.0）——
     * 所以叶子入水会有反应，但响应曲线把它压到最弱的一档，被人手搅起来的那圈才是主角。
     */
    private static final float LEAF_DROP_POWER = 0.3f;

    // ---- 蓝藻：着色器与逐叶受光**共用**的常量 ----
    //
    // 两份代码必须用同一套，否则"叶子被照亮"会和"水里那一圈光"对不上。
    // 放在场景侧（逻辑归 Scene，渲染归 GL），FallGL 引用这里的值去设 uniform。

    /**
     * 触发阈值。**要低于落叶入水那一档（0.3）** —— 自动产生的波纹也该有反应，
     * 只是响应曲线让它更弱。梯度：落叶 0.3 < 轻点 0.5 < 快划 1.0。
     */
    static final float ALGAE_THRESHOLD = 0.20f;
    /**
     * 闪光贴在波前后面多宽（网格单位）。spread 每秒走 30 单位，所以约 0.1 秒。
     *
     * <p>**这个值就是环的宽度。** 收到 3 之前是 5，上机看环太胖、不像环。
     * 顺带也更接近实测：甲藻的闪光只有 50~150ms，5 单位那版是 0.17 秒，偏长。
     *
     * <p>还想更细就继续调小；再往细里走要靠辉光的半径一起收，否则光晕会把环糊胖。
     */
    static final float ALGAE_BAND = 3.0f;
    /**
     * 蓝藻打在叶子上的**光色**（增益已经乘进去）。
     *
     * <p>片元里是 {@code rgb *= (1 + uLightColor * band * above)} —— 所以这几个数
     * 直接就是"照亮时各通道能提亮多少"。蓝远大于红，叶子才会偏蓝。
     *
     * <p>比水里的 low/high 更中性一点，免得把叶色整片染死。
     */
    static final float[] LEAF_LIGHT_COLOR = {0.55f, 1.05f, 1.75f};
    /**
     * 峰值亮度。
     *
     * <p>**最亮处是刻意过曝的。** 蓝眼泪的照片里最亮处本来就是白的，所以峰值要推进截断区：
     * 蓝色通道先被截成 1，亮度再往上顶，最后读作"白得发亮、边缘一圈蓝"。
     *
     * <p>（这与**白色发光体**那边是相反的取舍：那个的峰值压到 1 附近是为了保住黄色。
     * 这里保住的是"过曝"本身。）
     */
    static final float ALGAE_GAIN = 4.0f;
    /**
     * 噪声贴图每铺满一次覆盖多少网格单位。
     *
     * <p>颗粒**必须用有机的团状噪声**，不能用方格哈希 —— 第一版是
     * {@code hash21(floor(uv * 密度))}，上机看是"一片细密的均匀点子糊在屏幕上"。
     * 贴图取自本项目 magicsmoke 壁纸的 noise2.png。这个值越小颗粒越细。
     *
     * <p>**16 是照着参考那边的密度定的。** 它那几层在整个屏幕宽度上只铺
     * 1.05~1.47 次，而 6 网格单位等于铺 8.3 次 —— 密太多，同形重复一眼可见。
     * 16 对应约 3 次，配合多层错开的旋转。想更细就调小，想更团就调大。
     */
    static final float ALGAE_NOISE_TILE = 16.0f;
    /**
     * 亮弧场的尺度：方向坐标乘它再去采噪声。**与波纹大小无关。**
     *
     * <p>同一时刻沿波前只有一部分细胞在闪 —— 每个细胞的阈值不同（文献里的 "cell anxiety"），
     * 触发时刻也就各不相同，所以真实的光从来不是一整圈，而是几段亮弧。
     *
     * <p>取 0.28 是仿真定的：40 组随机种子里一圈得到 2~6 段弧、亮的比例 21%~76%
     * （中位 54%），**没有一次整圈全暗**。值越大弧段越多越碎。
     */
    static final float ALGAE_ARC_SCALE = 0.28f;
    /**
     * 一团藻的颜色范围（疏 → 密）。**算法取自 magicsmoke**：
     * 噪声亮度当密度，颜色在两端之间走，而不是"同一个颜色乘亮度"。
     *
     * <p>low 是稀疏处的深蓝（几乎融进夜色），high 是密集处的亮蓝白 ——
     * 于是每一团自带深浅，边缘偏深、中心偏亮。
     */
    static final float[] ALGAE_LOW = {0.03f, 0.07f, 0.42f};

    static final float[] ALGAE_HIGH = {0.12f, 0.38f, 1.00f};

    // ---- HDR + 辉光 ----
    //
    // ⚠ 阈值是**取舍**，不是硬约束。这套合成是 `场景 + 辉光`，加法、没有色调映射，
    // 屏幕在 1.0 截断。而白日天空最亮的一端本身就有约 0.93 —— 阈值只要低到
    // 能收到发光体，就必然也收到天空最亮的那一段。两者不可能干净分开。
    //
    // 曾经把阈值抬到 1.0 来求"辉光只来自发光体"，代价是发光体必须亮过 1，
    // 于是核心被压成一片平白、边界是一道圆弧硬边、颜色也读不出来。**那个取舍不划算。**
    // 现在两边一起降：阈值 0.80、发光体峰值压到 1 附近不再截断 ——
    // 颜色留得住，代价是天空最亮的那一小段也会带一点晕（参考图本来也有这层雾）。
    //
    // 取值是上机调下来的，观感不对就调这里。

    /** 亮度阈值。低于它的不发辉光。 */
    static final float GLOW_THRESHOLD = 0.80f;
    /**
     * 蓝藻亮起来时用的阈值。**低得多。**
     *
     * <p>蓝藻的光进不了亮部，原因有两层：一是它本来就不该把场景本身推到过曝
     * （那就变成一块死白），二是**蓝色是低明度色** ——
     * {@code lum = 0.299R + 0.587G + 0.114B}，一个蓝色通道已经满格的像素，
     * 明度也只有约 0.5，够不到 0.80。
     *
     * <p>所以解法是**把"选中谁"和"有多亮"分开**：阈值降下来负责选中，
     * 选出来的那部分再由 {@link #GLOW_STRENGTH_ALGAE} 放大到过曝 ——
     * 源头自己始终不过曝，但仍然有很强的辉光。
     *
     * <p>白天不能这么干：白日天空最亮端有 0.93，阈值一降整片都会进辉光。
     * 蓝藻只在夜里出现，所以这一档跟着蓝藻权重走，白天自动回到
     * {@link #GLOW_THRESHOLD}。
     */
    static final float GLOW_THRESHOLD_ALGAE = 0.30f;
    /** 阈值之上的过渡宽度。硬阈值会在光晕边缘留下可见的台阶。 */
    static final float GLOW_SOFT_KNEE = 0.25f;
    /**
     * 模糊半径（像素，半分辨率下）。光晕发硬/发窄先调它，不是加遍数。
     *
     * <p><b>想让它更黄就调这里，不是把发光体做大。</b> 亮的核在心里必定是白的
     * （要进辉光就得亮过阈值，亮过 1.0 就被截断成白），
     * 能读出颜色的只有核心外面那圈晕 —— 而这圈有多宽、多暖，全看模糊铺多开。
     * 把发光体做大只会把白色区域一起做大。
     *
     * <p><b>但这条有个上限，别贪。</b> 模糊是 5 抽头近似，抽头落在
     * ±1.38·半径 与 ±3.23·半径 处 —— 半径给到 18 时那是屏幕上 ±50px 与 ±116px，
     * 等于把同一张图在四个方向各叠了一份。**树冠的遮罩边缘对比度最高**，
     * 重影全部显在那里，树会被打成一片白色星芒，完全看不出是树。
     * 上机实测 18 就是这样，退回 9（与 grass 同档）后干净。
     * 真需要更宽的光晕，得给 GlowRenderer 加模糊遍数，而不是继续抬这个值。
     */
    static final float GLOW_RADIUS = 9.0f;
    /** 辉光叠加强度。 */
    static final float GLOW_STRENGTH = 0.70f;
    /**
     * 蓝藻亮起来时的叠加强度。**比白天高一档。**
     *
     * <p>配合 {@link #GLOW_THRESHOLD_ALGAE}：降阈值只是把蓝藻**选进**亮部，
     * 选进来的东西本身还是暗的，得在这里放大才有"发光"的样子。
     * 这就是"亮部单独加亮到过曝、而源头不过曝"的那一半。
     */
    static final float GLOW_STRENGTH_ALGAE = 0.85f;

    // ---- 天空里的发光体 ----

    /**
     * 屏幕 UV 上的位置（0,0 = 左下）。
     *
     * <p>放在上方是因为色场的浅色端在屏幕顶部 —— 见 {@code pond_sky_fields.txt}
     * 里每条色带的走向。摆低会和天空的明暗对不上，读起来像"光在水里"。
     */
    static final float EMITTER_X = 0.45f;
    /** 竖直位置（0 = 屏幕底、1 = 屏幕顶）。**上机调下来的，不是推导出来的。** */
    static final float EMITTER_Y = 0.6f;
    /**
     * 横向半轴，占**屏幕宽度**的比例。
     *
     * <p>纵向半轴不在这里 —— 它由这一个乘上 {@link #EMITTER_ASPECT} 再按屏幕长宽比折算，
     * 见 {@code drawWaterQuad}。**不能直接把这个值也当纵向的 UV 半径**：
     * UV 是逐轴归一化的，竖屏上 x 的 0.36 只有 389px，y 的 0.22 却有 528px，
     * 于是"横向的 UV 值更大"画出来反而是个**竖**椭圆 —— 上机就是这么栽的。
     */
    static final float EMITTER_HALF_W = 0.55f;
    /**
     * 纵向半轴 ÷ 横向半轴，**在屏幕上量**（&lt; 1 才是横扁的）。
     *
     * <p>参考图里这一团是横向跨开、扁的。
     */
    static final float EMITTER_ASPECT = 0.60f;
    /**
     * 黄白。**偏黄要够狠**：中心那一块必定被截断成纯白，
     * 能读出"黄"的只有它周围那一圈 —— 颜色本身不黄，整团就是白的。
     */
    static final float[] EMITTER_COLOR = {1.00f, 0.74f, 0.30f};
    /**
     * 峰值亮度。
     *
     * <p><b>与 {@link #GLOW_THRESHOLD} 是一对，改一个必须同时看另一个：</b>
     * 峰值在阈值之下 → 完全不发辉光；远在阈值之上 → 那一大片被屏幕截断成同一个白，
     * 平、没有颜色、边界是一道圆弧硬边。
     *
     * <p>上机实测过 6.0 与 3.5，两次都是后面那种。原因不是"太亮"那么简单：
     * 发光体中心那片天空本身已经有约 0.66，峰值一高，
     * "天空 + 发光体 > 1"的范围就覆盖整个 blob，颜色（黄）全部丢在截断里。
     *
     * <p>辉光关掉时**不画**（增益给 0）。不画而不是画暗一点：一个很亮的高斯斑
     * 没有辉光来收尾，看着就是一块糊在天空上的白渍，比不做还难看。
     */
    static final float EMITTER_GAIN = 1.5f;

    private float mLeafSizeMultiplier = 1.0f;
    private float mFallSpeedMultiplier = 1.0f;

    float getLeafSizeMultiplier() {
        return effectiveLeafSizeMultiplier();
    }

    /** 设置里的倍率 × 朝向补偿（竖屏时补偿恒为 1）。 */
    private float effectiveLeafSizeMultiplier() {
        return mLeafSizeMultiplier * leafOrientationScale();
    }

    /**
     * 实际会用到的叶子贴图数（绿叶开 20、关 14，见 prepareNonGLResources）。
     * GL 侧据此只加载需要的那几张，别把用不到的也传上显存。
     */
    int getLeafTextureCount() {
        return mLeafTextureCount;
    }

    /** Plugin path: use host-provided prefs instead of WallpaperSettings. */
    void setPluginPrefs(SharedPreferences prefs) {
        mPrefs = prefs;
        mLeafSizeMultiplier = prefs.getInt("fall_leaf_size", 100) / 100.0f;
        mFallSpeedMultiplier = prefs.getInt("fall_speed", 100) / 100.0f;
    }

    void setLeafTextureCount(int leafTextureCount) {
        if (leafTextureCount > 0) {
            mLeafTextureCount = leafTextureCount;
        }
    }

    void setOffset(float xOffset) {
        mSceneData.xOffset = xOffset;
    }

    /**
     * 按当前屏幕尺寸刷新朝向与世界高度。
     *
     * <p><b>世界高度恒按竖屏方向取</b>（长边 / 短边），横屏时靠
     * {@link #updateProjectionMatrix()} 把世界转 90° 摆正。于是竖屏和横屏的世界形状
     * 一致（约 2 × 3.8），叶片的**像素**尺寸与背景贴图的长宽比都不会变
     * —— 这正是"保留竖屏叶子大小"要的。
     *
     * <p>这里原先是三处赋值、两种公式：{@code resize()} 用 2*height/width（不交换），
     * {@code prepareNonGLResources()} 与 {@code addDrop()} 交换。竖屏下两者相等，
     * 横屏差 4.9 倍，谁最后写谁赢 —— 桌面是后者，于是世界被横向拉 4 倍。
     */
    private void updateOrientation() {
        mRotate = mWidth > mHeight ? 1 : 0;
        mGlHeight = WORLD_HEIGHT;
    }

    /**
     * 世界恒为 2 × {@link #WORLD_HEIGHT}，与屏幕无关。
     *
     * <p>屏幕比例由 {@link #updateProjectionMatrix()} 用"铺满 + 裁切"适配 ——
     * 被裁掉的是画面范围，不是比例。
     */
    static float worldHeight() {
        return WORLD_HEIGHT;
    }

    /**
     * 叶片的朝向补偿 —— 与波纹同一个系数，见 {@link #rippleScale()}。
     *
     * <p>两者本来各用各的（叶片按"短边/屏幕宽"、波纹按每世界单位像素），
     * 结果横屏叶子比竖屏小 25%。现在统一：同一个世界尺寸的东西，
     * 在两个朝向下都落在同样的物理尺寸上。竖屏恒为 1。
     */
    private float leafOrientationScale() {
        return rippleScale();
    }

    /**
     * 朝向系数：让世界尺寸的东西（叶片、波纹）**在两个朝向下落在同样的物理尺寸上**。
     * 竖屏恒为 1，方形屏幕也是 1。
     *
     * <p>屏幕尺寸 = 世界尺寸 × 每世界单位像素，而铺满 + 裁切之后每世界单位像素随朝向变
     * （本机横屏 1147、竖屏 720，差 1.59 倍）—— 同一张叶片、同一个波纹半径，横屏看着
     * 就大一半以上。
     *
     * <p>系数取"同一块屏幕竖过来时会是多少"与当前值的比，不含任何硬编码参考值。
     */
    private float rippleScale() {
        if (mWidth <= 0 || mHeight <= 0) {
            return 1.0f;
        }
        return pixelsPerWorldUnit(Math.min(mWidth, mHeight), Math.max(mWidth, mHeight))
                / pixelsPerWorldUnit(mWidth, mHeight);
    }

    /** 铺满 + 裁切之后，每世界单位对应多少像素（两轴相等）。 */
    private static float pixelsPerWorldUnit(int width, int height) {
        float screenAspect = (float) width / height;
        float worldAspect = (2.0f * WORLD_HALF_WIDTH) / WORLD_HEIGHT;
        float halfW =
                screenAspect < worldAspect ? WORLD_HEIGHT * 0.5f * screenAspect : WORLD_HALF_WIDTH;
        return width / (2.0f * halfW);
    }

    void resize(int width, int height) {
        mWidth = width;
        mHeight = height;
        updateOrientation();
        updateProjectionMatrix();
        createWaterMesh();
        mMeshBuffersDirty = true;
        mWaterTexCoordsDirty = true;
    }

    void update(long timeMs) {
        if (!mInitialized) {
            prepareNonGLResources();
        }

        long nowMs = System.currentTimeMillis();
        mDeltaTime = Math.min((nowMs - mLastTimeMs) * 0.001f, 0.2f);
        mLastTimeMs = nowMs;

        ensureWaterDropCount();
        updateDrops();
        updateLeaves();
        updateWaterMesh(nowMs);
        updateSkyWeights();
    }

    /**
     * 天空四条色带的权重。
     *
     * <p><b>开关关掉时一次天文计算都不做</b>——直接把权重钉在黄昏那一条上，
     * 连定位查询都不会发生。这是"基线不变"的兜底：关掉开关的画面与加这套之前逐位相同。
     *
     * <p>顺带算出本帧的蓝藻可见度 {@code mAlgaeAmount}：水面的光和叶子上的受光都乘它，
     * 所以两边的开关是同一个 —— 不存在"叶子亮着但水里没有"的中间态。
     */
    private void updateSkyWeights() {
        if (!isDayNightEnabled()) {
            // 关掉时：天空固定到用户选的那一档；叶子染色、星空、蓝藻、太阳光晕
            // 都按这一档算，等价于"手动指定当前时段"。
            mDayNightSystem.resetToSky(skyIndex());
        } else {
            mDayNightSystem.updateWeights(sceneClockMs());
        }
        float[] weights = mDayNightSystem.getWeights();
        mEmitterWeight = mDayNightSystem.emitterWeight();
        mLeafTintAmount = FallDayNightSystem.computeLeafTint(weights, mLeafTint);
        mLeafTintValue = FallDayNightSystem.computeLeafValue(weights);
        mStarAmount = mDayNightSystem.starAmount();
        mAlgaeAmount = mDayNightSystem.algaeAmount();
    }

    /**
     * 算日夜该用哪个时刻。
     *
     * <p>实机是真实时间；预览走压缩时间轴，否则设置页里根本等不到天黑。
     */
    private long sceneClockMs() {
        long realMs = System.currentTimeMillis();
        if (!mIsPreview) {
            return realMs;
        }
        return mDayNightSystem.compressedClockMs(realMs, PREVIEW_CYCLE_MS);
    }

    /** 天空色带权重 {@code [夜, 晨, 昏, 昼]}，恒和为 1。GL 侧每帧取一次。 */
    float[] getSkyWeights() {
        return mDayNightSystem.getWeights();
    }

    /** 本帧天空发光体的权重（0 = 不画，正午最大）。 */
    float getEmitterWeight() {
        return mEmitterWeight;
    }

    /** 本帧落叶染色目标色，长度 3。 */
    float[] getLeafTintRgb() {
        return mLeafTint;
    }

    /** 本帧落叶染色强度（0 = 保持原样）。 */
    float getLeafTintAmount() {
        return mLeafTintAmount;
    }

    /** 本帧落叶的明度缩放（1 = 保持原样）。 */
    float getLeafTintValue() {
        return mLeafTintValue;
    }

    /** 本帧夜空星星的可见度（0 = 不画）。 */
    float getStarAmount() {
        return mStarAmount;
    }

    /** 本帧蓝藻生物光的可见度（0 = 不画）。 */
    float getAlgaeAmount() {
        return mAlgaeAmount;
    }

    /** 不指定强度：按最弱处理（蓝藻那边）。波纹本身与以前完全一样。 */
    void addDrop(int x, int y) {
        addDrop(x, y, 1.0f);
    }

    /**
     * @param power 这次扰动的强度 0..1。**只影响蓝藻的闪光**，波纹的振幅不受它影响 ——
     *              波纹观感与加蓝藻之前逐像素一致。轻点弱、快划强。
     */
    void addDrop(int x, int y, float power) {
        // Lazy-init water drops on first touch (before first frame renders)
        if (mWaterDrops == null || mWaterDropCount <= 0) {
            mWaterDropCount = Math.max(1, getMaxDrops());
            mWaterDrops = new Drop[mWaterDropCount];
            for (int i = 0; i < mWaterDropCount; i++) {
                mWaterDrops[i] = new Drop();
                mWaterDrops[i].init();
            }
            if (mMeshWidth <= 1 || mMeshHeight <= 1) {
                updateOrientation();
                createWaterMesh();
            }
        }

        int minIndex = 0;
        float minAmp = Float.MAX_VALUE;
        for (int i = 0; i < mWaterDropCount; i++) {
            float score = mWaterDrops[i].ampE;
            if (score < minAmp) {
                minAmp = score;
                minIndex = i;
            }
        }

        /*
         * 像素 → 世界。必须按**可见**矩形换算：铺满 + 裁切之后，屏幕边缘对应的
         * 是 mVisibleHalfW/H，而不是世界半宽/半高。以前这里写死 ±1 与 ±glHeight/2，
         * 投影一改成裁切，横屏点击就整体偏掉了。
         */
        float posX = (((float) x / (float) mWidth) * 2.0f - 1.0f) * mVisibleHalfW;
        float posY = (1.0f - (float) y / (float) mHeight) * 2.0f * mVisibleHalfH - mVisibleHalfH;
        if (mRotate == 0) {
            posX += mSceneData.xOffset * 2.0f;
        }

        float scaleX = (mMeshWidth - 1) * 0.5f;
        float scaleY = (mMeshHeight - 1) * 0.5f;
        float dropX = (posX + 1.0f) * scaleX;
        float dropY = ((posY / (mGlHeight * 0.5f)) + 1.0f) * scaleY;

        Drop drop = mWaterDrops[minIndex];
        drop.activateLegacy(dropX, dropY, 1.2f, MathUtils.clamp(power, 0.0f, 1.0f));
        mWaterTexCoordsDirty = true;
    }

    SceneData getSceneData() {
        return mSceneData;
    }

    float[] buildLeafDataForVK() {
        Leaf[] leaves = mSceneData.leaves;
        int leafCount = leaves != null ? leaves.length : 0;
        int required = leafCount * 6;
        if (required <= 0) {
            mVkLeafFloatCount = 0;
            return mVkLeafData;
        }
        if (mVkLeafData.length < required) {
            mVkLeafData = new float[required];
        }
        for (int i = 0; i < leafCount; i++) {
            Leaf leaf = leaves[i];
            int base = i * 6;
            mVkLeafData[base] = leaf.x;
            mVkLeafData[base + 1] = leaf.y;
            mVkLeafData[base + 2] = leaf.scale * effectiveLeafSizeMultiplier();
            mVkLeafData[base + 3] = leaf.angle;
            mVkLeafData[base + 4] = leaf.altitude;
            mVkLeafData[base + 5] = leaf.leafTextureIndex;
        }
        mVkLeafFloatCount = required;
        return mVkLeafData;
    }

    int getVKLeafCount() {
        return mVkLeafFloatCount / 6;
    }

    boolean consumeMeshBufferRebuildRequested() {
        boolean value = mMeshBuffersDirty;
        mMeshBuffersDirty = false;
        return value;
    }

    boolean consumeWaterTexCoordsDirty() {
        boolean value = mWaterTexCoordsDirty;
        mWaterTexCoordsDirty = false;
        return value;
    }

    private void prepareNonGLResources() {
        if (mInitialized) {
            return;
        }
        mInitialized = true;
        // 叶子按 glHeight 布点，必须先把朝向定下来
        updateOrientation();

        mLeafTextureCount = isGreenLeaves() ? 20 : 14;
        mLeafCount = getLeafCount();
        mLastLeafCount = mLeafCount;
        mSceneData.leaves = new Leaf[mLeafCount];
        for (int i = 0; i < mLeafCount; i++) {
            mSceneData.leaves[i] = new Leaf();
            mSceneData.leaves[i].init(mRandom, mLeafTextureCount, false, mGlHeight);
        }

        mDrops = new Drop[DEFAULT_RANDOM_DROPS];
        for (int i = 0; i < DEFAULT_RANDOM_DROPS; i++) {
            mDrops[i] = new Drop();
            mDrops[i].init();
        }

        mWaterDropCount = Math.max(1, getMaxDrops());
        mLastWaterDropCount = mWaterDropCount;
        mWaterDrops = new Drop[mWaterDropCount];
        for (int i = 0; i < mWaterDropCount; i++) {
            mWaterDrops[i] = new Drop();
            mWaterDrops[i].init();
        }

        createWaterMesh();
        Matrix.setLookAtM(mSceneData.viewMatrix, 0, 0, 0, 1, 0, 0, 0, 0, 1, 0);
        updateProjectionMatrix();
        Log.d(TAG, "FallScene 初始化完成");
    }

    /**
     * 把定值世界映射到屏幕：**铺满 + 裁切**，两轴每世界单位对应的像素恒相等。
     *
     * <p>世界长宽比是 0.6，屏幕几乎不会正好相等，于是取"能盖住屏幕的最大矩形"：
     * 屏幕比世界窄就按高度对齐、横向裁掉两侧；比世界宽就按宽度对齐、纵向裁掉上下。
     * 无论哪种，被裁掉的是**画面范围**而不是比例 —— 这正是"背景不应该拉伸"。
     */
    private void updateProjectionMatrix() {
        float screenAspect = mHeight > 0 ? (float) mWidth / mHeight : 1.0f;
        float worldAspect = (2.0f * WORLD_HALF_WIDTH) / WORLD_HEIGHT;

        float halfW;
        float halfH;
        if (screenAspect < worldAspect) {
            halfH = WORLD_HEIGHT * 0.5f;
            halfW = halfH * screenAspect;
        } else {
            halfW = WORLD_HALF_WIDTH;
            halfH = halfW / screenAspect;
        }

        mVisibleHalfW = halfW;
        mVisibleHalfH = halfH;
        Matrix.orthoM(mSceneData.projectionMatrix, 0, -halfW, halfW, -halfH, halfH, 0.1f, 10.0f);
    }

    /**
     * 水面网格纵向该切多少个区间 —— 世界是定值，所以这也**与屏幕无关**。
     *
     * <p>取"两轴每区间对应的世界长度相等"：横向 {@code wIntervals} 个区间铺满世界宽 2，
     * 纵向就该有 {@code wIntervals * WORLD_HEIGHT / 2} 个区间铺满世界高。
     * 这样 {@code addDrop()} 在网格单位里算的等距线投到屏幕上才是圆。
     */
    static int meshYIntervals(int wIntervals) {
        return Math.max(2, Math.round(wIntervals * WORLD_HEIGHT / (2.0f * WORLD_HALF_WIDTH)));
    }

    /**
     * 水面网格。顶点本身只提供"采样密度"，但网格**区间数**决定了
     * {@code addDrop()} 里的距离度量 —— 所以两个轴的区间必须对应同样多的屏幕像素，
     * 否则波纹的等距线投到屏幕上就是椭圆。
     *
     * <pre>
     *   X 每区间像素 = width  / Ux
     *   Y 每区间像素 = height / (Uy * yScale)
     * </pre>
     *
     * <p>（Y 这一侧：Uy 个区间铺满 glHeight 个世界单位，而屏幕上只看得见其中
     * {@code yScale} 那么多，所以每个区间落到 {@code height/(Uy*yScale)} 像素。）
     *
     * <p>令两者相等即得 {@code Uy = Ux * height / (width * yScale)}。
     *
     * <p><b>用的是屏幕宽高，不是 mGlHeight。</b> 网格区间铺满多少世界单位会被
     * glHeight 约掉 —— 它只决定可见范围，不决定每区间多少像素。
     *
     * <p>旧写法 {@code (int)(MESH_RESOLUTION * glHeight / 2) + 2} 隐含假设
     * "网格纵向跨度 == 可见纵向跨度"，既漏了 yScale（竖屏差 11%），
     * 又与横向密度差了 4%（常数取了 48 而不是 50），合起来 14%。
     */
    private void createWaterMesh() {
        int wResolution = MESH_RESOLUTION + 2;
        int hResolution = meshYIntervals(wResolution);

        List<Float> vertices = new ArrayList<>();
        List<Float> texCoords = new ArrayList<>();
        for (int y = 0; y <= hResolution; y++) {
            float yOffset = (((float) y / hResolution) * 2.0f - 1.0f) * mGlHeight / 2.0f;
            for (int x = 0; x <= wResolution; x++) {
                float xPos = ((float) x / wResolution) * 2.0f - 1.0f;
                vertices.add(xPos);
                vertices.add(yOffset);
                vertices.add(0.0f);
                texCoords.add((float) x / wResolution);
                texCoords.add((float) y / hResolution);
            }
        }

        List<Integer> indices = new ArrayList<>();
        for (int y = 0; y < hResolution; y++) {
            int yOffset = y * (wResolution + 1);
            for (int x = 0; x < wResolution; x++) {
                int index = yOffset + x;
                int nextRow = index + wResolution + 1;
                indices.add(index);
                indices.add(index + 1);
                indices.add(nextRow);
                indices.add(index + 1);
                indices.add(nextRow + 1);
                indices.add(nextRow);
            }
        }

        mSceneData.waterMeshVertexCount = vertices.size() / 3;
        mSceneData.waterMeshIndexCount = indices.size();
        mMeshWidth = wResolution + 1;
        mMeshHeight = hResolution + 1;

        mSceneData.waterMeshVertices = new float[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            mSceneData.waterMeshVertices[i] = vertices.get(i);
        }

        mSceneData.waterMeshTexCoords = new float[texCoords.size()];
        for (int i = 0; i < texCoords.size(); i++) {
            mSceneData.waterMeshTexCoords[i] = texCoords.get(i);
        }

        mSceneData.waterMeshIndices = new short[indices.size()];
        for (int i = 0; i < indices.size(); i++) {
            mSceneData.waterMeshIndices[i] = (short) (int) indices.get(i);
        }
    }

    private void ensureWaterDropCount() {
        int desired = Math.max(1, getMaxDrops());
        if (desired == mLastWaterDropCount && mWaterDrops != null) {
            return;
        }

        // Preserve active drops when resizing the array
        Drop[] oldDrops = mWaterDrops;
        int oldCount = mWaterDropCount;
        mWaterDropCount = desired;
        mLastWaterDropCount = desired;
        mWaterDrops = new Drop[mWaterDropCount];
        for (int i = 0; i < mWaterDropCount; i++) {
            if (i < oldCount && oldDrops != null) {
                mWaterDrops[i] = oldDrops[i];
            } else {
                mWaterDrops[i] = new Drop();
                mWaterDrops[i].init();
            }
        }
        mWaterTexCoordsDirty = true;
    }

    private void updateDrops() {
        for (Drop drop : mDrops) {
            drop.updateLegacy(mDeltaTime);
        }
        if (mRandom.nextFloat() < 0.3f) {
            int index = mRandom.nextInt(DEFAULT_RANDOM_DROPS);
            Drop drop = mDrops[index];
            drop.ampS = 1.0f;
            drop.spread = 0.0f;
            drop.x = (mRandom.nextFloat() - 0.5f) * 2.0f;
            drop.y = (mRandom.nextFloat() - 0.5f) * 3.0f;
        }
    }

    private void updateLeaves() {
        int desiredCount = getLeafCount();
        if (desiredCount != mLastLeafCount && desiredCount > 0) {
            mLeafCount = desiredCount;
            mLastLeafCount = desiredCount;
            mSceneData.leaves = new Leaf[mLeafCount];
            for (int i = 0; i < mLeafCount; i++) {
                mSceneData.leaves[i] = new Leaf();
                mSceneData.leaves[i].init(mRandom, mLeafTextureCount, false, mGlHeight);
            }
        }

        for (Leaf leaf : mSceneData.leaves) {
            if (leaf.altitude <= 0.0f) {
                if (!leaf.rippled) {
                    genLeafDrop(leaf, 1.5f);
                    leaf.rippled = true;
                    leaf.spin *= 0.25f;
                }

                leaf.x += leaf.deltaX * mDeltaTime;
                leaf.y += leaf.deltaY * mDeltaTime * mFallSpeedMultiplier;
                leaf.angle += leaf.spin;

                float margin = LEAF_SIZE * mLeafSizeMultiplier * 0.6f;
                float screenBottom = -mGlHeight / 2.0f - margin;
                float screenTop = mGlHeight / 2.0f + margin;
                if (leaf.y < screenBottom || leaf.y > screenTop) {
                    leaf.init(mRandom, mLeafTextureCount, true, mGlHeight);
                }
            } else {
                leaf.altitude -= 0.15f * mDeltaTime;
                leaf.angle += leaf.spin * 2.0f;
            }
        }
    }

    private void genLeafDrop(Leaf leaf, float amplitude) {
        float posX = leaf.x;
        float posY = leaf.y;
        if (mRotate < 1) {
            posX += mSceneData.xOffset * 2.0f;
        }

        float scaleX = (mMeshWidth - 1) * 0.5f;
        float scaleY = (mMeshHeight - 1) * 0.5f;
        float meshX = (posX + 1.0f) * scaleX;
        float meshY = ((posY / (mGlHeight * 0.5f)) + 1.0f) * scaleY;

        int minIndex = 0;
        float minAmp = Float.MAX_VALUE;
        if (mWaterDrops == null || mWaterDropCount <= 0) {
            return;
        }
        for (int i = 0; i < mWaterDropCount; i++) {
            float score = mWaterDrops[i].ampE;
            if (score < minAmp) {
                minIndex = i;
                minAmp = score;
            }
        }

        Drop drop = mWaterDrops[minIndex];
        drop.activateLegacy(meshX, meshY, amplitude, LEAF_DROP_POWER);
    }

    private void updateWaterMesh(long nowMs) {
        if (mWaterDrops == null || mWaterDropCount <= 0) {
            mSceneData.activeDropCount = 0;
            return;
        }

        // Update drop state (spread/ampE decay)
        for (Drop drop : mWaterDrops) {
            drop.spread += 30.0f * mDeltaTime;
            /*
             * spread 仍为 0 说明这一帧没有任何时间流逝（同一毫秒内被 update 两次），
             * 直接除会得到 Infinity 并作为顶点数据进入 shader —— 水面会消失或花屏。
             * 这种情况下保留上一帧的 ampE（新生成的 drop 是 0，也就是先不放波纹），
             * spread 一涨起来就照常。
             */
            if (drop.spread > 0.0f) {
                drop.ampE = drop.ampS / drop.spread;
            }
        }

        // Pack all active drops for GPU: (x, y, ampE, spread) per drop, no artificial limit
        mSceneData.activeDropCount = mWaterDropCount;
        float[] d = mSceneData.dropData;
        int needed = mWaterDropCount * 4;
        if (d.length < needed) {
            mSceneData.dropData = d = new float[needed];
            // 强度单独一条数组 —— u_drop 的四个分量已经占满了，塞不进去
            mSceneData.algaePower = new float[mWaterDropCount];
            mSceneData.algaeWorld = new float[mWaterDropCount * 2];
        }
        float[] power = mSceneData.algaePower;
        float[] algaeWorld = mSceneData.algaeWorld;
        float halfH = mGlHeight * 0.5f;
        float offsetX2 = mSceneData.xOffset * 2.0f;
        for (int i = 0; i < mWaterDropCount; i++) {
            int off = i * 4;
            Drop drop = mWaterDrops[i];
            d[off] = drop.x;
            d[off + 1] = drop.y;
            /*
             * 半径与幅度一起乘朝向系数 —— 这样波纹是**整体缩小**，形状不变。
             *
             * 半径（d.w）与幅度（d.z）同乘 f 时，shader 里
             *   amp = z*0.12*dist/(w*w)*sin(w-dist)
             * 在 mesh 距离 f·d 处的值恰好等于原来 d 处的值，即同一张波纹按 f 缩放。
             * 只缩半径不缩幅度的话，幅度会被 1/f² 放大。
             *
             * 位置不能动 —— 它也是 mesh 单位，本来就跟着世界走。
             */
            d[off + 2] = drop.ampE * rippleScale();
            d[off + 3] = drop.spread * rippleScale();
            power[i] = drop.power;
            // 网格 → 世界（addDrop 的逆运算），叶子那边用的是世界坐标
            algaeWorld[i * 2] = drop.x / mSceneData.meshScaleX - 1.0f - offsetX2;
            algaeWorld[i * 2 + 1] = (drop.y / mSceneData.meshScaleY - 1.0f) * halfH;
        }

        // Precompute shader parameters
        mSceneData.glHeight = mGlHeight;
        mSceneData.bgScale = mBackgroundScale;
        mSceneData.meshScaleX = (mMeshWidth - 1) * 0.5f;
        mSceneData.meshScaleY = (mMeshHeight - 1) * 0.5f;
        /*
         * 恒为 1。
         *
         * addDrop() 里 dxMul 只进 distance —— 它把 X 方向的度量压扁，两端的
         * `ret.x /= dxMul` 又抵消掉，所以**它只改变波纹的形状，不改变幅度**。
         * 网格两轴已经是等距的（见 createWaterMesh），任何非 1 的值都只会把圆
         * 拉成椭圆。原来横屏取 2.5 是在补旧网格 4.3 倍的各向异性，补不全，
         * 于是横屏波纹一直是扁的。
         *
         * 参数本身留着（JNI 的签名和 SPIR-V 都带着它），只是不再有非 1 的理由。
         */
        mSceneData.dxMul = 1.0f;
        mSceneData.rotate = mRotate;

        mWaterTexCoordsDirty = true;
    }

    // ---- Plugin-aware settings fallback ----

    private boolean isGreenLeaves() {
        if (mPrefs != null)
            return mPrefs.getBoolean(WallpaperSettings.KEY_FALL_GREEN_LEAVES, false);
        return WallpaperSettings.isGreenLeavesEnabled(false);
    }

    private int getLeafCount() {
        if (mPrefs != null)
            return mPrefs.getInt(WallpaperSettings.KEY_FALL_LEAF_COUNT, DEFAULT_LEAVES_COUNT);
        return WallpaperSettings.getFallLeafCount(DEFAULT_LEAVES_COUNT);
    }

    private int getMaxDrops() {
        if (mPrefs != null)
            return mPrefs.getInt(WallpaperSettings.KEY_FALL_MAX_DROPS, DEFAULT_WATER_MESH_DROPS);
        return WallpaperSettings.getFallMaxDrops(DEFAULT_WATER_MESH_DROPS);
    }

    /** 日夜变换开关（默认关：原版是一片固定的黄昏水面）。 */
    /** 手动选择的天空档位：0=夜, 1=晨, 2=昏, 3=昼；默认黄昏（原版画面）。 */
    private int skyIndex() {
        Object raw = mPrefs != null ? mPrefs.getAll().get("fall_sky_choice") : null;
        String value = raw instanceof String ? (String) raw : "dusk";
        switch (value) {
            case "night":
                return 0;
            case "dawn":
                return 1;
            case "day":
                return 3;
            default:
                return 2;
        }
    }

    private boolean isDayNightEnabled() {
        if (mPrefs != null) return mPrefs.getBoolean(WallpaperSettings.KEY_FALL_DAY_NIGHT, false);
        return WallpaperSettings.isFallDayNightEnabled(false);
    }

    /** 辉光开关（默认关）。只决定亮部要不要走 HDR 那一趟，见 FallGL。 */
    boolean isGlowEnabled() {
        if (mPrefs != null) return mPrefs.getBoolean(WallpaperSettings.KEY_FALL_GLOW, false);
        return WallpaperSettings.isFallGlowEnabled(false);
    }

    /**
     * 落叶受水面夜光照明的开关（默认开）。
     *
     * <p>只关叶子这一侧：水面照旧发光。叶子着色器里的蓝藻循环按片元、按活跃波纹走，
     * 是"夜光 + 落叶"这个交互里最贵的一段；归零后叶子着色器在
     * {@code uAlgaeAmount > 0.001} 处整段跳过。
     */
    private boolean isLeafAlgaeEnabled() {
        if (mPrefs != null) return mPrefs.getBoolean(WallpaperSettings.KEY_FALL_LEAF_ALGAE, true);
        return WallpaperSettings.isFallLeafAlgaeEnabled(true);
    }

    /** 叶子那边看到的夜光强度：关掉"落叶受光"后为 0，水面不受影响。 */
    float getLeafAlgaeAmount() {
        return isLeafAlgaeEnabled() ? mAlgaeAmount : 0.0f;
    }

    /** 滑动水波纹开关：滑动每 42px 触发一次点击水波纹（默认开启） */
    boolean isSwipeRippleEnabled() {
        if (mPrefs != null) return mPrefs.getBoolean(WallpaperSettings.KEY_FALL_SWIPE_RIPPLE, true);
        return WallpaperSettings.isFallSwipeRippleEnabled(true);
    }
}
