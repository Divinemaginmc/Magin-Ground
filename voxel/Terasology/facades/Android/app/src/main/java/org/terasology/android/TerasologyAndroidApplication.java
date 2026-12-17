// Copyright 2026 The Terasology Foundation
// SPDX-License-Identifier: Apache-2.0
package org.terasology.android;

import android.app.Application;
import android.util.Log;

import org.terasology.engine.core.PathManager;

import java.io.IOException;

/** Establishes Android-owned Terasology paths before an engine provider can initialize the engine. */
public final class TerasologyAndroidApplication extends Application {
    private static final String TAG = "TerasologyAndroid";

    @Override
    public void onCreate() {
        super.onCreate();

        AndroidStorageRoots.Roots roots = AndroidStorageRoots.forApplication(
                getFilesDir().toPath(), getNoBackupFilesDir().toPath());
        try {
            PathManager.getInstance().useOverridePaths(roots.getInstallRoot(), roots.getUserDataRoot());
        } catch (IOException failure) {
            throw new IllegalStateException("Could not initialize Terasology's app-private storage", failure);
        }

        Log.i(TAG, "Configured app-private Terasology install and user-data roots");
    }
}
