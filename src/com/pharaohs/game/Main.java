package com.pharaohs.game;

import android.app.Activity;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.os.Bundle;
import android.view.MotionEvent;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.opengles.GL10;

public class Main extends Activity {

    private GLSurfaceView glView;
    private float angleX = 20f;
    private float angleY = 45f;
    private float lastX, lastY;
    private float rotationSpeed = 0.5f;
    private boolean autoRotate = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        glView = new GLSurfaceView(this);
        glView.setEGLContextClientVersion(2);
        glView.setRenderer(new PharaohRenderer());
        glView.setRenderMode(GLSurfaceView.RENDERMODE_CONTINUOUSLY);
        setContentView(glView);
    }

    @Override
    protected void onPause() {
        super.onPause();
        glView.onPause();
    }

    @Override
    protected void onResume() {
        super.onResume();
        glView.onResume();
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                autoRotate = false;
                break;
            case MotionEvent.ACTION_MOVE:
                float dx = x - lastX;
                float dy = y - lastY;
                angleY += dx * 0.5f;
                angleX += dy * 0.5f;
                if (angleX > 80) angleX = 80;
                if (angleX < -80) angleX = -80;
                break;
            case MotionEvent.ACTION_UP:
                autoRotate = true;
                break;
        }
        lastX = x;
        lastY = y;
        return true;
    }

    private class PharaohRenderer implements GLSurfaceView.Renderer {

        private final float[] mProjectionMatrix = new float[16];
        private final float[] mViewMatrix = new float[16];
        private final float[] mModelMatrix = new float[16];
        private final float[] mMVPMatrix = new float[16];

        private final float[] pyramidVertices = {
                0f, 1.2f, 0f,      -0.6f, -0.6f, 0.6f,      0.6f, -0.6f, 0.6f,
                0f, 1.2f, 0f,       0.6f, -0.6f, 0.6f,      0.6f, -0.6f, -0.6f,
                0f, 1.2f, 0f,       0.6f, -0.6f, -0.6f,     -0.6f, -0.6f, -0.6f,
                0f, 1.2f, 0f,      -0.6f, -0.6f, -0.6f,     -0.6f, -0.6f, 0.6f,
                -0.6f, -0.6f, 0.6f,  0.6f, -0.6f, 0.6f,     0.6f, -0.6f, -0.6f,
                0.6f, -0.6f, -0.6f, -0.6f, -0.6f, -0.6f,   -0.6f, -0.6f, 0.6f
        };

        private final float[] pyramidColors = {
                1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,
                1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,
                1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,
                1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,   1f, 0.84f, 0f, 1f,
                0.82f, 0.71f, 0.55f, 1f,   0.82f, 0.71f, 0.55f, 1f,   0.82f, 0.71f, 0.55f, 1f,
                0.82f, 0.71f, 0.55f, 1f,   0.82f, 0.71f, 0.55f, 1f,   0.82f, 0.71f, 0.55f, 1f
        };

        private final String vertexShader =
                "uniform mat4 u_MVPMatrix;\n" +
                "attribute vec4 a_Position;\n" +
                "attribute vec4 a_Color;\n" +
                "varying vec4 v_Color;\n" +
                "void main() {\n" +
                "  gl_Position = u_MVPMatrix * a_Position;\n" +
                "  v_Color = a_Color;\n" +
                "}\n";

        private final String fragmentShader =
                "precision mediump float;\n" +
                "varying vec4 v_Color;\n" +
                "void main() {\n" +
                "  gl_FragColor = v_Color;\n" +
                "}\n";

        private int mProgram;
        private int mMVPMatrixHandle;
        private int mPositionHandle;
        private int mColorHandle;

        private FloatBuffer vertexBuffer;
        private FloatBuffer colorBuffer;

        public PharaohRenderer() {
            ByteBuffer bb = ByteBuffer.allocateDirect(pyramidVertices.length * 4);
            bb.order(ByteOrder.nativeOrder());
            vertexBuffer = bb.asFloatBuffer();
            vertexBuffer.put(pyramidVertices);
            vertexBuffer.position(0);

            ByteBuffer cb = ByteBuffer.allocateDirect(pyramidColors.length * 4);
            cb.order(ByteOrder.nativeOrder());
            colorBuffer = cb.asFloatBuffer();
            colorBuffer.put(pyramidColors);
            colorBuffer.position(0);
        }

        @Override
        public void onSurfaceCreated(GL10 glUnused, EGLConfig config) {
            GLES20.glClearColor(0.02f, 0.02f, 0.08f, 1f);
            GLES20.glEnable(GLES20.GL_DEPTH_TEST);
            GLES20.glEnable(GLES20.GL_CULL_FACE);
            mProgram = createProgram(vertexShader, fragmentShader);
            mMVPMatrixHandle = GLES20.glGetUniformLocation(mProgram, "u_MVPMatrix");
            mPositionHandle = GLES20.glGetAttribLocation(mProgram, "a_Position");
            mColorHandle = GLES20.glGetAttribLocation(mProgram, "a_Color");
        }

        @Override
        public void onSurfaceChanged(GL10 glUnused, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            float ratio = (float) width / height;
            Matrix.frustumM(mProjectionMatrix, 0, -ratio, ratio, -1, 1, 3f, 10f);
        }

        @Override
        public void onDrawFrame(GL10 glUnused) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);

            if (autoRotate) {
                angleY += rotationSpeed;
            }

            Matrix.setLookAtM(mViewMatrix, 0, 0f, 0.8f, -4f, 0f, 0f, 0f, 0f, 1f, 0f);

            Matrix.setIdentityM(mModelMatrix, 0);
            Matrix.rotateM(mModelMatrix, 0, angleY, 0f, 1f, 0f);
            Matrix.rotateM(mModelMatrix, 0, angleX, 1f, 0f, 0f);

            Matrix.multiplyMM(mMVPMatrix, 0, mViewMatrix, 0, mModelMatrix, 0);
            Matrix.multiplyMM(mMVPMatrix, 0, mProjectionMatrix, 0, mMVPMatrix, 0);

            GLES20.glUseProgram(mProgram);

            vertexBuffer.position(0);
            GLES20.glVertexAttribPointer(mPositionHandle, 3, GLES20.GL_FLOAT, false, 0, vertexBuffer);
            GLES20.glEnableVertexAttribArray(mPositionHandle);

            colorBuffer.position(0);
            GLES20.glVertexAttribPointer(mColorHandle, 4, GLES20.GL_FLOAT, false, 0, colorBuffer);
            GLES20.glEnableVertexAttribArray(mColorHandle);

            GLES20.glUniformMatrix4fv(mMVPMatrixHandle, 1, false, mMVPMatrix, 0);

            GLES20.glDrawArrays(GLES20.GL_TRIANGLES, 0, 18);
        }

        private int loadShader(int type, String shaderCode) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, shaderCode);
            GLES20.glCompileShader(shader);
            return shader;
        }

        private int createProgram(String vertexSource, String fragmentSource) {
            int vertexShader = loadShader(GLES20.GL_VERTEX_SHADER, vertexSource);
            int fragmentShader = loadShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
            int program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program, vertexShader);
            GLES20.glAttachShader(program, fragmentShader);
            GLES20.glLinkProgram(program);
            return program;
        }
    }
}