package com.veno.playercodex.core;

import com.veno.playercodex.core.math.VanillaXpMath;
import com.veno.playercodex.core.math.XpCurveMath;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.model.StatDefinitionCodec;
import com.veno.playercodex.core.perk.VitalPerkCalculator;
import com.veno.playercodex.core.title.DynamicTitleResolver;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class VitalCoreTests {

    @Test
    void vanillaXpRoundTripExactAcrossAllBrackets() {
        int[] testLevels = {0, 1, 5, 15, 16, 17, 29, 30, 31, 32, 50, 100, 250};
        for (int lvl : testLevels) {
            long exact = VanillaXpMath.totalXpForLevel(lvl);
            VanillaXpMath.LevelState state = VanillaXpMath.fromTotalXpPoints(exact);
            assertEquals(lvl, state.level(), "Exact level mismatch for level " + lvl);
            assertEquals(0.0f, state.progress(), 1e-5f, "Progress should be 0 on exact boundary " + lvl);

            int cap = VanillaXpMath.xpNeededForNextLevel(lvl);
            long mid = exact + (cap / 2);
            VanillaXpMath.LevelState midState = VanillaXpMath.fromTotalXpPoints(mid);
            assertEquals(lvl, midState.level(), "Mid-bar level mismatch for level " + lvl);
            long reconstructed = VanillaXpMath.totalXpPoints(midState.level(), midState.progress());
            assertTrue(Math.abs(mid - reconstructed) <= 1, "Round-trip drift > 1 XP at level " + lvl);
        }
    }

    @Test
    void vanillaXpDeductionNeverUnderflowsAndMatchesExactPoints() {
        long start = VanillaXpMath.totalXpForLevel(30); // 1395 points
        assertEquals(1395L, start);
        long cost = XpCurveMath.xpCostForNextLevel(0); // 75 points
        assertEquals(75L, cost);

        VanillaXpMath.LevelState after = VanillaXpMath.fromTotalXpPoints(start - cost);
        assertEquals(1320, after.totalExperienceInt());
        assertEquals(29, after.level());

        VanillaXpMath.LevelState zero = VanillaXpMath.fromTotalXpPoints(-500L);
        assertEquals(0, zero.level());
        assertEquals(0.0f, zero.progress(), 1e-6f);
    }

    @Test
    void xpCurveStartsAccessibleAndBecomesNearImpossibleLateGame() {
        long l0 = XpCurveMath.xpCostForNextLevel(0);
        long l10 = XpCurveMath.xpCostForNextLevel(10);
        long l30 = XpCurveMath.xpCostForNextLevel(30);
        long l50 = XpCurveMath.xpCostForNextLevel(50);
        long l65 = XpCurveMath.xpCostForNextLevel(65);

        assertEquals(75L, l0);
        assertTrue(l10 > l0 * 5, "Level 10 should scale meaningfully");
        assertTrue(l30 > 3_500L, "Level 30 should be hard");
        assertTrue(l50 > 30_000L, "Level 50 should be very hard");
        assertTrue(l65 > 200_000L, "Level 65+ should be near-impossible anti-farm wall");
        assertTrue(XpCurveMath.grantsRefundPointOnLevel(10));
        assertFalse(XpCurveMath.grantsRefundPointOnLevel(11));
    }

    @Test
    void dynamicTitleResolverReflectsDominantStat() {
        assertEquals("title.playercodex.novice", DynamicTitleResolver.resolveTitleKey(PlayerVitalData.empty()));
        PlayerVitalData tank = new PlayerVitalData(1, 5, 0, 0, Map.of("constitution", 4, "strength", 1));
        assertEquals("title.playercodex.vanguard", DynamicTitleResolver.resolveTitleKey(tank));
        PlayerVitalData balanced = new PlayerVitalData(1, 6, 0, 0, Map.of("constitution", 3, "strength", 3));
        assertEquals("title.playercodex.wanderer", DynamicTitleResolver.resolveTitleKey(balanced));
    }

    @Test
    void fullStatsResetReturnsAllSpentPointsWithoutLosingLevel() {
        PlayerVitalData built = new PlayerVitalData(1, 12, 2, 1, Map.of("constitution", 6, "strength", 4));
        assertEquals(10, built.totalSpentPoints());
        PlayerVitalData reset = built.withAllStatsReset();
        assertEquals(12, reset.rpgLevel());
        assertEquals(12, reset.unspentPoints());
        assertEquals(1, reset.refundPoints());
        assertEquals(0, reset.totalSpentPoints());
        assertTrue(reset.statLevels().isEmpty());
    }

    @Test
    void perkCalculatorTiersAndCapsBehaveSafely() {
        assertEquals(0.0f, VitalPerkCalculator.deepBreathHealAmount(9), 1e-6f);
        assertEquals(0.35f, VitalPerkCalculator.deepBreathHealAmount(10), 1e-6f);
        assertEquals(0.65f, VitalPerkCalculator.deepBreathHealAmount(20), 1e-6f);
        assertEquals(1.00f, VitalPerkCalculator.deepBreathHealAmount(30), 1e-6f);

        assertEquals(1.0f, VitalPerkCalculator.fallDamageMultiplier(9), 1e-6f);
        assertEquals(0.88f, VitalPerkCalculator.fallDamageMultiplier(10), 1e-6f);
        assertEquals(0.78f, VitalPerkCalculator.fallDamageMultiplier(20), 1e-6f);
        assertEquals(0.70f, VitalPerkCalculator.fallDamageMultiplier(35), 1e-6f);

        assertEquals(0.25f, VitalPerkCalculator.rpgCritChance(50), 1e-6f);
        assertEquals(0.25f, VitalPerkCalculator.rpgCritChance(999), 1e-6f);
        assertEquals(0.0f, VitalPerkCalculator.effectiveRpgCritChance(0, 0), 1e-6f);
        assertEquals(0.05f, VitalPerkCalculator.effectiveRpgCritChance(0, 10), 1e-6f);
        assertEquals(0.30f, VitalPerkCalculator.effectiveRpgCritChance(50, 0), 1e-6f);
        assertEquals(0.30f, VitalPerkCalculator.effectiveRpgCritChance(50, 50), 1e-6f);
        assertEquals(1.25f, VitalPerkCalculator.critDamageMultiplier(0), 1e-6f);
        assertEquals(1.50f, VitalPerkCalculator.critDamageMultiplier(50), 1e-6f);
        assertEquals(0.0f, VitalPerkCalculator.critDamageBonusPercent(0), 1e-6f);
        assertEquals(0.5f, VitalPerkCalculator.critDamageBonusPercent(1), 1e-6f);
        assertEquals(25.0f, VitalPerkCalculator.critDamageBonusPercent(50), 1e-6f);
        assertEquals(0.12f, VitalPerkCalculator.durabilitySaveChance(30), 1e-6f);
        assertEquals(180L, VitalPerkCalculator.anvilXpRefundPoints(1000L, 20));
        assertEquals(0.55f, VitalPerkCalculator.harmfulEffectDurationMultiplier(999), 1e-6f);
    }

    @Test
    void anvilXpSpentAndOverflowGuardsAreExact() {
        // Player at Lv.30 pays 10 levels -> lands on Lv.20: 1395 - 550 = 845 exact XP points
        long expected30 = VanillaXpMath.totalXpForLevel(30) - VanillaXpMath.totalXpForLevel(20);
        assertEquals(845L, expected30);
        assertEquals(expected30, VanillaXpMath.xpSpentForAnvilLevels(20, 0.0f, 10));

        long expected50 = VanillaXpMath.totalXpForLevel(50) - VanillaXpMath.totalXpForLevel(40);
        assertEquals(expected50, VanillaXpMath.xpSpentForAnvilLevels(40, 0.0f, 10));
        assertTrue(expected50 > 2000L, "High-level anvil refund must reflect actual spent XP, not Lv.0..10");

        // Overflow safety on astronomical values (must return cleanly without hanging or negative values)
        VanillaXpMath.LevelState huge = VanillaXpMath.fromTotalXpPoints(Long.MAX_VALUE);
        assertEquals(VanillaXpMath.MAX_SAFE_LEVEL, huge.level());
        assertEquals(Integer.MAX_VALUE, huge.totalExperienceInt());
        assertTrue(VanillaXpMath.xpNeededForNextLevel(Integer.MAX_VALUE) > 0);
    }

    @Test
    void realStatJsonFilesParseCleanlyAndExcludeMiningSpeed() throws IOException {
        Path statsDir = Path.of("..", "common-resources", "data", "playercodex", "playercodex_stats");
        List<String> expected = List.of("constitution", "strength", "dexterity", "intelligence", "luck");

        for (String name : expected) {
            Path file = statsDir.resolve(name + ".json");
            assertTrue(Files.exists(file), "Missing stat JSON: " + file);
            String raw = Files.readString(file, StandardCharsets.UTF_8);
            StatDefinition def = StatDefinitionCodec.fromJsonString(raw);
            assertEquals(name, def.id());
            assertEquals(3, def.milestones().size(), "Expected 3 milestones for " + name);
            assertTrue(def.bindings().stream().noneMatch(b -> b.attributeId().contains("block_break_speed")),
                    "Mining speed must NOT be present in " + name);
        }

        StatDefinition con = StatDefinitionCodec.fromJsonString(
                Files.readString(statsDir.resolve("constitution.json"), StandardCharsets.UTF_8)
        );
        assertEquals(2, con.bindings().size());
        assertEquals(1.0d, con.bindings().get(0).perPoint(), 1e-9);
        assertEquals(0.01d, con.bindings().get(1).perPoint(), 1e-9);
        assertEquals(VitalPerkCalculator.deepBreathHealAmount(10), con.milestones().get(0).value(), 1e-6);
        assertEquals(VitalPerkCalculator.deepBreathHealAmount(20), con.milestones().get(1).value(), 1e-6);
        assertEquals(VitalPerkCalculator.deepBreathHealAmount(30), con.milestones().get(2).value(), 1e-6);

        StatDefinition str = StatDefinitionCodec.fromJsonString(
                Files.readString(statsDir.resolve("strength.json"), StandardCharsets.UTF_8)
        );
        assertEquals(VitalPerkCalculator.heavyBlowKnockbackImpulse(10), str.milestones().get(0).value(), 1e-6);
        assertEquals(VitalPerkCalculator.heavyBlowKnockbackImpulse(20), str.milestones().get(1).value(), 1e-6);
        assertEquals(VitalPerkCalculator.heavyBlowKnockbackImpulse(30), str.milestones().get(2).value(), 1e-6);
    }
}
