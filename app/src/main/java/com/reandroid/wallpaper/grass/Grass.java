package com.reandroid.wallpaper.grass;

import android.app.Activity;
import android.os.Bundle;

/* loaded from: classes.dex */
public class Grass extends Activity {
    private GrassView mView;

    @Override // android.app.Activity
    public void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        GrassView grassView = new GrassView(this);
        this.mView = grassView;
        setContentView(grassView);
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
