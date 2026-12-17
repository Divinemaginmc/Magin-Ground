// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.terasology.engine.core.modes.GameState;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class AndroidGameEngineFrameDriverTest {
    private FrameDrivenGameEngine engine;
    private AndroidGameEngineFrameDriver driver;
    private GameState initialState;

    @BeforeEach
    void setUp() {
        engine = mock(FrameDrivenGameEngine.class);
        initialState = mock(GameState.class);
        driver = new AndroidGameEngineFrameDriver(engine, initialState);
    }

    @Test
    void startsTheEngineWithTheConfiguredInitialState() {
        driver.start();

        verify(engine).startFrameDrivenRun(initialState);
    }

    @Test
    void forwardsFramesAndFinishesWhenTheEngineStops() {
        when(engine.tick()).thenReturn(true, false);
        driver.start();

        assertTrue(driver.tick());
        assertFalse(driver.tick());

        verify(engine).finish();
    }

    @Test
    void forwardsCrossThreadShutdownRequestsToTheEngine() {
        driver.start();

        driver.requestShutdown();

        verify(engine).shutdown();
    }
}
