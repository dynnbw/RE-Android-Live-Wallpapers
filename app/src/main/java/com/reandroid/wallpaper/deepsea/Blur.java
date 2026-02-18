package com.reandroid.wallpaper.deepsea;

import android.content.Context;
import com.reandroid.wallpaper.R;

/* compiled from: DeepSeaGL.java */
/* loaded from: classes.dex */
class Blur extends Jellyfish {
    @Override // com.reandroid.wallpaper.deepsea.Jellyfish, com.reandroid.wallpaper.deepsea.GLBaseView
    public void remove() {
    }

    public Blur() {
    }

    public Blur(Context context) {
        super(context);
    }

    @Override // com.reandroid.wallpaper.deepsea.Jellyfish
    protected int getTextureId() {
        return GLHelper.getTexture(getContext(), R.drawable.unit_a_core_glow_s256x256_eeee_mip_0);
    }

    @Override // com.reandroid.wallpaper.deepsea.Jellyfish
    protected int getAlphaTextureId() {
        return GLHelper.getTexture(getContext(), R.drawable.unit_a_core_glow_s256x256_eeee_mip_0_alpha);
    }
}
