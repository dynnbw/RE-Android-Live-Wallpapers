package com.reandroid.wallpaper.fall;

import android.app.Activity;
import android.os.Bundle;

/* loaded from: classes.dex */
public class Fall extends Activity {
    private FallView mView;

    @Override // android.app.Activity
    public void onCreate(Bundle icicle) {
        super.onCreate(icicle);
        FallView fallView = new FallView(this);
        this.mView = fallView;
        setContentView(fallView);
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
