// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.engine.core.subsystem.common;

import org.terasology.context.Lifetime;
import org.terasology.engine.core.EngineTime;
import org.terasology.engine.core.Time;
import org.terasology.engine.core.internal.JvmTime;
import org.terasology.gestalt.di.ServiceRegistry;

import javax.inject.Inject;

/** Platform-neutral timer for JVM runtimes, including Android. */
public final class JvmTimer implements TimeSubsystem {

    private EngineTime time;

    @Inject
    public JvmTimer() {
    }

    @Override
    public String getName() {
        return "Time";
    }

    @Override
    public void preInitialise(ServiceRegistry serviceRegistry) {
        time = new JvmTime();
        serviceRegistry.with(Time.class).lifetime(Lifetime.Singleton).use(() -> time);
        serviceRegistry.with(EngineTime.class).lifetime(Lifetime.Singleton).use(() -> time);
    }

    @Override
    public EngineTime getEngineTime() {
        return time;
    }
}
