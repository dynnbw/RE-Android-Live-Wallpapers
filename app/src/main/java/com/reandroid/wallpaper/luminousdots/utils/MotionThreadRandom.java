package com.reandroid.wallpaper.luminousdots.utils;

import com.reandroid.wallpaper.luminousdots.LuminousDotsRenderer;
import com.reandroid.wallpaper.luminousdots.classes.Const;
import java.nio.FloatBuffer;

public class MotionThreadRandom extends Thread {
    public long SystemTimer;
    private FloatBuffer attrBuffer;
    private long eventTimer;
    private int maxCnt;
    public char runState;
    private float speed;
    public long eventStartTime = 0;
    public long eventEndTime = 0;
    private long eventDeleyTime = 0;
    public float speedTimer = 0.0f;

    public MotionThreadRandom(FloatBuffer floatBuffer, long j, float f, int i) {
        this.runState = (char) 0;
        this.attrBuffer = floatBuffer;
        this.speed = f;
        this.eventTimer = j;
        this.maxCnt = i;
        this.runState = (char) 0;
    }

    @Override // java.lang.Thread, java.lang.Runnable
    public void run() {
        while (this.runState == 2) {
            try {
                for (int i = 0; i < this.maxCnt; i++) {
                    if (!Const.resourceDeleted) {
                        this.runState = (char) 3;
                        interrupt();
                        break;
                    }
                    if (this.runState != 2) {
                        break;
                    }

                    long j = (this.SystemTimer - this.eventTimer) + this.eventStartTime + this.eventDeleyTime;
                    if (j < this.eventStartTime) {
                        this.eventDeleyTime = this.eventStartTime - j;
                    }
                    if (((float) j) > ((float) this.eventEndTime) + this.speedTimer) {
                        this.runState = (char) 3;
                        break;
                    }

                    int i3 = i * 4 * 12;
                    float f = LuminousDotsRenderer.getrandomalpha(j, this.attrBuffer.get(i3 + 10), 2500L, this.attrBuffer.get(i3 + 5), this.speed);
                    this.attrBuffer.put(i3 + 6 + 3, f);
                    this.attrBuffer.put(i3 + 12 + 6 + 3, f);
                    this.attrBuffer.put(i3 + 24 + 6 + 3, f);
                    this.attrBuffer.put(i3 + 36 + 6 + 3, f);
                }

                if (this.runState == 2 && !isInterrupted()) {
                    Thread.sleep(31L);
                }
            } catch (InterruptedException e) {
                interrupt();
                return;
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
    }
}
