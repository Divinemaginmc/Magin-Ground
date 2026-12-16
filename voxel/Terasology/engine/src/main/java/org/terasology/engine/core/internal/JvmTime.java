// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core.internal;

/**
 * Monotonic JVM clock shared by desktop and mobile platform facades.
 *
 * <p>This deliberately avoids GLFW so Android can use the engine time service without loading a desktop native
 * library. Display refresh and frame pacing remain the responsibility of each platform's graphics subsystem.</p>
 */
public class JvmTime extends TimeBase {

    private final long startNanos = System.nanoTime();

    public JvmTime() {
        super(0);
    }

    @Override
    protected long getRawTimeInMs() {
        return (System.nanoTime() - startNanos) / 1_000_000L;
    }
}
