# Sharphancements

Small client-side quality-of-life enhancements for Minecraft Java 26.1–26.4.1 (Fabric). One JAR for all supported versions.

## Features

- Assign **Store Held Item** under Controls > Key Binds > Sharphancements (unbound by default). Press your assigned key to move the selected hotbar stack to the first empty slot in the main inventory.
- If the hotbar slot is empty or the main inventory is full, nothing happens.

Uses a normal vanilla inventory swap, so no server-side mod is required. Works during gameplay, not while screens are open.

## Build and install

With JDK 25, run `./gradlew build` (Windows: `gradlew.bat build`). Install Fabric Loader 0.20.1 or later and Fabric API matching your Minecraft version, then put `build/libs/sharphancements-1.0.0.jar` in your instance's `mods` folder.

The client integration test runs with `./gradlew runClientGameTest`. CI runs the same production JAR on all seven supported versions, checking keybind registration, inventory transfer, no-op cases and server synchronization.

License: [GPLv3](LICENSE).
