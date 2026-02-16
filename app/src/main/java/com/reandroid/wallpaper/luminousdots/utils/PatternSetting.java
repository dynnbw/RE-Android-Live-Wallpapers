package com.reandroid.wallpaper.luminousdots.utils;

import android.util.Log;
import com.reandroid.wallpaper.luminousdots.classes.Const;
import com.reandroid.wallpaper.luminousdots.classes.ConstGraphic;
import java.nio.FloatBuffer;

public class PatternSetting extends SmallGLUT {
    private ConstGraphic mConst;
    private float mAmountAlpha = 1.0f;
    private float mAlpha = 1.0f;

    public PatternSetting(ConstGraphic constGraphic) {
        this.mConst = constGraphic;
    }

    public FloatBuffer createPattern(int i, FloatBuffer floatBuffer, int[][] iArr, float[][][] fArr, int i2, boolean z, boolean z2, int i3) {
        if (i3 <= 7) {
            this.mAmountAlpha = 0.8f - (0.05f * (8 - i3));
        } else {
            this.mAmountAlpha = i3 / 10.0f;
        }
        if (i3 <= 5) {
            this.mAlpha = 1.0f - (0.05f * (5 - i3));
        }
        for (int[] iArr2 : iArr) {
            createStreamPattern(i, fArr, floatBuffer, iArr2, i2, z, z2);
        }
        return floatBuffer;
    }

    private void createStreamPattern(int i, float[][][] fArr, FloatBuffer floatBuffer, int[] iArr, int i2, boolean z, boolean z2) {
        int[][] objShape;
        int i3;
        float f;
        int i4;
        int i5;
        int i6;
        int i7;
        int randomIntNum;
        if (iArr.length <= 8) {
            if (floatBuffer == null) {
                Log.d("LuminusDots", "CreateStreamPattern: graphicCellAttr is null.");
            }
            int i8 = iArr[0];
            int i9 = iArr[1];
            int i10 = iArr[3];
            int i11 = iArr[2];
            if (z) {
                objShape = this.mConst.getRandomObjShape(iArr[4]);
            } else {
                objShape = this.mConst.getObjShape(iArr[4]);
            }
            int i12 = iArr[5];
            int i13 = iArr[6];
            int randomIntNum2 = getRandomIntNum(1000, 3000);
            int i14 = iArr[7];
            if (!z) {
                i3 = 10;
            } else {
                i3 = 181;
            }
            if ((i8 < 10 && i9 < 10) || ((i8 > 20 && i9 > 20) || ((i8 < 10 && i9 > 20) || (i8 > 20 && i9 < 10)))) {
                f = this.mAlpha;
            } else {
                f = this.mAmountAlpha;
            }
            int i15 = 1;
            while (true) {
                int i16 = i15;
                if (i16 < objShape.length) {
                    int i17 = 0;
                    while (true) {
                        int i18 = i17;
                        if (i18 >= objShape[i16].length) {
                            break;
                        }
                        if (objShape[i16][i18] != 0) {
                            if (i11 >= fArr[i].length) {
                                do {
                                    randomIntNum = getRandomIntNum(0, fArr[i].length);
                                } while (randomIntNum == 9);
                                i6 = randomIntNum;
                            } else {
                                i6 = i11;
                            }
                            float[][] fArr2 = fArr[i];
                            if (z2) {
                                i7 = (((((objShape.length - 2) - (i16 - 1)) + i8) * i2) + ((objShape[i16].length - 1) - i18) + i9) * 4 * 12;
                            } else {
                                i7 = ((((i16 - 1) + i8) * i2) + i18 + i9) * 4 * 12;
                            }
                            int i19 = objShape[i16][i18];
                            float levAlpha = getLevAlpha(i10);
                            int randomIntNum3 = i19 >= 99 ? getRandomIntNum(0, objShape[0][0]) : i19;
                            if (randomIntNum3 == 0) {
                                break;
                            }
                            float f2 = 0.0f;
                            int i20 = 0;
                            while (true) {
                                int i21 = i20;
                                if (i21 < 4) {
                                    int i22 = (i21 * 12) + i7 + 2;
                                    floatBuffer.put(i22 + 4, fArr2[i6][0]);
                                    floatBuffer.put(i22 + 5, fArr2[i6][1]);
                                    floatBuffer.put(i22 + 6, fArr2[i6][2]);
                                    floatBuffer.put(i22 + 7, fArr2[i6][3] * levAlpha * f);
                                    if (!z && i14 == 0) {
                                        floatBuffer.put(i22 + 7, floatBuffer.get(i22 + 7) * (randomIntNum3 / (objShape[0][0] / 3.0f)));
                                    }
                                    floatBuffer.put(i22 + 3, floatBuffer.get(i22 + 7));
                                    if (z) {
                                        floatBuffer.put(i22 + 8, (randomIntNum3 * i3) + i12);
                                        floatBuffer.put(i22 + 9, i13 + randomIntNum2);
                                        floatBuffer.put(i22 + 7, 0.0f);
                                    } else {
                                        floatBuffer.put(i22 + 8, i12);
                                        floatBuffer.put(i22 + 9, i13 + 2000 + (randomIntNum3 * i3) + randomIntNum2);
                                        if (f2 == 0.0f) {
                                            f2 = SmallGLUT.getdefaultalpha(40000L, floatBuffer.get(i22 + 8), floatBuffer.get(i22 + 9), 6500L, 6500L, floatBuffer.get(i22 + 3), Const.mSpeed, Const.mSpeedTimer);
                                        }
                                        floatBuffer.put(i22 + 7, f2);
                                    }
                                    i20 = i21 + 1;
                                }
                            }
                        } else {
                            int i23 = 0;
                            while (true) {
                                int i24 = i23;
                                if (i24 < 4) {
                                    if (z2) {
                                        i4 = (((objShape.length - 2) - (i16 - 1)) + i8) * i2;
                                        i5 = ((objShape[i16].length - 1) - i18) + i9;
                                    } else {
                                        i4 = ((i16 - 1) + i8) * i2;
                                        i5 = i18 + i9;
                                    }
                                    int i25 = ((i4 + i5) * 4 * 12) + (i24 * 12) + 2;
                                    floatBuffer.put(i25 + 3, 0.0f);
                                    floatBuffer.put(i25 + 4, 0.0f);
                                    floatBuffer.put(i25 + 5, 0.0f);
                                    floatBuffer.put(i25 + 6, 0.0f);
                                    floatBuffer.put(i25 + 7, 0.0f);
                                    i23 = i24 + 1;
                                }
                            }
                        }
                        i17 = i18 + 1;
                    }
                    i15 = i16 + 1;
                } else {
                    return;
                }
            }
        }
    }
}
package com.reandroid.wallpaper.LuminousDots.utils;

import android.util.Log;
import com.reandroid.wallpaper.LuminousDots.LuminousDotsRenderer;
import com.reandroid.wallpaper.LuminousDots.classes.Const;
import com.reandroid.wallpaper.LuminousDots.classes.ConstGraphic;
import java.nio.FloatBuffer;

public class PatternSetting extends SmallGLUT {
    private ConstGraphic mConst;
    private float mAmountAlpha = 1.0f;
    private float mAlpha = 1.0f;

    public PatternSetting(ConstGraphic constGraphic) {
        this.mConst = constGraphic;
    }

    // TODO: createPattern与createStreamPattern方法迁移
}
