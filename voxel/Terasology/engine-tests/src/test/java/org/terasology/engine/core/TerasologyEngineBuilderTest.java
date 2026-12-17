// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core;

import org.junit.jupiter.api.Test;
import org.terasology.engine.core.subsystem.common.TimeSubsystem;

import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;

class TerasologyEngineBuilderTest {

    @Test
    void usesTheConfiguredNativeBootstrapDuringEngineConstruction() {
        AtomicBoolean initialized = new AtomicBoolean();
        TimeSubsystem timeSubsystem = mock(TimeSubsystem.class);
        TerasologyEngineBuilder builder = new TerasologyEngineBuilder()
                .add(timeSubsystem)
                .nativeBootstrap(() -> initialized.set(true));

        assertFalse(initialized.get());
        builder.build();
        assertTrue(initialized.get());
    }
}
