package com.reandroid.wallpaper.seismo;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * {@link SeismoScene} 的回归测试：33 ms 采样门控、重力滤波、10 秒历史窗口。
 */
public class SeismoSceneTest {

    private static final float EPS = 0.0001f;

    @Test
    public void samplesAreGatedToThirtyThreeMilliseconds() {
        SeismoScene scene = new SeismoScene();
        scene.update(1000L, 0f, 0f, 0f);
        assertEquals(1, scene.size());

        scene.update(1020L, 0f, 0f, 0f);
        assertEquals(1, scene.size());

        scene.update(1033L, 0f, 0f, 0f);
        assertEquals(2, scene.size());
    }

    @Test
    public void filterRemovesConstantGravity() {
        SeismoScene scene = new SeismoScene();
        scene.update(0L, 0f, 0f, 9.8f);
        // 第一个样本被当作平均值，输出为 0
        assertEquals(0f, scene.axisValue(scene.get(0)), EPS);

        for (long t = 33L; t <= 1000L; t += 33L) {
            scene.update(t, 0f, 0f, 9.8f);
        }
        assertEquals(0f, scene.axisValue(scene.get(scene.size() - 1)), EPS);
    }

    @Test
    public void filterShowsSuddenChange() {
        SeismoScene scene = new SeismoScene();
        scene.update(0L, 0f, 0f, 9.8f);
        scene.update(33L, 0f, 0f, 19.6f);
        // 19.6 - (0.1 * 19.6 + 0.9 * 9.8) = 8.82
        assertEquals(8.82f, scene.axisValue(scene.get(1)), EPS);
    }

    @Test
    public void historyKeepsTenSeconds() {
        SeismoScene scene = new SeismoScene();
        for (long t = 0L; t <= 12000L; t += SeismoScene.SAMPLE_PERIOD_MS) {
            scene.update(t, 1f, 2f, 3f);
        }
        long newest = scene.get(scene.size() - 1).timeMs;
        long oldest = scene.get(0).timeMs;
        assertTrue(newest - oldest <= SeismoScene.DISPLAY_MS);
        assertTrue(scene.size() >= 300);
    }

    @Test
    public void resetClearsHistory() {
        SeismoScene scene = new SeismoScene();
        scene.update(0L, 1f, 2f, 3f);
        scene.reset();
        assertEquals(0, scene.size());
        scene.update(5000L, 1f, 2f, 3f);
        assertEquals(1, scene.size());
    }

    @Test
    public void resetReprimesFilter() {
        SeismoScene scene = new SeismoScene();
        scene.update(0L, 0f, 0f, 9.8f);
        scene.reset();
        scene.update(1000L, 0f, 0f, 9.8f);
        assertEquals(0f, scene.axisValue(scene.get(0)), EPS);
    }
}
