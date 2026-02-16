package com.reandroid.wallpaper.LuminousDots.classes;

import android.opengl.GLES20;
import android.opengl.Matrix;
import com.reandroid.wallpaper.LuminousDots.utils.GraphicCell;
import com.reandroid.wallpaper.LuminousDots.utils.MotionThreadDefault;
import com.reandroid.wallpaper.LuminousDots.utils.PatternSetting;
import com.reandroid.wallpaper.LuminousDots.utils.SmallGLUT;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class Model {
    public GraphicCell mGraphicCell;
    private int mObjCnt;
    public PatternSetting mPatternSetting;
    public MotionThreadDefault motionThread;
    private float rotateX;
    private float rotateY;
    private float rotateZ;
    private float transX;
    private float transY;
    private float transZ;
    private float[] mMVPMatrix = new float[16];
    private float[] mMMatrix = new float[16];
    private float[] mVMatrix = new float[16];
    private float currentRotate = 0.0f;

    public Model(ConstGraphic constGraphic, int i, int i2) {
        this.mGraphicCell = new GraphicCell(i, i, i2);
        this.mPatternSetting = new PatternSetting(constGraphic);
        this.mObjCnt = i;
    }

    // TODO: 迁移draw等方法
}
