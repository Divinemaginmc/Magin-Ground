// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import org.junit.Test;

import java.nio.file.Paths;

import static org.junit.Assert.assertEquals;

public class AndroidStorageRootsTest {

    @Test
    public void keepsInstallContentAndMutableUserDataInSeparateAppPrivateRoots() {
        AndroidStorageRoots.Roots roots = AndroidStorageRoots.forApplication(
                Paths.get("/data/user/0/org.terasology.android/files"),
                Paths.get("/data/user/0/org.terasology.android/no_backup"));

        assertEquals(Paths.get("/data/user/0/org.terasology.android/no_backup/terasology/install"),
                roots.getInstallRoot());
        assertEquals(Paths.get("/data/user/0/org.terasology.android/files/terasology"),
                roots.getUserDataRoot());
    }
}
