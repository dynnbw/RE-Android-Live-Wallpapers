package com.reandroid.wallpaper.wildworld;

import static org.junit.Assert.assertTrue;

import org.junit.Test;

/**
 * 翼龙和恐龙的位移必须逐帧连续。
 * 原版的缩放与步态都是「整 tick 换值」，在高分屏上表现为一下一下的跳变；
 * 这里把两个角色推进若干个周期，检查相邻帧之间的变化量。
 */
public class WildWorldSceneTest {

    private static final long STEP_MS = 16L;

    private static WildWorldScene newScene() {
        WildWorldScene scene = new WildWorldScene();
        scene.initState(1080, 2400);
        return scene;
    }

    /** 翼龙的尺寸在四个 PTERO_DT 周期里都不能一跳几十像素。 */
    @Test
    public void pterosaurSizeChangesSmoothly() {
        WildWorldScene scene = newScene();
        long t = 1_000_000L;
        scene.updateFrame(t);

        WildWorldScene.Pterosaur p = scene.mPterosaur;
        p.alive = 1;
        p.time = t;
        p.x = -1000f;
        p.scale = 1.0f;
        scene.updateFrame(t);

        float previous = p.w;
        for (int frame = 0; frame < 600; frame++) {
            scene.updateFrame(t += STEP_MS);
            assertTrue("翼龙在第 " + frame + " 帧消失", p.alive != 0);
            float width = p.w;
            assertTrue(
                    "第 " + frame + " 帧宽度从 " + previous + " 跳到 " + width,
                    Math.abs(width - previous) < 10.0f);
            previous = width;
        }
    }

    /** 恐龙每 DINO_DT 重置一次步态，重置处不能突然落下。 */
    @Test
    public void dinosaurBobChangesSmoothly() {
        WildWorldScene scene = newScene();
        long t = 1_000_000L;
        scene.updateFrame(t);

        WildWorldScene.Dinosaur d = scene.mDinosaur[WildWorldScene.UP];
        d.alive = 1;
        d.time = t;
        d.x = 900f;
        d.stepY = 0f;
        scene.updateFrame(t);

        float previous = d.stepY;
        for (int frame = 0; frame < 600; frame++) {
            scene.updateFrame(t += STEP_MS);
            assertTrue("恐龙在第 " + frame + " 帧消失", d.alive != 0);
            float stepY = d.stepY;
            assertTrue(
                    "第 " + frame + " 帧摆幅从 " + previous + " 跳到 " + stepY,
                    Math.abs(stepY - previous) < 0.5f);
            assertTrue("摆幅不应为负", stepY >= -0.001f);
            previous = stepY;
        }
    }
}
