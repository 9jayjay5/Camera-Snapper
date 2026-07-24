# Camera Snapper

A Fabric mod for Minecraft **26.2** (Fabric Loader **0.19.3**) that lets you press a
keybind to instantly snap your camera to a predefined yaw/pitch — with two
switchable presets, a settings GUI, and optional ModMenu integration.


## What it does

- **`V`** — snap: instantly turns your view to whichever preset is currently active.
- **`B`** — switch: toggles which preset (1 or 2) is active, and briefly shows
  "Camera Snap: Preset X selected" on screen for 1.5 seconds.
- **`N`** — opens a settings screen where you can type in the yaw/pitch for both
  presets, or click "Use Current View" to capture your current look direction
  instead of typing numbers.
- All three keys are rebindable in *Options > Controls > Key Binds > Camera Snap*.
- `/camerasnap` (chat command) also opens the same settings screen, if you'd
  rather not bind a key to it.
- If [ModMenu](https://modrinth.com/mod/modmenu) is installed, the mod also shows
  up in its mod list with a config button that opens the same settings screen —
  this is entirely optional and the mod works fine without ModMenu present.

Typical flow: open the menu (`N`), set up Preset 1 and Preset 2 (type values or
walk/look somewhere and click "Use Current View"), close the menu. From then on,
tap `B` to pick which preset is active (you'll see a brief on-screen confirmation),
then tap `V` any time to snap your camera to it.

Both presets and the active selection are saved to `.minecraft/config/camerasnap.json`
and persist between sessions.

## Project layout

```
build.gradle                                            Gradle build script (Loom 1.17, Java 25, optional ModMenu dep)
gradle.properties                                       Version numbers (MC 26.2, Loader 0.19.3, Fabric API, ModMenu)
settings.gradle                                         Fabric's plugin repo + Foojay toolchain auto-provisioning
src/main/resources/fabric.mod.json                      Mod metadata / entrypoint declarations
src/main/resources/assets/camerasnap/icon.png           Mod icon (shown in ModMenu, /mods, etc.)
src/main/resources/assets/camerasnap/lang/en_us.json    Keybind translations
src/main/java/.../CameraSnapClient.java                 Keybinds, HUD notification, command
src/main/java/.../CameraSnapConfig.java                 Loads/saves both presets to JSON
src/main/java/.../CameraSnapScreen.java                 The settings GUI
src/main/java/.../CameraSnapModMenuIntegration.java     Optional ModMenu hook
```

There are **no mixins** — everything is done through the public Fabric API and
Minecraft's `LocalPlayer.setYRot()` / `setXRot()` methods, since 26.2 ships with
Mojang's official (unobfuscated) names baked in.

## Setting up the project

1. Make sure you have **Java 25** installed (required by MC 26.2) — or rely on
   the Foojay toolchain plugin already wired into `settings.gradle` to auto-download
   it for you the first time you build.
2. Unzip this project, `cd` into it.
3. Generate the Gradle wrapper if you don't already have one:
   ```
   gradle wrapper --gradle-version 9.5.1
   ```
   (Or let IntelliJ IDEA generate it for you: open the folder, then run the
   Gradle `wrapper` task from the Gradle tool window.)
4. Open the folder in IntelliJ IDEA (recommended) and let it import/sync.
5. Run the `runClient` Gradle task (or the generated "Minecraft Client" run
   configuration) to launch a dev instance with the mod loaded.
6. To build a distributable jar: `./gradlew build` — output appears in
   `build/libs/camerasnap-1.0.0.jar`.

## Notes on the implementation

- `KeyMapping.Category.register(...)` + `KeyMappingHelper.registerKeyMapping(...)`
  is the current (26.2) Fabric API for keybinds.
- `Identifier` is Mojang's own name for what used to be called `ResourceLocation`
  — Mojang renamed it themselves as of 1.21.11, right before 26.x.
- Utility classes like `Util` moved into `net.minecraft.util` as of the same
  1.21.11 rename pass.
- Screen access moved off the `Minecraft` class and onto a new `Gui` object as
  part of 26.2's own GUI/HUD reorganization: `Minecraft.getInstance().setScreen(...)`
  became `Minecraft.getInstance().gui.setScreen(...)`.
- The settings screen (`CameraSnapScreen`) extends vanilla `Screen`, using
  `EditBox` widgets for the four number fields and `Button` for actions. Text is
  drawn manually in `extractRenderState(...)` (the 26.x replacement for the old
  `render(...)` override) via `graphics.text(...)`.
- The on-screen "Preset X selected" notice uses Fabric's `HudElementRegistry`
  (under `net.fabricmc.fabric.api.client.rendering.v1.hud`, the modern
  replacement for the deprecated `HudRenderCallback`), attached just before the
  chat HUD layer so it doesn't get overdrawn.
- ModMenu integration (`CameraSnapModMenuIntegration`) is wired up via a
  `modmenu` entrypoint in `fabric.mod.json` and a `compileOnly` Gradle
  dependency, so ModMenu is never bundled or required — the class simply isn't
  loaded if the player doesn't have ModMenu installed.
- Since snapping only touches `LocalPlayer.setYRot()`/`setXRot()` (the same
  fields used for normal look-direction), the new direction is also reported to
  the server on the next movement packet — this isn't just a visual trick, it
  actually turns where your character is looking, same as moving the mouse would.


