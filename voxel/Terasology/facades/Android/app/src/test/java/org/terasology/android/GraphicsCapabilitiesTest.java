// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class GraphicsCapabilitiesTest {
    @Test
    public void parsesVersionFromDriverString() {
        GraphicsCapabilities capabilities = capabilities("OpenGL ES 3.2 V@0502.0 (GIT@abc123)");

        assertEquals(3, capabilities.getGlesMajorVersion());
        assertEquals(2, capabilities.getGlesMinorVersion());
        assertTrue(capabilities.isAtLeastGlesVersion(3, 0));
        assertTrue(capabilities.isAtLeastGlesVersion(3, 2));
        assertFalse(capabilities.isAtLeastGlesVersion(3, 3));
    }

    @Test
    public void parsesOpenGlesCmVersion() {
        GraphicsCapabilities capabilities = capabilities("OpenGL ES-CM 1.1");

        assertEquals(1, capabilities.getGlesMajorVersion());
        assertEquals(1, capabilities.getGlesMinorVersion());
        assertFalse(capabilities.isAtLeastGlesVersion(2, 0));
    }

    @Test
    public void leavesUnrecognizedVersionUnknown() {
        GraphicsCapabilities capabilities = capabilities("Unknown graphics driver");

        assertEquals(0, capabilities.getGlesMajorVersion());
        assertEquals(0, capabilities.getGlesMinorVersion());
        assertFalse(capabilities.isAtLeastGlesVersion(0, 1));
    }

    @Test
    public void countsSpaceSeparatedExtensions() {
        assertEquals(0, GraphicsCapabilities.countExtensions("  "));
        assertEquals(3, GraphicsCapabilities.countExtensions("GL_A GL_B\tGL_C"));
    }

    @Test
    public void reportsMissingExtensionListsAsEmpty() {
        GraphicsCapabilities capabilities = new GraphicsCapabilities(null, null, null,
                null, null, "OpenGL ES 2.0", null, 2048);

        assertEquals(0, GraphicsCapabilities.countExtensions(capabilities.getEglExtensions()));
        assertEquals(0, GraphicsCapabilities.countExtensions(capabilities.getGlExtensions()));
        assertTrue(capabilities.toDiagnosticReport().contains("EGL extensions (0): (none reported)"));
    }

    private static GraphicsCapabilities capabilities(String version) {
        return new GraphicsCapabilities("EGL vendor", "1.5", "EGL_EXT_one",
                "GPU vendor", "GPU renderer", version, "GL_EXT_one GL_EXT_two", 8192);
    }
}
