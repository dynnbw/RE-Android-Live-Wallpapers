package com.reandroid.wallpaper.LuminousDots.utils;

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

    // TODO: oneDotSetting与getAttrBuffer等方法迁移
}
