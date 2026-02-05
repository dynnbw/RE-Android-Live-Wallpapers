package com.reandroid.wallpaper.luminousdots.classes;

import android.opengl.GLES20;
import android.util.Log;
import android.opengl.Matrix;
import com.reandroid.wallpaper.luminousdots.classes.GraphicCell;
import com.reandroid.wallpaper.luminousdots.utils.MotionThreadDefault;
import com.reandroid.wallpaper.luminousdots.utils.SmallGLUT;
import java.nio.Buffer;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

public class Glow {
    public GraphicCell mGraphicCell;
    public MotionThreadDefault motionThread;
    private static final String TAG = "LuminousDotsGlow";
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
                if (SmallGLUT.maPositionHandle >= 0) {
                    GLES20.glVertexAttribPointer(SmallGLUT.maPositionHandle, 3, 5126, false, 48, (Buffer) attrBuffer);
                    GLES20.glEnableVertexAttribArray(SmallGLUT.maPositionHandle);
                }
                attrBuffer.position(3);
                if (SmallGLUT.maTextureHandle >= 0) {
                    GLES20.glVertexAttribPointer(SmallGLUT.maTextureHandle, 2, 5126, false, 48, (Buffer) attrBuffer);
                    GLES20.glEnableVertexAttribArray(SmallGLUT.maTextureHandle);
                }
                attrBuffer.position(5);
                if (SmallGLUT.maAlphaHandle >= 0) {
                    GLES20.glVertexAttribPointer(SmallGLUT.maAlphaHandle, 1, 5126, false, 48, (Buffer) attrBuffer);
                    GLES20.glEnableVertexAttribArray(SmallGLUT.maAlphaHandle);
                }
                attrBuffer.position(6);
                if (SmallGLUT.maColorHandle >= 0) {
                    GLES20.glVertexAttribPointer(SmallGLUT.maColorHandle, 4, 5126, false, 48, (Buffer) attrBuffer);
                    GLES20.glEnableVertexAttribArray(SmallGLUT.maColorHandle);
                }
                Matrix.setLookAtM(this.mVMatrix, 0, 0.0f, 0.0f, -SmallGLUT.mHeight, 0.0f, 0.0f, 0.0f, f2, f3, 0.0f);
                Matrix.setRotateM(this.mMMatrix, 0, 180.0f, 0.0f, 1.0f, 0.0f);
                Matrix.multiplyMM(this.mMVPMatrix, 0, this.mVMatrix, 0, this.mMMatrix, 0);
                Matrix.multiplyMM(this.mMVPMatrix, 0, SmallGLUT.mProjMatrix, 0, this.mMVPMatrix, 0);
                Matrix.rotateM(this.mMVPMatrix, 0, this.currentRotate, this.x, this.y, this.z);
                Matrix.scaleM(this.mMVPMatrix, 0, f, f, 1.0f);
                GLES20.glUniformMatrix4fv(SmallGLUT.mMVPLoc, 1, false, this.mMVPMatrix, 0);
                // debug: log draw parameters and GL state for glow
                try {
                    int count = 6;
                    int indicesCap = shortBuffer != null ? shortBuffer.capacity() : -1;
                    int indicesRem = shortBuffer != null ? shortBuffer.remaining() : -1;
                    int[] boundTex = new int[1];
                    GLES20.glGetIntegerv(GLES20.GL_TEXTURE_BINDING_2D, boundTex, 0);
                    int[] currentProg = new int[1];
                    GLES20.glGetIntegerv(GLES20.GL_CURRENT_PROGRAM, currentProg, 0);
                        int[] posEnabled = new int[1];
                        int[] texEnabled = new int[1];
                        int[] alphaEnabled = new int[1];
                        int[] colorEnabled = new int[1];
                        try {
                        if (SmallGLUT.maPositionHandle >= 0) GLES20.glGetVertexAttribiv(SmallGLUT.maPositionHandle, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, posEnabled, 0); else posEnabled[0]=0;
                        if (SmallGLUT.maTextureHandle >= 0) GLES20.glGetVertexAttribiv(SmallGLUT.maTextureHandle, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, texEnabled, 0); else texEnabled[0]=0;
                        if (SmallGLUT.maAlphaHandle >= 0) GLES20.glGetVertexAttribiv(SmallGLUT.maAlphaHandle, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, alphaEnabled, 0); else alphaEnabled[0]=0;
                        if (SmallGLUT.maColorHandle >= 0) GLES20.glGetVertexAttribiv(SmallGLUT.maColorHandle, GLES20.GL_VERTEX_ATTRIB_ARRAY_ENABLED, colorEnabled, 0); else colorEnabled[0]=0;
                        } catch (Exception e) { posEnabled[0]=texEnabled[0]=alphaEnabled[0]=colorEnabled[0]=0; }
                        Log.i(TAG, "draw glow: objCnt=" + this.objCnt + " count=" + count + " indicesCap=" + indicesCap + " indicesRem=" + indicesRem + " boundTex=" + boundTex[0] + " prog=" + currentProg[0]
                            + " attrEnabled(pos,tex,alpha,color)=" + posEnabled[0] + "," + texEnabled[0] + "," + alphaEnabled[0] + "," + colorEnabled[0]);
                } catch (Exception e) {
                    Log.w(TAG, "glow draw debug failed", e);
                }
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

