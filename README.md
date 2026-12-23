# MinecraftMods

A monorepo for Minecraft mods.

Each mod lives in its own top-level directory, with its own source code, build configuration, and README. Mods can be built independently; no shared build system is required.

## Build credentials

Keep local credentials outside the repository. Use environment variables or a local untracked configuration file for development, and GitHub Actions secrets for CI or publishing. Never commit tokens, passwords, private keys, or signing credentials.
