package com.reandroid.wallpaper.musicvis;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

/**
 * {@link BeatRotation} 的回归测试：两侧交替、60/120° 幅度、最短路径、200ms 过渡与
 * 久无节拍时回到 0°。
 */
public class BeatRotationTest {

    private static final float EPS = 0.01f;
    private static final long T0 = 1000L;

    @Test
    public void firstBeatGoesPositive() {
        BeatRotation weak = new BeatRotation();
        weak.onBeat(0f, T0);
        assertEquals(60f, weak.update(T0 + 200L), EPS);

        BeatRotation strong = new BeatRotation();
        strong.onBeat(1f, T0);
        assertEquals(120f, strong.update(T0 + 200L), EPS);
    }

    @Test
    public void secondBeatGoesNegative() {
        BeatRotation r = new BeatRotation();
        r.onBeat(1f, T0);
        r.update(T0 + 200L);
        r.onBeat(1f, T0 + 300L);
        assertEquals(-120f, r.update(T0 + 500L), EPS);
    }

    @Test
    public void strongBeatsSpanMinusToPlusOneHundredTwenty() {
        BeatRotation r = new BeatRotation();
        r.onBeat(1f, T0);
        float first = r.update(T0 + 200L);
        r.onBeat(1f, T0 + 300L);
        float second = r.update(T0 + 500L);
        assertEquals(240f, Math.abs(second - first), EPS);
        assertEquals(120f, Math.abs(BeatRotation.shortestDelta(first, second)), EPS);
    }

    @Test
    public void weakBeatsStillSwingSixtyDegrees() {
        BeatRotation r = new BeatRotation();
        r.onBeat(0f, T0);
        assertEquals(60f, r.update(T0 + 200L), EPS);
    }

    @Test
    public void silenceRelaxesToZero() {
        BeatRotation r = new BeatRotation();
        r.onBeat(1f, T0);
        assertEquals(120f, r.update(T0 + 200L), EPS);
        // 超过 1.5 秒没有节拍: 缓慢回到 0°
        assertEquals(0f, r.update(T0 + 3000L), EPS);
    }

    @Test
    public void thirdBeatReturnsToPositiveSide() {
        BeatRotation r = new BeatRotation();
        r.onBeat(1f, T0);
        r.update(T0 + 200L);
        r.onBeat(1f, T0 + 200L);
        r.update(T0 + 400L);
        r.onBeat(1f, T0 + 400L);
        assertEquals(120f, r.update(T0 + 600L), EPS);
    }

    @Test
    public void anglesUseSixtyDegreeSteps() {
        for (float strength = 0f; strength <= 1f; strength += 0.1f) {
            BeatRotation r = new BeatRotation();
            r.onBeat(strength, T0);
            assertEquals(0f, r.update(T0 + 300L) % 60f, EPS);
        }
    }

    @Test
    public void updateTweensOver200Ms() {
        BeatRotation r = new BeatRotation();
        r.onBeat(1f, T0); // 0 -> 120
        assertEquals(0f, r.update(T0), EPS);
        assertEquals(60f, r.update(T0 + 100L), EPS);
        assertEquals(120f, r.update(T0 + 200L), EPS);
        assertEquals(120f, r.update(T0 + 400L), EPS);
    }

    @Test
    public void tweenLengthIsConfigurable() {
        BeatRotation r = new BeatRotation();
        r.setTweenMs(400L);
        r.onBeat(1f, T0); // 0 -> 120
        assertEquals(60f, r.update(T0 + 200L), EPS);
        assertEquals(120f, r.update(T0 + 400L), EPS);
    }

    @Test
    public void zeroTweenSnapsImmediately() {
        BeatRotation r = new BeatRotation();
        r.setTweenMs(0L);
        r.onBeat(1f, T0);
        assertEquals(120f, r.update(T0), EPS);
    }

    @Test
    public void shortestDeltaWrapsAt180() {
        assertEquals(20f, BeatRotation.shortestDelta(350f, 10f), EPS);
        assertEquals(-20f, BeatRotation.shortestDelta(10f, 350f), EPS);
        assertEquals(180f, BeatRotation.shortestDelta(0f, 180f), EPS);
        assertEquals(-120f, BeatRotation.shortestDelta(0f, 240f), EPS);
    }
}
