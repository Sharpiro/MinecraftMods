# Ender Chest Drops Itself

Datapack for Minecraft Java 26.1.2. Ender chests drop themselves when mined with any pickaxe, no Silk Touch needed. Tested and working in-game by the author.

## Behavior

- Any pickaxe: drops 1 ender chest (vanilla drops 8 obsidian without Silk Touch)
- By hand: still drops nothing
- Blown up: may drop nothing (`survives_explosion`)

## How it works

The file path matches vanilla's ender chest loot table, so it replaces it.

## Install

1. In Prism, right-click the instance > Edit > Worlds > pick world > View Folder.
2. Copy this folder into `datapacks`, or zip its contents as `ender_chest_drops_itself.zip` and place the zip there. Ensure `pack.mcmeta` and `data/` are at the zip root.
3. In game: `/reload`, then `/datapack list` to check it loaded.

## Notes

- Installs per world.
- Format 101 covers 26.1 to 26.1.2; review and bump `max_format` when Minecraft updates.
- License: [GPLv3](LICENSE).
