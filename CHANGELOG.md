# Changelog

All notable changes to **PlayerCodex** are documented in this file.

## [Unreleased]

- Prepare `1.0.0` stable release after Public Beta feedback.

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
