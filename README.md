# Magin-Ground
**Open-World Game Engine, Voxel Sandbox, and GTA/LAC Mobile Development Library**

`Magin-Ground` is an organized, multi-engine repository containing open-source AA/AAA game engine reimplementations, standalone 3D voxel sandboxes, and modular Godot 4 systems for building **Los Angeles Crimes (LAC)** / GTA-style open-world Android games.

## Game Library

A lightweight, responsive game-library interface lives at the repository root. It includes search, genre filters, favorites, recently viewed projects, and clearly labeled download/source actions. Terasology is the first actual game available from the library: its card opens the official desktop game ZIP and launcher releases from MovingBlocks on GitHub. The download is external, large, and for Windows, macOS, or Linux; there is no Android version. Defy and OpenMW are labeled as source-only entries, not playable games. Favorites and history are saved locally in your browser.

Run it locally from the repository root:

```sh
python3 -m http.server 4173 --bind 0.0.0.0
```

Then open `http://localhost:4173`.

---

## Repository Directory Map

### 1. `engines/` — AA & AAA Open-World Engine Reimplementations
* **`engines/openmw`** (`OpenMW/openmw`) — Modern C++/OpenSceneGraph reimplementation of *The Elder Scrolls III: Morrowind* with PBR shaders, Lua scripting, and Android support.
* **`engines/reVC`** (`mrxenginner/reVC`) — Open-source C++ RenderWare reimplementation of *GTA: Vice City*.
* **`engines/re3-android`** (`codepdbh/re3-android-port-evolved`) — Native Android OpenGL ES port of *GTA III* (`re3`) with 60+ FPS interpolation.

### 2. `sandboxes/` — Standalone 3D Open-World Games & Sandboxes
* **`sandboxes/veloren`** (`veloren/veloren`) — Multiplayer open-world voxel action RPG in Rust featuring gliding, dungeons, crafting, and procedural cities.
* **`sandboxes/luanti`** (`luanti-org/luanti`) — Cross-platform C++/Lua open-world voxel game engine (formerly Minetest) with native Android APK builds.
* **`sandboxes/Cubyz`** (`PixelGuys/Cubyz`) — Zig-based 3D voxel sandbox featuring massive LOD render distances and procedural biomes.
* **`sandboxes/OpenLiberty`** (`openfw-game/OpenLiberty`) — Open-source Godot/Redot 4.x open-world GTA-style vehicle and city sandbox.

### 3. `voxel/` — Minecraft-Like Voxel Platforms, Clones & Engines
* **`voxel/Terasology`** (`MovingBlocks/Terasology`) — Modular Java voxel world platform and survival RPG framework.
* **`voxel/horizon`** (`horizon-rust/horizon`) — High-performance Rust + `wgpu`/Vulkan reimplementation of *Minecraft: Java Edition*.
* **`voxel/ClassiCube`** (`ClassiCube/ClassiCube`) — Lightweight, zero-dependency C reimplementation of *Minecraft Classic* for low-end devices and Android.
* **`voxel/pebble`** (`thebriangao/pebble`) — Standalone Swift voxel survival game with Overworld/Nether/End progression, mobs, redstone, and villages.
* **`voxel/voxelis`** (`WildPixelGames/voxelis`) — Pure Rust micro-voxel engine using Sparse Voxel Octree DAG compression.
* **`voxel/Rezcraft`** (`Shapur1234/Rezcraft`) — Hackable Rust + `wgpu` voxel engine targeting native desktop and WebGPU.

### 4. `gta-lac/` — GTA / Los Angeles Crimes (LAC) Core & Modules
#### Base Projects & Physics
* **`gta-lac/defy`** (`openfw-game/defy`) — Godot/Redot 4.x third-person open-world crime sandbox.
* **`gta-lac/gta-reversed`** (`gta-reversed/gta-reversed`) — C++ source reimplementation of *GTA: San Andreas* for studying mission logic, ped AI, and vehicle handling.
* **`gta-lac/JoltPhysics`** (`jrouwe/JoltPhysics`) — Multi-core C++ rigid-body and vehicle physics engine for ragdolls and car crashes.

#### Modular Systems (`gta-lac/modules/`)
* **Player, Camera & Ragdolls**
  * `active-ragdoll` (`DanilKhmyrov/godot-active-ragdoll`) — Physical ragdoll reactions, hit impulses, and get-up blending.
  * `tps-controller` (`Bliblu/Godot-4-Third-Person-Controller`) — Third-person character movement and vehicle entry/exit controller.
  * `gdquest-tps` (`gdquest-demos/godot-4-3d-third-person-controller`) — Over-the-shoulder aiming and third-person shooter camera rig.
  * `virtual-joystick` (`MarcoFazioRandom/Virtual-Joystick-Godot`) — Multi-touch virtual joystick and mobile HUD controls for Android.
* **Vehicles & Driving**
  * `gevp-vehicles` (`DAShoe1/Godot-Easy-Vehicle-Physics`) — Raycast 3D vehicle physics with arcade, drift, and simcade presets.
  * `arcade-vehicles` (`HaileNegash/godot4-vehicle-framework`) — 4-wheel raycast suspension with anti-roll stabilizers and engine RPM audio.
* **Weapons & Combat**
  * `weapon-pack` (`zees-games/zee-dot-weapons`) — 27-weapon arsenal (guns, melee, grenades, fists) for 3rd-person and 1st-person play.
  * `procedural-recoil` (`vi4hu/godot-procedural-recoil`) — Procedural weapon kickback and camera recoil system.
* **AI Pedestrians, Traffic & Police**
  * `open-theft-auto` (`mehulkapadia5/open-theft-auto`) — Procedural LA-inspired city with civilian NPCs, cop AI, and escalating wanted stars.
  * `pedestrian-ai` (`a6xdev/PedAI-System-Godot`) — Open-world sidewalk crowd pathing and reaction system.
  * `road-traffic` (`TheDuckCow/godot-road-generator`) — 3D street builder with lane-following AI traffic nodes.
  * `limboai` (`limbonaut/limboai`) — C++ Behavior Tree and State Machine plugin for police pursuit AI.
* **Multiplayer & LAN (`gta-lac/modules/multiplayer/`)**
  * `nakama-godot` (`heroiclabs/nakama-godot`) — Online matchmaking, lobbies, chat, and leaderboards.
  * `webrtc-native` (`Faless/gd-webrtc-native`) — Peer-to-peer WebRTC networking across mobile networks.
  * `lan-ynet` (`imjp94/gd-YNet`) — Local Wi-Fi / hotspot LAN discovery and ENet multiplayer wrapper.

### 5. `tactical/` — Deep Space & Survival Sandboxes *(Optional)*
* **`tactical/endless-sky`** (`endless-sky/endless-sky`) — Open-world space exploration, trading, and fleet combat.
* **`tactical/Cataclysm-DDA`** (`CleverRaven/Cataclysm-DDA`) — Post-apocalyptic open-world survival simulator with custom vehicle building and Android support.

---

## Android Test APKs

A CI workflow builds two debug APKs on the current development branch:

- **Magin Ground library** — an Android WebView wrapper around the catalog. Its HTML, styles, and artwork are bundled locally, so the catalog opens offline. External download/source links open in the browser. It does not bundle Terasology or run desktop games.
- **Defy** — the Godot project at `gta-lac/defy`, exported as a separate arm64 Android debug APK. The APK is a CI artifact, not bundled into the library app, and it has not been device-tested.

Push changes to the app or Defy project, or run **Actions → Build Test APKs → Run workflow**. Download `magin-ground-library-test-apk` and `defy-game-test-apk` from that run's Artifacts section. These are test builds, not Play Store releases. Terasology is currently desktop-only and is distributed from the official MovingBlocks GitHub releases linked in its library card. A true native Android port has not been built; the constraints and playable acceptance criteria are tracked in [`voxel/Terasology/docs/Android-Porting.md`](voxel/Terasology/docs/Android-Porting.md).

The library APK can be built locally with JDK 17, Android SDK API 35, and Gradle 8.9:

```sh
node scripts/build-mobile-web.mjs
gradle --no-daemon -p mobile-app assembleDebug
```

The Defy APK uses the versioned Android export preset at `gta-lac/defy/export_presets.cfg` and the Godot 4.3 Android export templates.
