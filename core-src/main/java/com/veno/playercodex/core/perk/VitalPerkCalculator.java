package com.veno.playercodex.core.perk;

/**
 * Pure Java math for PlayerCodex secondary stat hooks and Milestone Perks (tiers 10 / 20 / 30).
 * Keeps combat, fall mitigation, regeneration, anvil insight, and durability preservation
 * deterministic and unit-testable across all loaders and Minecraft versions.
 */
public final class VitalPerkCalculator {
    public static final float BASE_CRIT_DAMAGE_MULTIPLIER = 1.25f;
    public static final float BASE_RPG_CRIT_CHANCE = 0.05f;
    public static final float MAX_LUCK_CRIT_BONUS = 0.25f;
    public static final float MAX_TOTAL_RPG_CRIT_CHANCE = 0.30f;

    private VitalPerkCalculator() {}

    public static int tierForLevel(int statLevel) {
        if (statLevel >= 30) {
            return 3;
        }
        if (statLevel >= 20) {
            return 2;
        }
        if (statLevel >= 10) {
            return 1;
        }
        return 0;
    }

    // --- Constitution: Deep Breath (natural regeneration boost when well-fed) ---
    public static float deepBreathHealAmount(int constitutionLevel) {
        return switch (tierForLevel(constitutionLevel)) {
            case 1 -> 0.35f;
            case 2 -> 0.65f;
            case 3 -> 1.00f;
            default -> 0.0f;
        };
    }

    // --- Strength: Crit Damage + Heavy Blow (bonus knockback impulse on RPG crit) ---
    public static float critDamageMultiplier(int strengthLevel) {
        int clamped = Math.max(0, Math.min(strengthLevel, 50));
        return BASE_CRIT_DAMAGE_MULTIPLIER + (clamped * 0.005f);
    }

    /**
     * Pure Strength bonus percentage added on top of BASE_CRIT_DAMAGE_MULTIPLIER (+0.5% per point, up to +25%).
     */
    public static float critDamageBonusPercent(int strengthLevel) {
        int clamped = Math.max(0, Math.min(strengthLevel, 50));
        return clamped * 0.5f;
    }

    public static double heavyBlowKnockbackImpulse(int strengthLevel) {
        return switch (tierForLevel(strengthLevel)) {
            case 1 -> 0.18d;
            case 2 -> 0.30d;
            case 3 -> 0.42d;
            default -> 0.0d;
        };
    }

    // --- Dexterity: Projectile Damage + Cat Step (fall damage reduction) ---
    public static float projectileDamageMultiplier(int dexterityLevel) {
        int clamped = Math.max(0, Math.min(dexterityLevel, 50));
        return 1.0f + (clamped * 0.015f);
    }

    public static float fallDamageMultiplier(int dexterityLevel) {
        return switch (tierForLevel(dexterityLevel)) {
            case 1 -> 0.88f; // -12%
            case 2 -> 0.78f; // -22%
            case 3 -> 0.70f; // -30%
            default -> 1.0f;
        };
    }

    // --- Intelligence: Harmful Effect Duration Reduction + World Insight (Anvil XP refund) ---
    public static float harmfulEffectDurationMultiplier(int intelligenceLevel) {
        int clamped = Math.max(0, Math.min(intelligenceLevel, 50));
        return Math.max(0.55f, 1.0f - (clamped * 0.015f));
    }

    public static int anvilXpRefundPercent(int intelligenceLevel) {
        return switch (tierForLevel(intelligenceLevel)) {
            case 1 -> 10;
            case 2 -> 18;
            case 3 -> 25;
            default -> 0;
        };
    }

    public static long anvilXpRefundPoints(long spentXpPoints, int intelligenceLevel) {
        if (spentXpPoints <= 0L) {
            return 0L;
        }
        int pct = anvilXpRefundPercent(intelligenceLevel);
        if (pct <= 0) {
            return 0L;
        }
        return Math.max(0L, (long) Math.floor(spentXpPoints * (pct / 100.0d)));
    }

    // --- Luck: RPG Crit Chance + Traveler's Star (durability save chance) ---
    /**
     * Pure Luck crit chance bonus (+0.5% per point, capped at +25% at Lv.50).
     */
    public static float rpgCritChance(int luckLevel) {
        int clamped = Math.max(0, Math.min(luckLevel, 50));
        return Math.min(MAX_LUCK_CRIT_BONUS, clamped * 0.005f);
    }

    /**
     * Effective melee RPG crit chance in combat.
     * Novices (0 Strength & 0 Luck) have 0%; investing in either Strength or Luck unlocks
     * the 5% base RPG crit chance so pure Strength builds can trigger crit bonuses & Heavy Blow.
     */
    public static float effectiveRpgCritChance(int luckLevel, int strengthLevel) {
        if (luckLevel <= 0 && strengthLevel <= 0) {
            return 0.0f;
        }
        return Math.min(MAX_TOTAL_RPG_CRIT_CHANCE, BASE_RPG_CRIT_CHANCE + rpgCritChance(luckLevel));
    }

    public static float durabilitySaveChance(int luckLevel) {
        return switch (tierForLevel(luckLevel)) {
            case 1 -> 0.04f;
            case 2 -> 0.08f;
            case 3 -> 0.12f;
            default -> 0.0f;
        };
    }
}
