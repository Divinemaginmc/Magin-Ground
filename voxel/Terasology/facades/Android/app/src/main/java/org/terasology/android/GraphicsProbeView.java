// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import android.content.Context;
import android.opengl.GLES20;
import android.opengl.GLSurfaceView;
import android.util.Log;

import org.terasology.engine.core.AndroidEngineFrameDriver;

import java.util.Locale;

import javax.microedition.khronos.egl.EGL10;
import javax.microedition.khronos.egl.EGLConfig;
import javax.microedition.khronos.egl.EGLContext;
import javax.microedition.khronos.egl.EGLDisplay;
import javax.microedition.khronos.opengles.GL10;

/** A native EGL/GLES surface used to inspect device capabilities before engine integration. */
final class GraphicsProbeView extends GLSurfaceView {
    private static final String TAG = "TerasologyAndroid";
    private static final int EGL_CONTEXT_CLIENT_VERSION = 0x3098;
    private static final int EGL_RENDERABLE_TYPE = 0x3040;
    private static final int EGL_OPENGL_ES2_BIT = 0x0004;
    private static final int EGL_OPENGL_ES3_BIT_KHR = 0x0040;
    private static final int EXTENSION_LOG_CHUNK_SIZE = 3000;
    private static final long ENGINE_SHUTDOWN_TIMEOUT_MILLIS = 2_000;

    interface Listener {
        void onProbeResult(GraphicsCapabilities capabilities);
    }

    private final AndroidEngineFrameLoop engineFrameLoop;

    GraphicsProbeView(Context context, Listener listener) {
        this(context, listener, null);
    }

    GraphicsProbeView(Context context, Listener listener, AndroidEngineFrameDriver.Factory engineFrameDriverFactory) {
        super(context);

        engineFrameLoop = new AndroidEngineFrameLoop(engineFrameDriverFactory);
        RuntimeConfigChooser configChooser = new RuntimeConfigChooser();
        setEGLConfigChooser(configChooser);
        setEGLContextFactory(new FallbackContextFactory(configChooser));
        setRenderer(new ProbeRenderer(listener, engineFrameLoop));
        setRenderMode(engineFrameLoop.hasDriverFactory() ? RENDERMODE_CONTINUOUSLY : RENDERMODE_WHEN_DIRTY);
        setPreserveEGLContextOnPause(false);
    }

    @Override
    public void onResume() {
        engineFrameLoop.onHostResumed();
        super.onResume();
    }

    /** Requests shutdown from the Activity thread and waits for the GL thread to finish one final frame. */
    boolean requestEngineShutdownAndWait() {
        java.util.concurrent.CountDownLatch stopped = new java.util.concurrent.CountDownLatch(1);
        engineFrameLoop.requestShutdown(stopped::countDown);
        try {
            return stopped.await(ENGINE_SHUTDOWN_TIMEOUT_MILLIS, java.util.concurrent.TimeUnit.MILLISECONDS);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return false;
        }
    }

    private static final class RuntimeConfigChooser implements GLSurfaceView.EGLConfigChooser {
        private int clientVersion = 2;

        @Override
        public EGLConfig chooseConfig(EGL10 egl, EGLDisplay display) {
            EGLConfig config = choose(egl, display, EGL_OPENGL_ES3_BIT_KHR);
            if (config != null) {
                clientVersion = 3;
                Log.i(TAG, "Selected an EGL config for an OpenGL ES 3 context.");
                return config;
            }

            config = choose(egl, display, EGL_OPENGL_ES2_BIT);
            if (config != null) {
                clientVersion = 2;
                Log.i(TAG, "ES 3 EGL config unavailable; using an OpenGL ES 2 context for diagnostics.");
                return config;
            }

            throw new IllegalArgumentException("No Android EGL window config supports OpenGL ES 2 or 3.");
        }

        int getClientVersion() {
            return clientVersion;
        }

        private static EGLConfig choose(EGL10 egl, EGLDisplay display, int renderableType) {
            int[] attributes = {
                    EGL10.EGL_RED_SIZE, 8,
                    EGL10.EGL_GREEN_SIZE, 8,
                    EGL10.EGL_BLUE_SIZE, 8,
                    EGL10.EGL_ALPHA_SIZE, 8,
                    EGL10.EGL_DEPTH_SIZE, 16,
                    EGL10.EGL_SURFACE_TYPE, EGL10.EGL_WINDOW_BIT,
                    EGL_RENDERABLE_TYPE, renderableType,
                    EGL10.EGL_NONE
            };
            EGLConfig[] configs = new EGLConfig[1];
            int[] configCount = new int[1];
            boolean found = egl.eglChooseConfig(display, attributes, configs, 1, configCount);
            if (!found || configCount[0] == 0) {
                return null;
            }
            return configs[0];
        }
    }

    private static final class FallbackContextFactory implements GLSurfaceView.EGLContextFactory {
        private final RuntimeConfigChooser configChooser;

        private FallbackContextFactory(RuntimeConfigChooser configChooser) {
            this.configChooser = configChooser;
        }

        @Override
        public EGLContext createContext(EGL10 egl, EGLDisplay display, EGLConfig config) {
            int preferredVersion = configChooser.getClientVersion();
            EGLContext context = tryCreateContext(egl, display, config, preferredVersion);
            if (context != EGL10.EGL_NO_CONTEXT || preferredVersion == 2) {
                return context;
            }

            Log.w(TAG, "Could not create an ES 3 context; retrying with ES 2 for capability diagnostics.");
            return tryCreateContext(egl, display, config, 2);
        }

        @Override
        public void destroyContext(EGL10 egl, EGLDisplay display, EGLContext context) {
            if (!egl.eglDestroyContext(display, context)) {
                Log.w(TAG, String.format(Locale.ROOT, "eglDestroyContext failed: 0x%04x", egl.eglGetError()));
            }
        }

        private static EGLContext tryCreateContext(EGL10 egl, EGLDisplay display, EGLConfig config, int clientVersion) {
            int[] attributes = {EGL_CONTEXT_CLIENT_VERSION, clientVersion, EGL10.EGL_NONE};
            EGLContext context = egl.eglCreateContext(display, config, EGL10.EGL_NO_CONTEXT, attributes);
            if (context == EGL10.EGL_NO_CONTEXT) {
                Log.w(TAG, String.format(Locale.ROOT,
                        "eglCreateContext for ES %d failed: 0x%04x", clientVersion, egl.eglGetError()));
            }
            return context;
        }
    }

    private static final class ProbeRenderer implements GLSurfaceView.Renderer {
        private final Listener listener;
        private final AndroidEngineFrameLoop engineFrameLoop;

        private ProbeRenderer(Listener listener, AndroidEngineFrameLoop engineFrameLoop) {
            this.listener = listener;
            this.engineFrameLoop = engineFrameLoop;
        }

        @Override
        public void onSurfaceCreated(GL10 gl, EGLConfig config) {
            GLES20.glClearColor(0.035f, 0.055f, 0.075f, 1.0f);
            engineFrameLoop.onSurfaceCreated();
            publishCapabilities();
        }

        @Override
        public void onSurfaceChanged(GL10 gl, int width, int height) {
            GLES20.glViewport(0, 0, width, height);
            engineFrameLoop.onSurfaceChanged(width, height);
        }

        @Override
        public void onDrawFrame(GL10 gl) {
            GLES20.glClear(GLES20.GL_COLOR_BUFFER_BIT | GLES20.GL_DEPTH_BUFFER_BIT);
            engineFrameLoop.onFrame();
        }

        private void publishCapabilities() {
            EGL10 egl = (EGL10) EGLContext.getEGL();
            EGLDisplay display = egl.eglGetCurrentDisplay();
            int[] maxTextureSize = new int[1];
            GLES20.glGetIntegerv(GLES20.GL_MAX_TEXTURE_SIZE, maxTextureSize, 0);

            GraphicsCapabilities capabilities = new GraphicsCapabilities(
                    egl.eglQueryString(display, EGL10.EGL_VENDOR),
                    egl.eglQueryString(display, EGL10.EGL_VERSION),
                    egl.eglQueryString(display, EGL10.EGL_EXTENSIONS),
                    GLES20.glGetString(GLES20.GL_VENDOR),
                    GLES20.glGetString(GLES20.GL_RENDERER),
                    GLES20.glGetString(GLES20.GL_VERSION),
                    GLES20.glGetString(GLES20.GL_EXTENSIONS),
                    maxTextureSize[0]
            );

            logCapabilities(capabilities);
            if (listener != null) {
                listener.onProbeResult(capabilities);
            }
        }

        private static void logCapabilities(GraphicsCapabilities capabilities) {
            Log.i(TAG, "EGL vendor: " + capabilities.getEglVendor());
            Log.i(TAG, "EGL version: " + capabilities.getEglVersion());
            logExtensions("EGL", capabilities.getEglExtensions());
            Log.i(TAG, "GLES vendor: " + capabilities.getGlVendor());
            Log.i(TAG, "GLES renderer: " + capabilities.getGlRenderer());
            Log.i(TAG, "GLES version: " + capabilities.getGlVersion());
            Log.i(TAG, "Maximum texture size: " + capabilities.getMaxTextureSize());
            logExtensions("GLES", capabilities.getGlExtensions());
        }

        private static void logExtensions(String label, String extensions) {
            int count = GraphicsCapabilities.countExtensions(extensions);
            if (count == 0) {
                Log.i(TAG, label + " extensions: none reported");
                return;
            }

            for (int start = 0, chunk = 1; start < extensions.length(); start += EXTENSION_LOG_CHUNK_SIZE, chunk++) {
                int end = Math.min(start + EXTENSION_LOG_CHUNK_SIZE, extensions.length());
                Log.i(TAG, label + " extensions (part " + chunk + "): " + extensions.substring(start, end));
            }
        }
    }
}
