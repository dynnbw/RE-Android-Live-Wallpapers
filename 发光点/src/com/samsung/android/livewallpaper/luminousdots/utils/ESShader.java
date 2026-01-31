package com.samsung.android.livewallpaper.luminousdots.utils;

import android.opengl.GLES20;
import android.util.Log;

public class ESShader {
    public static int fragmentShader;
    public static int programObject;
    public static int vertexShader;

    public static int loadShader(int i, String str) {
        int[] iArr = new int[1];
        int glCreateShader = GLES20.glCreateShader(i);
        if (glCreateShader == 0) {
            return 0;
        }
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] == 0) {
            Log.e("ESShader", GLES20.glGetShaderInfoLog(glCreateShader));
            GLES20.glDeleteShader(glCreateShader);
            return 0;
        }
        return glCreateShader;
    }

    public static int loadProgram(String str, String str2) {
        int[] iArr = new int[1];
        vertexShader = loadShader(35633, str);
        if (vertexShader == 0) {
            return 0;
        }
        fragmentShader = loadShader(35632, str2);
        if (fragmentShader == 0) {
            GLES20.glDeleteShader(vertexShader);
            return 0;
        }
        programObject = GLES20.glCreateProgram();
        if (programObject != 0) {
            GLES20.glAttachShader(programObject, vertexShader);
            GLES20.glAttachShader(programObject, fragmentShader);
            GLES20.glLinkProgram(programObject);
            GLES20.glGetProgramiv(programObject, 35714, iArr, 0);
            if (iArr[0] == 0) {
                Log.e("ESShader", "Error linking program:");
                Log.e("ESShader", GLES20.glGetProgramInfoLog(programObject));
                GLES20.glDeleteProgram(programObject);
                return 0;
            }
            GLES20.glDeleteShader(vertexShader);
            GLES20.glDeleteShader(fragmentShader);
            return programObject;
        }
        return 0;
    }
}