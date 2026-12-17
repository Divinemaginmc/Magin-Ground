// Copyright 2021 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import com.google.common.base.Preconditions;
import com.google.common.collect.Lists;
import org.terasology.engine.core.subsystem.EngineSubsystem;
import org.terasology.engine.core.subsystem.common.TimeSubsystem;

import java.util.List;
import java.util.Objects;

public class TerasologyEngineBuilder {

    private TimeSubsystem timeSubsystem;

    private List<EngineSubsystem> otherSubsystems = Lists.newArrayList();
    private Runnable nativeBootstrap = TerasologyEngine::initializeNativeRuntime;

    public TerasologyEngineBuilder add(TimeSubsystem time) {
        this.timeSubsystem = time;
        return this;
    }

    public TerasologyEngineBuilder add(EngineSubsystem other) {
        otherSubsystems.add(other);
        return this;
    }

    /**
     * Overrides the default Bullet native bootstrap for a platform-specific native runtime.
     *
     * <p>The initializer runs synchronously during engine construction, after native library paths are configured but
     * before the engine's subsystems are created. It must initialize every native dependency required by the selected
     * subsystems and gameplay modules; a no-op bootstrap does not make the physics backend usable.</p>
     *
     * @param bootstrap native library initialization callback
     * @return this builder
     */
    public TerasologyEngineBuilder nativeBootstrap(Runnable bootstrap) {
        nativeBootstrap = Objects.requireNonNull(bootstrap, "bootstrap");
        return this;
    }

    public TerasologyEngine build() {
        Preconditions.checkState(timeSubsystem != null, "TimeSubsystem is required");
        return new TerasologyEngine(timeSubsystem, otherSubsystems, nativeBootstrap);
    }
}
