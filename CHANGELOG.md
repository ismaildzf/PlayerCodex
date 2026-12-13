# Changelog

All notable changes to **PlayerCodex** are documented in this file.

## [Unreleased]

- Future post-1.0.0 enhancements and new Minecraft version ports.

## [1.0.0] - 2026-12-13

### Changed
- Promoted **PlayerCodex** to stable **1.0.0** Release across **Fabric 1.21.1**, **NeoForge 1.21.1**, and **Forge 1.20.1** (enabling full CurseForge App and modpack ecosystem indexing).
- Verified live singleplayer client UI, exact Vanilla XP math synchronization, Constitution extra hearts HUD, and Tome of Renewal crafting recipe.

### Compatibility
- **Fabric 1.21.1** (requires **Fabric API**).
- **NeoForge 1.21.1** (no external dependencies).
- **Forge 1.20.1** (no external dependencies).
- Required on **both client and server**.

## [1.0.0-beta.1] - 2026-12-10

### Added
- Vanilla-authentic **PlayerCodex** RPG Attributes screen integrated directly as a **Book tab** on the player Inventory screen (`#C6C6C6` Minecraft container chrome, custom `16x16` HUD pixel-art icons, 3D player model box, direct inline stat descriptions with live `+`/`-` previews, and built-in milestone footer).
- 5 balanced core RPG stats (**Constitution, Strength, Dexterity, Intelligence, Luck**) with Tier I / II / III Milestone Perks unlocked at levels `10 / 20 / 30`.
- Exact-point exponential Vanilla XP leveling curve (`floor(75 * 1.13^level + 28 * level)`) and free Refund Points every 10 RPG levels.
- Craftable **Tome of Renewal** item to reset all allocated stat points without losing RPG level progress.
- Dynamic character titles (*Novice, Vanguard, Brawler, Swiftblade, Arcanist, Fortunate, Balanced Wanderer*) reflecting your dominant build.
- Self-documented 4-section server configuration in `config/playercodex.json` (`progression`, `gameplay`, `effects`, `clientUi`) plus datapack customization under `data/playercodex/playercodex_stats/*.json`.
- Lightweight Vanilla audio & particle feedback (level-up particles and chimes, rising/falling XP orb tones on stat allocate/refund, and golden milestone unlock celebration).
- Full **English (`en_us`)** and **Arabic (`ar_sa`)** translations.

### Compatibility
- **Fabric 1.21.1** (requires **Fabric API**).
- **NeoForge 1.21.1** (no external dependencies).
- **Forge 1.20.1** (no external dependencies).
- Required on **both client and server**.
