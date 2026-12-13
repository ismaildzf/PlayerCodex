# PlayerCodex — Changelog & Verification Log

## 1.0.0 (2026-12-13) — STABLE RELEASE (PUBLISHED)
- Promoted PlayerCodex from `1.0.0-beta.1` to official stable **`1.0.0`** Release across Fabric `1.21.1`, NeoForge `1.21.1`, and Forge `1.20.1`.
- Upgraded Modrinth page description images from `_350.webp` thumbnails to full high-resolution `raw_url` assets.
- Packaged and verified (`preflight.py` `0` errors):
  - `playercodex-fabric-1.0.0+1.21.1-fabric.jar` (`134,899` B) — SHA-256: `0abf8a198728c60cfd6ab20344b838a1692aa72036c6669af840c78a2643f570`
  - `playercodex-neoforge-1.0.0+1.21.1-neoforge.jar` (`133,029` B) — SHA-256: `882d8d50f9837cfb7dbdef3e27d84fcfc3963daec81a09785e47f45062f1a9f2`
  - `playercodex-forge-1.0.0+1.20.1-forge.jar` (`145,004` B) — SHA-256: `6a87179650546b5fa468431eb8c80ab413454032ca5bd42d44e3e4394b663b9f`

## 1.0.0-beta.1 (2026-12-10) — PUBLIC BETA RELEASE PACKAGE (VERIFIED)
- **Full Identity Rebrand (`VitalEX` -> `PlayerCodex` / `modId = playercodex`):**
  - Migrated all packages (`com.veno.playercodex.*`), assets (`assets/playercodex/`), datapacks (`data/playercodex/playercodex_stats/`), Mixins (`playercodex.mixins.json`, `playercodex.client.mixins.json`), command root (`/playercodex`), and config (`config/playercodex.json`) with `0` leftover `vitalex` references in code/resources/JARs.
  - Set beta release versions matching `minecraft-mod-publishing` (`1.0.0-beta.1+1.21.1-fabric`, `1.0.0-beta.1+1.21.1-neoforge`, `1.0.0-beta.1+1.20.1-forge`) so `1.0.0` remains reserved for stable release.
- **Store Publishing Assets (`minecraft-mod-publishing` compliant):**
  - Generated crisp `512x512` pixel-art store logo (`docs/page/assets/logo-512.png` & `docs/page/assets/icon.png`, `15.4 KiB`) and updated in-jar `icon.png` (`128x128`, `1.7 KiB`).
  - Captured and integrated 5 real in-game `1920x1017` Fabric 1.21.1 screenshots (`01-hero.png`, `02-inventory-tab.png`, `03-live-preview.png`, `04-bonus-health-hud.png`, `05-tome-recipe.png`) into `docs/page/assets/` and `docs/page/body.md` with full descriptive Alt Text and captions.
  - Created `CHANGELOG.md`, `docs/page/body.md` (English-first + Arabic summary, zero placeholders), and updated `README.md`.
- **Verification Gates (`PASS`):**
  - **Builds:** Fabric `job_215958_b507` (`40s`), NeoForge `job_215958_c80a` (`24s`), Forge 1.20.1 `job_215959_bd80` (`35s` + `reobfJar`).
  - **`preflight.py`:** `0 errors`, `0 page warnings` across all 3 JARs + `docs/page` (`page.images: 5 images`, `page.icon: 512x512, 15 KiB`, `jar.name.mc` clean).
  - **3-Loader Dedicated Server Smoke Tests:**
    - Fabric 1.21.1 (`job_220051_3170`): `playercodex 1.0.0-beta.1+1.21.1-fabric`, `Loaded 5 PlayerCodex stat definition(s).`, `Done (1.151s)!`, `playercodex.json` PASS.
    - NeoForge 1.21.1 (`job_220137_0087`): `PlayerCodex NeoForge 1.21.1 initialized.`, `Loaded 5 PlayerCodex stat definition(s).`, `Done (1.017s)!`, `playercodex.json` PASS.
    - Forge 1.20.1 (`job_220219_33da`): `PlayerCodex Forge 1.20.1 initialized.`, `Loaded 5 PlayerCodex stat definition(s).`, `Done (4.118s)!`, `playercodex.json` PASS.
- **Packaged Artifacts (`release/1.0.0-beta.1/`):**
  - `playercodex-fabric-1.0.0-beta.1+1.21.1-fabric.jar` (`134,909` bytes) — SHA-256: `f71bcb4ca254dd12059b361b19f578ab13bab248e2b9ec15e5e2bdd1bd1942a4`
  - `playercodex-neoforge-1.0.0-beta.1+1.21.1-neoforge.jar` (`133,036` bytes) — SHA-256: `eef384592fafcaff051a5ca2e55f0d6a0f24d314b57677a01e52732dd7a17cef`
  - `playercodex-forge-1.0.0-beta.1+1.20.1-forge.jar` (`145,011` bytes) — SHA-256: `160ffd00c5ffd17c4aa6b02ab608277772092aa8d31eeed81202586ab5bb2fec`
  - `SHA256SUMS.txt`

## 0.4.0-milestone4 (2026-12-09) — VERIFIED BUILDS & ARTIFACTS
- Added `VitalClientServices` (`client-src-1.21.1`) so `VitalCodexScreen` and `InventoryCrestWidget` share identical client UI code across Fabric 1.21.1 and NeoForge 1.21.1.
- Created `64x64` Obsidian & Tarnished Gold mod icon (`icon.png`).
- Built & verified **NeoForge 1.21.1** (`job_183635_9325`: `BUILD SUCCESSFUL in 58s`, `0` errors) and ran live Dedicated Server smoke test (`job_184417_99a2`: booted MC `1.21.1` NeoForge `21.1.265`, logged `VitalEX NeoForge 1.21.1 initialized.`, `Loaded 5 VitalEX stat definition(s).`, `Done (1.087s)!`, `0` errors), then cleanly stopped.
- Built & verified **Forge 1.20.1** (`job_184259_070f`: `BUILD SUCCESSFUL in 1m 8s`, including `reobfJar`, `0` errors) with `PlayerVitalCapability`, `ForgeVitalPackets` (`SimpleChannel`), `DistExecutor` client gating, deterministic UUID modifiers (`UUID.nameUUIDFromBytes`), and `data/vitalex/recipes/tome_of_renewal.json`.
- Ran live Dedicated Server smoke test on **Forge 1.20.1** (`job_200204_eb4b`, `gradlew.bat runServer -x downloadAssets --no-daemon`): booted MC `1.20.1` Forge `47.4.29`, logged `VitalEX Forge 1.20.1 initialized.`, `Loaded 5 VitalEX stat definition(s).`, `Done (6.064s)!`, generated `config/vitalex.json` (`279 B`), `0` recipe/VitalEX errors, and `javap -c` verified SRG bytecode (`f_36078_`, `f_36079_`, `f_36080_`, `f_8906_`) in `release/0.4.0/vitalex-forge-0.4.0+mc1.20.1-forge.jar`; server cleanly stopped.
- Ported full Obsidian & Tarnished Gold **Codex UI parity** to **Forge 1.20.1** (`client-src-1.20.1`: `VitalCodexScreen`, `InventoryCrestWidget`, `VitalDeltaFormatter`, `VitalClientServices`, and `ClientVitalCache` with bundled multiplayer stat fallback), wired `ForgeVitalClient` + `ForgeVitalClientHandlers`, rebuilt cleanly (`job_200800_3226`: `BUILD SUCCESSFUL in 28s` with `reobfJar`, `0` errors), verified SRG bytecode (`m_7856_`, `m_88315_`, `m_280273_`, `m_280666_`) on `VitalCodexScreen` inside updated `release/0.4.0/vitalex-forge-0.4.0+mc1.20.1-forge.jar` (`130,003` bytes), and confirmed dedicated-server boot safety (`job_200843_6132`).
- Added `ClientVitalCache.ensureClientStatsLoaded()` (invoked in `VitalCodexScreen.init()` and `ClientVitalCache.handleSync()`) to `client-src-1.21.1` so remote multiplayer clients on Fabric & NeoForge 1.21.1 load bundled stat definitions even when server datapack reload listeners do not run locally; rebuilt Fabric 1.21.1 (`job_202117_edf8`: `BUILD SUCCESSFUL in 46s`) and NeoForge 1.21.1 (`job_202118_2777`: `BUILD SUCCESSFUL in 31s`), verified `ensureClientStatsLoaded()` via `javap` in both release JARs.
- **UI Visual Fix (MC 1.21.1 Blur & Native Inventory Codex Button):**
  - Root cause of blurred/dark Codex screen confirmed via `javap -c Screen`: in MC 1.21.1 `super.render(...)` invokes `renderBackground(...)` (which runs `GameRenderer.processBlurEffect`), so calling `super.render(...)` after drawing the Codex UI blurred the entire Codex screen. Fixed by overriding `renderBackground` to call `renderTransparentBackground(g)` (clean dim scrim, zero blur) and invoking `super.render(...)` first before drawing the Codex panels.
  - Redesigned `InventoryCrestWidget` (both `1.21.1` and `1.20.1`): moved from floating outside `leftPos - 24` to integrated native `20x18` beveled button right next to the green Recipe Book (`leftPos + 128, topPos + 61` on Survival Inventory; top-right header on Creative Inventory) with a custom `16x16` pixel-art crimson-gold RPG tome icon (`assets/vitalex/textures/gui/codex_button_icon.png`).
  - Rebuilt all 3 targets cleanly (`job_204806_4e24` Fabric `1m 5s`, `job_204807_a4e3` NeoForge `38s`, `job_204808_66fc` Forge 1.20.1 `59s` with `reobfJar`) and verified `codex_button_icon.png` inside all 3 JARs.
- **UI Polish (Book Tab Icon, Concise Inline Descriptions & Visual Consistency):**
  - Refined `tab_stats.png` (`16x16`) into a cleaner leather-and-gold codex book silhouette for the player inventory tab across `1.21.1` and `1.20.1`.
  - Tightened `en_us.json` and `ar_sa.json` (`115/115` keys synced) inline stat descriptions so every row stays concise, balanced, and readable under its stat value.
  - Rebuilt all three targets cleanly (`job_104332_dd89` Fabric `47s`, `job_104340_c8df` NeoForge `30s`, `job_104347_591f` Forge 1.20.1 `49s` with `reobfJar`) and refreshed `release/0.4.0/` JARs (`129,109 B`, `127,018 B`, `138,521 B`).
- **Audit Catch — Wired Gameplay Hooks in NeoForge 1.21.1:**
  - Discovered during final audit that `VitalEXNeoForgeEvents.java` was missing event subscribers for `LivingFallEvent`, `LivingIncomingDamageEvent`, `MobEffectEvent.Applicable`, `AnvilRepairEvent`, and `PlayerDestroyItemEvent`; wired all 5 hooks cleanly (`job_105855_97dd`: `BUILD SUCCESSFUL in 18s`) and updated `release/0.4.0/vitalex-neoforge-0.4.0+mc1.21.1-neoforge.jar` (`128,297` bytes).
- **Math & Data Consistency Pass (`2026-12-10`):**
  - Synced milestone `value` entries in `constitution.json` (`0.35 / 0.65 / 1.00`) and `strength.json` (`0.18 / 0.30 / 0.42`) across `common-resources` and `common-resources-1.20.1` to match `VitalPerkCalculator` 1:1.
  - Added `VitalPerkCalculator.BASE_CRIT_DAMAGE_MULTIPLIER` (`1.35f`) and `critDamageBonusPercent(int)` (`+0.5%` per Strength point, capped at `+25%`) so `VanillaGuiRenderer` and `VitalDeltaFormatter` display the pure Strength crit bonus (`+0.5%`, `+1%`, ...) without a confusing `+35.5%` jump at level 1.
  - Preserved `XpCurveMath.DEFAULT_GROWTH_FACTOR = 1.145` (intentional PlayerEX-style anti-farm wall covered by `VitalCoreTests` and customizable via `config/vitalex.json`).
  - Expanded `VitalCoreTests` to assert JSON milestone values and `critDamageBonusPercent` (`BUILD SUCCESSFUL in 42s`), and rebuilt all 3 loaders (`job_112640_feef` Fabric `1m 8s`, `job_112640_e91d` NeoForge `53s`, `job_112641_66e3` Forge 1.20.1 `57s` with `reobfJar`).
- **Slightly Lowered XP Curve for Enchanting/Anvil Balance (`2026-12-10`):**
  - Tuned `XpCurveMath` defaults from `(base=90, growth=1.145, slope=35)` to `(base=75, growth=1.13, slope=28)` and synced `ClientVitalCache` fallback (`75L`) so players keep enough XP for enchanting and anvil repairs while retaining the steep late-game anti-farm wall.
  - Cleared stale dev `config/vitalex.json`, updated `VitalCoreTests` (`BUILD SUCCESSFUL in 15s`), and rebuilt all 3 release JARs (`job_133340_1089` Fabric `1m 19s`, `job_133341_b738` NeoForge `51s`, `job_133342_17cd` Forge 1.20.1 `1m 6s`).
- **Structured Server-Friendly Config & Vanilla Audio/Particle Polish (`2026-12-10`):**
  - Reorganized `config/vitalex.json` (`VitalConfig.java` across `1.21.1` and `1.20.1`) into 4 self-documented sections (`progression`, `gameplay`, `effects`, `clientUi`) with `_readme`/`_info` notes, server-side mechanic toggles (`enableMilestonePerks`, `enableCritSystem`, `enableProjectileBonus`, `enableHarmfulEffectReduction`, `enableAnvilXpRefund`, `enableDurabilitySave`, `pointsPerLevel`), and automatic migration from legacy flat configs.
  - Added version-stable Vanilla audio & particle feedback in `VitalTransactionService` (zero custom sound/particle registries for effortless future porting):
    - **Level Up:** `HAPPY_VILLAGER` + `ENCHANT` particles around the player + `PLAYER_LEVELUP` sound (respecting config toggles).
    - **Stat Allocate (`+`) / Refund (`-`):** `EXPERIENCE_ORB_PICKUP` chime with rising pitch on allocate and lower pitch on refund.
    - **Milestone Unlock (`10 / 20 / 30`):** `UI_TOAST_CHALLENGE_COMPLETE` sound + `TOTEM_OF_UNDYING` particle burst + gold actionbar announcement (`actionbar.vitalex.milestone_unlocked` in `en_us.json` & `ar_sa.json`, `116/116` keys synced).
    - **Tome of Renewal:** `ENCHANTMENT_TABLE_USE` sound + `ENCHANT` particle burst.
  - Built & verified all 3 targets (`job_141416_4f4c` Fabric, `job_141416_4b01` NeoForge, `job_141418_9ce5` Forge 1.20.1 with `reobfJar` SRG verified via `javap` on `ServerLevel.m_8767_`, `0` client imports in server/common).
- **Deep Runtime-Safety Audit & Critical Bugfixes (`2026-12-10`):**
  - **NeoForge 1.21.1 (Duplicate Hook Removal):** Confirmed `neoforge.mods.toml` already loads `vitalex.mixins.json`, so the 5 event listeners added earlier to `VitalEXNeoForgeEvents` were double-firing fall reduction, crits, anvil refunds, and causing recursive `MobEffectEvent.Applicable` via `forceAddEffect`. Removed the 5 duplicate listeners so NeoForge 1.21.1 shares exact 1:1 mixin behavior with Fabric 1.21.1 (`job_153502_aa2f`: `BUILD SUCCESSFUL in 17s`).
  - **Forge 1.20.1 (`MobEffectEvent.Applicable` Recursion & Durability Restore Fix):** Added a `ThreadLocal<Boolean> APPLYING_MODIFIED_EFFECT` re-entrancy guard around `forceAddEffect` and fixed `onItemDestroyed` to actually restore the saved item copy back into `player.setItemInHand(event.getHand(), restored)` (`job_153521_a49d`: `BUILD SUCCESSFUL in 36s`, SRG verified `m_21120_` / `m_21008_`).
- **Final Math & Architecture Audit Fixes (`2026-12-10` — Intelligence cap intentionally left unchanged per user choice):**
  - **Exact Anvil XP Refund (`VanillaXpMath.xpSpentForAnvilLevels`):** Fixed `VitalGameplayHooks` (`1.21.1` & `1.20.1`) to refund a percentage of actual XP deducted (`totalXpPoints(after + cost, progress) - totalXpPoints(after, progress)`) instead of `totalXpForLevel(cost)`.
  - **`VitalCommands` Config Parity (`1.21.1`):** Switched `/vitalex info` to `VitalConfig.xpCostForNextLevel` and raised `/vitalex admin setlevel` bound to `500` matching `1.20.1` & `VitalConfig`.
  - **Strength/Luck Combat Balance (`VitalPerkCalculator`):** Added `effectiveRpgCritChance(luck, strength)` (`5%` base when investing in Strength or Luck, `0%` for novices, capped at `30%`), set `BASE_CRIT_DAMAGE_MULTIPLIER = 1.25f` (`1.50x` max at Strength 50), and tightened `rpgCritChance` cap to `0.25f`.
  - **Datapack-Driven UI Readout (`VanillaGuiRenderer`):** Inline stat descriptions now read `per_point` dynamically from `stat.bindings()` and `VitalPerkCalculator.anvilXpRefundPercent(...)`.
  - **Integer XP Math & Hygiene:** Converted `VanillaXpMath.totalXpForLevel` to pure integer division with `MAX_SAFE_LEVEL = 200_000_000` overflow guards; removed quarter-heart heal clamp (`Math.max(1.0f, ...)`) in `DeterministicAttributeEngine`; removed dead `VitalDeltaFormatter.java` from both `1.21.1` and `1.20.1`.
  - Expanded `VitalCoreTests` (`8/8` JUnit tests PASS in `17s`) and rebuilt all 3 release JARs (`job_160112_5185` Fabric `1m 31s`, `job_160113_c0a0` NeoForge `53s`, `job_160114_4f99` Forge 1.20.1 `1m 17s` with `reobfJar`).
- **Final Release `0.4.0` Packaging, Docs & 3-Loader Server Smoke Tests (`2026-12-10`):**
  - Unified `mod_version` across all 3 `gradle.properties` files (`0.4.0+mc1.21.1-fabric`, `0.4.0+mc1.21.1-neoforge`, `0.4.0+mc1.20.1-forge`), added `"icon": "icon.png"` to `fabric.mod.json`, and verified embedded metadata & `icon.png` in all 3 JARs.
  - Added root `README.md`, `LICENSE` (MIT), and `release/0.4.0/SHA256SUMS.txt`.
  - Rebuilt all 3 release artifacts (`job_212012_13e5` Fabric `52s`, `job_212014_f3bb` NeoForge `26s`, `job_212014_71ba` Forge 1.20.1 `56s` with `reobfJar`).
  - Verified clean dedicated-server boot and fresh 4-section `config/vitalex.json` generation (`progression`, `gameplay`, `effects`, `clientUi`, `(75.0, 1.13, 28.0)`) on all 3 platforms, then cleanly stopped each server:
    - **Fabric 1.21.1** (`job_212141_47a4`): `vitalex 0.4.0+mc1.21.1-fabric`, `Loaded 5 VitalEX stat definition(s).`, `Done (1.307s)!`, `0` errors.
    - **NeoForge 1.21.1** (`job_212238_429a`): `VitalEX NeoForge 1.21.1 initialized.`, `Loaded 5 VitalEX stat definition(s).`, `Done (2.950s)!`, `0` VitalEX/Mixin errors.
    - **Forge 1.20.1** (`job_213656_91b6`): `VitalEX Forge 1.20.1 initialized.`, `Loaded 5 VitalEX stat definition(s).`, `Done (5.788s)!`, `0` errors.
- Packaged final `0.4.0` release artifacts in `C:\Users\Administrator\Downloads\first mod\VitalEX\release\0.4.0\`:
  - `vitalex-fabric-0.4.0+mc1.21.1-fabric.jar` (`132,598` bytes) — SHA-256: `d47f8761afb4659e29dd8579a1b7e8d72ad4e4aa9f34e2ee5479e0e62d88f916`
  - `vitalex-neoforge-0.4.0+mc1.21.1-neoforge.jar` (`130,672` bytes) — SHA-256: `a6a867dde96c74b1bc118dd47850b1afe1d29012aa49725fdcc5a80ece03a6f0`
  - `vitalex-forge-0.4.0+mc1.20.1-forge.jar` (`142,692` bytes) — SHA-256: `7c8b94d5e6d13e0a117ec134dc6d3e5261648f58d12feb936b18821ddba6a4cf`
  - `SHA256SUMS.txt` (`323` bytes)

## 0.3.0-milestone3 (2026-12-09) — VERIFIED BUILD
- Fixed `Screens.getButtons(screen)` API signature in `VitalEXFabricClient` (`job_183309_bba8`: `BUILD SUCCESSFUL in 36s`, `115,148` bytes).
- Delivered `VitalCodexScreen`, `InventoryCrestWidget`, `VitalDeltaFormatter`, and `AbstractContainerScreenAccessor` (`vitalex.client.mixins.json`).

## 0.2.0-milestone2 (2026-12-09) — VERIFIED
- Delivered `VitalConfig`, `VitalNetworkPayloads`, `ClientVitalCache`, `VitalPerkCalculator`, `VitalGameplayHooks`, 3 common Mixins, and `TomeOfRenewalItem` (`core-tests` `7/7` pass, Fabric JAR `93,757` bytes, live server `Done (1.946s)!`).

## 0.1.0-milestone1 (2026-12-09) — VERIFIED
- Initialized workspace at `C:\Users\Administrator\Downloads\first mod\VitalEX`, `VISION.md`, `read me/`, Pure Java Core (`5/5` JUnit tests), and Fabric 1.21.1 server (`Done (1.641s)!`).