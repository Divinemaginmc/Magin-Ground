# Native Android Port: Status and Work Plan

## Status

**Not built yet.** This is a native-port plan, not an Android game or APK. The current Android library app is only a catalog and must not be presented as Terasology for Android.

The first code slice is underway: the PC and headless facades now share a JVM monotonic clock instead of requiring GLFW for timekeeping, and CI is set up to compile the engine and run its tests. This removes one desktop dependency only; rendering, audio, input, modules, and an installable Android game are still outstanding.

## Initial target device

The first physical-device target is the user's **Samsung Galaxy A15 (arm64)**. The 4G/5G variant and installed Android version have not been specified, so the port must query and log the device's actual EGL vendor/renderer, GLES version, extensions, and maximum texture size instead of assuming capabilities from the model name. The first APK target should be `arm64-v8a`; other ABIs are out of scope until the game runs on this device.

## Why this is a port, not an APK export

The checked-in Terasology workspace has a `facades/PC` application and no Android facade or Android Gradle module. The PC runtime uses GLFW for its window/event loop, LWJGL desktop OpenGL for rendering, and OpenAL for audio. The engine has hundreds of direct LWJGL/OpenGL calls, and the project README currently lists Windows, macOS, and Linux with OpenGL 3.3 as its supported requirements. Android's EGL/GLES lifecycle, input, audio, storage, and native libraries need separate implementations; GLES is not a drop-in OpenGL 3.3 replacement.

The repository snapshot also has no game modules in `voxel/Terasology/modules`. A client port will need a supported way to install or bundle the actual modules before a world can be created.

## Native-port milestones

1. **Select and verify a device baseline.** Start with 64-bit ARM Android and an explicitly detected GLES capability. Reject unsupported devices with a useful message; do not silently fall back to a blank or headless screen.
2. **Separate platform services from the PC facade.** Add an Android application entry point and Android implementations for the window/context lifecycle, frame timing, input, storage paths, and audio. Keep the existing PC facade working.
3. **Port the renderer to GLES.** Put graphics calls behind an engine-level API, implement the Android GLES backend, and convert or replace desktop-only shaders and unsupported GL features. The Android `Surface` lifecycle must own EGL creation, resize, pause/resume, and context loss.
4. **Add mobile controls and UI scaling.** Map touch gestures and on-screen controls to the existing action system, preserve external gamepad input, and verify NUI scaling on phone-sized displays.
5. **Resolve native/runtime dependencies and modules.** Audit JNLua, JNBullet, JNA, and other native components for Android ARM64 support or replace them. Package or install the required gameplay modules with license and storage handling.
6. **Build and test the real game.** Add a CI APK build, then test on an emulator and a physical ARM64 device.

## Minimum playable acceptance criteria

- The APK launches the Terasology engine and reaches its actual main menu.
- A new local world loads from the included/installed gameplay modules.
- The player can look and move with touch controls, place and remove blocks, and save/reopen a world.
- Android pause/resume and graphics-context loss do not corrupt the session.
- The client does not depend on a desktop JVM, Pojav/Termux, or a WebView pretending to be the game.
- The APK is labeled experimental until the above is tested on a real device.
