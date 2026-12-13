# VISION.md — PlayerCodex (PlayerEX-Inspired RPG Stats Mod)

## Core Goal
بناء مود RPG لتطوير إحصائيات اللاعب (مستلهم من PlayerEX) بزيادات طفيفة متوازنة وتكلفة Vanilla XP تتصاعد أُسّياً حتى تصبح المستويات العليا شبه مستحيلة، مع واجهة Codex جمالية وبنية خالية من القلتشات.

## Constraints
- المسار: `C:\Users\Administrator\Downloads\first mod\PlayerCodex` | المعرّف: `playercodex` | المرجع الأول: Fabric 1.21.1 (JDK 21).
- صفر مكتبات طرف ثالث ثقيلة وقت التشغيل (Zero heavy runtime dependencies).
- بنية Multi-Loader مفصولة (`core-src` + `common-src` + `client-src-1.21.1` + `fabric-1.21.1` / `neoforge-1.21.1` / `forge-1.20.1`).
- دعم كامل للغتين `en_us.json` و`ar_sa.json` منذ اليوم الأول مع عزل صارم للعميل (`splitEnvironmentSourceSets`).

## Non-Negotiables
- التطوير بالـ Vanilla XP عبر خصم نقاط XP حقيقية (`VanillaXpLedger`) لا مستويات خام لمنع ثغرة المستويات المنخفضة والـ Desync.
- محرك `DeterministicAttributeEngine` بمعرّفات ثابتة ومسح/إعادة تطبيق حتمية عند Join/Respawn/EndPortal/Reload (صفر تراكم أو ضياع قلوب).
- زيادات طفيفة بدون سرعة تعدين (`block_break_speed` محذوفة) + 100% Data-Driven JSON مع `optional: true` لتوافق المودات.
- السيرفر هو السلطة الوحيدة (Atomic Transactions + 4-tick Anti-DoubleClick) مع صفر كيانات سيرفر مؤقتة للتأثيرات.

## Conscious Trade-offs
- الاعتماد على Vanilla XP بدل شريط RPG منفصل للبساطة والألفة، مع منحنى أُسّي حاد (`90 * 1.145^L + 35 * L`) لكبح استغلال المزارع.
- منح ميزة جانبية خفيفة (Milestone Perk) عند 10/20/30 نقطة لتعويض بطء نمو الأرقام دون التسبب بـ Power Creep.