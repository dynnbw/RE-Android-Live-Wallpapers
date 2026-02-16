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

    public interface Renderer {
        boolean onDrawFrame(GL10 gl10);
        void onSurfaceChanged(GL10 gl10, int i, int i2);
        void onSurfaceCreated(GL10 gl10, EGLConfig eGLConfig);
    }

    @Override
    public WallpaperService.Engine onCreateEngine() {
        return new GLEngine(this);
    }

    @Override
    public void onRebind(Intent intent) {
        Log.i("GLWallpaperService", "onRebind() Intent=" + intent.toString());
        super.onRebind(intent);
    }

    public class GLEngine extends WallpaperService.Engine {
        private GLSurfaceView.EGLConfigChooser mEGLConfigChooser;
        private GLSurfaceView.EGLContextFactory mEGLContextFactory;
        private GLSurfaceView.EGLWindowSurfaceFactory mEGLWindowSurfaceFactory;
        public GLThread mGLThread;
        private GLWrapper mGLWrapper;
        final GLWallpaperService this$0;

        public GLEngine(GLWallpaperService gLWallpaperService) {
            super(gLWallpaperService);
            this.this$0 = gLWallpaperService;
        }

        @Override
        public Bundle onCommand(String str, int i, int i2, int i3, Bundle bundle, boolean z) {
            Log.i("onCommand", "onCommand() action=" + str);
            return super.onCommand(str, i, i2, i3, bundle, z);
        }

        @Override
        public void onVisibilityChanged(boolean z) {
            if (z) {
                onResume();
            } else {
                onPause();
            }
        }
        // ...existing code...
    }
    // ...existing code...
}
