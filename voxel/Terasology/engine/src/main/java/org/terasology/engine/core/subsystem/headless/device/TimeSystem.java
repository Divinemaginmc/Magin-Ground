// Copyright 2021 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core.subsystem.headless.device;

import org.terasology.engine.core.internal.JvmTime;

/**
 * Backwards-compatible name retained for headless callers and tests.
 * New platform facades should use {@link JvmTime} or {@code JvmTimer}.
 */
public final class TimeSystem extends JvmTime {
}
