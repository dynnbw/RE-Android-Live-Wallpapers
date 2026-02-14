package com.reandroid.wallpaper.fall;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

/* loaded from: classes.dex */
class FallView extends View {
    private Object mRender;

    public FallView(Context context) {
        super(context);
        setFocusable(true);
        setFocusableInTouchMode(true);
    }

    void init(Object rs, Object scene) {
        this.mRender = scene;
    }

    public void resume() {
    }

    public void pause() {
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case 0:
                Object obj = this.mRender;
                if (obj != null && (obj instanceof FallGL)) {
                    ((FallGL) obj).addDrop((int) event.getX(), (int) event.getY());
                }
                try {
                    Thread.sleep(16L);
                    break;
                } catch (InterruptedException e) {
                    return true;
                }
        }
        return true;
    }
}
