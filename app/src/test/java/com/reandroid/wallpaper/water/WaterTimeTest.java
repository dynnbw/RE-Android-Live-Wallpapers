package com.reandroid.wallpaper.water;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/** 水面动画的时间归一化回归测试。 */
public class WaterTimeTest {

    /** 同一段真实时间，120fps 的 120 个四分之一步与 30fps 的 30 个整步必须得到同一圈涟漪。 */
    @Test
    public void rippleProgressIsFrameRateIndependent() {
        WaterRippleField at120 = new WaterRippleField();
        at120.reset();
        at120.add(10f, 20f, 1.0f);
        for (int i = 0; i < 120; i++) {
            at120.advance(0.25f);
        }

        WaterRippleField at30 = new WaterRippleField();
        at30.reset();
        at30.add(10f, 20f, 1.0f);
        for (int i = 0; i < 30; i++) {
            at30.advance(1.0f);
        }

        assertEquals(at30.spread(0), at120.spread(0), 1.0E-3f);
        assertEquals(at30.amplitude(0), at120.amplitude(0), 1.0E-5f);
    }

    /** 涟漪随时间扩散、振幅随之衰减。 */
    @Test
    public void rippleDecaysAsItSpreads() {
        WaterRippleField field = new WaterRippleField();
        field.reset();
        field.add(10f, 20f, 2.0f);
        float startAmp = field.amplitude(0);

        field.advance(10f);

        assertTrue(field.spread(0) > 10f);
        assertTrue(field.amplitude(0) < startAmp);
    }

    /** 帧间隔换算：以 30fps 为 1，第一帧按一帧算，负间隔归零，长间隔夹住。 */
    @Test
    public void frameScaleIsReferenceFpsNormalized() {
        assertEquals(1.0f, WaterGL.frameScale(-1L, 123456L), 1.0E-6f);

        // 8ms 一帧、125 帧 = 1 秒 = 30 个参考帧
        long t = 5000L;
        float sum = 0f;
        for (int i = 0; i < 125; i++) {
            sum += WaterGL.frameScale(t + i * 8L, t + (i + 1) * 8L);
        }
        assertEquals(30.0f, sum, 1.0E-3f);

        assertEquals(0.0f, WaterGL.frameScale(1000L, 900L), 1.0E-6f);
        assertEquals(3.0f, WaterGL.frameScale(1000L, 2000L), 1.0E-5f);
    }
}
