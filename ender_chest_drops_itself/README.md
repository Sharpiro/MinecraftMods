# Ender Chest Drops Itself

Fabric mod for Minecraft Java 26.1–26.4.1. One JAR for all supported versions.

## Gameplay changes

- Ender chests drop themselves with any pickaxe, no Silk Touch required.
- Ender chests cannot be placed in bundles, like shulker boxes.

## Implementation

The base loot table supports 26.1–26.2. A standard `pack.mcmeta` overlay selects the updated loot-table syntax for 26.3–26.4.1 (data formats 121–129). Fabric API automatically loads the bundled data pack; no additional Java code or separate version-specific mod JARs are needed. Mining by hand or with non-pickaxes still drops nothing; the explosion survival condition is preserved.

One mixin adds an Ender Chest check to Mojang's `BundleContents.canItemBeInBundle` predicate, which already enforces the vanilla shulker-box restriction. All other bundle and container behavior is unchanged. Remove any Ender Chests already stored in bundles before upgrading.

The build uses Fabric's non-remapping Loom plugin for Minecraft 26.1+, so future Java additions can use Mojang's official unobfuscated class and method names directly. There is no mappings dependency or `remapJar` task.

## Build

Install JDK 25 and run from this directory:

```sh
./gradlew build
```

On Windows, use `gradlew.bat build`. The output is `build/libs/ender_chest_drops_itself-1.2.0.jar`.

## Install

1. Install Fabric Loader (0.20.1 or later) for your supported Minecraft version.
2. Install Fabric API matching your Minecraft version.
3. Replace any previous version of the mod. Place the built JAR in the instance's or dedicated server's `mods` directory. Remove the standalone datapack from worlds where it was previously installed.
4. Launch the game/server. `/datapack list enabled` should include `ender_chest_drops_itself (Fabric mod)`.

For single-player, install in the instance. For multiplayer, install on the client and server so the bundle restriction is consistent in both inventory UI and server logic.

## Integration tests

GitHub Actions builds the production JAR and server-only smoke-test JAR once, then runs the same artifact on all seven supported Minecraft releases (26.1, 26.1.1, 26.1.2, 26.2, 26.3, 26.4, 26.4.1), each with matching Fabric API. It checks:

- Both bundle insertion paths reject Ender Chests (single and stacked), preserve shulker restrictions, and allow ordinary items.
- The bundled loot table loads, all seven pickaxes drop exactly one Ender Chest, and an axe, stick, or empty hand drops nothing.

To run locally with JDK 25 and Python 3:

```sh
./gradlew build smokeTestJar
python3 tests/run_smoke_tests.py
```

The runner downloads the official Fabric server launcher and API, accepts the Minecraft server EULA for its disposable test instance, and deletes that instance on exit. It does not touch existing worlds. The smoke-test JAR is excluded from the published artifact. Graphical client and explosion behavior are not tested.

License: [GPLv3](LICENSE).
