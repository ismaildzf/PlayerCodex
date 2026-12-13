# PlayerCodex

**Vanilla-authentic RPG player stats, exact-point Vanilla XP leveling, and milestone perks for Fabric 1.21.1, NeoForge 1.21.1, and Forge 1.20.1.** *(Fabric requires Fabric API; NeoForge and Forge require zero external dependencies.)*

> **Public Beta Notice:** `1.0.0-beta.1` is feature-complete and tested across singleplayer and dedicated servers. Please share any feedback before the `1.0.0` stable release.

![PlayerCodex RPG Attributes screen showing five core stats, dynamic title, XP progress bar, and upgrade buttons](assets/01-hero.png)

Vanilla Minecraft gives you no permanent character growth beyond armor and tools. **PlayerCodex** adds a clean, PlayerEX-inspired RPG progression system accessed directly from a Book tab on your Inventory screen—spending exact Vanilla XP points while leaving plenty of XP for enchanting and anvil repairs, with zero HUD clutter and full server configurability.

## What it adds

- **Grow your character permanently** across 5 balanced stats (Constitution, Strength, Dexterity, Intelligence, Luck) with subtle, Vanilla-faithful scaling.
- **Unlock Milestone Perks at levels 10, 20, and 30**—from extra well-fed regen and fall mitigation to exact Anvil XP refunds and tool durability preservation.
- **Respec freely without losing your RPG level** using free Refund Points earned every 10 levels or the craftable **Tome of Renewal**.

## Gallery

![Vanilla Minecraft Inventory screen with the integrated PlayerCodex Book tab on the top bar](assets/02-inventory-book-tab.png)

*Seamless Book tab fused onto the Vanilla Inventory header—no floating HUD clutter.*

![Hovering the upgrade button inside PlayerCodex to preview the next stat bonus and milestone progress inline](assets/03-inline-stat-preview.png)

*Direct inline stat readouts with live `+` and `-` previews and a built-in milestone footer.*

![In-game survival HUD displaying bonus health hearts gained from investing in Constitution](assets/04-constitution-extra-hearts.png)

*Permanent stat upgrades reflect cleanly on your native Vanilla HUD without extra overlays.*

![Crafting Table showing the Tome of Renewal recipe and item tooltip for resetting allocated stat points](assets/05-tome-of-renewal-recipe.png)

*Craft the Tome of Renewal to refund all allocated stat points whenever you want to try a new build.*

## Features

| Feature | Why it matters |
|---|---|
| Integrated Book Tab UI | Opens straight from your Inventory with native `#C6C6C6` Minecraft chrome, custom `16x16` HUD icons, and live `+`/`-` previews. |
| Exact-Point XP Curve | Prevents low-level XP exploits while staying fair for enchanting tables and anvils. |
| 5 Stats + 15 Milestone Perks | Meaningful specialization (tank, melee, agile archer, arcane utility, lucky explorer) without breaking Vanilla balance. |
| Exact Anvil XP Refund | Intelligence milestones refund 10% / 18% / 25% of the actual XP points spent at an Anvil. |
| Dynamic Character Titles | Your character title adapts automatically to your dominant stat build. |
| Datapack & Config Driven | Customize XP curves and mechanic toggles in `config/playercodex.json` and stat bindings via `data/playercodex/playercodex_stats/*.json`. |
| Bilingual Support | Ships with complete English (`en_us`) and Arabic (`ar_sa`) localization. |

## Installation

1. Install **Fabric** (`1.21.1`), **NeoForge** (`1.21.1`), or **Forge** (`1.20.1`).
2. Drop the matching `playercodex-*-1.0.0-beta.1+*.jar` into your `mods/` folder.
3. **Fabric only:** install **Fabric API** (required). NeoForge and Forge need no dependencies.
4. Launch once to generate `config/playercodex.json`, edit if desired, and restart.
5. **Multiplayer:** install the same jar on both the server and all clients.

**Client or server?** Required on **both client and server**.

## Compatibility

| Minecraft | Loader | Channel | Required Dependencies |
|---|---|---|---|
| `1.21.1` | Fabric (`0.16+`) | Beta (`1.0.0-beta.1`) | Fabric API |
| `1.21.1` | NeoForge (`21.1+`) | Beta (`1.0.0-beta.1`) | None |
| `1.20.1` | Forge (`47.4+`) | Beta (`1.0.0-beta.1`) | None |

Optional cross-mod Intelligence bindings activate automatically when **Iron's Spellbooks** or **Spell Power** are installed.

## FAQ

**Does it work on a server with vanilla clients?**
No. Both server and clients must install PlayerCodex for the synced network payloads and Book-tab UI.

**Will removing PlayerCodex corrupt my world?**
No. It adds no custom blocks or worldgen; only the Tome of Renewal item and player stat data are removed cleanly.

**Can I customize XP costs or disable specific perks on my server?**
Yes. Edit `config/playercodex.json` (`progression`, `gameplay`, `effects`, `clientUi`) and restart the server.

**Can I include PlayerCodex in my modpack?**
Yes—free to include in CurseForge or Modrinth modpacks with credit and a link to this page. Do not rehost the jar.

## Credits & License

- Author & Code: **V_eno**
- License: **MIT** ([LICENSE](https://github.com/ismaildzf/PlayerCodex/blob/main/LICENSE))
- Source Code: [GitHub](https://github.com/ismaildzf/PlayerCodex)
- Bug Reports & Suggestions: [GitHub Issues](https://github.com/ismaildzf/PlayerCodex/issues)

---

## النسخة العربية (ملخص سريع)

يضيف **PlayerCodex** نظام إحصائيات RPG متناسق مع أسلوب ماينكرافت الأصلي عبر تبويب **كتاب** مدمج في قائمة الحقيبة، مع 5 خصائص (البنية، القوة، البراعة، الفطنة، الحظ)، ومعالم مزايا عند المستويات `10 / 20 / 30`، وكتاب **مخطوطة التطهير (`Tome of Renewal`)** لإعادة توزيع النقاط، وملف إعدادات منظم `config/playercodex.json` لأصحاب السيرفرات.

- **التثبيت:** ضع ملف `.jar` المطابق لنسختك داخل مجلد `mods/` (نسخة `Fabric 1.21.1` تتطلب `Fabric API`؛ بينما `NeoForge 1.21.1` و`Forge 1.20.1` لا تتطلبان أي مكتبات إضافية). المود مطلوب على **السيرفر والعميل معاً**.
