package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import com.reandroid.wallpaper.R;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class BlurEffect extends Jellyfish {
    public BlurEffect() {
    }

    public BlurEffect(Context context) {
        super(context);
    }

    @Override // com.reandroid.wallpaper.deepsea.Jellyfish
    protected int getTextureId() {
        return GLHelper.getTexture(getContext(), R.drawable.unit_a_blured_12_s256x256_mip_0);
    }

    @Override // com.reandroid.wallpaper.deepsea.Jellyfish
    protected int getAlphaTextureId() {
        return GLHelper.getTexture(getContext(), R.drawable.unit_a_blured_12_s256x256_mip_0_alpha);
    }
}
