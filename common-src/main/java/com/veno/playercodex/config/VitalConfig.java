package com.veno.playercodex.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.math.XpCurveMath;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Clean, self-documenting, zero-dependency JSON configuration (config/playercodex.json).
 * Organized into logical sections for server owners, with automatic migration from flat legacy configs.
 */
public final class VitalConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();
    private static volatile Data current = new Data();

    private VitalConfig() {}

    public static final class Data {
        public String _readme = "PlayerCodex Configuration. Edit values and restart the server. Stat attributes & milestones can also be customized via datapack in data/playercodex/playercodex_stats/*.json.";
        public Progression progression = new Progression();
        public Gameplay gameplay = new Gameplay();
        public Effects effects = new Effects();
        public ClientUi clientUi = new ClientUi();

        public void sanitize() {
            if (_readme == null || _readme.isBlank()) {
                _readme = "PlayerCodex Configuration. Edit values and restart the server. Stat attributes & milestones can also be customized via datapack in data/playercodex/playercodex_stats/*.json.";
            }
            if (progression == null) progression = new Progression();
            if (gameplay == null) gameplay = new Gameplay();
            if (effects == null) effects = new Effects();
            if (clientUi == null) clientUi = new ClientUi();

            progression.sanitize();
            gameplay.sanitize();
            effects.sanitize();
            clientUi.sanitize();
        }
    }

    public static final class Progression {
        public String _info = "XP curve formula: floor(xpBaseCost * (xpGrowthFactor ^ level) + xpLinearSlope * level).";
        public int maxRpgLevel = XpCurveMath.DEFAULT_MAX_RPG_LEVEL;
        public int pointsPerLevel = 1;
        public int refundIntervalLevels = XpCurveMath.REFUND_INTERVAL_LEVELS;
        public double xpBaseCost = XpCurveMath.DEFAULT_BASE_COST;
        public double xpGrowthFactor = XpCurveMath.DEFAULT_GROWTH_FACTOR;
        public double xpLinearSlope = XpCurveMath.DEFAULT_LINEAR_SLOPE;

        public void sanitize() {
            if (_info == null || _info.isBlank()) {
                _info = "XP curve formula: floor(xpBaseCost * (xpGrowthFactor ^ level) + xpLinearSlope * level).";
            }
            maxRpgLevel = Math.max(1, Math.min(500, maxRpgLevel));
            pointsPerLevel = Math.max(1, Math.min(10, pointsPerLevel));
            refundIntervalLevels = Math.max(1, Math.min(100, refundIntervalLevels));
            if (!Double.isFinite(xpBaseCost) || xpBaseCost < 1.0d) xpBaseCost = XpCurveMath.DEFAULT_BASE_COST;
            if (!Double.isFinite(xpGrowthFactor) || xpGrowthFactor < 1.01d) xpGrowthFactor = XpCurveMath.DEFAULT_GROWTH_FACTOR;
            if (!Double.isFinite(xpLinearSlope) || xpLinearSlope < 0.0d) xpLinearSlope = XpCurveMath.DEFAULT_LINEAR_SLOPE;
        }
    }

    public static final class Gameplay {
        public String _info = "Server-side toggles for perks, combat hooks, anvil refund, durability save, and Tome of Renewal cooldown.";
        public boolean enableMilestonePerks = true;
        public boolean enableCritSystem = true;
        public boolean enableProjectileBonus = true;
        public boolean enableHarmfulEffectReduction = true;
        public boolean enableAnvilXpRefund = true;
        public boolean enableDurabilitySave = true;
        public int respecCooldownSeconds = 30;

        public void sanitize() {
            if (_info == null || _info.isBlank()) {
                _info = "Server-side toggles for perks, combat hooks, anvil refund, durability save, and Tome of Renewal cooldown.";
            }
            respecCooldownSeconds = Math.max(0, Math.min(3600, respecCooldownSeconds));
        }
    }

    public static final class Effects {
        public String _info = "Audio and particle feedback toggles (lightweight Vanilla sounds & particles).";
        public boolean enableLevelUpSound = true;
        public boolean enableLevelUpParticles = true;
        public boolean enableStatAllocateSound = true;
        public boolean enableMilestoneUnlockEffects = true;
        public boolean enableCritSparks = true;

        public void sanitize() {
            if (_info == null || _info.isBlank()) {
                _info = "Audio and particle feedback toggles (lightweight Vanilla sounds & particles).";
            }
        }
    }

    public static final class ClientUi {
        public String _info = "Client-only Inventory tab toggle and pixel offset adjustments (useful if another mod uses the top tab bar).";
        public boolean showInventoryButton = true;
        public int inventoryButtonOffsetX = 0;
        public int inventoryButtonOffsetY = 0;

        public void sanitize() {
            if (_info == null || _info.isBlank()) {
                _info = "Client-only Inventory tab toggle and pixel offset adjustments (useful if another mod uses the top tab bar).";
            }
        }
    }

    public static Data get() {
        return current;
    }

    public static long xpCostForNextLevel(int currentRpgLevel) {
        Progression p = current.progression;
        return XpCurveMath.xpCostForNextLevel(currentRpgLevel, p.xpBaseCost, p.xpGrowthFactor, p.xpLinearSlope);
    }

    public static boolean grantsRefundPointOnLevel(int newRpgLevel) {
        int interval = current.progression.refundIntervalLevels;
        return newRpgLevel > 0 && (newRpgLevel % interval == 0);
    }

    public static void load(Path configDir) {
        Path file = configDir.resolve("playercodex.json");
        try {
            Files.createDirectories(configDir);
            if (Files.exists(file)) {
                String raw = Files.readString(file, StandardCharsets.UTF_8);
                JsonElement root = JsonParser.parseString(raw);
                if (root != null && root.isJsonObject()) {
                    JsonObject obj = root.getAsJsonObject();
                    Data parsed = GSON.fromJson(obj, Data.class);
                    if (parsed == null) {
                        parsed = new Data();
                    }
                    parsed.sanitize();
                    migrateLegacyFlatFields(obj, parsed);
                    parsed.sanitize();
                    current = parsed;
                }
            }
            Files.writeString(file, GSON.toJson(current), StandardCharsets.UTF_8);
        } catch (Exception ex) {
            PlayerCodexConstants.LOGGER.error("Failed to load/save config/playercodex.json: {}", ex.getMessage());
        }
    }

    private static void migrateLegacyFlatFields(JsonObject obj, Data target) {
        if (!obj.has("progression")) {
            if (obj.has("maxRpgLevel")) target.progression.maxRpgLevel = obj.get("maxRpgLevel").getAsInt();
            if (obj.has("refundIntervalLevels")) target.progression.refundIntervalLevels = obj.get("refundIntervalLevels").getAsInt();
            if (obj.has("xpBaseCost")) target.progression.xpBaseCost = obj.get("xpBaseCost").getAsDouble();
            if (obj.has("xpGrowthFactor")) target.progression.xpGrowthFactor = obj.get("xpGrowthFactor").getAsDouble();
            if (obj.has("xpLinearSlope")) target.progression.xpLinearSlope = obj.get("xpLinearSlope").getAsDouble();
        }
        if (!obj.has("gameplay") && obj.has("respecCooldownSeconds")) {
            target.gameplay.respecCooldownSeconds = obj.get("respecCooldownSeconds").getAsInt();
        }
        if (!obj.has("effects") && obj.has("enableCritSparks")) {
            target.effects.enableCritSparks = obj.get("enableCritSparks").getAsBoolean();
        }
        if (!obj.has("clientUi")) {
            if (obj.has("showInventoryButton")) target.clientUi.showInventoryButton = obj.get("showInventoryButton").getAsBoolean();
            if (obj.has("inventoryButtonOffsetX")) target.clientUi.inventoryButtonOffsetX = obj.get("inventoryButtonOffsetX").getAsInt();
            if (obj.has("inventoryButtonOffsetY")) target.clientUi.inventoryButtonOffsetY = obj.get("inventoryButtonOffsetY").getAsInt();
        }
    }
}
