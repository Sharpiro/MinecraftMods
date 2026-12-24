# Ender Chest Drops Itself

Fabric mod for Minecraft Java 26.1.2. Ender chests drop themselves when mined with any pickaxe, without Silk Touch. Mining with a non-pickaxe or by hand yields nothing; the loot table retains the explosion survival condition.

## Implementation

The existing datapack's loot table is unchanged and lives at `src/main/resources/data/minecraft/loot_table/blocks/ender_chest.json`. Fabric API's resource loader exposes this as an automatically loaded server-side data pack, replacing vanilla's table. No standalone `pack.mcmeta`, Java entrypoint, mixin, or client assets are needed.

The build uses Fabric's non-remapping Loom plugin for Minecraft 26.1+, so future Java additions can use Mojang's official unobfuscated class and method names directly. There is no mappings dependency or `remapJar` task.

## Build

Install JDK 25 and run from this directory:

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The output is `build/libs/ender_chest_drops_itself-1.0.0.jar`.

## Install

1. Install Fabric Loader for Minecraft 26.1.2 (0.20.1 or later).
2. Install Fabric API for 26.1.2.
3. Place the built JAR in the instance's or dedicated server's `mods` directory. Remove the standalone datapack from worlds where it was previously installed.
4. Launch the game/server. `/datapack list enabled` should include `ender_chest_drops_itself (Fabric mod)`.

Install on the server for multiplayer or on the instance for single-player. No client mod is required when playing on a server that has it installed.

## Verification

The packaged mod JAR was loaded on a real Fabric 26.1.2 dedicated server (Loader 0.20.1, Fabric API 0.155.5+26.1.2), without a standalone world datapack. In-game `/loot spawn … mine` tests returned one ender chest for all seven pickaxes and zero items for an iron axe and a stick. The original datapack also passed survival mining tests, including bare hand. Explosion behavior was not tested.

The resource JAR was built with Gradle's standard Java plugin and tested; the Loom build itself could not be run in the test environment because Gradle's external dependency downloads were blocked.

License: [GPLv3](LICENSE).
