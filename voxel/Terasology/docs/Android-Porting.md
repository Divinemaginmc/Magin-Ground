# Native Android Port: Status and Work Plan

## Status

**A playable Android game is not built yet.** The Magin Ground Android library remains only a catalog and must not be presented as Terasology for Android. A separate native Android probe app now lives at `facades/Android`; its tests and diagnostic APK build pass, and a user-supplied screenshot shows the probe running on a phone. The probe is not a Terasology game client.

The platform-neutral timer slice is verified: the PC and headless timer paths share a JVM monotonic clock instead of requiring GLFW for timekeeping. The engine exposes a frame-driven lifecycle (`FrameDrivenGameEngine` / `GameEngineFramePump`) and an Android frame-driver adapter. `PathManager` accepts explicit install/user-data roots, and `TerasologyEngineBuilder` accepts a platform-specific native bootstrap. Engine compile and tests—including the adapter, native-bootstrap, storage-root, and frame-pump tests—passed in [CI run 50038064902](https://github.com/Divinemaginmc/Magin-Ground/actions/runs/50038064902) on Java 17. The Android `GLSurfaceView` can start/tick/drain an optional driver on its GL thread; its host unit tests, standalone probe APK build, and package/launch-activity checks passed in [CI run 50038064834](https://github.com/Divinemaginmc/Magin-Ground/actions/runs/50038064834), which uploaded the `terasology-android-port-probe-apk` artifact. The current probe installs no provider and has no engine dependency, so it still executes no Terasology code. Neither the path override nor native-bootstrap hook is wired into an Android engine build. The screenshot confirms EGL/GLES context creation on the phone, but not renderer compatibility or gameplay. Android-compatible native libraries, graphics, audio, input, storage integration, and gameplay modules remain outstanding.

## Initial target device

The first physical-device target is the user's **Samsung Galaxy A15 (arm64)**. The 4G/5G variant and installed Android version have not been specified, so the port must query and log the device's actual EGL vendor/renderer, GLES version, extensions, and maximum texture size instead of assuming capabilities from the model name. The first APK target should be `arm64-v8a`; other ABIs are out of scope until the game runs on this device.

The user-provided first-device screenshot reports **OpenGL ES 3.2**, GLES vendor **ARM**, and renderer **Mali-G52 MC2**. Treat this as the target-phone probe result; the exact phone variant/Android version and the full EGL report are still unknown. It establishes that this phone can create the probe's EGL/GLES context only; it does not establish that the Terasology desktop renderer is compatible.

## Separate Android probe build

`facades/Android` is a standalone Android Gradle project, deliberately separate from both the PC facade and the Magin Ground library. It builds a native Activity with an EGL/GLES diagnostic surface, reports EGL and GLES vendor/version/extensions plus maximum texture size, and tries an ES 3 context before falling back to ES 2 for diagnostics. The blank dark rectangle in the screenshot is the probe's clear-only GL surface; no game renderer is connected yet. `./gradlew :app:testDebugUnitTest :app:assembleDebug` builds its APK from that directory. The dedicated `Build Terasology Android Port Probe` workflow builds and uploads this APK independently.

The probe does **not** link the engine or contain game assets/modules, so it is neither a playable client nor an `arm64-v8a` game APK; it does not change the library catalog. Its Android API levels are provisional (minSdk 23, compileSdk 35, targetSdk 34). CI build verification and a first on-phone GLES probe have passed; confirmation of the exact device/Android version and capture of the complete EGL report remain pending.

## Why this is a port, not an APK export

The checked-in Terasology workspace has a `facades/PC` application and a standalone `facades/Android` diagnostic app, but still has no Android engine facade: the probe does not depend on or launch the engine. The PC runtime uses GLFW for its window/event loop, LWJGL desktop OpenGL for rendering, and OpenAL for audio. The engine has hundreds of direct LWJGL/OpenGL calls, and the project README currently lists Windows, macOS, and Linux with OpenGL 3.3 as its supported requirements. Android's EGL/GLES lifecycle, input, audio, storage, and native libraries need separate implementations; GLES is not a drop-in OpenGL 3.3 replacement.

The repository snapshot also has no game modules in `voxel/Terasology/modules`. A client port will need a supported way to install or bundle the actual modules before a world can be created.

The Android host cannot reuse the PC `main()`, which is a command-line launcher with a blocking `runMain()` loop. The engine frame pump and Android `GLSurfaceView` now meet at a shared optional `AndroidEngineFrameDriver` contract, with `AndroidGameEngineFrameDriver` adapting `GameEngineFramePump` to it. `PathManager` also exposes explicit installation and user-data roots so a provider can select app-private storage, but the current probe does not call it. The probe has no engine dependency or provider that constructs a `TerasologyEngine`, so the hook still exercises no Terasology code in the APK. The default engine bootstrap still loads Bullet natives during construction, but `TerasologyEngineBuilder` now accepts a platform-specific native bootstrap. No Android-compatible Bullet/JNLua native bundle is available here, and selecting a custom bootstrap alone does not make those subsystems safe. The core `PathManager` no longer imports JNA or Swing: the PC facade owns Windows shell-folder lookup, while the core keeps a portable fallback and accepts explicit app-owned roots. Other shared engine areas still import desktop-only AWT/Swing APIs, and renderer code makes direct desktop OpenGL calls. These remain integration boundaries to remove or replace before a native Activity can run the game; the frame-pump API, path override, and native-bootstrap hook alone do not make the engine Android-compatible.

## Native-port milestones

1. **Select and verify a device baseline.** Start with 64-bit ARM Android and an explicitly detected GLES capability. The first phone screenshot reports GLES 3.2 on an ARM Mali-G52 MC2; confirm the A15 variant/Android version and capture the complete EGL/GLES report. Reject unsupported devices with a useful message; do not silently fall back to a blank or headless screen.
2. **Connect the engine to the Android host.** The probe Activity is only a native shell; add Android implementations for the engine window/context lifecycle, frame scheduling, input, storage paths, and audio while keeping the PC facade working.
3. **Port the renderer to GLES.** Put graphics calls behind an engine-level API, implement the Android GLES backend, and convert or replace desktop-only shaders and unsupported GL features. The Android `Surface` lifecycle must own EGL creation, resize, pause/resume, and context loss.
4. **Add mobile controls and UI scaling.** Map touch gestures and on-screen controls to the existing action system, preserve external gamepad input, and verify NUI scaling on phone-sized displays.
5. **Resolve native/runtime dependencies and modules.** Audit JNLua, JNBullet, JNA, and other native components for Android ARM64 support or replace them. Package or install the required gameplay modules with license and storage handling.
6. **Build and test the real game.** Add a CI APK build for the engine-integrated `arm64-v8a` client, then test it on an emulator and a physical ARM64 device. The probe APK workflow is not this milestone.

## Minimum playable acceptance criteria

- The APK launches the Terasology engine and reaches its actual main menu.
- A new local world loads from the included/installed gameplay modules.
- The player can look and move with touch controls, place and remove blocks, and save/reopen a world.
- Android pause/resume and graphics-context loss do not corrupt the session.
- The client does not depend on a desktop JVM, Pojav/Termux, or a WebView pretending to be the game.
- The APK is labeled experimental until the above is tested on a real device.
