# Terasology Android port probe

This is a **separate Android application build** under the Terasology source tree. It is not connected to the Magin Ground library and will stay separate until the real game is playable.

## Current scope

The native Android Activity creates an EGL/GLES surface and reports the device's EGL vendor/version/extensions, GLES vendor/renderer/version/extensions, and maximum texture size. It tries an ES 3 context first and falls back to ES 2 for diagnostics. The probe re-runs when Android recreates its graphics context after pause/resume.

The `GLSurfaceView` now has an optional `AndroidEngineFrameDriver` bridge. Its platform-neutral contract lives in `platform-api` and is compiled by both the engine and standalone Android facade. If the Android `Application` implements `AndroidEngineFrameDriver.Provider`, the view creates the driver on the GL thread, starts it with the EGL context current, calls `tick()` from `onDrawFrame`, forwards surface changes/context recreation, and requests/drains shutdown on Activity pause. Resume asks for a fresh driver; automatic world/session restoration is not implemented. The engine now includes `AndroidGameEngineFrameDriver`, which adapts `GameEngineFramePump` to this contract.

**This is not Terasology gameplay.** The current APK installs no frame-driver provider and still does not include or initialize the Terasology engine, world renderer, gameplay modules, save system, or touch controls. A successful APK build or graphics probe does not mean the game is playable. The host/engine adapter seam is present, but the Android application does not yet construct a `TerasologyEngine` or provide Android subsystems.

The engine's `PathManager` accepts explicit install and user-data roots, so an Android provider can target app-private directories. `TerasologyEngineBuilder` also accepts a platform-specific native bootstrap. The current probe calls neither API, and there is still no Android-compatible Bullet/JNLua native bundle or packaged game modules.

The current probe is pure Java and has no ARM native libraries, so it is not yet an `arm64-v8a` game build. ABI targeting will be applied when engine/native dependencies are integrated.

## Build and test

Requirements: JDK 17 and Android SDK Platform 35 / Build Tools 35.0.0, with Android SDK licenses accepted.

From this directory:

```sh
./gradlew :app:testDebugUnitTest :app:assembleDebug
```

The standalone debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`. Install it on an Android device and inspect the native diagnostic screen with:

```sh
adb install -r app/build/outputs/apk/debug/app-debug.apk
adb logcat -s TerasologyAndroid
```

Copy the EGL/GLES report or logcat output into the porting notes when testing the Galaxy A15.

The temporary Android build baseline is minSdk 23, compileSdk 35, and targetSdk 34. Revisit it when engine and native-library requirements are known.
