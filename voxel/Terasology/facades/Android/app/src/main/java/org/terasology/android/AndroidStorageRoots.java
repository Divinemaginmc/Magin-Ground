// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import java.nio.file.Path;
import java.util.Objects;

/** Selects app-private locations for Terasology's installed content and mutable user data. */
final class AndroidStorageRoots {
    private static final String APP_DIRECTORY = "terasology";

    private AndroidStorageRoots() {
    }

    static Roots forApplication(Path filesDirectory, Path noBackupFilesDirectory) {
        Objects.requireNonNull(filesDirectory, "filesDirectory");
        Objects.requireNonNull(noBackupFilesDirectory, "noBackupFilesDirectory");

        Path appDirectory = filesDirectory.resolve(APP_DIRECTORY);
        Path installRoot = noBackupFilesDirectory.resolve(APP_DIRECTORY).resolve("install");
        return new Roots(installRoot, appDirectory);
    }

    static final class Roots {
        private final Path installRoot;
        private final Path userDataRoot;

        private Roots(Path installRoot, Path userDataRoot) {
            this.installRoot = installRoot;
            this.userDataRoot = userDataRoot;
        }

        Path getInstallRoot() {
            return installRoot;
        }

        Path getUserDataRoot() {
            return userDataRoot;
        }
    }
}
