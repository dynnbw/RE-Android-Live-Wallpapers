package com.reandroid.wallpaper.luminousdots.classes;

import android.opengl.GLES20;
import android.opengl.Matrix;
import com.reandroid.wallpaper.luminousdots.utils.GraphicCell; 
import com.reandroid.wallpaper.luminousdots.utils.MotionThreadDefault;
import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;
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

    public void draw(ShortBuffer shortBuffer, int i, float f, long j, float f2, float f3, int i2) {
        GLES20.glUniform1i(SmallGLUT.mObjTexLoc, i2);
        try {
            if (Const.resourceDeleted) {
                FloatBuffer attrBuffer = this.mGraphicCell.getAttrBuffer(i);
                attrBuffer.position(0);
                GLES20.glVertexAttribPointer(SmallGLUT.maPositionHandle, 3, 5126, false, 48, (Buffer) attrBuffer);
                GLES20.glEnableVertexAttribArray(SmallGLUT.maPositionHandle);
                attrBuffer.position(3);
                GLES20.glVertexAttribPointer(SmallGLUT.maTextureHandle, 2, 5126, false, 48, (Buffer) attrBuffer);
                GLES20.glEnableVertexAttribArray(SmallGLUT.maTextureHandle);
                attrBuffer.position(5);
                GLES20.glVertexAttribPointer(SmallGLUT.maAlphaHandle, 1, 5126, false, 48, (Buffer) attrBuffer);
                GLES20.glEnableVertexAttribArray(SmallGLUT.maAlphaHandle);
                attrBuffer.position(6);
                GLES20.glVertexAttribPointer(SmallGLUT.maColorHandle, 4, 5126, false, 48, (Buffer) attrBuffer);
                GLES20.glEnableVertexAttribArray(SmallGLUT.maColorHandle);
                Matrix.setLookAtM(this.mVMatrix, 0, 0.0f, 0.0f, -SmallGLUT.mHeight, 0.0f, 0.0f, 0.0f, f2, f3, 0.0f);
                Matrix.setRotateM(this.mMMatrix, 0, 180.0f, 0.0f, 1.0f, 0.0f);
                Matrix.multiplyMM(this.mMVPMatrix, 0, this.mVMatrix, 0, this.mMMatrix, 0);
                Matrix.multiplyMM(this.mMVPMatrix, 0, SmallGLUT.mProjMatrix, 0, this.mMVPMatrix, 0);
                Matrix.rotateM(this.mMVPMatrix, 0, this.currentRotate, this.x, this.y, this.z);
                Matrix.scaleM(this.mMVPMatrix, 0, f, f, 1.0f);
                GLES20.glUniformMatrix4fv(SmallGLUT.mMVPLoc, 1, false, this.mMVPMatrix, 0);
                GLES20.glDrawElements(4, 6, 5123, shortBuffer);
            }
        } catch (NullPointerException e) {
        }
    }

    public void setRotateAng(float f, float f2, float f3, float f4) {
        this.currentRotate = f;
        this.x = f2;
        this.y = f3;
        this.z = f4;
    }

    public void setMotionThread(int i, float f, float f2) {
        if (this.motionThread != null) {
            stopMotionThread();
        }
        this.motionThread = new MotionThreadDefault(this.mGraphicCell.getAttrBuffer(i), this.mGraphicCell.eventTimer, f, f2, this.objCnt * this.objCnt);
        this.motionThread.runState = 1;
    }

    public void startMotionThread(long j) {
        if (this.motionThread != null && this.motionThread.runState == 1) {
            this.motionThread.runState = 2;
            this.motionThread.start();
        }
        if (this.motionThread != null) {
            this.motionThread.SystemTimer = j;
        }
    }

    public void stopMotionThread() {
        if (this.motionThread != null && this.motionThread.isAlive()) {
            this.motionThread.runState = 3;
            this.motionThread.interrupt();
        }
        this.motionThread = null;
    }
}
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
