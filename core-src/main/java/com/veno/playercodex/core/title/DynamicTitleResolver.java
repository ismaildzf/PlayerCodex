package com.veno.playercodex.core.title;

import com.veno.playercodex.core.model.PlayerVitalData;

import java.util.Map;

/**
 * Resolves a localized RPG title key dynamically from a player's dominant stat build.
 */
public final class DynamicTitleResolver {
    private DynamicTitleResolver() {}

    public static String resolveTitleKey(PlayerVitalData data) {
        if (data == null || data.totalSpentPoints() < 3) {
            return "title.playercodex.novice";
        }

        String bestStat = null;
        int bestValue = 0;
        boolean tied = false;

        for (Map.Entry<String, Integer> entry : data.statLevels().entrySet()) {
            int val = entry.getValue();
            if (val > bestValue) {
                bestValue = val;
                bestStat = entry.getKey();
                tied = false;
            } else if (val == bestValue && val > 0) {
                tied = true;
            }
        }

        if (tied || bestStat == null) {
            return "title.playercodex.wanderer";
        }

        return switch (bestStat) {
            case "constitution" -> "title.playercodex.vanguard";
            case "strength" -> "title.playercodex.brawler";
            case "dexterity" -> "title.playercodex.swiftblade";
            case "intelligence" -> "title.playercodex.arcanist";
            case "luck" -> "title.playercodex.fortunate";
            default -> "title.playercodex.wanderer";
        };
    }
}