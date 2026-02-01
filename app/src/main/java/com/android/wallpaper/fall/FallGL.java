package com.android.wallpaper.fall;

import android.content.res.Resources;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.opengl.GLES20;
import android.opengl.GLUtils;
import android.opengl.Matrix;
import android.util.Log;
import com.android.wallpaper.R;
import com.android.wallpaper.gles.GLESScene;
import com.android.wallpaper.settings.WallpaperSettings;
import java.nio.Buffer;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.nio.ShortBuffer;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/* loaded from: classes.dex */
public class FallGL extends GLESScene {
    private static final int DEFAULT_LEAVES_COUNT = 14;
    private static final float LEAF_SIZE = 0.55f;
    private static final int MAX_DROPS = 10;
    private static final int MESH_RESOLUTION = 48;
    private static final float RIPPLE_SPEED = 0.3f;
    private static final String TAG = "FallGL";
    private static final int WATER_MESH_DROPS = 10;
    private int mAlphaHandle;
    private float mBackgroundScale;
    private int mColorHandle;
    private float mDeltaTime;
    private Drop[] mDrops;
    private int mFrameCount;
    private boolean mGLInitialized;
    private float mGlHeight;
    private float mGlWidth;
    private boolean mInitialized;
    private int mLastLeafCount;
    private long mLastTimeMs;
    private int mLeafCount;
    private Leaf[] mLeaves;
    private int mLeavesTexture;
    private float[] mMVPMatrix;
    private int mMatrixHandle;
    private int mMeshHeight;
    private int mMeshWidth;
    private float[] mModelMatrix;
    private int mPositionHandle;
    private int mProgram;
    private float[] mProjectionMatrix;
    private Random mRandom;
    private Resources mResources;
    private float mRippleTime;
    private int mRiverbedTexture;
    private int mRotate;
    private int mSamplerHandle;
    private int mTexCoordHandle;
    private float[] mViewMatrix;
    private Drop[] mWaterDrops;
    private int mWaterMeshIndexCount;
    private short[] mWaterMeshIndices;
    private FloatBuffer mWaterMeshTexCoordBuffer;
    private float[] mWaterMeshTexCoordsBase;
    private FloatBuffer mWaterMeshVertexBuffer;
    private int mWaterMeshVertexCount;
    private float[] mWaterMeshVertices;
    private float mXOffset;

    private static class Leaf {
        float altitude;
        float angle;
        float deltaX;
        float deltaY;
        boolean rippled;
        float scale;
        float spin;
        float u1;
        float u2;
        float x;
        float y;

        private Leaf() {
            this.rippled = false;
        }

        void init(Random random, int leafTexCount, boolean startAboveWater) {
            int sprite = random.nextInt(leafTexCount);
            this.x = (random.nextFloat() - 0.5f) * 4.0f;
            this.y = (random.nextFloat() - 0.5f) * 3.333f;
            this.scale = (random.nextFloat() * 0.1f) + 0.4f;
            this.angle = random.nextFloat() * 360.0f;
            this.spin = (random.nextFloat() - 0.5f) * 0.016f;
            this.u1 = sprite / leafTexCount;
            this.u2 = (sprite + 1) / leafTexCount;
            this.altitude = startAboveWater ? 0.7f : -1.0f;
            this.deltaX = (random.nextFloat() - 0.5f) * 0.02f;
            this.deltaY = -((random.nextFloat() * 0.008f) + 0.036f);
            this.rippled = !startAboveWater;
        }
    }

    private static class Drop {
        float ampE;
        float ampS;
        float spread;
        float x;
        float y;

        private Drop() {
        }

        void init() {
            this.ampS = 0.0f;
            this.ampE = 0.0f;
            this.spread = 1.0f;
        }

        void update(float dt) {
            float f = this.ampS;
            if (f > 0.0f) {
                float f2 = this.spread + (30.0f * dt);
                this.spread = f2;
                this.ampE = f / f2;
            }
        }
    }

    public FallGL(int width, int height) {
        super(width, height);
        this.mRandom = new Random();
        this.mLeafCount = 14;
        this.mLastLeafCount = 14;
        this.mProjectionMatrix = new float[16];
        this.mViewMatrix = new float[16];
        this.mModelMatrix = new float[16];
        this.mMVPMatrix = new float[16];
        this.mInitialized = false;
        this.mGLInitialized = false;
        this.mFrameCount = 0;
        this.mXOffset = 0.5f;
        this.mRotate = 0;
        this.mGlWidth = 2.0f;
        this.mGlHeight = 3.333f;
        this.mBackgroundScale = 0.75f;
        this.mRippleTime = 0.0f;
        this.mLastTimeMs = System.currentTimeMillis();
        Log.d(TAG, "FallGL created: " + width + "x" + height);
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setResources(Resources res) {
        this.mResources = res;
        Log.d(TAG, "setResources called");
    }

    @Override // com.android.wallpaper.gles.GLESScene
    protected void onCreate() {
        Log.d(TAG, "onCreate() called, mResources=" + this.mResources + ", width=" + this.mWidth + ", height=" + this.mHeight);
        prepareNonGLResources();
        if (this.mResources == null) {
            Log.w(TAG, "onCreate: resources null, GL init will occur on GL thread when context is current");
        }
    }

    private void prepareNonGLResources() {
        if (this.mInitialized) {
            return;
        }
        this.mInitialized = true;
        int fallLeafCount = WallpaperSettings.getFallLeafCount(14);
        this.mLeafCount = fallLeafCount;
        this.mLastLeafCount = fallLeafCount;
        this.mLeaves = new Leaf[fallLeafCount];
        int i = 0;
        while (true) {
            if (i >= this.mLeafCount) {
                break;
            }
            this.mLeaves[i] = new Leaf();
            this.mLeaves[i].init(this.mRandom, 8, false);
            i++;
        }
        Log.d(TAG, "Prepared " + this.mLeafCount + " leaves");
        this.mDrops = new Drop[10];
        for (int i2 = 0; i2 < 10; i2++) {
            this.mDrops[i2] = new Drop();
            this.mDrops[i2].init();
        }
        Log.d(TAG, "Prepared 10 drops");
        this.mRotate = this.mWidth <= this.mHeight ? 0 : 1;
        float width = this.mWidth > this.mHeight ? this.mHeight : this.mWidth;
        float height = this.mWidth > this.mHeight ? this.mWidth : this.mHeight;
        this.mGlHeight = (height * 2.0f) / width;
        this.mWaterDrops = new Drop[10];
        for (int i3 = 0; i3 < 10; i3++) {
            this.mWaterDrops[i3] = new Drop();
            this.mWaterDrops[i3].init();
        }
        createWaterMesh();
        Log.d(TAG, "Water mesh created");
        Matrix.setLookAtM(this.mViewMatrix, 0, 0.0f, 0.0f, 1.0f, 0.0f, 0.0f, 0.0f, 0.0f, 1.0f, 0.0f);
        float[] fArr = this.mProjectionMatrix;
        float f = this.mGlHeight;
        Matrix.orthoM(fArr, 0, -1.0f, 1.0f, (-f) / 2.0f, f / 2.0f, 0.1f, 10.0f);
        Log.d(TAG, "Non-GL matrices initialized");
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void resize(int width, int height) {
        super.resize(width, height);
        this.mRotate = width > height ? 1 : 0;
        float w = width > height ? height : width;
        float h = width > height ? width : height;
        float f = (h * 2.0f) / w;
        this.mGlHeight = f;
        Matrix.orthoM(this.mProjectionMatrix, 0, -1.0f, 1.0f, (-f) / 2.0f, f / 2.0f, 0.1f, 10.0f);
        createWaterMesh();
    }

    private void createWaterMesh() {
        float height = this.mGlHeight;
        int wResolution = 48 + 2;
        int hResolution = ((int) ((48.0f * height) / 2.0f)) + 2;
        List<Float> vertices = new ArrayList<>();
        List<Float> texCoords = new ArrayList<>();
        for (int y = 0; y <= hResolution; y++) {
            float yOffset = ((((y / hResolution) * 2.0f) - 1.0f) * height) / 2.0f;
            for (int x = 0; x <= wResolution; x++) {
                float xPos = ((x / wResolution) * 2.0f) - 1.0f;
                vertices.add(Float.valueOf(xPos));
                vertices.add(Float.valueOf(yOffset));
                vertices.add(Float.valueOf(0.0f));
                texCoords.add(Float.valueOf(x / wResolution));
                texCoords.add(Float.valueOf(y / hResolution));
            }
        }
        List<Integer> indices = new ArrayList<>();
        for (int y2 = 0; y2 < hResolution; y2++) {
            int yOffset2 = (wResolution + 1) * y2;
            for (int x2 = 0; x2 < wResolution; x2++) {
                int index = yOffset2 + x2;
                int iWR1 = index + wResolution + 1;
                indices.add(Integer.valueOf(index));
                indices.add(Integer.valueOf(index + 1));
                indices.add(Integer.valueOf(iWR1));
                indices.add(Integer.valueOf(index + 1));
                indices.add(Integer.valueOf(iWR1 + 1));
                indices.add(Integer.valueOf(iWR1));
            }
        }
        int y3 = vertices.size();
        this.mWaterMeshVertexCount = y3 / 3;
        this.mWaterMeshIndexCount = indices.size();
        this.mMeshWidth = wResolution + 1;
        this.mMeshHeight = hResolution + 1;
        float[] vertexArray = new float[vertices.size()];
        for (int i = 0; i < vertices.size(); i++) {
            vertexArray[i] = vertices.get(i).floatValue();
        }
        this.mWaterMeshVertices = (float[]) vertexArray.clone();
        FloatBuffer asFloatBuffer = ByteBuffer.allocateDirect(vertexArray.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mWaterMeshVertexBuffer = asFloatBuffer;
        asFloatBuffer.put(vertexArray).position(0);
        float[] texCoordArray = new float[texCoords.size()];
        for (int i2 = 0; i2 < texCoords.size(); i2++) {
            texCoordArray[i2] = texCoords.get(i2).floatValue();
        }
        this.mWaterMeshTexCoordsBase = (float[]) texCoordArray.clone();
        FloatBuffer asFloatBuffer2 = ByteBuffer.allocateDirect(texCoordArray.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        this.mWaterMeshTexCoordBuffer = asFloatBuffer2;
        asFloatBuffer2.put(texCoordArray).position(0);
        this.mWaterMeshIndices = new short[indices.size()];
        for (int i3 = 0; i3 < indices.size(); i3++) {
            this.mWaterMeshIndices[i3] = (short) indices.get(i3).intValue();
        }
        Log.d(TAG, "Water mesh: " + this.mWaterMeshVertexCount + " vertices, " + this.mWaterMeshIndexCount + " indices");
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void start() {
        if (!this.mGLInitialized) {
            this.mGLInitialized = true;
            GLES20.glClearColor(0.0f, 0.0f, 0.0f, 1.0f);
            Log.d(TAG, "GL: Set clear color to black (0, 0, 0)");
            GLES20.glEnable(3042);
            GLES20.glBlendFunc(770, 771);
            GLES20.glViewport(0, 0, this.mWidth, this.mHeight);
            Log.d(TAG, "GL: Set viewport to " + this.mWidth + "x" + this.mHeight);
            Log.d(TAG, "GL thread: Creating program...");
            createProgram();
            Log.d(TAG, "GL thread: Loading textures...");
            try {
                this.mLeavesTexture = loadTexture(R.drawable.leaves);
                Log.d(TAG, "Leaves texture loaded: " + this.mLeavesTexture);
            } catch (Exception e) {
                Log.e(TAG, "Error loading leaves texture on GL thread", e);
                this.mLeavesTexture = createPlaceholderTexture(128, 128, Color.parseColor("#8B4513"));
                Log.d(TAG, "Created placeholder leaves texture: " + this.mLeavesTexture);
            }
            try {
                this.mRiverbedTexture = loadTexture(R.drawable.pond);
                Log.d(TAG, "Riverbed texture loaded: " + this.mRiverbedTexture);
            } catch (Exception e2) {
                Log.e(TAG, "Error loading riverbed texture on GL thread", e2);
                this.mRiverbedTexture = createPlaceholderTexture(256, 256, Color.parseColor("#4A6FA5"));
                Log.d(TAG, "Created placeholder riverbed texture: " + this.mRiverbedTexture);
            }
            Log.d(TAG, "GL initialization complete");
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void onCommand(String action, int x, int y, int z) {
        Log.i(TAG, "onCommand: action=" + action + " x=" + x + " y=" + y + " z=" + z);
        if (action != null && action.toLowerCase().contains("tap")) {
            addDrop(x, y);
        }
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void setOffset(float xOffset, float yOffset, int xPixels, int yPixels) {
        this.mXOffset = xOffset;
    }

    private void createProgram() {
        int vs = compileShader(35633, "uniform mat4 uMVPMatrix;\nattribute vec4 aPosition;\nattribute vec2 aTexCoord;\nvarying vec2 vTexCoord;\nvoid main() {\n  gl_Position = uMVPMatrix * aPosition;\n  vTexCoord = aTexCoord;\n}\n");
        int fs = compileShader(35632, "precision mediump float;\nuniform sampler2D uSampler;\nuniform float uAlpha;\nuniform vec4 uColor;\nvarying vec2 vTexCoord;\nvoid main() {\n  vec4 texColor = texture2D(uSampler, vTexCoord);\n  gl_FragColor = texColor * uColor;\n  gl_FragColor.a *= uAlpha;\n}\n");
        if (vs == 0 || fs == 0) {
            Log.e(TAG, "Shader compilation failed!");
            return;
        }
        int glCreateProgram = GLES20.glCreateProgram();
        this.mProgram = glCreateProgram;
        GLES20.glAttachShader(glCreateProgram, vs);
        GLES20.glAttachShader(this.mProgram, fs);
        GLES20.glLinkProgram(this.mProgram);
        int[] linkStatus = new int[1];
        GLES20.glGetProgramiv(this.mProgram, 35714, linkStatus, 0);
        if (linkStatus[0] != 1) {
            Log.e(TAG, "Program linking failed: " + GLES20.glGetProgramInfoLog(this.mProgram));
        }
        this.mPositionHandle = GLES20.glGetAttribLocation(this.mProgram, "aPosition");
        this.mTexCoordHandle = GLES20.glGetAttribLocation(this.mProgram, "aTexCoord");
        this.mMatrixHandle = GLES20.glGetUniformLocation(this.mProgram, "uMVPMatrix");
        this.mAlphaHandle = GLES20.glGetUniformLocation(this.mProgram, "uAlpha");
        this.mSamplerHandle = GLES20.glGetUniformLocation(this.mProgram, "uSampler");
        this.mColorHandle = GLES20.glGetUniformLocation(this.mProgram, "uColor");
        Log.d(TAG, "Program created. Handles: pos=" + this.mPositionHandle + ", tex=" + this.mTexCoordHandle + ", matrix=" + this.mMatrixHandle + ", alpha=" + this.mAlphaHandle + ", sampler=" + this.mSamplerHandle + ", color=" + this.mColorHandle);
        GLES20.glDeleteShader(vs);
        GLES20.glDeleteShader(fs);
    }

    private int compileShader(int shaderType, String source) {
        int shader = GLES20.glCreateShader(shaderType);
        GLES20.glShaderSource(shader, source);
        GLES20.glCompileShader(shader);
        int[] compileStatus = new int[1];
        GLES20.glGetShaderiv(shader, 35713, compileStatus, 0);
        if (compileStatus[0] != 1) {
            String type = shaderType == 35633 ? "VERTEX" : "FRAGMENT";
            Log.e(TAG, type + " shader compilation failed: " + GLES20.glGetShaderInfoLog(shader));
            return 0;
        }
        return shader;
    }

    private int loadTexture(int resourceId) {
        BitmapFactory.Options options = new BitmapFactory.Options();
        options.inScaled = false;
        options.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap bitmap = BitmapFactory.decodeResource(this.mResources, resourceId, options);
        if (bitmap == null) {
            Log.e(TAG, "Failed to decode resource: " + resourceId);
            return 0;
        }
        Log.d(TAG, "Loading texture: " + resourceId + " (" + bitmap.getWidth() + "x" + bitmap.getHeight() + ")");
        int[] texture = new int[1];
        GLES20.glGenTextures(1, texture, 0);
        GLES20.glBindTexture(3553, texture[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLES20.glTexParameteri(3553, 10242, 33071);
        GLES20.glTexParameteri(3553, 10243, 33071);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        int glError = GLES20.glGetError();
        if (glError != 0) {
            Log.e(TAG, "GL Error loading texture: " + glError);
        }
        bitmap.recycle();
        return texture[0];
    }

    private int createPlaceholderTexture(int width, int height, int color) {
        Log.d(TAG, "Creating placeholder texture: " + width + "x" + height);
        Bitmap bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmap);
        canvas.drawColor(color);
        int[] texture = new int[1];
        GLES20.glGenTextures(1, texture, 0);
        GLES20.glBindTexture(3553, texture[0]);
        GLES20.glTexParameteri(3553, 10241, 9728);
        GLES20.glTexParameteri(3553, 10240, 9728);
        GLUtils.texImage2D(3553, 0, bitmap, 0);
        bitmap.recycle();
        return texture[0];
    }

    @Override // com.android.wallpaper.gles.GLESScene
    public void drawFrame(long timeMs) {
        long now = System.currentTimeMillis();
        float min = Math.min((now - this.mLastTimeMs) * 0.001f, 0.2f);
        this.mDeltaTime = min;
        this.mLastTimeMs = now;
        this.mRippleTime += min * RIPPLE_SPEED;
        if (this.mFrameCount == 0) {
            Log.d(TAG, "First drawFrame() start");
        }
        this.mFrameCount++;
        GLES20.glClear(16640);
        if (!this.mInitialized) {
            if (this.mResources != null) {
                Log.d(TAG, "Resources now available in drawFrame, initializing GL resources via start()");
                start();
            } else {
                return;
            }
        }
        int i = this.mProgram;
        if (i == 0) {
            Log.w(TAG, "Program not initialized");
            return;
        }
        GLES20.glUseProgram(i);
        updateDrops();
        updateLeaves();
        drawWaterQuad();
        for (Leaf leaf : this.mLeaves) {
            drawLeaf(leaf);
        }
        int glError = GLES20.glGetError();
        if (glError != 0) {
            Log.w(TAG, "GL Error in drawFrame: " + glError);
        }
    }

    private void drawWaterQuad() {
        updateWaterMesh();
        Matrix.setIdentityM(this.mModelMatrix, 0);
        float[] mv = new float[16];
        Matrix.multiplyMM(mv, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, mv, 0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glUniform1f(this.mAlphaHandle, 1.0f);
        GLES20.glUniform4f(this.mColorHandle, 1.0f, 1.0f, 1.0f, 1.0f);
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        this.mWaterMeshVertexBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 12, (Buffer) this.mWaterMeshVertexBuffer);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        this.mWaterMeshTexCoordBuffer.position(0);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 8, (Buffer) this.mWaterMeshTexCoordBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, this.mRiverbedTexture);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        ShortBuffer indexBuffer = ByteBuffer.allocateDirect(this.mWaterMeshIndices.length * 2).order(ByteOrder.nativeOrder()).asShortBuffer();
        indexBuffer.put(this.mWaterMeshIndices).position(0);
        GLES20.glDrawElements(4, this.mWaterMeshIndexCount, 5123, indexBuffer);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    private void updateWaterMesh() {
        float varU;
        float varV;
        float posX;
        if (this.mWaterMeshVertices == null) {
            return;
        }
        for (Drop drop : this.mWaterDrops) {
            drop.spread += this.mDeltaTime * 30.0f;
            drop.ampE = drop.ampS / drop.spread;
        }
        float height = this.mGlHeight;
        int hResolution = ((int) ((48.0f * height) / 2.0f)) + 2;
        float[] deformedTex = new float[this.mWaterMeshTexCoordsBase.length];
        for (int y = 0; y < hResolution; y++) {
            int x = 0;
            while (x < 50) {
                int vertexIdx = ((y * 50) + x) * 3;
                float[] fArr = this.mWaterMeshVertices;
                float xPos = fArr[vertexIdx];
                float yPos = fArr[vertexIdx + 1];
                float posX2 = xPos;
                float varU2 = posX2 + 1.0f;
                float f = this.mGlHeight;
                float varV2 = yPos + (f * 0.5f);
                float dxMul = 1.0f;
                if (this.mRotate < 1) {
                    float vScale = (3.333f / f) * 0.33f;
                    varV = varV2 * vScale;
                    float f2 = this.mXOffset;
                    varU = (varU2 * 0.25f) + (f2 * 0.5f);
                    posX2 += f2 * 2.0f;
                } else {
                    varU = varU2 * 0.5f;
                    float vScale2 = (3.333f / f) * 0.3125f;
                    varV = varV2 * vScale2;
                    dxMul = 2.5f;
                }
                float f3 = this.mBackgroundScale;
                float varU3 = ((varU - 0.5f) * f3) + 0.5f;
                float varV3 = ((varV - 0.5f) * f3) + 0.5f;
                float scaleX = (this.mMeshWidth - 1) * 0.5f;
                float height2 = height;
                float scaleY = (this.mMeshHeight - 1) * 0.5f;
                float posScaledX = (posX2 + 1.0f) * scaleX;
                float posScaledY = ((yPos / (f * 0.5f)) + 1.0f) * scaleY;
                Drop[] dropArr = this.mWaterDrops;
                int hResolution2 = hResolution;
                int hResolution3 = dropArr.length;
                int i = 0;
                while (i < hResolution3) {
                    int i2 = hResolution3;
                    Drop drop2 = dropArr[i];
                    Drop[] dropArr2 = dropArr;
                    float dx = drop2.x - posScaledX;
                    int vertexIdx2 = vertexIdx;
                    float dy = drop2.y - posScaledY;
                    float dx2 = dx * dxMul;
                    float posScaledY2 = posScaledY;
                    float posScaledY3 = (dx2 * dx2) + (dy * dy);
                    float yPos2 = yPos;
                    float xPos2 = xPos;
                    float dist = (float) Math.sqrt(posScaledY3);
                    if (dist >= drop2.spread) {
                        posX = posX2;
                    } else {
                        posX = posX2;
                        float amp = (((drop2.ampE * 0.12f) * dist) / (drop2.spread * drop2.spread)) * ((float) Math.sin(drop2.spread - dist));
                        varU3 += dx2 * amp;
                        varV3 += dy * amp;
                    }
                    i++;
                    hResolution3 = i2;
                    dropArr = dropArr2;
                    vertexIdx = vertexIdx2;
                    xPos = xPos2;
                    yPos = yPos2;
                    posScaledY = posScaledY2;
                    posX2 = posX;
                }
                int texIdx = ((y * 50) + x) * 2;
                deformedTex[texIdx] = varU3;
                deformedTex[texIdx + 1] = varV3;
                x++;
                hResolution = hResolution2;
                height = height2;
            }
        }
        this.mWaterMeshTexCoordBuffer.clear();
        this.mWaterMeshTexCoordBuffer.put(deformedTex).position(0);
    }

    private void updateDrops() {
        for (Drop drop : this.mDrops) {
            drop.update(this.mDeltaTime);
        }
        if (this.mRandom.nextFloat() < RIPPLE_SPEED) {
            int idx = this.mRandom.nextInt(10);
            Drop drop2 = this.mDrops[idx];
            drop2.ampS = 1.0f;
            drop2.spread = 0.0f;
            drop2.x = (this.mRandom.nextFloat() - 0.5f) * 2.0f;
            drop2.y = (this.mRandom.nextFloat() - 0.5f) * 3.0f;
        }
    }

    private void updateLeaves() {
        int desiredCount = WallpaperSettings.getFallLeafCount(14);
        if (desiredCount != this.mLastLeafCount && desiredCount > 0) {
            this.mLeafCount = desiredCount;
            this.mLastLeafCount = desiredCount;
            this.mLeaves = new Leaf[desiredCount];
            for (int i = 0; i < this.mLeafCount; i++) {
                this.mLeaves[i] = new Leaf();
                this.mLeaves[i].init(this.mRandom, 8, false);
            }
            Log.d(TAG, "Updated leaf count to " + this.mLeafCount);
        }
        for (Leaf leaf : this.mLeaves) {
            if (leaf.altitude <= 0.0f) {
                if (!leaf.rippled) {
                    genLeafDrop(leaf, 1.5f);
                    leaf.rippled = true;
                    leaf.spin *= 0.25f;
                }
                leaf.x += leaf.deltaX * this.mDeltaTime;
                leaf.y += leaf.deltaY * this.mDeltaTime;
                leaf.angle += leaf.spin;
                if (leaf.x > 2.0f || leaf.x < -2.0f || leaf.y < -1.67f) {
                    leaf.init(this.mRandom, 8, true);
                }
            } else {
                leaf.altitude -= this.mDeltaTime * 0.15f;
                leaf.angle += leaf.spin * 2.0f;
            }
        }
    }

    private void genLeafDrop(Leaf leaf, float amplitude) {
        float posX = leaf.x / this.mGlWidth;
        float posY = leaf.y;
        float scaleX = (this.mMeshWidth - 1) * 0.5f;
        float scaleY = (this.mMeshHeight - 1) * 0.5f;
        float meshX = (posX + 1.0f) * scaleX;
        float meshY = ((posY / (this.mGlHeight * 0.5f)) + 1.0f) * scaleY;
        int iMin = 0;
        float minAmp = Float.MAX_VALUE;
        for (int ct = 0; ct < 10; ct++) {
            if (this.mWaterDrops[ct].ampE < minAmp) {
                iMin = ct;
                minAmp = this.mWaterDrops[ct].ampE;
            }
        }
        Drop drop = this.mWaterDrops[iMin];
        drop.ampS = amplitude;
        drop.spread = 0.0f;
        drop.x = meshX;
        drop.y = meshY;
        Log.i(TAG, "Leaf drop at mesh coords: (" + meshX + ", " + meshY + "), amplitude: " + amplitude);
    }

    private void drawLeaf(Leaf leaf) {
        float leafAlpha;
        if (leaf.altitude > 0.0f) {
            float shadowAlpha = 1.0f;
            if (leaf.altitude >= 0.4f) {
                shadowAlpha = 1.0f - ((leaf.altitude - 0.4f) / 0.1f);
            }
            float shadowAlpha2 = clamp(shadowAlpha, 0.0f, 1.0f) * 0.15f;
            float shadowAlpha3 = leaf.altitude;
            float shadowOffset = shadowAlpha3 * 0.2f;
            drawLeafQuad(leaf.x - shadowOffset, leaf.y - shadowOffset, leaf.scale, leaf.angle, leaf.u1, leaf.u2, this.mLeavesTexture, shadowAlpha2, true);
        }
        if (leaf.altitude <= 0.0f) {
            leafAlpha = 1.0f;
        } else {
            float leafAlpha2 = 1.0f;
            if (leaf.altitude >= 0.4f) {
                leafAlpha2 = 1.0f - ((leaf.altitude - 0.4f) / 0.1f);
            }
            leafAlpha = clamp(leafAlpha2, 0.0f, 1.0f);
        }
        drawLeafQuad(leaf.x, leaf.y, leaf.scale, leaf.angle, leaf.u1, leaf.u2, this.mLeavesTexture, leafAlpha, false);
    }

    private void drawLeafQuad(float x, float y, float scale, float rotation, float u1, float u2, int texture, float alpha, boolean silhouette) {
        float drawX = x - (this.mXOffset * 2.0f);
        Matrix.setIdentityM(this.mModelMatrix, 0);
        Matrix.translateM(this.mModelMatrix, 0, drawX, y, 0.0f);
        Matrix.rotateM(this.mModelMatrix, 0, rotation, 0.0f, 0.0f, 1.0f);
        Matrix.scaleM(this.mModelMatrix, 0, scale, scale, 1.0f);
        float[] mvMatrix = new float[16];
        Matrix.multiplyMM(mvMatrix, 0, this.mViewMatrix, 0, this.mModelMatrix, 0);
        Matrix.multiplyMM(this.mMVPMatrix, 0, this.mProjectionMatrix, 0, mvMatrix, 0);
        drawQuad(-0.55f, -0.55f, LEAF_SIZE, LEAF_SIZE, texture, u1, u2, alpha, silhouette);
    }

    private void drawQuad(float left, float top, float right, float bottom, int texture, float u1, float u2, float alpha, boolean silhouette) {
        float[] vertices = {left, bottom, 0.0f, u1, 0.0f, right, bottom, 0.0f, u2, 0.0f, right, top, 0.0f, u2, 1.0f, left, top, 0.0f, u1, 1.0f};
        FloatBuffer vertexBuffer = ByteBuffer.allocateDirect(vertices.length * 4).order(ByteOrder.nativeOrder()).asFloatBuffer();
        vertexBuffer.put(vertices).position(0);
        GLES20.glUniformMatrix4fv(this.mMatrixHandle, 1, false, this.mMVPMatrix, 0);
        GLES20.glUniform1f(this.mAlphaHandle, alpha);
        if (silhouette) {
            GLES20.glUniform4f(this.mColorHandle, 0.0f, 0.0f, 0.0f, 1.0f);
        } else {
            GLES20.glUniform4f(this.mColorHandle, 1.0f, 1.0f, 1.0f, 1.0f);
        }
        GLES20.glEnableVertexAttribArray(this.mPositionHandle);
        GLES20.glVertexAttribPointer(this.mPositionHandle, 3, 5126, false, 20, (Buffer) vertexBuffer);
        vertexBuffer.position(3);
        GLES20.glEnableVertexAttribArray(this.mTexCoordHandle);
        GLES20.glVertexAttribPointer(this.mTexCoordHandle, 2, 5126, false, 20, (Buffer) vertexBuffer);
        GLES20.glActiveTexture(33984);
        GLES20.glBindTexture(3553, texture);
        GLES20.glUniform1i(this.mSamplerHandle, 0);
        GLES20.glDrawArrays(6, 0, 4);
        GLES20.glDisableVertexAttribArray(this.mPositionHandle);
        GLES20.glDisableVertexAttribArray(this.mTexCoordHandle);
    }

    public void addDrop(int x, int y) {
        int minIdx = 0;
        float minAmp = Float.MAX_VALUE;
        for (int i = 0; i < 10; i++) {
            if (this.mWaterDrops[i].ampE < minAmp) {
                minAmp = this.mWaterDrops[i].ampE;
                minIdx = i;
            }
        }
        float posX = ((x / this.mWidth) * 2.0f) - 1.0f;
        float f = this.mGlHeight;
        float posY = ((1.0f - (y / this.mHeight)) * f) - (f * 0.5f);
        if (this.mRotate == 0) {
            posX += this.mXOffset * 2.0f;
        }
        float scaleX = (this.mMeshWidth - 1) * 0.5f;
        float scaleY = (this.mMeshHeight - 1) * 0.5f;
        float dropX = (posX + 1.0f) * scaleX;
        float dropY = ((posY / (f * 0.5f)) + 1.0f) * scaleY;
        Drop drop = this.mWaterDrops[minIdx];
        drop.ampS = 1.2f;
        drop.spread = 0.0f;
        drop.x = dropX;
        drop.y = dropY;
        Log.i(TAG, "Touch drop at mesh coords: (" + dropX + ", " + dropY + ")");
    }

    private float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
