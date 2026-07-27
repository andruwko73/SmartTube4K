package com.liskovsoft.smartyoutubetv2.tv.ui.playback.mod.surface;

import android.content.Context;
import android.graphics.PixelFormat;
import android.graphics.SurfaceTexture;
import android.opengl.GLES11Ext;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.opengl.Matrix;
import android.util.Log;
import android.view.Surface;
import android.view.SurfaceHolder;
import android.view.View;
import android.view.ViewGroup;
import com.liskovsoft.smartyoutubetv2.tv.ui.playback.enhance.VideoEnhancementSettings;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.FloatBuffer;
import java.util.concurrent.atomic.AtomicBoolean;

/**
 * Zero-CPU-copy video path: MediaCodec writes into an external OES texture and a single
 * GLES2 pass scales and sharpens it directly into the TV surface.
 */
public final class EnhancingSurfaceViewWrapper implements SurfaceWrapper {
    private static final String TAG = "EnhancingSurface";

    private final EnhancingGlView mVideoSurface;
    private SurfaceHolder.Callback mMediaPlaybackCallback;
    private TextureViewSurfaceHolder mInputHolder;
    private int mState = SURFACE_NOT_CREATED;

    public EnhancingSurfaceViewWrapper(Context context, ViewGroup root,
                                       VideoEnhancementSettings settings) {
        mVideoSurface = new EnhancingGlView(context, settings.getSharpenStrength(),
                new InputSurfaceListener() {
                    @Override
                    public void onInputSurfaceCreated(Surface surface) {
                        notifySurfaceDestroyed();
                        mInputHolder = new TextureViewSurfaceHolder(surface);
                        mState = SURFACE_CREATED;
                        if (mMediaPlaybackCallback != null) {
                            mMediaPlaybackCallback.surfaceCreated(mInputHolder);
                        }
                    }

                    @Override
                    public void onInputSurfaceChanged(int width, int height) {
                        if (mMediaPlaybackCallback != null && mInputHolder != null) {
                            mMediaPlaybackCallback.surfaceChanged(
                                    mInputHolder, PixelFormat.OPAQUE, width, height);
                        }
                    }

                    @Override
                    public void onInputSurfaceDestroyed() {
                        notifySurfaceDestroyed();
                    }
                });
        mVideoSurface.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
    }

    @Override
    public void setSurfaceHolderCallback(SurfaceHolder.Callback callback) {
        mMediaPlaybackCallback = callback;
        if (callback != null && mState == SURFACE_CREATED && mInputHolder != null) {
            callback.surfaceCreated(mInputHolder);
        }
    }

    @Override
    public View getSurfaceView() {
        return mVideoSurface;
    }

    @Override
    public void setVideoSize(int width, int height) {
        mVideoSurface.setVideoSize(width, height);
    }

    @Override
    public void setEnhancementStrength(float strength) {
        mVideoSurface.setStrength(strength);
    }

    @Override
    public void release() {
        notifySurfaceDestroyed();
        mVideoSurface.release();
    }

    private void notifySurfaceDestroyed() {
        if (mState == SURFACE_CREATED && mMediaPlaybackCallback != null && mInputHolder != null) {
            mMediaPlaybackCallback.surfaceDestroyed(mInputHolder);
        }
        mState = SURFACE_NOT_CREATED;
        mInputHolder = null;
    }

    private interface InputSurfaceListener {
        void onInputSurfaceCreated(Surface surface);
        void onInputSurfaceChanged(int width, int height);
        void onInputSurfaceDestroyed();
    }

    private static final class EnhancingGlView extends GLSurfaceView implements GLSurfaceView.Renderer,
            SurfaceTexture.OnFrameAvailableListener {
        private static final float[] VERTICES = {
                -1f, -1f, 0f, 0f,
                 1f, -1f, 1f, 0f,
                -1f,  1f, 0f, 1f,
                 1f,  1f, 1f, 1f
        };

        private static final String VERTEX_SHADER =
                "attribute vec4 aPosition;\n" +
                "attribute vec4 aTexCoord;\n" +
                "uniform mat4 uTexMatrix;\n" +
                "varying vec2 vTexCoord;\n" +
                "void main() {\n" +
                "  gl_Position = aPosition;\n" +
                "  vTexCoord = (uTexMatrix * aTexCoord).xy;\n" +
                "}\n";

        private static final String FRAGMENT_SHADER =
                "#extension GL_OES_EGL_image_external : require\n" +
                "precision mediump float;\n" +
                "uniform samplerExternalOES uTexture;\n" +
                "uniform vec2 uTexelSize;\n" +
                "uniform float uStrength;\n" +
                "varying vec2 vTexCoord;\n" +
                "float luma(vec3 c) { return dot(c, vec3(0.299, 0.587, 0.114)); }\n" +
                "void main() {\n" +
                "  vec3 c = texture2D(uTexture, vTexCoord).rgb;\n" +
                "  vec3 n = texture2D(uTexture, vTexCoord + vec2(0.0, -uTexelSize.y)).rgb;\n" +
                "  vec3 s = texture2D(uTexture, vTexCoord + vec2(0.0,  uTexelSize.y)).rgb;\n" +
                "  vec3 e = texture2D(uTexture, vTexCoord + vec2( uTexelSize.x, 0.0)).rgb;\n" +
                "  vec3 w = texture2D(uTexture, vTexCoord + vec2(-uTexelSize.x, 0.0)).rgb;\n" +
                "  vec3 lo = min(c, min(min(n, s), min(e, w)));\n" +
                "  vec3 hi = max(c, max(max(n, s), max(e, w)));\n" +
                "  float edge = abs(luma(c) - (luma(n) + luma(s) + luma(e) + luma(w)) * 0.25);\n" +
                "  float adaptive = smoothstep(0.008, 0.12, edge);\n" +
                "  vec3 detail = c * 4.0 - n - s - e - w;\n" +
                "  vec3 enhanced = c + detail * uStrength * (0.35 + 0.65 * adaptive);\n" +
                "  enhanced = clamp(enhanced, lo - vec3(0.025), hi + vec3(0.025));\n" +
                "  gl_FragColor = vec4(clamp(enhanced, 0.0, 1.0), 1.0);\n" +
                "}\n";

        private final FloatBuffer mVertexBuffer;
        private final float[] mTextureMatrix = new float[16];
        private final AtomicBoolean mFrameAvailable = new AtomicBoolean();
        private final InputSurfaceListener mListener;
        private volatile float mStrength;
        private volatile int mVideoWidth = 1920;
        private volatile int mVideoHeight = 1080;
        private SurfaceTexture mSurfaceTexture;
        private Surface mInputSurface;
        private int mTextureId;
        private int mProgram;
        private int mPositionHandle;
        private int mTexCoordHandle;
        private int mTexMatrixHandle;
        private int mTexelSizeHandle;
        private int mStrengthHandle;

        EnhancingGlView(Context context, float strength, InputSurfaceListener listener) {
            super(context);
            mStrength = strength;
            mListener = listener;
            mVertexBuffer = ByteBuffer.allocateDirect(VERTICES.length * 4)
                    .order(ByteOrder.nativeOrder()).asFloatBuffer();
            mVertexBuffer.put(VERTICES).position(0);
            Matrix.setIdentityM(mTextureMatrix, 0);

            setEGLContextClientVersion(2);
            setEGLConfigChooser(8, 8, 8, 8, 0, 0);
            getHolder().setFormat(PixelFormat.OPAQUE);
            setPreserveEGLContextOnPause(true);
            setRenderer(this);
            setRenderMode(RENDERMODE_WHEN_DIRTY);
        }

        void setVideoSize(int width, int height) {
            if (width > 0 && height > 0) {
                mVideoWidth = width;
                mVideoHeight = height;
            }
        }

        void setStrength(float strength) {
            mStrength = Math.max(0f, Math.min(0.35f, strength));
        }

        void release() {
            queueEvent(this::releaseGlObjects);
            onPause();
        }

        @Override
        public void onSurfaceCreated(javax.microedition.khronos.opengles.GL10 gl,
                                     javax.microedition.khronos.egl.EGLConfig config) {
            releaseGlObjects();
            mProgram = createProgram(VERTEX_SHADER, FRAGMENT_SHADER);
            mPositionHandle = GLES20.glGetAttribLocation(mProgram, "aPosition");
            mTexCoordHandle = GLES20.glGetAttribLocation(mProgram, "aTexCoord");
            mTexMatrixHandle = GLES20.glGetUniformLocation(mProgram, "uTexMatrix");
            mTexelSizeHandle = GLES20.glGetUniformLocation(mProgram, "uTexelSize");
            mStrengthHandle = GLES20.glGetUniformLocation(mProgram, "uStrength");

            int[] textures = new int[1];
            GLES20.glGenTextures(1, textures, 0);
            mTextureId = textures[0];
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, mTextureId);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                    GLES20.GL_TEXTURE_MIN_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                    GLES20.GL_TEXTURE_MAG_FILTER, GLES20.GL_LINEAR);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                    GLES20.GL_TEXTURE_WRAP_S, GLES20.GL_CLAMP_TO_EDGE);
            GLES20.glTexParameteri(GLES11Ext.GL_TEXTURE_EXTERNAL_OES,
                    GLES20.GL_TEXTURE_WRAP_T, GLES20.GL_CLAMP_TO_EDGE);

            mSurfaceTexture = new SurfaceTexture(mTextureId);
            mSurfaceTexture.setOnFrameAvailableListener(this);
            mInputSurface = new Surface(mSurfaceTexture);
            Surface inputSurface = mInputSurface;
            post(() -> mListener.onInputSurfaceCreated(inputSurface));
        }

        @Override
        public void onSurfaceChanged(javax.microedition.khronos.opengles.GL10 gl,
                                     int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            post(() -> mListener.onInputSurfaceChanged(width, height));
        }

        @Override
        public void onDrawFrame(javax.microedition.khronos.opengles.GL10 gl) {
            if (mSurfaceTexture == null || mProgram == 0) {
                return;
            }

            if (mFrameAvailable.compareAndSet(true, false)) {
                try {
                    mSurfaceTexture.updateTexImage();
                    mSurfaceTexture.getTransformMatrix(mTextureMatrix);
                } catch (RuntimeException error) {
                    Log.w(TAG, "Unable to acquire video frame", error);
                    return;
                }
            }

            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT);
            GLES20.glUseProgram(mProgram);
            GLES20.glActiveTexture(GLES20.GL_TEXTURE0);
            GLES20.glBindTexture(GLES11Ext.GL_TEXTURE_EXTERNAL_OES, mTextureId);

            mVertexBuffer.position(0);
            GLES20.glVertexAttribPointer(mPositionHandle, 2, GLES20.GL_FLOAT,
                    false, 16, mVertexBuffer);
            GLES20.glEnableVertexAttribArray(mPositionHandle);
            mVertexBuffer.position(2);
            GLES20.glVertexAttribPointer(mTexCoordHandle, 2, GLES20.GL_FLOAT,
                    false, 16, mVertexBuffer);
            GLES20.glEnableVertexAttribArray(mTexCoordHandle);

            GLES20.glUniformMatrix4fv(mTexMatrixHandle, 1, false, mTextureMatrix, 0);
            GLES20.glUniform2f(mTexelSizeHandle, 1f / Math.max(1, mVideoWidth),
                    1f / Math.max(1, mVideoHeight));
            GLES20.glUniform1f(mStrengthHandle, mStrength);
            GLES20.glDrawArrays(GLES20.GL_TRIANGLE_STRIP, 0, 4);

            GLES20.glDisableVertexAttribArray(mPositionHandle);
            GLES20.glDisableVertexAttribArray(mTexCoordHandle);
        }

        @Override
        public void onFrameAvailable(SurfaceTexture surfaceTexture) {
            mFrameAvailable.set(true);
            requestRender();
        }

        private void releaseGlObjects() {
            if (mInputSurface != null) {
                post(mListener::onInputSurfaceDestroyed);
                mInputSurface.release();
                mInputSurface = null;
            }
            if (mSurfaceTexture != null) {
                mSurfaceTexture.setOnFrameAvailableListener(null);
                mSurfaceTexture.release();
                mSurfaceTexture = null;
            }
            if (mTextureId != 0) {
                int[] textures = {mTextureId};
                GLES20.glDeleteTextures(1, textures, 0);
                mTextureId = 0;
            }
            if (mProgram != 0) {
                GLES20.glDeleteProgram(mProgram);
                mProgram = 0;
            }
        }

        private static int createProgram(String vertexSource, String fragmentSource) {
            int vertexShader = compileShader(GLES20.GL_VERTEX_SHADER, vertexSource);
            int fragmentShader = compileShader(GLES20.GL_FRAGMENT_SHADER, fragmentSource);
            int program = GLES20.glCreateProgram();
            GLES20.glAttachShader(program, vertexShader);
            GLES20.glAttachShader(program, fragmentShader);
            GLES20.glLinkProgram(program);
            int[] status = new int[1];
            GLES20.glGetProgramiv(program, GLES20.GL_LINK_STATUS, status, 0);
            GLES20.glDeleteShader(vertexShader);
            GLES20.glDeleteShader(fragmentShader);
            if (status[0] == 0) {
                String message = GLES20.glGetProgramInfoLog(program);
                GLES20.glDeleteProgram(program);
                throw new IllegalStateException("Unable to link enhancement shader: " + message);
            }
            return program;
        }

        private static int compileShader(int type, String source) {
            int shader = GLES20.glCreateShader(type);
            GLES20.glShaderSource(shader, source);
            GLES20.glCompileShader(shader);
            int[] status = new int[1];
            GLES20.glGetShaderiv(shader, GLES20.GL_COMPILE_STATUS, status, 0);
            if (status[0] == 0) {
                String message = GLES20.glGetShaderInfoLog(shader);
                GLES20.glDeleteShader(shader);
                throw new IllegalStateException("Unable to compile enhancement shader: " + message);
            }
            return shader;
        }
    }
}
