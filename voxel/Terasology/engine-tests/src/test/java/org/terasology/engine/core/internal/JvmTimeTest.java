// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core.internal;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JvmTimeTest {

    @Test
    void realTimeIsMonotonicAndNonNegative() {
        JvmTime time = new JvmTime();

        long first = time.getRealTimeInMs();
        long second = time.getRealTimeInMs();

        assertTrue(first >= 0);
        assertTrue(second >= first);
    }
}
