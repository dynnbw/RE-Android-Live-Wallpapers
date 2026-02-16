package com.reandroid.wallpaper.LuminousDots.classes;

import android.opengl.GLES20;
import android.opengl.Matrix;
import com.reandroid.wallpaper.LuminousDots.utils.GraphicCell;
import com.reandroid.wallpaper.LuminousDots.utils.MotionThreadDefault;
import com.reandroid.wallpaper.LuminousDots.utils.SmallGLUT;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class Glow {
    public GraphicCell mGraphicCell;
    public MotionThreadDefault motionThread;
    private int objCnt;
    private float x;
    private float y;
    private float z;
    private float[] mMVPMatrix = new float[16];
    private float[] mMMatrix = new float[16];
    private float[] mVMatrix = new float[16];
    private float currentRotate = 0.0f;

    public Glow(ConstGraphic constGraphic, int i) {
        this.mGraphicCell = new GraphicCell(i, i, 1);
        this.objCnt = i;
    }

    // TODO: 迁移draw与setRotateAng等方法
}
