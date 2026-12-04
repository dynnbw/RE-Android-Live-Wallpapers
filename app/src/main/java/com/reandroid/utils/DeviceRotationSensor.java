package com.reandroid.utils;

import android.content.Context;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.opengl.Matrix;
import android.view.Surface;
import android.view.WindowManager;

/**
 * 设备朝向传感器：给出 world→device 的视图旋转矩阵，以及相对基准朝向的
 * 旋转增量矩阵。
 *
 * 视图矩阵按屏幕方向 remap，供需要整幅视图跟随的壁纸使用；增量矩阵供 vis5
 * 这类把旋转乘到模型矩阵左侧的 3D 场景使用。
 *
 * 增量必须是矩阵而不是欧拉角：手机竖着拿时，{@code getOrientation} 的
 * yaw / pitch 是退化的（顶部朝上，水平投影为零），转一下就乱跳；Z-Y-X 分解
 * 在俯仰接近 ±90 度时也会跳 180 度。
 *
 * 增量表达在当前设备坐标系（Rc^T * R0），再换算到当前屏幕坐标系。视线方向
 * （左右转、俯仰）跟着手机同向，绕视线的滚转反向，侧倒时画面保持水平。
 */
public final class DeviceRotationSensor implements SensorEventListener {

    private final float[] viewRot = new float[16];
    private final float[] deltaRot = new float[16];
    private final float[] sensorRot3 = new float[9];
    private final float[] sensorRemap3 = new float[9];
    private final float[] refRaw3 = new float[9];
    private final float[] rawDelta3 = new float[9];
    private final float[] matA = new float[16];
    private final float[] matB = new float[16];
    private final float[] matC = new float[16];
    private final float[] matD = new float[16];
    private final float[] quatA = new float[4];
    private final float[] quatTwist = new float[4];
    private final float[] quatSwing = new float[4];
    private final float[] quatOut = new float[4];

    private SensorManager sensorManager;
    private Sensor rotationVector;
    private volatile int displayRotation = Surface.ROTATION_0;
    private boolean started;

    private volatile boolean hasReference;

    public DeviceRotationSensor() {
        Matrix.setIdentityM(viewRot, 0);
        Matrix.setIdentityM(deltaRot, 0);
        Matrix.setIdentityM(matA, 0);
        Matrix.setIdentityM(matB, 0);
        Matrix.setIdentityM(matC, 0);
        Matrix.setIdentityM(matD, 0);
    }

    /** 当前屏幕方向；拿不到时按竖直处理。 */
    public static int getDisplayRotation(Context context) {
        if (context == null) {
            return Surface.ROTATION_0;
        }
        WindowManager wm = (WindowManager) context.getSystemService(Context.WINDOW_SERVICE);
        return wm != null ? wm.getDefaultDisplay().getRotation() : Surface.ROTATION_0;
    }

    public void init(Context context) {
        if (context == null) {
            return;
        }
        sensorManager = (SensorManager) context.getSystemService(Context.SENSOR_SERVICE);
        if (sensorManager != null) {
            rotationVector = sensorManager.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR);
        }
    }

    public void start() {
        if (sensorManager != null && rotationVector != null && !started) {
            started = true;
            hasReference = false;
            // 固定采样率，注册一次就不再动。以前按空闲/运动来回切采样周期，
            // 每次都 unregister + register，传感器服务反复重配置，场景会卡顿。
            sensorManager.registerListener(this, rotationVector, SensorManager.SENSOR_DELAY_GAME);
        }
    }

    public void stop() {
        if (sensorManager != null) {
            sensorManager.unregisterListener(this);
        }
        started = false;
        hasReference = false;
    }

    public boolean isStarted() {
        return started;
    }

    /** 重新以当前朝向为基准；之后增量矩阵回到单位阵。 */
    public void resetReference() {
        synchronized (deltaRot) {
            Matrix.setIdentityM(deltaRot, 0);
        }
        hasReference = false;
    }

    public void copyViewMatrix(float[] out16) {
        synchronized (viewRot) {
            System.arraycopy(viewRot, 0, out16, 0, 16);
        }
    }

    /**
     * 相对基准朝向的相机空间旋转，乘到模型矩阵左侧。左右转、俯仰跟着手机同向，
     * 绕视线的滚转反向。
     */
    public void copyDeltaViewMatrix(float[] out16) {
        synchronized (deltaRot) {
            System.arraycopy(deltaRot, 0, out16, 0, 16);
        }
    }

    public void setDisplayRotation(int rotation) {
        displayRotation = rotation;
    }

    /** 屏幕方向对应的绕屏幕法线角度。 */
    private static float rotationDeg(int rotation) {
        switch (rotation) {
            case Surface.ROTATION_90:
                return 90f;
            case Surface.ROTATION_180:
                return 180f;
            case Surface.ROTATION_270:
                return 270f;
            case Surface.ROTATION_0:
            default:
                return 0f;
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event == null || event.values == null || event.values.length < 3) {
            return;
        }
        if (event.sensor == null || event.sensor.getType() != Sensor.TYPE_ROTATION_VECTOR) {
            return;
        }

        SensorManager.getRotationMatrixFromVector(sensorRot3, event.values);

        int axisX;
        int axisY;
        switch (displayRotation) {
            case Surface.ROTATION_90:
                axisX = SensorManager.AXIS_Y;
                axisY = SensorManager.AXIS_MINUS_X;
                break;
            case Surface.ROTATION_180:
                axisX = SensorManager.AXIS_MINUS_X;
                axisY = SensorManager.AXIS_MINUS_Y;
                break;
            case Surface.ROTATION_270:
                axisX = SensorManager.AXIS_MINUS_Y;
                axisY = SensorManager.AXIS_X;
                break;
            case Surface.ROTATION_0:
            default:
                axisX = SensorManager.AXIS_X;
                axisY = SensorManager.AXIS_Y;
                break;
        }
        SensorManager.remapCoordinateSystem(sensorRot3, axisX, axisY, sensorRemap3);

        // sensorRemap3 是 device->world；世界坐标里看场景要用它的转置 world->device。
        // 列主序数组里，转置就是把行优先的 R 按行填进列。
        synchronized (viewRot) {
            viewRot[0] = sensorRemap3[0];
            viewRot[1] = sensorRemap3[1];
            viewRot[2] = sensorRemap3[2];
            viewRot[4] = sensorRemap3[3];
            viewRot[5] = sensorRemap3[4];
            viewRot[6] = sensorRemap3[5];
            viewRot[8] = sensorRemap3[6];
            viewRot[9] = sensorRemap3[7];
            viewRot[10] = sensorRemap3[8];
        }

        if (!hasReference) {
            System.arraycopy(sensorRot3, 0, refRaw3, 0, 9);
            synchronized (deltaRot) {
                Matrix.setIdentityM(deltaRot, 0);
            }
            hasReference = true;
            return;
        }

        // 相对基准的旋转，表达在当前设备坐标系里：M = Rc^T * R0。
        // 用当前坐标系而不是基准坐标系，手机从别的姿势拿起来后轴向也不会错位。
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                float sum = 0f;
                for (int k = 0; k < 3; k++) {
                    sum += sensorRot3[k * 3 + i] * refRaw3[k * 3 + j];
                }
                rawDelta3[i * 3 + j] = sum;
            }
        }

        // 换算到当前屏幕坐标系：M = Rz(δ) * M * Rz(-δ)。
        Matrix.setRotateM(matA, 0, rotationDeg(displayRotation), 0f, 0f, 1f);
        Matrix.setRotateM(matB, 0, -rotationDeg(displayRotation), 0f, 0f, 1f);
        matC[0] = rawDelta3[0];
        matC[1] = rawDelta3[3];
        matC[2] = rawDelta3[6];
        matC[4] = rawDelta3[1];
        matC[5] = rawDelta3[4];
        matC[6] = rawDelta3[7];
        matC[8] = rawDelta3[2];
        matC[9] = rawDelta3[5];
        matC[10] = rawDelta3[8];
        Matrix.multiplyMM(matD, 0, matA, 0, matC, 0);
        Matrix.multiplyMM(matA, 0, matD, 0, matB, 0);

        // 拆成 swing（视线方向）和 twist（绕视线的滚转），用四元数而不是欧拉角，
        // 不会在平放/竖直的边界上跳变。视线方向取反，滚转保留。
        matrixToQuat(matA, quatA);
        float twistLen = (float) Math.sqrt(quatA[2] * quatA[2] + quatA[3] * quatA[3]);
        if (twistLen < 1e-6f) {
            quatTwist[0] = 0f;
            quatTwist[1] = 0f;
            quatTwist[2] = 0f;
            quatTwist[3] = 1f;
        } else {
            quatTwist[0] = 0f;
            quatTwist[1] = 0f;
            quatTwist[2] = quatA[2] / twistLen;
            quatTwist[3] = quatA[3] / twistLen;
        }
        quatConj(quatSwing, quatTwist);
        quatMul(quatSwing, quatA, quatSwing);
        quatConj(quatOut, quatSwing);
        quatMul(quatOut, quatOut, quatTwist);
        synchronized (deltaRot) {
            quatToMatrix(quatOut, deltaRot);
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    /** 列主序 4x4 旋转矩阵转四元数。 */
    private static void matrixToQuat(float[] m, float[] q) {
        float m00 = m[0];
        float m10 = m[1];
        float m20 = m[2];
        float m01 = m[4];
        float m11 = m[5];
        float m21 = m[6];
        float m02 = m[8];
        float m12 = m[9];
        float m22 = m[10];
        float x;
        float y;
        float z;
        float w;
        float tr = m00 + m11 + m22;
        if (tr > 0f) {
            float s = (float) Math.sqrt(tr + 1f) * 2f;
            w = 0.25f * s;
            x = (m21 - m12) / s;
            y = (m02 - m20) / s;
            z = (m10 - m01) / s;
        } else if (m00 > m11 && m00 > m22) {
            float s = (float) Math.sqrt(1f + m00 - m11 - m22) * 2f;
            w = (m21 - m12) / s;
            x = 0.25f * s;
            y = (m01 + m10) / s;
            z = (m02 + m20) / s;
        } else if (m11 > m22) {
            float s = (float) Math.sqrt(1f + m11 - m00 - m22) * 2f;
            w = (m02 - m20) / s;
            x = (m01 + m10) / s;
            y = 0.25f * s;
            z = (m12 + m21) / s;
        } else {
            float s = (float) Math.sqrt(1f + m22 - m00 - m11) * 2f;
            w = (m10 - m01) / s;
            x = (m02 + m20) / s;
            y = (m12 + m21) / s;
            z = 0.25f * s;
        }
        float len = (float) Math.sqrt(x * x + y * y + z * z + w * w);
        if (len < 1e-8f) {
            q[0] = 0f;
            q[1] = 0f;
            q[2] = 0f;
            q[3] = 1f;
        } else {
            q[0] = x / len;
            q[1] = y / len;
            q[2] = z / len;
            q[3] = w / len;
        }
    }

    /** 四元数转列主序 4x4 旋转矩阵。 */
    private static void quatToMatrix(float[] q, float[] m) {
        float x = q[0];
        float y = q[1];
        float z = q[2];
        float w = q[3];
        m[0] = 1f - 2f * (y * y + z * z);
        m[1] = 2f * (x * y + z * w);
        m[2] = 2f * (x * z - y * w);
        m[4] = 2f * (x * y - z * w);
        m[5] = 1f - 2f * (x * x + z * z);
        m[6] = 2f * (y * z + x * w);
        m[8] = 2f * (x * z + y * w);
        m[9] = 2f * (y * z - x * w);
        m[10] = 1f - 2f * (x * x + y * y);
        m[3] = 0f;
        m[7] = 0f;
        m[11] = 0f;
        m[12] = 0f;
        m[13] = 0f;
        m[14] = 0f;
        m[15] = 1f;
    }

    /** out = a * b，先拷贝 a、b 的分量，允许 out 与 a 或 b 是同一个数组。 */
    private static void quatMul(float[] out, float[] a, float[] b) {
        float ax = a[0];
        float ay = a[1];
        float az = a[2];
        float aw = a[3];
        float bx = b[0];
        float by = b[1];
        float bz = b[2];
        float bw = b[3];
        out[0] = aw * bx + ax * bw + ay * bz - az * by;
        out[1] = aw * by - ax * bz + ay * bw + az * bx;
        out[2] = aw * bz + ax * by - ay * bx + az * bw;
        out[3] = aw * bw - ax * bx - ay * by - az * bz;
    }

    private static void quatConj(float[] out, float[] a) {
        out[0] = -a[0];
        out[1] = -a[1];
        out[2] = -a[2];
        out[3] = a[3];
    }
}
