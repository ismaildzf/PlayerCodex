package com.veno.playercodex.core.math;

/**
 * PlayerEX-inspired exponential Vanilla XP cost curve.
 * Early levels are accessible, while high levels form a steep anti-farm wall.
 */
public final class XpCurveMath {
    public static final int DEFAULT_MAX_RPG_LEVEL = 80;
    public static final double DEFAULT_BASE_COST = 75.0d;
    public static final double DEFAULT_GROWTH_FACTOR = 1.13d;
    public static final double DEFAULT_LINEAR_SLOPE = 28.0d;
    public static final int REFUND_INTERVAL_LEVELS = 10;

    private XpCurveMath() {}

    public static long xpCostForNextLevel(int currentRpgLevel) {
        return xpCostForNextLevel(currentRpgLevel, DEFAULT_BASE_COST, DEFAULT_GROWTH_FACTOR, DEFAULT_LINEAR_SLOPE);
    }

    public static long xpCostForNextLevel(int currentRpgLevel, double baseCost, double growthFactor, double linearSlope) {
        int safeLevel = Math.max(0, currentRpgLevel);
        double raw = baseCost * Math.pow(growthFactor, safeLevel) + linearSlope * safeLevel;
        if (!Double.isFinite(raw) || raw >= (double) Long.MAX_VALUE) {
            return Long.MAX_VALUE;
        }
        return Math.max(1L, (long) Math.floor(raw));
    }

    public static boolean grantsRefundPointOnLevel(int newRpgLevel) {
        return newRpgLevel > 0 && (newRpgLevel % REFUND_INTERVAL_LEVELS == 0);
    }
}