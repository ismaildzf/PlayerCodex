# VitalEX — Project Map & Files

## Module Layout
- `core-src/main/java/com/veno/vitalex/core/` — Pure Java RPG math, models, perks, JSON codec, and title resolver (zero Minecraft imports).
  - `math/VanillaXpMath.java` & `math/XpCurveMath.java` — Exact Vanilla XP point <-> (level, progress) math and exponential level cost curve.
  - `model/` — `AttributeOperationType`, `AttributeBinding`, `StatMilestone`, `StatDefinition`, `StatDefinitionCodec`, `PlayerVitalData`.
  - `perk/VitalPerkCalculator.java` — Pure Java math for secondary hooks and Milestone Perks (`10 / 20 / 30`).
  - `title/DynamicTitleResolver.java` — Automatic build title resolver (`novice`, `vanguard`, `brawler`, `swiftblade`, `arcanist`, `fortunate`, `wanderer`).
- `core-tests/` — Standalone JUnit 5 test suite (`7/7` tests passing).
- `common-src/main/java/com/veno/vitalex/` — Shared Minecraft 1.21.1 Mojang-mapped server/common implementation (zero client imports).
  - `VitalEXConstants.java`, `config/VitalConfig.java` (`config/vitalex.json`).
  - `data/StatRegistry.java`, `data/StatDataLoader.java`.
  - `xp/VanillaXpLedger.java`, `engine/DeterministicAttributeEngine.java`.
  - `persistence/PlayerVitalDataCodec.java`, `platform/VitalPlatformServices.java`.
  - `network/VitalNetworkPayloads.java` — 4 C2S + 3 S2C strongly-typed `CustomPacketPayload` records.
  - `item/TomeOfRenewalItem.java` — Full stat respec item (`vitalex:tome_of_renewal`).
  - `server/VitalTransactionService.java`, `server/VitalGameplayHooks.java`, `server/VitalCommands.java`.
  - `mixin/` — `LivingEntityVitalMixin`, `AnvilMenuVitalMixin`, `ItemStackVitalMixin`.
- `client-src-1.21.1/java/com/veno/vitalex/client/` — Strictly isolated client layer (`splitEnvironmentSourceSets`).
  - `VitalEXClientInit.java`, `state/ClientVitalCache.java`.
  - `mixin/AbstractContainerScreenAccessor.java` (`vitalex.client.mixins.json`).
  - `gui/VanillaGuiRenderer.java` — Authentic Minecraft `#C6C6C6` container panel, sunken wells, PlayerEX-style top tabs, genuine `widget/button` sprites, vanilla green XP bar, custom `16x16` HUD pixel-art icons, and datapack-driven inline stat descriptions.
  - `gui/VitalCodexScreen.java` — Authentic `296x212` Vanilla/PlayerEX RPG Attributes screen with Book & Inventory top tabs, 3D player box, dedicated Level-Up icon button, inline stat descriptions with live `[+]`/`[-]` previews, milestone footer strip, and `E` key close.
  - `gui/InventoryCrestWidget.java` — PlayerEX-style top tab pair on Survival Inventory (`leftPos` Recipe-Book safe) and left-edge tab on Creative Inventory.
- `client-src-1.20.1/java/com/veno/vitalex/client/` — Full MC 1.20.1 Vanilla/PlayerEX Inventory UI parity layer (`VanillaGuiRenderer`, `VitalClientServices`, `ClientVitalCache` with bundled multiplayer stat fallback, `VitalCodexScreen`, `InventoryCrestWidget` using `getGuiLeft()/getGuiTop()`).
- `common-resources/` & `common-resources-1.20.1/` — Shared assets, `icon.png`, `vitalex_stats/*.json`, and version-specific recipe paths (`recipe/` on 1.21.1 vs `recipes/` on 1.20.1).
- `fabric-1.21.1/` — Fabric 1.21.1 Reference Target (`VitalEXFabric.java`, `VitalEXFabricClient.java`, `FabricStatReloadListener.java`).
- `neoforge-1.21.1/` — NeoForge 1.21.1 Port (`VitalEXNeoForge.java`, `VitalEXNeoForgeEvents.java`, `VitalEXNeoForgeClient.java`, `VitalEXNeoForgeClientPayloads.java`).
- `forge-1.20.1/` — Forge 1.20.1 Port (`VitalEXForge.java`, `PlayerVitalCapability.java`, `ForgeVitalPackets.java`, `ForgeVitalClient.java`, `ForgeVitalClientHandlers.java`).