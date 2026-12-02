package com.reandroid.wallpaper.weatherwallpapers;

/**
 * 横屏时把贴图铺满长边的两种方式。
 *
 * <p>竖屏时横屏系数为 1，两种方式都退化成单张绘制，画面与以前完全一致。
 */
public final class ScreenSprite {
    /** 场景统一 45° 竖直视场（见 OceanWeatherScene / WindmillScene）。 */
    private static final float HALF_FOV_TAN = 0.41421356f;
    /** 精灵 quad 宽度（与 weatherwallpapers 各数据文件的 quad 一致）。 */
    private static final float QUAD_WIDTH = 16.0f;

    public interface Drawer {
        void drawSprite(
                int texture,
                float x,
                float y,
                float z,
                float scaleX,
                float scaleY,
                float rotation,
                float alpha);
    }

    private ScreenSprite() {}

    /**
     * 整屏遮罩（雾、霜、雨幕、水膜……）：按原比例等比放大，直到横向盖住屏幕，
     * 多出的纵向部分落在屏幕外。没有接缝，也不会把水滴、霜花拉长。
     */
    public static void drawCover(
            Drawer drawer,
            int texture,
            float centerX,
            float y,
            float z,
            float scaleX,
            float scaleY,
            float alpha,
            float landscape) {
        float factor = coverFactor(landscape, z, scaleX);
        drawer.drawSprite(texture, centerX, y, z, scaleX * factor, scaleY * factor, 0.0f, alpha);
    }

    /**
     * 可平铺贴图（海浪、沙滩）：按原比例并排多铺几份，奇数份左右镜像 ——
     * 相邻两份共用同一条纹理边，接缝处像素连续。
     */
    public static void drawMirrored(
            Drawer drawer,
            int texture,
            float centerX,
            float y,
            float z,
            float scaleX,
            float scaleY,
            float alpha,
            float landscape) {
        int copies = mirroredCopies(landscape, z, scaleX);
        float step = QUAD_WIDTH * scaleX;
        float start = centerX - (copies - 1) * step * 0.5f;
        for (int i = 0; i < copies; i++) {
            float sign = (i & 1) == 0 ? 1.0f : -1.0f;
            drawer.drawSprite(
                    texture, start + (i * step), y, z, sign * scaleX, scaleY, 0.0f, alpha);
        }
    }

    /** 等比放大到盖住 z 处的可见宽度。 */
    private static float coverFactor(float landscape, float z, float scaleX) {
        if (landscape <= 1.0f) {
            return 1.0f;
        }
        return Math.max(1.0f, visibleWidth(landscape, z) / (QUAD_WIDTH * scaleX));
    }

    /** 并排铺满 z 处的可见宽度需要几份。 */
    private static int mirroredCopies(float landscape, float z, float scaleX) {
        if (landscape <= 1.0f) {
            return 1;
        }
        return Math.max(2, (int) Math.ceil(visibleWidth(landscape, z) / (QUAD_WIDTH * scaleX)));
    }

    private static float visibleWidth(float landscape, float z) {
        return 2.0f * HALF_FOV_TAN * Math.abs(z) * landscape;
    }
}
