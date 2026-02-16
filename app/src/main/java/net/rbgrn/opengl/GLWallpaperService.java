package net.rbgrn.opengl;

import android.content.Intent;
import android.opengl.GLSurfaceView;
import android.os.Bundle;
import android.service.wallpaper.WallpaperService;
import android.util.Log;
import android.view.MotionEvent;
import android.view.SurfaceHolder;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;
import net.rbgrn.opengl.BaseConfigChooser;

public class GLWallpaperService extends WallpaperService {

    /* loaded from: /data/np/file-convert/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c/20260215125905749e21e6-93a0-4c72-b3bd-0bac4c11621c.dex */
    public interface Renderer {
        boolean onDrawFrame(GL10 gl10);

        void onSurfaceChanged(GL10 gl10, int i, int i2);
