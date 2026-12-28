# Sharphancements

Small client-side quality-of-life enhancements for Minecraft Java 26.1.2 (Fabric).

## Features

- Press **G** to move the selected hotbar stack to the first empty slot in the main inventory. The keybind is configurable under Controls > Key Binds > Sharphancements.
- If the hotbar slot is empty or the main inventory is full, nothing happens.

Uses a normal vanilla inventory swap, so no server-side mod is required. Works during gameplay, not while screens are open.

## Build and install

With JDK 25, run `./gradlew build` (Windows: `gradlew.bat build`). Install Fabric Loader 0.20.1 or later and Fabric API for Minecraft 26.1.2, then put `build/libs/sharphancements-1.0.0.jar` in your instance's `mods` folder.

The client integration test runs with `./gradlew runClientGameTest` and checks the actual keybind, inventory transfer, no-op cases and server synchronization.

License: [GPLv3](LICENSE).
