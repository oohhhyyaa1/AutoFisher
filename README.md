# AutoFisher

Client-side auto fishing for Minecraft.

| Minecraft | Loader | Project |
|-----------|--------|---------|
| 1.8.9     | Forge  | `:1.8.9-forge` (preprocessed from `src/`) |
| 1.12.2    | Forge  | `:1.12.2-forge` (main version, `src/`) |
| 1.21.10   | Fabric | `fabric-1.21.10/` (standalone, needs Fabric API, Java 21) |

## Features
- Bite detection from the bobber splash sound (works on servers), with a bobber-motion fallback for singleplayer
- Randomised reaction and recast delays so timing is not robotic
- Auto recast, stuck-bobber and no-bite timeout recovery
- Rod saver: stops (or swaps to another hotbar rod) before the rod breaks
- Auto switch to a rod in the hotbar
- HUD with catch count and catches/hour, in-game menu, saved config

Keys (rebindable): **G** toggle, **V** menu.

## Building
Forge 1.8.9 / 1.12.2 (Gradle 9, JDK 17+ to run; a JDK 8 toolchain is auto-downloaded):
```
./gradlew :1.8.9-forge:build :1.12.2-forge:build
```
Jars land in `versions/<version>/build/libs/`.

Fabric 1.21.10 (JDK 21+):
```
cd fabric-1.21.10
./gradlew build
```

## Adding a version
Forge versions: add the node in `root.gradle.kts` and `settings.gradle.kts`. All version-specific API calls live in `Compat.java`, guarded by `//#if MC>=...` preprocessor blocks.

Use on servers is at your own risk; many servers prohibit automated fishing.
