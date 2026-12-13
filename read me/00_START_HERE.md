# VitalEX (`vitalex`) — Master Developer & AI Documentation Hub

> **READ THIS FOLDER BEFORE MAKING ANY CHANGE.**

## Mod Identity
| Field | Value |
| :--- | :--- |
| Mod ID | `vitalex` |
| Display Name | `VitalEX` |
| Author | `V_eno` |
| License | `MIT` |
| Current Version | `0.4.0` |
| Last Updated | `2026-12-09` |
| Repository Root | `C:\Users\Administrator\Downloads\first mod\VitalEX` |
| Reference & Port Targets | `Fabric 1.21.1` (JDK 25 Gradle -> Java 21), `NeoForge 1.21.1` (JDK 21), `Forge 1.20.1` (JDK 17 + `reobfJar`) |
| Release Folder | `C:\Users\Administrator\Downloads\first mod\VitalEX\release\0.4.0\` |
| Languages | `en_us.json`, `ar_sa.json` |

## Documentation Index
1. `01_PROJECT_MAP_AND_FILES.md` — Exact paths & purpose of every module, Java class, Mixin, JSON stat, and test.
2. `02_SYSTEMS_AND_ARCHITECTURE.md` — Mathematical formulas, VanillaXpLedger, DeterministicAttributeEngine, Networking, Perks, Codex UI, and Hard Invariants.
3. `03_VERSION_MATRIX_AND_PORTING_GUIDE.md` — Loader/version matrix, Gradle/JDK build commands, and API drift guard.
4. `04_CHANGELOG_AND_FIXES_LOG.md` — Full milestone log, live test matrix, and verification receipts.

## Golden Rules
- Never mutate `AttributeInstance.baseValue`; always use `DeterministicAttributeEngine` with deterministic IDs (`vitalex:stat_<id>_<index>`).
- Never deduct raw Vanilla XP levels; always deduct exact XP points via `VanillaXpLedger` and sync `ClientboundSetExperiencePacket`.
- Keep strict Client/Server separation (`splitEnvironmentSourceSets` on Fabric; `FMLEnvironment.dist.isClient()` + isolated client payload handlers on NeoForge; `DistExecutor` on Forge 1.20.1).
- Never add `block_break_speed` (mining speed) to stats.
- Keep `en_us.json` and `ar_sa.json` 100% synchronized.