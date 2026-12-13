# VitalEX — Systems & Architecture

## 1. Exact-Point Vanilla XP Economy (`VanillaXpMath` + `VanillaXpLedger` + `XpCurveMath`)
- **Formula:** `cost(L) = floor(90 * 1.145^L + 35 * L)` (configurable via `config/vitalex.json`, default max RPG level: `80`).
- **Zero-Desync Deduction:** Computes exact points from `(experienceLevel, experienceProgress)`, subtracts `cost` atomically, converts back to `(newLevel, newProgress, totalExperience)`, and pushes `ClientboundSetExperiencePacket` immediately.
- **Anti-Double-Click:** `VitalTransactionService` enforces a `4-tick` cooldown per player on all upgrade/allocate/refund operations.

## 2. Deterministic Attribute Engine (`DeterministicAttributeEngine`)
- **Deterministic IDs:** Every binding uses `vitalex:stat_<stat_id>_<binding_index>`.
- **Zero-Stacking Invariant:** On `Join`, `AfterRespawn`, `DimensionChange`, `DatapackReload`, `Allocate`, `Refund`, or `Reset`, purges all `vitalex:stat_*` modifiers and reapplies exact active modifiers while preserving bonus HP safely.
- **Cross-Version & Cross-Mod Safety:** Skips missing `"optional": true` bindings silently and resolves `minecraft:<name>` <-> `minecraft:generic.<name>` across MC 1.20.1–26.3+.

## 3. Gameplay Hooks, Milestone Perks & Respec (`VitalGameplayHooks` + `VitalPerkCalculator`)
- **Constitution:** `+1.0 HP` (0.5 heart) + `+1%` knockback resistance per point; Milestone `10/20/30` **Deep Breath** heals `+0.35 / +0.65 / +1.0 HP` every 60 ticks when food >= 18.
- **Strength:** `+0.25` melee damage + `+0.5%` RPG crit damage per point; Milestone `10/20/30` **Heavy Blow** adds bonus knockback on RPG crits.
- **Dexterity:** `+1.2%` attack speed + `+0.5%` move speed + `+1.5%` projectile damage per point; Milestone `10/20/30` **Cat Step** reduces fall damage by `12% / 22% / 30%`.
- **Intelligence:** `-1.5%` harmful effect duration per point (capped at `-45%`) + silent optional bindings for `irons_spellbooks` and `spell_power`; Milestone `10/20/30` **World Insight** refunds `10% / 18% / 25%` of Anvil XP points spent.
- **Luck:** `+0.15` vanilla luck + `+0.5%` RPG crit chance (capped at `35%`, triggers client-only golden `ENCHANTED_HIT` spark packet); Milestone `10/20/30` **Traveler's Star** gives `4% / 8% / 12%` chance to prevent tool/weapon durability loss.
- **Respec:** +1 free refund point every 10 RPG levels + `vitalex:tome_of_renewal` item (full stat reset with configurable `respecCooldownSeconds`).

## 4. Networking & Codex UI (`VitalNetworkPayloads` + `VitalCodexScreen` + `InventoryCrestWidget`)
- **Payloads:** `c2s_level_up`, `c2s_allocate_stat`, `c2s_refund_stat`, `c2s_request_sync`, `s2c_sync_vital`, `s2c_level_up_toast`, `s2c_crit_spark`.
- **UI Architecture:** Obsidian & Tarnished Gold dual-panel `VitalCodexScreen` (`348x222`) with live 3D player paperdoll, scrollable stat cards supporting arbitrary datapack stats, 3-node milestone bars, Before -> After hover delta tooltips, unbound optional keybind (`key.vitalex.open_codex`), and `InventoryCrestWidget` tracking `leftPos` every frame so it never collides with the Recipe Book.
'@,file_path: