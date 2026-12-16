# Magin-Ground
**Open-World Game Engine, Voxel Sandbox, and GTA/LAC Mobile Development Library**

`Magin-Ground` is an organized, multi-engine repository containing open-source AA/AAA game engine reimplementations, standalone 3D voxel sandboxes, and modular Godot 4 systems for building **Los Angeles Crimes (LAC)** / GTA-style open-world Android games.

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

## Cloud Android APK Compilation (GitHub Actions)

`Magin-Ground` includes an automated cloud builder at **`.github/workflows/build-lac-apk.yml`** that compiles Godot 4 projects into debug Android `.apk` files without local PC hardware:

1. Open the **Actions** tab on GitHub.
2. Select **Build LAC Android APK** -> **Run workflow**.
3. Enter the relative path to any folder containing a `project.godot` and `export_presets.cfg` (e.g., `gta-lac/modules/open-theft-auto` or `gta-lac/defy`).
4. Download the compiled **`MaginLAC-Debug-APK`** from the workflow run's **Artifacts** section.
