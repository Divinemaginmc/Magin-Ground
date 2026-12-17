// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Immutable EGL/GLES information captured from the current Android graphics context. */
final class GraphicsCapabilities {
    private static final Pattern GLES_VERSION_PATTERN =
            Pattern.compile("OpenGL ES(?:-[A-Za-z0-9]+)?\\s+(\\d+)\\.(\\d+)");

    private final String eglVendor;
    private final String eglVersion;
    private final String eglExtensions;
    private final String glVendor;
    private final String glRenderer;
    private final String glVersion;
    private final String glExtensions;
    private final int maxTextureSize;
    private final int glesMajorVersion;
    private final int glesMinorVersion;

    GraphicsCapabilities(String eglVendor, String eglVersion, String eglExtensions,
                         String glVendor, String glRenderer, String glVersion, String glExtensions,
                         int maxTextureSize) {
        this.eglVendor = valueOrUnavailable(eglVendor);
        this.eglVersion = valueOrUnavailable(eglVersion);
        this.eglExtensions = normalizeExtensions(eglExtensions);
        this.glVendor = valueOrUnavailable(glVendor);
        this.glRenderer = valueOrUnavailable(glRenderer);
        this.glVersion = valueOrUnavailable(glVersion);
        this.glExtensions = normalizeExtensions(glExtensions);
        this.maxTextureSize = maxTextureSize;

        int[] version = parseGlesVersion(this.glVersion);
        this.glesMajorVersion = version[0];
        this.glesMinorVersion = version[1];
    }

    int getGlesMajorVersion() {
        return glesMajorVersion;
    }

    int getGlesMinorVersion() {
        return glesMinorVersion;
    }

    boolean isAtLeastGlesVersion(int major, int minor) {
        return glesMajorVersion > major || (glesMajorVersion == major && glesMinorVersion >= minor);
    }

    String getSummary() {
        if (glesMajorVersion == 0) {
            return "EGL/GLES context created, but the GLES version string could not be parsed. See the diagnostics below.";
        }
        return "EGL/GLES probe succeeded — OpenGL ES " + glesMajorVersion + "." + glesMinorVersion
                + " reported. Terasology renderer compatibility is not yet tested.";
    }

    String toDiagnosticReport() {
        return "EGL vendor: " + eglVendor + "\n"
                + "EGL version: " + eglVersion + "\n"
                + extensionReport("EGL extensions", eglExtensions) + "\n\n"
                + "GLES vendor: " + glVendor + "\n"
                + "GLES renderer: " + glRenderer + "\n"
                + "GLES version: " + glVersion + "\n"
                + "Maximum texture size: " + maxTextureSize + " px\n"
                + extensionReport("GLES extensions", glExtensions);
    }

    String getEglVendor() {
        return eglVendor;
    }

    String getEglVersion() {
        return eglVersion;
    }

    String getEglExtensions() {
        return eglExtensions;
    }

    String getGlVendor() {
        return glVendor;
    }

    String getGlRenderer() {
        return glRenderer;
    }

    String getGlVersion() {
        return glVersion;
    }

    String getGlExtensions() {
        return glExtensions;
    }

    int getMaxTextureSize() {
        return maxTextureSize;
    }

    static int[] parseGlesVersion(String value) {
        Matcher matcher = GLES_VERSION_PATTERN.matcher(value == null ? "" : value);
        if (!matcher.find()) {
            return new int[]{0, 0};
        }
        return new int[]{Integer.parseInt(matcher.group(1)), Integer.parseInt(matcher.group(2))};
    }

    static int countExtensions(String extensions) {
        String normalized = extensions == null ? "" : extensions.trim();
        if (normalized.isEmpty()) {
            return 0;
        }
        int count = 0;
        for (String extension : normalized.split("\\s+")) {
            if (!extension.isEmpty()) {
                count++;
            }
        }
        return count;
    }

    private static String normalizeExtensions(String extensions) {
        return extensions == null ? "" : extensions.trim();
    }

    private static String extensionReport(String label, String extensions) {
        int count = countExtensions(extensions);
        String extensionValue = count == 0 ? "(none reported)" : extensions.trim();
        return label + " (" + count + "): " + extensionValue;
    }

    private static String valueOrUnavailable(String value) {
        if (value == null || value.trim().isEmpty()) {
            return "unavailable";
        }
        return value.trim();
    }
}
