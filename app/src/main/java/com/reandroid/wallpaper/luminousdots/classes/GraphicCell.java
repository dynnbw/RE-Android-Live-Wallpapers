package com.reandroid.wallpaper.luminousdots.classes;

import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.concurrent.ConcurrentHashMap;

public class GraphicCell extends SmallGLUT {
    public long eventTimer;
    public ConcurrentHashMap<Integer, FloatBuffer> mMapAttrDataBuffer = new ConcurrentHashMap<>();
    private int attrCnt = 12;
    public boolean eventReset = false;

    public GraphicCell(int i, int i2, int i3) {
        initDotSetting(i, i2, i3);
    }

    public void initDotSetting(int i, int i2, int i3) {
        for (int i4 = 0; i4 < i3; i4++) {
            float[] fArr = new float[i * i2 * 4 * this.attrCnt];
            FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(fArr.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
            asFloatBuffer.put(fArr).position(0);
            this.mMapAttrDataBuffer.remove(Integer.valueOf(i4));
            this.mMapAttrDataBuffer.put(Integer.valueOf(i4), asFloatBuffer);
        }
    }

    public float[] getInitObjAttr(float f, float f2, float f3, float f4) {
        return new float[]{f, f2, f3, f4, 0.016f, 0.016f, 0.016f, 1.0f, 0.0f, 0.0f, 0.0f};
    }

    public void oneDotSetting(int i, int i2, float[] fArr, int i3, int i4, boolean z) {
        int i5;
        if (!z) {
            i5 = 0;
        } else {
            i5 = getRandomIntNum(0, 11);
        }
        FloatBuffer floatBuffer = this.mMapAttrDataBuffer.get(Integer.valueOf(i2));
        int i6 = 0;
        while (true) {
            int i7 = i6;
            if (i7 < 4) {
                int i8 = i + (this.attrCnt * i7);
                floatBuffer.put(i8 + 0, i7 % 2 == 0 ? (int) fArr[0] : ((int) fArr[0]) + i3);
                floatBuffer.put(i8 + 1, i7 < 2 ? (int) fArr[1] : ((int) fArr[1]) - i4);
                floatBuffer.put(i8 + 2, (int) fArr[2]);
                floatBuffer.put(i8 + 3, i7 % 2 == 0 ? 1.0f : 0.0f);
                floatBuffer.put(i8 + 4, i7 < 2 ? 0.0f : 1.0f);
                floatBuffer.put(i8 + 6, fArr[4] * fArr[3]);
                floatBuffer.put(i8 + 7, fArr[5] * fArr[3]);
                floatBuffer.put(i8 + 8, fArr[6] * fArr[3]);
                floatBuffer.put(i8 + 9, fArr[7] * fArr[3]);
                floatBuffer.put(i8 + 5, fArr[3]);
                floatBuffer.put(i8 + 10, fArr[8]);
                floatBuffer.put(i8 + 11, fArr[9]);
                floatBuffer.put(i8 + 0, (i7 % 2 == 0 ? i5 : -i5) + floatBuffer.get(i8 + 0));
                floatBuffer.put(i8 + 1, (i7 < 2 ? -i5 : i5) + floatBuffer.get(i8 + 1));
                i6 = i7 + 1;
            } else {
                return;
            }
        }
    }

    public void commitPattern(int i, long j) {
        this.eventTimer = j;
    }

    public FloatBuffer getAttrBuffer(int i) {
        return this.mMapAttrDataBuffer.get(Integer.valueOf(i));
    }

    public void setAttrBuffer(int i, FloatBuffer floatBuffer) {
        this.mMapAttrDataBuffer.put(Integer.valueOf(i), floatBuffer);
    }

    public void removeBuffer() {
        if (this.mMapAttrDataBuffer != null) {
            this.mMapAttrDataBuffer.remove(0);
            this.mMapAttrDataBuffer.remove(1);
            this.mMapAttrDataBuffer.remove(2);
            this.mMapAttrDataBuffer.clear();
        }
    }
}
