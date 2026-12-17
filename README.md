# YVvapor

**A community-maintained Vapor 4.21 Fabric client for Minecraft 26.2.**

YVvapor is a standalone client-side Fabric mod based on the recovered OpenVapeCN 4.21 Java implementation. It runs as a normal Fabric mod and does not include a native DLL, injector, or embedded payload.

> This is an independent project and is not affiliated with or endorsed by the official Vape team.

## Download

The latest build is available in [`dist/`](dist/):

- [`Vapor-FabricMC26.2_v4.21-fixed-spear-swapper.jar`](dist/Vapor-FabricMC26.2_v4.21-fixed-spear-swapper.jar) — current client build
- [`Vapor-FabricMC26.2_v4.21-sources.jar`](dist/Vapor-FabricMC26.2_v4.21-sources.jar) — matching source archive

## Installation

1. Install Minecraft **26.2** with Fabric Loader **0.19.3 or newer**.
2. Install Fabric API **0.156.0+26.2 or newer**.
3. Use **Java 25**.
4. Put the client JAR in the instance's `mods` folder.
5. Launch the Fabric instance and press **Right Shift** to open the GUI.

Use the client only on servers where client-side modifications are allowed.

## Current highlights

- Fabric-native client startup and lifecycle integration
- ClickGUI and overlay rendering
- Module keybind support for regular keyboard keys and mouse buttons
- Packet, tick, movement, attack, render, and world-change event hooks
- Persistent HUD and frame layout state
- **Spear Swapper** combat module

### Spear Swapper

Spear Swapper selects the first spear in the hotbar when left click is pressed or its action keybind is activated. It can optionally return to the original slot after a configurable delay.

The multiplayer fix updates the local selected slot and sends the normal held-item-change packet before the attack packet, so the server receives the same hotbar selection as the client.

## Build from source

Linux or macOS:

```sh
./gradlew build
```

Windows:

```powershell
.\gradlew.bat build
```

Build output is written to `build/libs/`.

## Compatibility

| Component | Requirement |
| --- | --- |
| Minecraft | 26.2 |
| Fabric Loader | 0.19.3+ |
| Fabric API | 0.156.0+26.2 |
| Java | 25+ |
| Platform | Fabric client |

This release is not intended for Forge, older Minecraft versions, Vulkan rendering, or native injection workflows.

## Project status

The 26.2 Fabric conversion is the active target. Some recovered modules may still need additional testing and cleanup; contributions and bug reports are welcome.

## Credits and licensing

The recovered Java implementation is attributed to [OpenVapeCN](https://github.com/OpenVapeCN/VapeV4.21). YVvapor's repository is provided under [CC0 1.0 Universal](LICENSE). Third-party libraries, assets, trademarks, and other existing materials remain subject to their own licenses and rights.
