# Sharphancements

Quality-of-life and gameplay enhancements for Minecraft Java 26.1–26.4.1 (Fabric). One JAR for all supported versions.

## Features

- **Store Held Item:** Move the selected hotbar stack to the first empty main-inventory slot.
  - Assign the key under Controls > Key Binds > Sharphancements (unbound by default).
  - Nothing happens if the selected slot is empty or the main inventory is full.
- **Blast resistance:** Rebalance building blocks.
  - Cobblestone and cobbled deepslate: 3.
  - Stone, clay, deepslate, blackstone, nether and end stone bricks (including mossy, cracked and chiseled variants), deepslate tiles and chiseled deepslate: 9.
  - Iron blocks: 12.
  - Matching stairs, slabs and walls are included. Other blocks and mining speed retain vanilla behavior. Explosion reach varies with distance, randomness and intervening blocks.

## Build and install

With JDK 25, run `./gradlew build` (Windows: `gradlew.bat build`). Install Fabric Loader 0.20.1 or later and Fabric API matching your Minecraft version, then put `build/libs/sharphancements-1.1.0.jar` in your instance's `mods` folder.

The hotkey is client-side and uses a normal vanilla inventory swap. Blast resistance is server-authoritative; install the mod on the server to enable it in multiplayer. Single-player needs only the instance installation.

The client integration test runs with `./gradlew runClientGameTest`. CI runs the same production JAR on all seven supported versions, checking the inventory shortcut and the actual explosion resistance calculation on the integrated server.

License: [GPLv3](LICENSE).
