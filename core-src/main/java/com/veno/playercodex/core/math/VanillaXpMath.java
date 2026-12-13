package com.veno.playercodex.core.math;

/**
 * Exact Vanilla Minecraft XP point <-> (level, progress) conversion.
 * Uses pure integer arithmetic with strict upper-bound guards to prevent overflow,
 * precision drift, low-level XP deduction exploits, and client/server XP bar desync.
 */
public final class VanillaXpMath {
    /**
     * Safe level cap where both xpNeededForNextLevel (32-bit int) and totalXpForLevel (64-bit long)
     * remain strictly below overflow limits.
     */
    public static final int MAX_SAFE_LEVEL = 200_000_000;
    private static final long MAX_SAFE_TOTAL_XP = totalXpForLevelUnchecked(MAX_SAFE_LEVEL);

    private VanillaXpMath() {}

    public static int xpNeededForNextLevel(int level) {
        if (level < 0) {
            return 7;
        }
        int safe = Math.min(level, MAX_SAFE_LEVEL);
        if (safe >= 30) {
            return 112 + (safe - 30) * 9;
        }
        if (safe >= 15) {
            return 37 + (safe - 15) * 5;
        }
        return 7 + safe * 2;
    }

    public static long totalXpForLevel(int level) {
        if (level <= 0) {
            return 0L;
        }
        return totalXpForLevelUnchecked(Math.min(level, MAX_SAFE_LEVEL));
    }

    private static long totalXpForLevelUnchecked(int level) {
        long l = level;
        if (level <= 16) {
            return l * l + 6L * l;
        }
        if (level <= 31) {
            // l * (5l - 81) is always even for all integers l
            return (5L * l * l - 81L * l + 720L) / 2L;
        }
        // l * (9l - 325) is always even for all integers l
        return (9L * l * l - 325L * l + 4440L) / 2L;
    }

    public static long totalXpPoints(int level, float progress) {
        int safeLevel = Math.max(0, Math.min(level, MAX_SAFE_LEVEL));
        float clampedProgress = Float.isFinite(progress) ? Math.max(0.0f, Math.min(1.0f, progress)) : 0.0f;
        long base = totalXpForLevel(safeLevel);
        int barCapacity = xpNeededForNextLevel(safeLevel);
        long partial = Math.round(clampedProgress * (double) barCapacity);
        if (partial >= barCapacity) {
            partial = barCapacity - 1L;
        }
        return Math.max(0L, base + partial);
    }

    /**
     * Computes exact XP points deducted by Minecraft's Anvil (player.giveExperienceLevels(-levelsSpent))
     * given the player's post-deduction level and bar progress.
     */
    public static long xpSpentForAnvilLevels(int levelAfter, float progressAfter, int levelsSpent) {
        if (levelsSpent <= 0) {
            return 0L;
        }
        int safeAfter = Math.max(0, Math.min(levelAfter, MAX_SAFE_LEVEL));
        int safeSpent = Math.min(levelsSpent, MAX_SAFE_LEVEL - safeAfter);
        if (safeSpent <= 0) {
            return 0L;
        }
        long before = totalXpPoints(safeAfter + safeSpent, progressAfter);
        long after = totalXpPoints(safeAfter, progressAfter);
        return Math.max(0L, before - after);
    }

    public static LevelState fromTotalXpPoints(long totalPoints) {
        long remaining = Math.max(0L, Math.min(totalPoints, MAX_SAFE_TOTAL_XP));
        int level;

        // Fast jump via quadratic inverse, then exact integer step adjustment
        if (remaining >= 1395L) {
            double approx = (162.5d + Math.sqrt(162.5d * 162.5d - 18.0d * (2220.0d - (double) remaining))) / 9.0d;
            level = Math.max(31, Math.min(MAX_SAFE_LEVEL, (int) Math.floor(approx) - 1));
        } else if (remaining >= 352L) {
            double approx = (40.5d + Math.sqrt(40.5d * 40.5d - 10.0d * (360.0d - (double) remaining))) / 5.0d;
            level = Math.max(16, (int) Math.floor(approx) - 1);
        } else {
            double approx = (-6.0d + Math.sqrt(36.0d + 4.0d * (double) remaining)) / 2.0d;
            level = Math.max(0, (int) Math.floor(approx) - 1);
        }

        while (level > 0 && totalXpForLevel(level) > remaining) {
            level--;
        }
        while (level < MAX_SAFE_LEVEL && totalXpForLevel(level + 1) <= remaining) {
            level++;
        }

        long xpIntoLevel = remaining - totalXpForLevel(level);
        int cap = xpNeededForNextLevel(level);
        float progress = cap > 0 ? Math.min(0.999999f, (float) xpIntoLevel / (float) cap) : 0.0f;
        int clampedTotalInt = remaining > Integer.MAX_VALUE ? Integer.MAX_VALUE : (int) remaining;
        return new LevelState(level, progress, clampedTotalInt);
    }

    public record LevelState(int level, float progress, int totalExperienceInt) {}
}
