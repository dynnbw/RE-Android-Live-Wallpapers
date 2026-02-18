package com.reandroid.wallpaper.musicvis;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.opengl.GLES20;
import android.opengl.GLUtils;

/* loaded from: classes.dex */
public final class GLTextureUtils {
    private GLTextureUtils() {
    }

    public static int loadTexture(Resources resources, int i) {
        return loadTexture(resources, i, true, false);
    }

    public static int loadTexture(Resources resources, int i, boolean z, boolean z2) {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        int i2 = iArr[0];
        if (i2 == 0) {
            return 0;
        }
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        Bitmap decodeResource = BitmapFactory.decodeResource(resources, i, options);
        if (decodeResource == null) {
            GLES20.glDeleteTextures(1, iArr, 0);
            return 0;
        }
        GLES20.glBindTexture(3553, i2);
        int i3 = z ? 9729 : 9728;
        int i4 = z ? 9729 : 9728;
        int i5 = z2 ? 10497 : 33071;
        GLES20.glTexParameteri(3553, 10241, i3);
        GLES20.glTexParameteri(3553, 10240, i4);
        GLES20.glTexParameteri(3553, 10242, i5);
        GLES20.glTexParameteri(3553, 10243, i5);
        GLUtils.texImage2D(3553, 0, decodeResource, 0);
        decodeResource.recycle();
        return i2;
    }
}
