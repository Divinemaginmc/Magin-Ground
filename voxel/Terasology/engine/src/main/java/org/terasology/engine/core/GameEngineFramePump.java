// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.terasology.engine.core.modes.GameState;

import java.util.Objects;

/**
 * Drives a {@link FrameDrivenGameEngine} from a host-owned frame callback instead of blocking in {@code runMain()}.
 *
 * <p>Call {@link #start(GameState)}, then call {@link #tick()} on the same thread for each host frame. When a stop is
 * requested, keep ticking until it returns {@code false}; the pump then finishes the engine run. A platform lifecycle
 * callback on another thread can call {@link #requestShutdown()}, but start/tick/finish must stay on the engine thread.
 * Pausing the host's frame scheduler does not by itself handle game-time pausing or graphics-context loss.</p>
 */
public final class GameEngineFramePump {
    private enum State {
        NEW,
        STARTING,
        RUNNING,
        FINISHED
    }

    private final FrameDrivenGameEngine engine;
    private volatile State state = State.NEW;
    private volatile Thread engineThread;

    public GameEngineFramePump(FrameDrivenGameEngine engine) {
        this.engine = Objects.requireNonNull(engine, "engine");
    }

    /** Starts the engine on the calling thread without entering its blocking loop. */
    public synchronized void start(GameState initialState) {
        if (state != State.NEW) {
            throw new IllegalStateException("An engine frame pump can only be started once");
        }

        state = State.STARTING;
        engineThread = Thread.currentThread();
        try {
            engine.startFrameDrivenRun(initialState);
            state = State.RUNNING;
        } catch (RuntimeException | Error failure) {
            state = State.FINISHED;
            if (engine.isRunning()) {
                try {
                    engine.finish();
                } catch (RuntimeException | Error finishFailure) {
                    failure.addSuppressed(finishFailure);
                }
            }
            throw failure;
        }
    }

    /** Runs one frame; returns {@code false} once the engine has finished shutting down. */
    public boolean tick() {
        requireEngineThread();
        if (state == State.FINISHED) {
            return false;
        }
        if (state != State.RUNNING) {
            throw new IllegalStateException("Start the engine frame pump before ticking it");
        }

        try {
            boolean continueRunning = engine.tick();
            if (!continueRunning) {
                finish();
            }
            return continueRunning;
        } catch (RuntimeException | Error failure) {
            finishAfterFailure(failure);
            throw failure;
        }
    }

    /** Requests shutdown; safe to call from a platform lifecycle thread. */
    public void requestShutdown() {
        State currentState = state;
        if (currentState == State.STARTING || currentState == State.RUNNING) {
            engine.shutdown();
        }
    }

    /** Finishes the engine run on the engine thread. Repeated calls after completion are harmless. */
    public void finish() {
        if (state == State.FINISHED) {
            return;
        }
        requireEngineThread();
        if (state != State.RUNNING) {
            throw new IllegalStateException("The engine frame pump is not running");
        }

        state = State.FINISHED;
        engine.finish();
    }

    private void finishAfterFailure(Throwable failure) {
        if (state != State.RUNNING) {
            return;
        }
        try {
            finish();
        } catch (RuntimeException | Error finishFailure) {
            failure.addSuppressed(finishFailure);
        }
    }

    private void requireEngineThread() {
        Thread owner = engineThread;
        if (owner == null) {
            throw new IllegalStateException("The engine frame pump has not been started");
        }
        if (Thread.currentThread() != owner) {
            throw new IllegalStateException("Engine frames and cleanup must run on the thread that started the pump");
        }
    }
}
