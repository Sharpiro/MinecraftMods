# Sharphancements

Quality-of-life and gameplay enhancements for Minecraft Java 26.1–26.4.1 (Fabric). One JAR for all supported versions.

## Features

- Assign **Store Held Item** under Controls > Key Binds > Sharphancements (unbound by default). Move the selected hotbar stack into the first empty main-inventory slot. Empty hand and full inventory are no-ops.
- **Blast resistance:** cobblestone and cobbled deepslate: 3; stone, clay, deepslate, blackstone, nether and end stone bricks (including mossy, cracked and chiseled brick variants), deepslate tiles and chiseled deepslate: 9; iron blocks: 12.

Blast resistance changes apply to the listed building blocks and their matching stairs, slabs and walls. Other blocks and mining speed retain vanilla behavior. Actual explosion reach varies with distance, randomness and intervening blocks.

## Build and install

With JDK 25, run `./gradlew build` (Windows: `gradlew.bat build`). Install Fabric Loader 0.20.1 or later and Fabric API matching your Minecraft version, then put `build/libs/sharphancements-1.1.0.jar` in your instance's `mods` folder.

The hotkey is client-side and uses a normal vanilla inventory swap. Blast resistance is server-authoritative; install the mod on the server to enable it in multiplayer. Single-player needs only the instance installation.

The client integration test runs with `./gradlew runClientGameTest`. CI runs the same production JAR on all seven supported versions, checking the inventory shortcut and the actual explosion resistance calculation on the integrated server.

License: [GPLv3](LICENSE).
