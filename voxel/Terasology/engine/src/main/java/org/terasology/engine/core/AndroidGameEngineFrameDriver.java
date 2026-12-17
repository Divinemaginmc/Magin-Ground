// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.terasology.engine.core.modes.GameState;

import java.util.Objects;

/**
 * Binds the engine's frame pump to the Android facade's platform-neutral driver contract.
 *
 * <p>This adapter only bridges lifecycle and frame calls. It does not provide Android graphics, input, audio, storage,
 * or native-library implementations.</p>
 */
public final class AndroidGameEngineFrameDriver implements AndroidEngineFrameDriver {
    private final GameEngineFramePump framePump;
    private final GameState initialState;

    public AndroidGameEngineFrameDriver(FrameDrivenGameEngine engine, GameState initialState) {
        framePump = new GameEngineFramePump(Objects.requireNonNull(engine, "engine"));
        this.initialState = Objects.requireNonNull(initialState, "initialState");
    }

    @Override
    public void start() {
        framePump.start(initialState);
    }

    @Override
    public boolean tick() {
        return framePump.tick();
    }

    @Override
    public void requestShutdown() {
        framePump.requestShutdown();
    }
}
