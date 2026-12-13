package com.veno.playercodex.core.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class StatDefinitionCodec {
    private StatDefinitionCodec() {}

    public static StatDefinition fromJsonString(String json) {
        JsonElement element = JsonParser.parseString(json);
        if (!element.isJsonObject()) {
            throw new JsonParseException("Stat definition root must be a JSON object");
        }
        return fromJsonObject(element.getAsJsonObject());
    }

    public static StatDefinition fromJsonObject(JsonObject obj) {
        String id = requireString(obj, "id").toLowerCase(Locale.ROOT);
        String icon = optionalString(obj, "icon", "playercodex:textures/gui/stat_" + id + ".png");
        String iconItem = optionalString(obj, "icon_item", defaultIconItemFor(id));
        String translationKey = optionalString(obj, "translation_key", "stat.playercodex." + id);
        String descriptionKey = optionalString(obj, "description_key", "stat.playercodex." + id + ".desc");
        int maxLevel = obj.has("max_level") ? obj.get("max_level").getAsInt() : 50;
        int sortOrder = obj.has("sort_order") ? obj.get("sort_order").getAsInt() : 100;

        List<AttributeBinding> bindings = new ArrayList<>();
        if (obj.has("bindings") && obj.get("bindings").isJsonArray()) {
            JsonArray arr = obj.getAsJsonArray("bindings");
            for (JsonElement elem : arr) {
                if (!elem.isJsonObject()) {
                    continue;
                }
                JsonObject b = elem.getAsJsonObject();
                String attr = requireString(b, "attribute");
                double perPoint = b.get("per_point").getAsDouble();
                AttributeOperationType op = AttributeOperationType.parse(optionalString(b, "operation", "ADD_VALUE"));
                boolean optional = b.has("optional") && b.get("optional").getAsBoolean();
                bindings.add(new AttributeBinding(attr, perPoint, op, optional));
            }
        }

        List<StatMilestone> milestones = new ArrayList<>();
        if (obj.has("milestones") && obj.get("milestones").isJsonArray()) {
            JsonArray arr = obj.getAsJsonArray("milestones");
            for (JsonElement elem : arr) {
                if (!elem.isJsonObject()) {
                    continue;
                }
                JsonObject m = elem.getAsJsonObject();
                int req = m.get("required_level").getAsInt();
                String perkId = requireString(m, "perk_id");
                String tKey = optionalString(m, "translation_key", "perk.playercodex." + perkId);
                double val = m.has("value") ? m.get("value").getAsDouble() : 0.0d;
                milestones.add(new StatMilestone(req, perkId, tKey, val));
            }
        }

        return new StatDefinition(id, icon, iconItem, translationKey, descriptionKey, maxLevel, sortOrder, bindings, milestones);
    }

    public static String defaultIconItemFor(String statId) {
        return switch (statId) {
            case "constitution" -> "minecraft:golden_apple";
            case "strength" -> "minecraft:iron_sword";
            case "dexterity" -> "minecraft:feather";
            case "intelligence" -> "minecraft:enchanted_book";
            case "luck" -> "minecraft:emerald";
            default -> "minecraft:nether_star";
        };
    }

    private static String requireString(JsonObject obj, String key) {
        if (!obj.has(key) || !obj.get(key).isJsonPrimitive()) {
            throw new JsonParseException("Missing required string field: " + key);
        }
        String value = obj.get(key).getAsString().trim();
        if (value.isEmpty()) {
            throw new JsonParseException("Field must not be empty: " + key);
        }
        return value;
    }

    private static String optionalString(JsonObject obj, String key, String fallback) {
        if (obj.has(key) && obj.get(key).isJsonPrimitive()) {
            String value = obj.get(key).getAsString().trim();
            if (!value.isEmpty()) {
                return value;
            }
        }
        return fallback;
    }
}
