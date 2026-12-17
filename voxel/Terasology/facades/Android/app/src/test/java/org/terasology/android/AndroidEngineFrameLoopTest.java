// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import org.junit.Test;
import org.terasology.engine.core.AndroidEngineFrameDriver;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class AndroidEngineFrameLoopTest {

    @Test
    public void startsAndTicksOnTheSurfaceRenderThread() {
        FakeDriver driver = new FakeDriver(true, false);
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(() -> driver);
        Thread renderThread = Thread.currentThread();

        loop.onSurfaceCreated();
        loop.onSurfaceChanged(1080, 2340);
        assertTrue(loop.onFrame());
        assertFalse(loop.onFrame());
        assertFalse(loop.onFrame());

        assertEquals(1, driver.starts);
        assertEquals(2, driver.ticks);
        assertEquals(1080, driver.surfaceWidth);
        assertEquals(2340, driver.surfaceHeight);
        assertSame(renderThread, driver.startThread);
        assertSame(renderThread, driver.lastTickThread);
    }

    @Test
    public void forwardsContextRecreationWithoutStartingTheEngineTwice() {
        FakeDriver driver = new FakeDriver(true);
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(() -> driver);

        loop.onSurfaceCreated();
        loop.onSurfaceCreated();

        assertEquals(1, driver.starts);
        assertEquals(1, driver.contextRecreations);
    }

    @Test
    public void shutdownCanBeRequestedFromTheActivityThreadAndCompletesAfterTheFinalFrame() throws Exception {
        FakeDriver driver = new FakeDriver(true, true);
        driver.stopWhenShutdownRequested = true;
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(() -> driver);
        loop.onSurfaceCreated();
        CountDownLatch stopped = new CountDownLatch(1);
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread activityThread = new Thread(() -> {
            try {
                loop.requestShutdown(stopped::countDown);
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        });

        activityThread.start();
        activityThread.join();

        assertNull(failure.get());
        assertEquals(1, driver.shutdownRequests);
        assertEquals(1, stopped.getCount());
        assertFalse(loop.onFrame());
        assertEquals(0, stopped.getCount());
    }

    @Test
    public void rejectsFramesFromANonRenderThread() throws InterruptedException {
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(() -> new FakeDriver(true));
        loop.onSurfaceCreated();
        AtomicReference<Throwable> failure = new AtomicReference<>();
        Thread otherThread = new Thread(() -> {
            try {
                loop.onFrame();
            } catch (Throwable throwable) {
                failure.set(throwable);
            }
        });

        otherThread.start();
        otherThread.join();

        assertTrue(failure.get() instanceof IllegalStateException);
    }

    @Test
    public void createsAFreshDriverAfterThePreviousRunFinishes() {
        FakeDriver first = new FakeDriver(false);
        FakeDriver second = new FakeDriver(true);
        AtomicReference<FakeDriver> current = new AtomicReference<>(first);
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(current::get);

        loop.onSurfaceCreated();
        assertFalse(loop.onFrame());
        current.set(second);
        loop.onSurfaceCreated();

        assertEquals(1, first.starts);
        assertEquals(1, second.starts);
        assertTrue(loop.onFrame());
    }

    @Test
    public void pauseBeforeFirstSurfacePreventsLateStartupUntilHostResumes() {
        FakeDriver driver = new FakeDriver(true);
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(() -> driver);
        CountDownLatch stopped = new CountDownLatch(1);

        loop.requestShutdown(stopped::countDown);
        loop.onSurfaceCreated();
        assertEquals(0, driver.starts);
        assertEquals(0, stopped.getCount());

        loop.onHostResumed();
        loop.onSurfaceCreated();
        assertEquals(1, driver.starts);
    }

    @Test
    public void doesNothingWhenNoEngineProviderIsInstalled() {
        AndroidEngineFrameLoop loop = new AndroidEngineFrameLoop(null);

        loop.onSurfaceCreated();
        loop.onSurfaceChanged(640, 480);

        assertFalse(loop.onFrame());
        assertFalse(loop.hasDriverFactory());
    }

    private static final class FakeDriver implements AndroidEngineFrameDriver {
        private final boolean[] tickResults;
        private int tickIndex;
        private boolean stopWhenShutdownRequested;
        private volatile boolean shutdownRequested;
        private int starts;
        private int ticks;
        private int shutdownRequests;
        private int contextRecreations;
        private int surfaceWidth;
        private int surfaceHeight;
        private Thread startThread;
        private Thread lastTickThread;

        private FakeDriver(boolean... tickResults) {
            this.tickResults = tickResults;
        }

        @Override
        public void start() {
            starts++;
            startThread = Thread.currentThread();
        }

        @Override
        public boolean tick() {
            ticks++;
            lastTickThread = Thread.currentThread();
            if (shutdownRequested) {
                return false;
            }
            if (tickIndex >= tickResults.length) {
                return true;
            }
            return tickResults[tickIndex++];
        }

        @Override
        public void requestShutdown() {
            shutdownRequests++;
            if (stopWhenShutdownRequested) {
                shutdownRequested = true;
            }
        }

        @Override
        public void onGraphicsContextRecreated() {
            contextRecreations++;
        }

        @Override
        public void onSurfaceChanged(int width, int height) {
            surfaceWidth = width;
            surfaceHeight = height;
        }
    }
}
