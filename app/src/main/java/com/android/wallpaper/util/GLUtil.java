package com.android.wallpaper.util;

import android.opengl.GLES20;
import android.util.Log;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;

/**
 * 完整的OpenGL工具类（修复createFloatBuffer等方法）
 */
public class GLUtil {
    private static final String TAG = "GLUtil";

    /**
     * 创建FloatBuffer（适配float[]输入）
     */
    public static FloatBuffer createFloatBuffer(float[] array) {
        ByteBuffer bb = ByteBuffer.allocateDirect(array.length * 4);
        bb.order(ByteOrder.nativeOrder());
        FloatBuffer fb = bb.asFloatBuffer();
        fb.put(array);
        fb.position(0);
        return fb;
    }

    /**
     * 创建ShortBuffer（适配short[]输入）
     */
    public static ShortBuffer createShortBuffer(short[] array) {
        ByteBuffer bb = ByteBuffer.allocateDirect(array.length * 2);
        bb.order(ByteOrder.nativeOrder());
        ShortBuffer sb = bb.asShortBuffer();
        sb.put(array);
        sb.position(0);
        return sb;
    }

    /**
     * 检查OpenGL错误
     */
    public static void checkGLError(String tag) {
        int error;
        while ((error = GLES20.glGetError()) != GLES20.GL_NO_ERROR) {
            Log.e(tag, "GLES Error: " + error + " (" + getErrorString(error) + ")");
        }
    }

    /**
     * 转换错误码为可读字符串
     */
    private static String getErrorString(int error) {
        switch (error) {
            case GLES20.GL_INVALID_ENUM:
                return "GL_INVALID_ENUM";
            case GLES20.GL_INVALID_VALUE:
                return "GL_INVALID_VALUE";
            case GLES20.GL_INVALID_OPERATION:
                return "GL_INVALID_OPERATION";
            case GLES20.GL_OUT_OF_MEMORY:
                return "GL_OUT_OF_MEMORY";
            default:
                return "UNKNOWN_ERROR(" + error + ")";
        }
    }
}