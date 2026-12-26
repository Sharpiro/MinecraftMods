# Ender Chest Drops Itself

Fabric mod for Minecraft Java 26.1.2. Ender chests drop themselves when mined with any pickaxe, without Silk Touch. Mining with a non-pickaxe or by hand yields nothing; the loot table retains the explosion survival condition. Ender chests cannot be inserted into bundles, like shulker boxes.

## Implementation

The existing datapack's loot table is unchanged and lives at `src/main/resources/data/minecraft/loot_table/blocks/ender_chest.json`. Fabric API's resource loader exposes this as an automatically loaded server-side data pack, replacing vanilla's table. No standalone `pack.mcmeta`, Java entrypoint, or client assets are needed.

One mixin adds an Ender Chest check to Mojang's `BundleContents.canItemBeInBundle` predicate, which already enforces the vanilla shulker-box restriction. All other bundle and container behavior is unchanged. Remove any Ender Chests already stored in bundles before upgrading.

The build uses Fabric's non-remapping Loom plugin for Minecraft 26.1+, so future Java additions can use Mojang's official unobfuscated class and method names directly. There is no mappings dependency or `remapJar` task.

## Build

Install JDK 25 and run from this directory:

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The output is `build/libs/ender_chest_drops_itself-1.1.0.jar`.

## Install

1. Install Fabric Loader for Minecraft 26.1.2 (0.20.1 or later).
2. Install Fabric API for 26.1.2.
3. Replace any previous version of the mod. Place the built JAR in the instance's or dedicated server's `mods` directory. Remove the standalone datapack from worlds where it was previously installed.
4. Launch the game/server. `/datapack list enabled` should include `ender_chest_drops_itself (Fabric mod)`.

For single-player, install in the instance. For multiplayer, install on the client and server so the bundle restriction is consistent in both inventory UI and server logic.

## Verification

Version 1.0.0 passed the full Loom build on [GitHub Actions](https://github.com/Sharpiro/MinecraftMods/actions/runs/51643867044). The exact build artifact was downloaded, installed, and tested on a fresh Fabric 26.1.2 dedicated server (Loader 0.20.1, Fabric API 0.155.5+26.1.2), without a standalone world datapack.

All ten in-game `/loot spawn … mine` tests passed: one ender chest for each of the seven pickaxes, and no drops with an iron axe, stick, or empty hand. The original standalone datapack also passed actual survival mining tests. Explosion behavior was not tested.

License: [GPLv3](LICENSE).
