// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import org.terasology.engine.core.AndroidEngineFrameDriver;

import java.util.ArrayList;
import java.util.List;

/** Adapts Android's GLSurfaceView callbacks to a single render-thread-owned engine run. */
final class AndroidEngineFrameLoop {
    private enum State {
        WAITING_FOR_SURFACE,
        STARTING,
        RUNNING,
        NO_DRIVER,
        FINISHED,
        FAILED
    }

    private final Object stateLock = new Object();
    private final AndroidEngineFrameDriver.Factory driverFactory;
    private final List<Runnable> shutdownCallbacks = new ArrayList<>();

    private volatile State state = State.WAITING_FOR_SURFACE;
    private volatile AndroidEngineFrameDriver driver;
    private volatile Thread renderThread;
    private boolean shutdownRequested;
    private boolean startAllowed = true;

    AndroidEngineFrameLoop(AndroidEngineFrameDriver.Factory driverFactory) {
        this.driverFactory = driverFactory;
    }

    /** Allows a new engine run after Activity pause has shut down the previous one. */
    void onHostResumed() {
        synchronized (stateLock) {
            startAllowed = true;
        }
    }

    /** Starts a new driver while the first EGL context for this run is current. */
    void onSurfaceCreated() {
        if (driverFactory == null) {
            return;
        }

        AndroidEngineFrameDriver activeDriver = null;
        boolean renderThreadChanged = false;
        synchronized (stateLock) {
            if (!startAllowed) {
                return;
            }
            if (state == State.RUNNING) {
                if (renderThread != Thread.currentThread()) {
                    renderThreadChanged = true;
                } else {
                    activeDriver = driver;
                }
            } else if (state == State.STARTING || state == State.FAILED) {
                return;
            } else {
                state = State.STARTING;
                shutdownRequested = false;
                driver = null;
                renderThread = Thread.currentThread();
            }
        }
        if (renderThreadChanged) {
            transitionTo(State.FAILED);
            return;
        }
        if (activeDriver != null) {
            try {
                activeDriver.onGraphicsContextRecreated();
            } catch (RuntimeException | Error failure) {
                transitionTo(State.FAILED);
                throw failure;
            }
            return;
        }

        try {
            AndroidEngineFrameDriver newDriver = driverFactory.create();
            if (newDriver == null) {
                transitionTo(State.NO_DRIVER);
                return;
            }

            boolean stopAfterStart;
            synchronized (stateLock) {
                driver = newDriver;
            }
            newDriver.start();

            synchronized (stateLock) {
                if (state == State.STARTING) {
                    state = State.RUNNING;
                }
                stopAfterStart = shutdownRequested;
            }
            if (stopAfterStart) {
                newDriver.requestShutdown();
            }
        } catch (RuntimeException | Error failure) {
            transitionTo(State.FAILED);
            throw failure;
        }
    }

    /** Forwards surface dimensions on the GL thread. */
    void onSurfaceChanged(int width, int height) {
        if (state != State.RUNNING) {
            return;
        }
        requireRenderThread();
        try {
            driver.onSurfaceChanged(width, height);
        } catch (RuntimeException | Error failure) {
            transitionTo(State.FAILED);
            throw failure;
        }
    }

    /** Runs one engine tick on Android's GL render thread. */
    boolean onFrame() {
        if (state != State.RUNNING) {
            return false;
        }
        requireRenderThread();
        try {
            boolean continueRunning = driver.tick();
            if (!continueRunning) {
                transitionTo(State.FINISHED);
            }
            return continueRunning;
        } catch (RuntimeException | Error failure) {
            transitionTo(State.FAILED);
            throw failure;
        }
    }

    /**
     * Requests shutdown and optionally notifies {@code completion} after a frame has returned false and cleanup is done.
     * The request may come from an Android lifecycle thread; completion runs on that caller only if there is no active
     * engine run, otherwise it runs on the GL thread.
     */
    void requestShutdown(Runnable completion) {
        AndroidEngineFrameDriver activeDriver = null;
        boolean completeImmediately = false;
        synchronized (stateLock) {
            startAllowed = false;
            if (state == State.STARTING || state == State.RUNNING) {
                if (completion != null) {
                    shutdownCallbacks.add(completion);
                }
                shutdownRequested = true;
                if (state == State.RUNNING) {
                    activeDriver = driver;
                }
            } else {
                completeImmediately = completion != null;
            }
        }

        if (activeDriver != null) {
            activeDriver.requestShutdown();
        }
        if (completeImmediately) {
            completion.run();
        }
    }

    boolean hasDriverFactory() {
        return driverFactory != null;
    }

    private void requireRenderThread() {
        Thread owner = renderThread;
        if (owner == null || Thread.currentThread() != owner) {
            throw new IllegalStateException("Engine frames and surface callbacks must run on the EGL render thread");
        }
    }

    private void transitionTo(State nextState) {
        List<Runnable> callbacks;
        synchronized (stateLock) {
            state = nextState;
            callbacks = new ArrayList<>(shutdownCallbacks);
            shutdownCallbacks.clear();
        }
        for (Runnable callback : callbacks) {
            callback.run();
        }
    }
}
