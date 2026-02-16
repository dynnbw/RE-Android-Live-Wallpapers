package com.reandroid.wallpaper.luminousdots.utils;

import com.reandroid.wallpaper.luminousdots.classes.Const;
import java.nio.FloatBuffer;

public class MotionThreadDefault extends Thread {
    public long SystemTimer;
    private FloatBuffer attrBuffer;
    private long eventTimer;
    private int maxCnt;
    public int runState;
    private float speed;
    private float speedTimer;

    public MotionThreadDefault(FloatBuffer floatBuffer, long j, float f, float f2, int i) {
        this.runState = 0;
        this.attrBuffer = floatBuffer;
        this.speed = f;
        this.speedTimer = f2;
        this.eventTimer = j;
        this.maxCnt = i;
        this.runState = 0;
    }

    @Override
    public void run() {
        while (this.runState == 2) {
            try {
                for (int i = 0; i < this.maxCnt; i++) {
                    if (!Const.resourceDeleted) {
                        this.runState = 3;
                        interrupt();
                    }
                    if (this.runState == 2) {
                        long j = this.SystemTimer;
                        long j2 = this.eventTimer;
                        int i2 = i * 4 * 12;
                        long j3 = (long) this.attrBuffer.get(i2 + 10);
                        if (j3 > 0) {
                            float f = SmallGLUT.getdefaultalpha((j - j2) + 40000, j3, (long) this.attrBuffer.get(i2 + 11), 6500L, 6500L, this.attrBuffer.get(i2 + 5), this.speed, this.speedTimer);
                            this.attrBuffer.put(i2 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 12 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 24 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 36 + 6 + 3, f);
                        }
                    }
                }
                try {
                    if (this.runState == 2 && !isInterrupted()) {
                        sleep(31L);
                    }
                } catch (InterruptedException e) {
                    interrupt();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
    }
}
package com.reandroid.wallpaper.LuminousDots.utils;

import com.reandroid.wallpaper.LuminousDots.LuminousDotsRenderer;
import com.reandroid.wallpaper.LuminousDots.classes.Const;
import java.nio.FloatBuffer;

public class MotionThreadDefault extends Thread {
    public long SystemTimer;
    private FloatBuffer attrBuffer;
    private long eventTimer;
    private int maxCnt;
    public int runState;
    private float speed;
    private float speedTimer;

    public MotionThreadDefault(FloatBuffer floatBuffer, long j, float f, float f2, int i) {
        this.runState = 0;
        this.attrBuffer = floatBuffer;
        this.speed = f;
        this.speedTimer = f2;
        this.eventTimer = j;
        this.maxCnt = i;
        this.runState = 0;
    }

    @Override
    public void run() {
        while (this.runState == 2) {
            try {
                for (int i = 0; i < this.maxCnt; i++) {
                    if (!Const.resourceDeleted) {
                        this.runState = 3;
                        interrupt();
                    }
                    if (this.runState == 2) {
                        long j = this.SystemTimer;
                        long j2 = this.eventTimer;
                        int i2 = i * 4 * 12;
                        long j3 = this.attrBuffer.get(i2 + 10);
                        if (j3 > 0) {
                            float f = LuminousDotsRenderer.getdefaultalpha((j - j2) + 40000, j3, this.attrBuffer.get(i2 + 11), 6500L, 6500L, this.attrBuffer.get(i2 + 5), this.speed, this.speedTimer);
                            this.attrBuffer.put(i2 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 12 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 24 + 6 + 3, f);
                            this.attrBuffer.put(i2 + 36 + 6 + 3, f);
                        }
                    }
                }
                try {
                    if (this.runState == 2 && !isInterrupted()) {
                        sleep(31L);
                    }
                } catch (InterruptedException e) {
                    interrupt();
                }
            } catch (Exception e2) {
                e2.printStackTrace();
                return;
            }
        }
    }
}
