package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.ETC1Util;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.util.Log;
import com.reandroid.wallpaper.R;
import java.io.IOException;
import java.io.InputStream;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class GLHelper {
    GLHelper() {
    }

    public static int getCompiledShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        if (glCreateShader == 0) {
            return 0;
        }
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateShader;
        }
        Log.e("Test", "Error compiling shader: " + GLES20.glGetShaderInfoLog(glCreateShader));
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    public static int getCreatedAndLinkedProgram(int i, int i2) {
        int glCreateProgram = GLES20.glCreateProgram();
        if (glCreateProgram == 0) {
            return 0;
        }
        GLES20.glAttachShader(glCreateProgram, i);
        GLES20.glAttachShader(glCreateProgram, i2);
        GLES20.glLinkProgram(glCreateProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(glCreateProgram, 35714, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateProgram;
        }
        Log.e("Test", "Error compiling program: " + GLES20.glGetProgramInfoLog(glCreateProgram));
        GLES20.glDeleteProgram(glCreateProgram);
        GLES20.glDeleteShader(i);
        GLES20.glDeleteShader(i2);
        return 0;
    }

    public static int getTexture(Context context, int i) {
        int[] iArr = new int[1];
        int resolveResourceId = resolveResourceId(i);
        Log.d("DeepSea", "getTexture called with ID: " + i + " -> " + resolveResourceId);
        Bitmap bitmap = null;
        try {
            bitmap = BitmapFactory.decodeResource(context.getResources(), resolveResourceId);
            if (bitmap != null) {
                Log.d("DeepSea", "Bitmap decoded successfully: " + bitmap.getWidth() + "x" + bitmap.getHeight());
            } else {
                Log.e("DeepSea", "BitmapFactory.decodeResource returned null for resource ID: " + resolveResourceId);
            }
            GLES20.glGenTextures(1, iArr, 0);
            GLES20.glBindTexture(3553, iArr[0]);
            GLES20.glTexParameterf(3553, 10240, 9729.0f);
            GLES20.glTexParameterf(3553, 10241, 9729.0f);
            if (bitmap != null) {
                GLUtils.texImage2D(3553, 0, bitmap, 0);
                Log.d("DeepSea", "Texture created with ID: " + iArr[0]);
            } else {
                Log.e("DeepSea", "Cannot create texture because bitmap is null");
            }
        } catch (Exception e) {
            Log.e("DeepSea", "Error loading texture: " + e.toString(), e);
        }
        if (bitmap != null) {
            bitmap.recycle();
        }
        Log.d("DeepSea", "Returning texture ID: " + iArr[0]);
        return iArr[0];
    }

    public static int getCompressedTexture(Context context, int i) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        GLES20.glBindTexture(3553, iArr[0]);
        GLES20.glTexParameterf(3553, 10240, 9729.0f);
        GLES20.glTexParameterf(3553, 10241, 9729.0f);
        GLES20.glTexParameterf(3553, 10242, 33071.0f);
        GLES20.glTexParameterf(3553, 10243, 33071.0f);
        InputStream openRawResource = context.getResources().openRawResource(resolveResourceId(i));
        try {
            try {
                ETC1Util.loadTexture(3553, 0, 0, 6407, 33635, openRawResource);
            } catch (IOException e) {
                Log.d("Test", "error compressing texture : " + e.toString());
                try {
                    openRawResource.close();
                } catch (IOException e2) {
                    Log.d("Test", "error closing input compressing texture : " + e2.toString());
                }
            }
            return iArr[0];
        } finally {
            try {
                openRawResource.close();
            } catch (IOException e3) {
                Log.d("Test", "error closing input compressing texture : " + e3.toString());
            }
        }
    }

    public static int getTextureByBitmap(Bitmap bitmap) {
        int[] iArr = new int[1];
        try {
            GLES20.glGenTextures(1, iArr, 0);
            GLES20.glBindTexture(3553, iArr[0]);
            GLES20.glTexParameterf(3553, 10240, 9729.0f);
            GLES20.glTexParameterf(3553, 10241, 9729.0f);
            GLUtils.texImage2D(3553, 0, bitmap, 0);
        } catch (Exception e) {
            Log.d("Test", e.toString() + ":" + e.getMessage() + ":" + e.getLocalizedMessage());
        }
        return iArr[0];
    }

    public static void deleteTextures(int i) {
        GLES20.glDeleteTextures(1, new int[]{i}, 0);
    }

    private static int resolveResourceId(int i) {
        switch (i) {
            case 2131034112:
                return R.drawable.bg_s512x512_opt;
            case 2131034113:
                return R.drawable.light_animation_0_s512x512_opt;
            case 2131034114:
                return R.drawable.light_animation_1_s512x512_opt;
            case 2131034115:
                return R.drawable.light_s512x512_opt;
            case 2131034116:
                return R.drawable.particle_mip_0;
            case 2131034117:
                return R.drawable.particle_mip_0_alpha;
            case 2131034118:
                return R.drawable.thumbnail;
            case 2131034119:
                return R.drawable.unit_a_blured_12_s256x256_mip_0;
            case 2131034120:
                return R.drawable.unit_a_blured_12_s256x256_mip_0_alpha;
            case 2131034121:
                return R.drawable.unit_a_core_glow_s256x256_eeee_mip_0;
            case 2131034122:
                return R.drawable.unit_a_core_glow_s256x256_eeee_mip_0_alpha;
            case 2131034123:
                return R.drawable.unit_a_s256x256_e_mip_0;
            case 2131034124:
                return R.drawable.unit_a_s256x256_e_mip_0_alpha;
            case 2131034125:
                return R.drawable.unit_b_blured_12_s256x256_mip_0;
            case 2131034126:
                return R.drawable.unit_b_blured_12_s256x256_mip_0_alpha;
            case 2131034127:
                return R.drawable.unit_b_core_glow_s256x256_e_mip_0;
            case 2131034128:
                return R.drawable.unit_b_core_glow_s256x256_e_mip_0_alpha;
            case 2131034129:
                return R.drawable.unit_b_s256x256_e_mip_0;
            case 2131034130:
                return R.drawable.unit_b_s256x256_e_mip_0_alpha;
            default:
                return i;
        }
    }
}
