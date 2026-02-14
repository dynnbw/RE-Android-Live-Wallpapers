package com.reandroid.wallpaper.galaxy;

import android.app.Activity;
import android.os.Bundle;

/* loaded from: classes.dex */
public class Galaxy extends Activity {
    private GalaxyView mView;

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        GalaxyView galaxyView = new GalaxyView(this);
        this.mView = galaxyView;
        setContentView(galaxyView);
    }

    @Override // android.app.Activity
    protected void onResume() {
        super.onResume();
        this.mView.resume();
    }

    @Override // android.app.Activity
    protected void onPause() {
        super.onPause();
        this.mView.pause();
        Runtime.getRuntime().exit(0);
    }
}
