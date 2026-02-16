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
