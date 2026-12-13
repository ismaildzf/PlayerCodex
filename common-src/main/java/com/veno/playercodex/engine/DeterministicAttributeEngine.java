package com.veno.playercodex.engine;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.model.AttributeBinding;
import com.veno.playercodex.core.model.AttributeOperationType;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.data.StatRegistry;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * Deterministic AttributeModifier engine.
 * Guarantees zero modifier stacking across joins, respawns, dimension changes, and datapack reloads,
 * while preserving third-party mod modifiers and never mutating baseValue.
 */
public final class DeterministicAttributeEngine {
    public static final String MODIFIER_PATH_PREFIX = "stat_";

    private DeterministicAttributeEngine() {}

    public enum HealthSyncMode {
        PRESERVE_AND_CLAMP,
        FULL_HEAL_ON_RESPAWN
    }

    public static ResourceLocation modifierId(String statId, int bindingIndex) {
        return PlayerCodexConstants.id(MODIFIER_PATH_PREFIX + statId + "_" + bindingIndex);
    }

    public static void reapplyAll(ServerPlayer player, PlayerVitalData data, HealthSyncMode healthMode) {
        float previousHealth = player.getHealth();
        float previousMaxHealth = player.getMaxHealth();

        BuiltInRegistries.ATTRIBUTE.holders().forEach(holder -> {
            AttributeInstance instance = player.getAttribute(holder);
            if (instance == null) {
                return;
            }
            List<ResourceLocation> toRemove = new ArrayList<>();
            for (AttributeModifier mod : instance.getModifiers()) {
                ResourceLocation id = mod.id();
                if (PlayerCodexConstants.MOD_ID.equals(id.getNamespace())
                        && id.getPath().startsWith(MODIFIER_PATH_PREFIX)) {
                    toRemove.add(id);
                }
            }
            for (ResourceLocation id : toRemove) {
                instance.removeModifier(id);
            }
        });

        for (StatDefinition stat : StatRegistry.all()) {
            int statLevel = data.statLevel(stat.id());
            if (statLevel <= 0) {
                continue;
            }
            int clampedLevel = Math.min(statLevel, stat.maxLevel());
            List<AttributeBinding> bindings = stat.bindings();
            for (int i = 0; i < bindings.size(); i++) {
                AttributeBinding binding = bindings.get(i);
                double amount = binding.valueAtLevel(clampedLevel);
                if (amount == 0.0d) {
                    continue;
                }
                Optional<Holder.Reference<Attribute>> attrHolder = resolveAttribute(binding.attributeId());
                if (attrHolder.isEmpty()) {
                    if (!binding.optional()) {
                        PlayerCodexConstants.LOGGER.warn(
                                "PlayerCodex stat '{}' references missing non-optional attribute '{}'",
                                stat.id(), binding.attributeId()
                        );
                    }
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attrHolder.get());
                if (instance == null) {
                    continue;
                }
                ResourceLocation modId = modifierId(stat.id(), i);
                AttributeModifier modifier = new AttributeModifier(modId, amount, toMcOperation(binding.operation()));
                instance.addPermanentModifier(modifier);
            }
        }

        float newMaxHealth = player.getMaxHealth();
        if (healthMode == HealthSyncMode.FULL_HEAL_ON_RESPAWN) {
            player.setHealth(newMaxHealth);
        } else if (previousHealth > 0.0f) {
            float targetHealth = previousHealth;
            if (newMaxHealth > previousMaxHealth && previousHealth >= previousMaxHealth - 0.05f) {
                targetHealth = Math.min(newMaxHealth, previousHealth + (newMaxHealth - previousMaxHealth));
            }
            player.setHealth(Math.min(targetHealth, newMaxHealth));
        }
    }

    public static Optional<Holder.Reference<Attribute>> resolveAttribute(String rawId) {
        ResourceLocation parsed = ResourceLocation.tryParse(rawId);
        if (parsed == null) {
            return Optional.empty();
        }
        Optional<Holder.Reference<Attribute>> direct = BuiltInRegistries.ATTRIBUTE.getHolder(parsed);
        if (direct.isPresent()) {
            return direct;
        }
        if ("minecraft".equals(parsed.getNamespace())) {
            String path = parsed.getPath();
            ResourceLocation alt = path.startsWith("generic.")
                    ? ResourceLocation.fromNamespaceAndPath("minecraft", path.substring("generic.".length()))
                    : ResourceLocation.fromNamespaceAndPath("minecraft", "generic." + path);
            return BuiltInRegistries.ATTRIBUTE.getHolder(alt);
        }
        return Optional.empty();
    }

    private static AttributeModifier.Operation toMcOperation(AttributeOperationType op) {
        return switch (op) {
            case ADD_VALUE -> AttributeModifier.Operation.ADD_VALUE;
            case ADD_MULTIPLIED_BASE -> AttributeModifier.Operation.ADD_MULTIPLIED_BASE;
            case ADD_MULTIPLIED_TOTAL -> AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL;
        };
    }
}
