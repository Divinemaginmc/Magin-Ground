# Terasology Android port probe

This is a **separate Android application build** under the Terasology source tree. It is not connected to the Magin Ground library and will stay separate until the real game is playable.

## Current scope

The native Android Activity creates an EGL/GLES surface and reports the device's EGL vendor/version/extensions, GLES vendor/renderer/version/extensions, and maximum texture size. It tries an ES 3 context first and falls back to ES 2 for diagnostics. The probe re-runs when Android recreates its graphics context after pause/resume.

The `GLSurfaceView` has an optional `AndroidEngineFrameDriver` bridge. Its platform-neutral contract lives in `platform-api`; the Android Gradle build is configured to include the Terasology checkout as a composite build and depend on the engine project, which provides that contract. If the Android `Application` implements `AndroidEngineFrameDriver.Provider`, the view creates the driver on the GL thread, starts it with the EGL context current, calls `tick()` from `onDrawFrame`, forwards surface changes/context recreation, and requests/drains shutdown on Activity pause. Resume asks for a fresh driver; automatic world/session restoration is not implemented. The engine includes `AndroidGameEngineFrameDriver`, which adapts `GameEngineFramePump` to this contract.

**This is not Terasology gameplay.** The app compiles and packages the real engine project: [CI run 50068998867](https://github.com/Divinemaginmc/Magin-Ground/actions/runs/50068998867) passed the host tests (including Android storage-root selection), engine-linked APK build, and DEX check confirming `TerasologyEngine` bytecode is present. No frame-driver provider is installed and the Activity still does not construct a `TerasologyEngine`, provide Android subsystems, or execute engine code. It has no game renderer, gameplay modules, save system, or touch controls. An engine-linked APK or graphics probe does not mean the game is playable.

The Android `TerasologyAndroidApplication` configures the engine's `PathManager` before any future engine startup: installed content is rooted under app-private `noBackupFilesDir/terasology/install`, and saves/configuration/logs are rooted under app-private `filesDir/terasology`. The roots are created by `PathManager`, but no gameplay modules are currently bundled or installed there, and no engine provider uses them yet. `TerasologyEngineBuilder` also accepts a platform-specific native bootstrap, but the app has not wired one; there is still no Android-compatible Bullet/JNLua native bundle.

The app has no Android ARM native libraries, so it is not yet an `arm64-v8a` game build. ABI targeting will be applied when compatible engine/native dependencies are integrated.

## Build and test

Requirements: JDK 17 and Android SDK Platform 35 / Build Tools 35.0.0, with Android SDK licenses accepted.

From this directory (the composite engine build expects these intentionally empty project directories):

```sh
mkdir -p ../../modules ../../metas ../../libs ../../facades
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The standalone debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on an Android device and inspect the native diagnostic screen with:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -s TerasologyAndroid
```

Copy the EGL/GLES report or logcat output into the porting notes when testing the Galaxy A15.

The temporary Android build baseline is minSdk 26, compileSdk 35, and targetSdk 34. Engine dexing reported API 26 as the minimum supported by its current runtime dependencies; both Galaxy A15 variants exceed this baseline. Revisit it when engine and native-library requirements are known.
