# PlayerCodex

A lightweight, **Vanilla-authentic** RPG player attributes and progression mod for **Minecraft: Java Edition**, inspired by PlayerEX. Built for **Fabric 1.21.1**, **NeoForge 1.21.1**, and **Forge 1.20.1** with zero external library dependencies.

---

## Key Features

* **Vanilla-Authentic Codex UI:** Accessible directly from an integrated **Book tab** on the player Inventory screen (or via keybind). Designed with native `#C6C6C6` Minecraft container chrome, custom `16x16` HUD-style pixel-art icons, a live 3D player preview, direct inline stat descriptions with `[+]` / `[-]` live previews, and zero HUD clutter.
* **Exact-Point Exponential Vanilla XP Progression:** Level up using exact Vanilla XP points (`floor(75 * 1.13^level + 28 * level)`) rather than raw level counts—preventing low-level XP exploits while leaving plenty of XP for enchanting and anvil repairs.
* **5 Core Attributes & Milestone Perks (Lv. 10 / 20 / 30):**
  * **Constitution:** `+0.5 Heart` & `+1% Knockback Resistance` per point. *Milestone — Deep Breath:* extra natural regeneration (`+0.35 / +0.65 / +1.00 HP` every 3s when well-fed).
  * **Strength:** `+0.25 Melee Damage` & `+0.5% RPG Crit Damage` per point. *Milestone — Heavy Blow:* bonus knockback impulse on RPG critical hits.
  * **Dexterity:** `+1.2% Attack Speed`, `+0.5% Movement Speed`, & `+1.5% Projectile Damage` per point. *Milestone — Cat Step:* `-12% / -22% / -30%` fall damage reduction.
  * **Intelligence:** `-1.5% Harmful Effect Duration` per point (capped at `45%`) plus optional cross-mod spell power / max mana bindings (`Iron's Spellbooks`, `Spell Power`). *Milestone — World Insight:* refunds `10% / 18% / 25%` of exact XP points spent at an Anvil.
  * **Luck:** `+0.15 Vanilla Luck` & `+0.5% RPG Crit Chance` per point. *Milestone — Traveler's Star:* `4% / 8% / 12%` chance to preserve tool/weapon durability.
* **Flexible Respec Options:** Earn `+1` free Refund Point every 10 RPG levels to adjust individual stats, or craft/use the **Tome of Renewal** for a full stat reset without losing your RPG level.
* **Dynamic Titles & Vanilla Audio/VFX:** Titles evolve with your dominant build (*Vanguard, Brawler, Swiftblade, Arcanist, Fortunate, Balanced Wanderer*), paired with lightweight Vanilla level-up particles, XP chimes, and golden milestone unlock feedback.
* **Localized:** Ships with complete **English (`en_us`)** and **Arabic (`ar_sa`)** translations.

---

## Supported Platforms (`1.0.0-beta.1`)

| Loader | Minecraft | Java | Artifact |
| :--- | :---: | :---: | :--- |
| **Fabric** | `1.21.1` | Java 21 | `playercodex-fabric-1.0.0-beta.1+1.21.1-fabric.jar` |
| **NeoForge** | `1.21.1` | Java 21 | `playercodex-neoforge-1.0.0-beta.1+1.21.1-neoforge.jar` |
| **Forge** | `1.20.1` | Java 17 | `playercodex-forge-1.0.0-beta.1+1.20.1-forge.jar` |

*(Fabric requires **Fabric API**.)*

---

## Server Configuration & Datapacks

### `config/playercodex.json`
Generated automatically on first launch and organized into 4 self-documented sections:
* `progression` — `maxRpgLevel`, `pointsPerLevel`, `refundIntervalLevels`, and XP curve parameters (`xpBaseCost`, `xpGrowthFactor`, `xpLinearSlope`).
* `gameplay` — Server-side toggles for `enableMilestonePerks`, `enableCritSystem`, `enableProjectileBonus`, `enableHarmfulEffectReduction`, `enableAnvilXpRefund`, `enableDurabilitySave`, and `respecCooldownSeconds`.
* `effects` — Audio/particle toggles (`enableLevelUpSound`, `enableLevelUpParticles`, `enableStatAllocateSound`, `enableMilestoneUnlockEffects`, `enableCritSparks`).
* `clientUi` — Client-only Inventory tab toggle (`showInventoryButton`) and pixel offsets (`inventoryButtonOffsetX`, `inventoryButtonOffsetY`).

### Datapack Customization
Override or extend stat bindings and max levels via `data/playercodex/playercodex_stats/*.json`. The Codex UI dynamically reads attribute `per_point` values from loaded datapacks.

---

## Commands

* `/playercodex info [player]` — View RPG level, title, points, XP cost, and stat levels.
* `/playercodex levelup` — Spend Vanilla XP to level up.
* `/playercodex allocate <stat>` — Spend 1 stat point.
* `/playercodex refund <stat>` — Spend 1 refund point.
* `/playercodex admin reset <player>` *(OP level 2)* — Reset a player's PlayerCodex data and modifiers.
* `/playercodex admin addpoints <player> <amount>` *(OP level 2)* — Grant stat points.
* `/playercodex admin setlevel <player> <level>` *(OP level 2)* — Set a player's RPG level (`0–500`).

---

## Building from Source

* **Core Unit Tests:** `cd core-tests && ./gradlew test`
* **Fabric 1.21.1:** `cd fabric-1.21.1 && ./gradlew build`
* **NeoForge 1.21.1:** `cd neoforge-1.21.1 && ./gradlew build`
* **Forge 1.20.1:** `cd forge-1.20.1 && ./gradlew build`

## Links

- **Source & Releases:** [GitHub](https://github.com/ismaildzf/PlayerCodex)
- **Bug Reports:** [GitHub Issues](https://github.com/ismaildzf/PlayerCodex/issues)
- **Modrinth:** [Modrinth](https://modrinth.com/mod/playercodex)

## License

Licensed under the [MIT License](LICENSE).
