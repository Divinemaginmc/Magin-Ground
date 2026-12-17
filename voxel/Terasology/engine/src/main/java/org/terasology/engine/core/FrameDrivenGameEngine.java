// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.terasology.engine.core.modes.GameState;

/**
 * Engine API for platform hosts that drive one frame at a time, such as an Android EGL render thread.
 *
 * <p>Start, frame, and finish calls must be made on the same thread. For a graphics host, that thread must own the
 * current graphics context. {@link #shutdown()} may be requested from another thread; the host should continue driving
 * frames until {@link #tick()} returns {@code false}, then call {@link #finish()} on the engine thread.</p>
 *
 * <p>This interface does not manage platform pause/resume or graphics-context recreation. A host must stop frame
 * scheduling while its surface is unavailable and restore platform resources before resuming.</p>
 */
public interface FrameDrivenGameEngine extends GameEngine {

    /**
     * Initializes the engine and initial game state without entering the blocking main loop.
     *
     * @param initialState initial state, normally the main menu
     */
    void startFrameDrivenRun(GameState initialState);

    /**
     * Runs one engine frame.
     *
     * @return {@code true} while the host should continue scheduling frames; {@code false} when the run should finish
     */
    boolean tick();

    /**
     * Cleans up a frame-driven run after frame scheduling has stopped.
     */
    void finish();
}
