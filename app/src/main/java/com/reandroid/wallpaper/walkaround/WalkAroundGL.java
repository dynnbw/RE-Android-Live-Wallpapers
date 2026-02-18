package com.reandroid.wallpaper.walkaround;

import android.content.Context;
import android.content.SharedPreferences;
import android.graphics.SurfaceTexture;
import android.hardware.Camera;
import android.opengl.GLES20;
import android.opengl.Matrix;
import android.view.WindowManager;
import androidx.core.content.ContextCompat;
import androidx.preference.PreferenceManager;
import com.reandroid.wallpaper.R;
import com.reandroid.wallpaper.gles.GLESScene;
import com.reandroid.wallpaper.gles.RawResourceLoader;
import java.io.IOException;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.List;

/* loaded from: classes.dex */
public class WalkAroundGL extends GLESScene {
    private Camera mCamera;
    private int mCameraId;
    private int mCameraRotation;
    private final Context mContext;
    private int mDisplayRotation;
    private boolean mHasPrefInit;
    private boolean mMirrorFront;
    private final float[] mMvp;
    private int mMvpLoc;
    private int mOesTexId;
    private FloatBuffer mPosBuffer;
    private int mPosLoc;
    private int mPreviewHeight;
    private int mPreviewWidth;
    private int mProgram;
    private int mSamplerLoc;
    private SurfaceTexture mSurfaceTexture;
    private FloatBuffer mTexBuffer;
    private int mTexLoc;
    private final float[] mTexMatrix;
    private int mTexMatrixLoc;
    private boolean mUseFront;

    private float getTargetRatioForDisplay(int i, int i2, int i3) {
        float f;
        float f2;
        if (i2 <= 0 || i3 <= 0) {
            return 1.0f;
        }
        if (i == 0 || i == 2) {
            f = i3;
            f2 = i2;
        } else {
            f = i2;
            f2 = i3;
        }
        return f / f2;
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    protected void onCreate() {
    }

    public WalkAroundGL(int i, int i2, Context context) {
        super(i, i2);
        this.mCameraId = -1;
        this.mCameraRotation = 0;
        this.mPreviewWidth = 0;
        this.mPreviewHeight = 0;
        this.mDisplayRotation = 0;
        float[] fArr = new float[16];
        this.mMvp = fArr;
        float[] fArr2 = new float[16];
        this.mTexMatrix = fArr2;
        this.mUseFront = false;
        this.mMirrorFront = true;
        this.mHasPrefInit = false;
        Context applicationContext = context.getApplicationContext();
        this.mContext = applicationContext;
        float[] readRawFloatArray = RawResourceLoader.readRawFloatArray(applicationContext.getResources(), R.raw.walkaround_quad_pos);
        float[] readRawFloatArray2 = RawResourceLoader.readRawFloatArray(applicationContext.getResources(), R.raw.walkaround_quad_tex);
        this.mPosBuffer = toFloatBuffer(readRawFloatArray);
        this.mTexBuffer = toFloatBuffer(readRawFloatArray2);
        Matrix.setIdentityM(fArr, 0);
        Matrix.setIdentityM(fArr2, 0);
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void start() {
        ensureCamera();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void stop() {
        releaseCamera();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void release() {
        releaseCamera();
        int i = this.mProgram;
        if (i != 0) {
            GLES20.glDeleteProgram(i);
            this.mProgram = 0;
        }
        int i2 = this.mOesTexId;
        if (i2 != 0) {
            GLES20.glDeleteTextures(1, new int[]{i2}, 0);
            this.mOesTexId = 0;
        }
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void resize(int i, int i2) {
        super.resize(i, i2);
        updateMvp();
    }

    @Override // com.reandroid.wallpaper.gles.GLESScene
    public void drawFrame(long j) {
        initGLIfNeeded();
        if (this.mProgram == 0) {
            return;
        }
        updatePrefs();
        ensureCamera();
        GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
        GLES20.glClear(16384);
        GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
        SurfaceTexture surfaceTexture = this.mSurfaceTexture;
        if (surfaceTexture == null) {
            return;
        }
        try {
            surfaceTexture.updateTexImage();
            this.mSurfaceTexture.getTransformMatrix(this.mTexMatrix);
            float[] fArr = new float[16];
            buildTexMatrix(fArr);
            GLES20.glUseProgram(this.mProgram);
            GLES20.glUniformMatrix4fv(this.mMvpLoc, 1, false, this.mMvp, 0);
            GLES20.glUniformMatrix4fv(this.mTexMatrixLoc, 1, false, fArr, 0);
            GLES20.glUniform1i(this.mSamplerLoc, 0);
            GLES20.glActiveTexture(33984);
            GLES20.glBindTexture(36197, this.mOesTexId);
            GLES20.glEnableVertexAttribArray(this.mPosLoc);
            GLES20.glEnableVertexAttribArray(this.mTexLoc);
            GLES20.glVertexAttribPointer(this.mPosLoc, 2, 5126, false, 0, (Buffer) this.mPosBuffer);
            GLES20.glVertexAttribPointer(this.mTexLoc, 2, 5126, false, 0, (Buffer) this.mTexBuffer);
            GLES20.glDrawArrays(5, 0, 4);
            GLES20.glDisableVertexAttribArray(this.mPosLoc);
            GLES20.glDisableVertexAttribArray(this.mTexLoc);
        } catch (RuntimeException unused) {
        }
    }

    private void initGLIfNeeded() {
        if (this.mProgram != 0) {
            return;
        }
        String readRawText = RawResourceLoader.readRawText(this.mContext.getResources(), R.raw.walkaround_vs);
        String readRawText2 = RawResourceLoader.readRawText(this.mContext.getResources(), R.raw.walkaround_fs);
        int loadShader = loadShader(35633, readRawText);
        int loadShader2 = loadShader(35632, readRawText2);
        if (loadShader == 0 || loadShader2 == 0) {
            return;
        }
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, loadShader);
        GLES20.glAttachShader(this.mProgram, loadShader2);
        GLES20.glLinkProgram(this.mProgram);
        int[] iArr = new int[1];
        GLES20.glGetProgramiv(this.mProgram, 35714, iArr, 0);
        if (iArr[0] == 0) {
            GLES20.glDeleteProgram(this.mProgram);
            this.mProgram = 0;
            return;
        }
        this.mPosLoc = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mTexLoc = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMvpLoc = GLES20.glGetUniformLocation(this.mProgram, "uMVP");
        this.mTexMatrixLoc = GLES20.glGetUniformLocation(this.mProgram, "uTexMatrix");
        this.mSamplerLoc = GLES20.glGetUniformLocation(this.mProgram, "uTex");
        int createOesTexture = createOesTexture();
        this.mOesTexId = createOesTexture;
        if (createOesTexture != 0) {
            this.mSurfaceTexture = new SurfaceTexture(this.mOesTexId);
            this.mSurfaceTexture.setDefaultBufferSize(this.mWidth, this.mHeight);
        }
    }

    private void updatePrefs() {
        SharedPreferences defaultSharedPreferences = PreferenceManager.getDefaultSharedPreferences(this.mContext);
        boolean z = defaultSharedPreferences.getBoolean("walkaround_use_front", false);
        boolean z2 = defaultSharedPreferences.getBoolean("walkaround_mirror_front", true);
        if (this.mHasPrefInit && z == this.mUseFront && z2 == this.mMirrorFront) {
            return;
        }
        this.mUseFront = z;
        this.mMirrorFront = z2;
        this.mHasPrefInit = true;
        restartCamera();
    }

    private void ensureCamera() {
        int i;
        if (this.mCamera == null && ContextCompat.checkSelfPermission(this.mContext, "android.permission.CAMERA") == 0 && this.mSurfaceTexture != null) {
            int findCameraId = findCameraId(this.mUseFront);
            if (findCameraId == -1) {
                findCameraId = findCameraId(!this.mUseFront);
            }
            if (findCameraId == -1) {
                return;
            }
            try {
                Camera open = Camera.open(findCameraId);
                this.mCamera = open;
                this.mCameraId = findCameraId;
                Camera.Parameters parameters = open.getParameters();
                int displayRotation = getDisplayRotation();
                this.mDisplayRotation = displayRotation;
                Camera.Size chooseBestSize = chooseBestSize(parameters.getSupportedPreviewSizes(), getTargetRatioForDisplay(displayRotation, this.mWidth, this.mHeight));
                if (chooseBestSize != null) {
                    parameters.setPreviewSize(chooseBestSize.width, chooseBestSize.height);
                    this.mPreviewWidth = chooseBestSize.width;
                    this.mPreviewHeight = chooseBestSize.height;
                }
                if (parameters.getSupportedFocusModes() != null && parameters.getSupportedFocusModes().contains("continuous-video")) {
                    parameters.setFocusMode("continuous-video");
                }
                this.mCamera.setParameters(parameters);
                int cameraDisplayOrientation = getCameraDisplayOrientation(findCameraId, this.mDisplayRotation);
                this.mCameraRotation = cameraDisplayOrientation;
                this.mCamera.setDisplayOrientation(cameraDisplayOrientation);
                this.mCamera.setPreviewTexture(this.mSurfaceTexture);
                int i2 = this.mPreviewWidth;
                if (i2 > 0 && (i = this.mPreviewHeight) > 0) {
                    this.mSurfaceTexture.setDefaultBufferSize(i2, i);
                }
                this.mCamera.startPreview();
                updateMvp();
            } catch (IOException | RuntimeException unused) {
                releaseCamera();
            }
        }
    }

    private void restartCamera() {
        releaseCamera();
        ensureCamera();
    }

    private void releaseCamera() {
        Camera camera = this.mCamera;
        if (camera != null) {
            try {
                camera.stopPreview();
            } catch (RuntimeException unused) {
            }
            this.mCamera.release();
            this.mCamera = null;
            this.mCameraId = -1;
            this.mCameraRotation = 0;
            this.mPreviewWidth = 0;
            this.mPreviewHeight = 0;
        }
    }

    private int findCameraId(boolean z) {
        int numberOfCameras = Camera.getNumberOfCameras();
        Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
        for (int i = 0; i < numberOfCameras; i++) {
            Camera.getCameraInfo(i, cameraInfo);
            if (z && cameraInfo.facing == 1) {
                return i;
            }
            if (!z && cameraInfo.facing == 0) {
                return i;
            }
        }
        return -1;
    }

    private int getDisplayRotation() {
        WindowManager windowManager = (WindowManager) this.mContext.getSystemService("window");
        if (windowManager != null) {
            return windowManager.getDefaultDisplay().getRotation();
        }
        return 0;
    }

    private int getCameraDisplayOrientation(int i, int i2) {
        Camera.CameraInfo cameraInfo = new Camera.CameraInfo();
        Camera.getCameraInfo(i, cameraInfo);
        int i3 = i2 == 1 ? 90 : i2 == 2 ? 180 : i2 == 3 ? 270 : 0;
        if (cameraInfo.facing == 1) {
            return (360 - ((cameraInfo.orientation + i3) % 360)) % 360;
        }
        return ((cameraInfo.orientation - i3) + 360) % 360;
    }

    private Camera.Size chooseBestSize(List<Camera.Size> list, float f) {
        Camera.Size size = null;
        if (list == null || list.isEmpty()) {
            return null;
        }
        float f2 = Float.MAX_VALUE;
        int i = 0;
        for (Camera.Size size2 : list) {
            float abs = Math.abs((size2.width / size2.height) - f);
            int i2 = size2.width * size2.height;
            if (abs < f2 || (Math.abs(abs - f2) < 0.001f && i2 > i)) {
                size = size2;
                f2 = abs;
                i = i2;
            }
        }
        return size != null ? size : list.get(0);
    }

    private void updateMvp() {
        float f;
        float f2;
        if (this.mWidth <= 0 || this.mHeight <= 0) {
            return;
        }
        int i = this.mPreviewWidth;
        if (i <= 0) {
            i = this.mWidth;
        }
        int i2 = this.mPreviewHeight;
        if (i2 <= 0) {
            i2 = this.mHeight;
        }
        int i3 = this.mCameraRotation;
        float f3 = i3 == 90 || i3 == 270 ? i2 / i : i / i2;
        float f4 = this.mWidth / this.mHeight;
        if (f4 > f3) {
            f = f4 / f3;
        } else {
            if (f4 < f3) {
                f2 = f3 / f4;
                f = 1.0f;
                Matrix.setIdentityM(this.mMvp, 0);
                Matrix.scaleM(this.mMvp, 0, f, f2, 1.0f);
            }
            f = 1.0f;
        }
        f2 = 1.0f;
        Matrix.setIdentityM(this.mMvp, 0);
        Matrix.scaleM(this.mMvp, 0, f, f2, 1.0f);
    }

    private void buildTexMatrix(float[] fArr) {
        System.arraycopy(this.mTexMatrix, 0, fArr, 0, 16);
        if (this.mUseFront && this.mMirrorFront) {
            float[] fArr2 = new float[16];
            Matrix.setIdentityM(fArr2, 0);
            Matrix.translateM(fArr2, 0, 1.0f, 0.0f, 0.0f);
            Matrix.scaleM(fArr2, 0, -1.0f, 1.0f, 1.0f);
            float[] fArr3 = new float[16];
            Matrix.multiplyMM(fArr3, 0, fArr2, 0, fArr, 0);
            System.arraycopy(fArr3, 0, fArr, 0, 16);
        }
    }

    private int createOesTexture() {
        int[] iArr = new int[1];
        GLES20.glGenTextures(1, iArr, 0);
        int i = iArr[0];
        if (i == 0) {
            return 0;
        }
        GLES20.glBindTexture(36197, i);
        GLES20.glTexParameteri(36197, 10241, 9729);
        GLES20.glTexParameteri(36197, 10240, 9729);
        GLES20.glTexParameteri(36197, 10242, 33071);
        GLES20.glTexParameteri(36197, 10243, 33071);
        return i;
    }

    private int loadShader(int i, String str) {
        int glCreateShader = GLES20.glCreateShader(i);
        GLES20.glShaderSource(glCreateShader, str);
        GLES20.glCompileShader(glCreateShader);
        int[] iArr = new int[1];
        GLES20.glGetShaderiv(glCreateShader, 35713, iArr, 0);
        if (iArr[0] != 0) {
            return glCreateShader;
        }
        GLES20.glDeleteShader(glCreateShader);
        return 0;
    }

    private FloatBuffer toFloatBuffer(float[] fArr) {
        ByteBuffer allocateDirect = ByteBuffer.allocateDirect(fArr.length * 4);
        allocateDirect.order(ByteOrder.nativeOrder());
        FloatBuffer asFloatBuffer = allocateDirect.asFloatBuffer();
        asFloatBuffer.put(fArr);
        asFloatBuffer.position(0);
        return asFloatBuffer;
    }
}
