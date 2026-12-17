// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.terasology.engine.core.modes.GameState;

import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class GameEngineFramePumpTest {
    private FrameDrivenGameEngine engine;
    private GameEngineFramePump pump;
    private GameState initialState;

    @BeforeEach
    void setUp() {
        engine = mock(FrameDrivenGameEngine.class);
        pump = new GameEngineFramePump(engine);
        initialState = mock(GameState.class);
    }

    @Test
    void startsAndTicksWithoutEnteringTheBlockingLoop() {
        when(engine.tick()).thenReturn(true, false);

        pump.start(initialState);

        assertTrue(pump.tick());
        assertFalse(pump.tick());
        assertFalse(pump.tick());
        verify(engine).startFrameDrivenRun(initialState);
        verify(engine).finish();
    }

    @Test
    void shutdownCanBeRequestedFromTheHostThread() {
        when(engine.tick()).thenReturn(false);
        pump.start(initialState);

        pump.requestShutdown();
        assertFalse(pump.tick());

        verify(engine).shutdown();
        verify(engine).finish();
    }

    @Test
    void frameFailureStillFinishesTheEngine() {
        when(engine.tick()).thenThrow(new IllegalStateException("frame failed"));
        pump.start(initialState);

        assertThrows(IllegalStateException.class, pump::tick);

        verify(engine).finish();
        assertFalse(pump.tick());
    }

    @Test
    void partialStartupFailureFinishesAnEngineThatReportsItselfRunning() {
        doThrow(new IllegalStateException("startup failed")).when(engine).startFrameDrivenRun(initialState);
        when(engine.isRunning()).thenReturn(true);

        assertThrows(IllegalStateException.class, () -> pump.start(initialState));

        verify(engine).finish();
        assertFalse(pump.tick());
    }

    @Test
    void rejectsFrameCallsFromAnotherThread() throws InterruptedException {
        pump.start(initialState);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread otherThread = new Thread(() -> {
            try {
                pump.tick();
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        });

        otherThread.start();
        otherThread.join();

        assertInstanceOf(IllegalStateException.class, failure.get());
        verify(engine, never()).tick();
        pump.finish();
    }
}
