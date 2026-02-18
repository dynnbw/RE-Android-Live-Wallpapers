package com.reandroid.wallpaper.gles;

import android.content.res.Resources;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;

/* loaded from: classes.dex */
public final class RawResourceLoader {
    private RawResourceLoader() {
    }

    public static String readRawText(Resources resources, int i) {
        if (resources == null) {
            throw new IllegalArgumentException("resources == null");
        }
        try {
            InputStream openRawResource = resources.openRawResource(i);
            try {
                ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
                byte[] bArr = new byte[4096];
                while (true) {
                    int read = openRawResource.read(bArr);
                    if (read == -1) {
                        break;
                    }
                    byteArrayOutputStream.write(bArr, 0, read);
                }
                String byteArrayOutputStream2 = byteArrayOutputStream.toString(StandardCharsets.UTF_8.name());
                if (openRawResource != null) {
                    openRawResource.close();
                }
                return byteArrayOutputStream2;
            } finally {
            }
        } catch (IOException e) {
            throw new IllegalStateException("Failed to read raw resource: " + i, e);
        }
    }

    public static float[] readRawFloatArray(Resources resources, int i) {
        String trim = readRawText(resources, i).trim();
        if (trim.isEmpty()) {
            return new float[0];
        }
        String[] split = trim.split("[,\\s]+");
        float[] fArr = new float[split.length];
        for (int i2 = 0; i2 < split.length; i2++) {
            fArr[i2] = Float.parseFloat(split[i2]);
        }
        return fArr;
    }
}
