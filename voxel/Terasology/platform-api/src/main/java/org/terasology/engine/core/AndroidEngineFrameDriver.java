// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

/**
 * Android facade contract for an engine run driven by the EGL render thread.
 *
 * <p>{@link #start()}, {@link #tick()}, and the surface callbacks run on the same GL thread while its EGL context is
 * current. {@link #requestShutdown()} may be called from Android's UI/lifecycle thread; it must only request a stop.
 * The host keeps scheduling frames until {@code tick()} returns {@code false}, which means engine cleanup is complete.
 * A Terasology adapter can implement this contract by capturing its initial game state and delegating to
 * {@code GameEngineFramePump}.</p>
 *
 * <p>This API intentionally has no Android SDK types so the engine's host adapter and the standalone Android facade can
 * share it without linking the desktop engine into the diagnostic APK.</p>
 */
public interface AndroidEngineFrameDriver {
    /** Starts a fresh engine run with the EGL context current. */
    void start();

    /** Runs one engine frame and returns {@code true} while more frames should be scheduled. */
    boolean tick();

    /** Requests shutdown from any thread; cleanup must happen on the GL thread through {@link #tick()}. */
    void requestShutdown();

    /** Called on the GL thread if Android replaces the EGL context without ending the current engine run. */
    default void onGraphicsContextRecreated() {
    }

    /** Called on the GL thread after the surface size changes. */
    default void onSurfaceChanged(int width, int height) {
    }

    /** Creates a fresh driver on the GL thread for a new surface/run. */
    @FunctionalInterface
    interface Factory {
        AndroidEngineFrameDriver create();
    }

    /**
     * Optional application hook through which a separate Android engine build can provide a frame driver. The factory
     * may be called again after Activity pause; it must create a fresh run and restore any desired game session itself.
     */
    interface Provider {
        Factory getEngineFrameDriverFactory();
    }
}
