package com.reandroid.wallpaper.fall;

import android.content.Context;
import android.view.MotionEvent;
import android.view.View;

/* loaded from: classes.dex */
class FallView extends View {
    private Object mRender;

    public void pause() {
    }

    public void resume() {
    }

    public FallView(Context context) {
        super(context);
        setFocusable(true);
        setFocusableInTouchMode(true);
    }

    void init(Object obj, Object obj2) {
        this.mRender = obj2;
    }

    @Override // android.view.View
    public boolean onTouchEvent(MotionEvent motionEvent) {
        if (motionEvent.getAction() != 0) {
            return true;
        }
        Object obj = this.mRender;
        if (obj != null && (obj instanceof FallGL)) {
            ((FallGL) obj).addDrop((int) motionEvent.getX(), (int) motionEvent.getY());
        }
        try {
            Thread.sleep(16L);
            return true;
        } catch (InterruptedException unused) {
            return true;
        }
    }
}
