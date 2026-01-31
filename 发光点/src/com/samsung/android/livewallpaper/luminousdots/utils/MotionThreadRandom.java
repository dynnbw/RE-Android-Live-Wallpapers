package com.samsung.android.livewallpaper.luminousdots.utils;

import com.samsung.android.livewallpaper.luminousdots.LuminousDotsRenderer;
import com.samsung.android.livewallpaper.luminousdots.classes.Const;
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

    /* JADX WARN: Code restructure failed: missing block: B:14:0x001b, code lost:
        if (r11.runState != 2) goto L34;
     */
    /* JADX WARN: Code restructure failed: missing block: B:16:0x0021, code lost:
        if (isInterrupted() != false) goto L33;
     */
    /* JADX WARN: Code restructure failed: missing block: B:17:0x0023, code lost:
        sleep(31);
     */
    @Override // java.lang.Thread, java.lang.Runnable
    /*
        Code decompiled incorrectly, please refer to instructions dump.
    */
    public void run() {
        while (this.runState == 2) {
            try {
                int i = 0;
                while (true) {
                    int i2 = i;
                    if (i2 < this.maxCnt) {
                        if (!Const.resourceDeleted) {
                            this.runState = (char) 3;
                            interrupt();
                        }
                        if (this.runState == 2) {
                            long j = (this.SystemTimer - this.eventTimer) + this.eventStartTime + this.eventDeleyTime;
                            if (j < this.eventStartTime) {
                                this.eventDeleyTime = this.eventStartTime - j;
                            }
                            if (((float) j) > ((float) this.eventEndTime) + this.speedTimer) {
                                this.runState = (char) 3;
                            }
                            int i3 = i2 * 4 * 12;
                            float f = LuminousDotsRenderer.getrandomalpha(j, this.attrBuffer.get(i3 + 10), 2500L, this.attrBuffer.get(i3 + 5), this.speed);
                            this.attrBuffer.put(i3 + 6 + 3, f);
                            this.attrBuffer.put(i3 + 12 + 6 + 3, f);
                            this.attrBuffer.put(i3 + 24 + 6 + 3, f);
                            this.attrBuffer.put(i3 + 36 + 6 + 3, f);
                            i = i2 + 1;
                        }
                    }
                    try {
                        break;
                    } catch (InterruptedException e) {
                        interrupt();
                    }
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
    }
}