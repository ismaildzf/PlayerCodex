package com.veno.playercodex.engine;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.model.AttributeBinding;
import com.veno.playercodex.core.model.AttributeOperationType;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.data.StatRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Deterministic AttributeModifier engine for Minecraft 1.20.1 (UUID-based AttributeModifiers).
 */
public final class DeterministicAttributeEngine {
    public static final String MODIFIER_NAME_PREFIX = "playercodex:stat_";

    private DeterministicAttributeEngine() {}

    public enum HealthSyncMode {
        PRESERVE_AND_CLAMP,
        FULL_HEAL_ON_RESPAWN
    }

    public static String modifierName(String statId, int bindingIndex) {
        return MODIFIER_NAME_PREFIX + statId + "_" + bindingIndex;
    }

    public static UUID modifierUuid(String statId, int bindingIndex) {
        return UUID.nameUUIDFromBytes(modifierName(statId, bindingIndex).getBytes(StandardCharsets.UTF_8));
    }

    public static void reapplyAll(ServerPlayer player, PlayerVitalData data, HealthSyncMode healthMode) {
        float previousHealth = player.getHealth();
        float previousMaxHealth = player.getMaxHealth();

        for (Attribute attribute : BuiltInRegistries.ATTRIBUTE) {
            AttributeInstance instance = player.getAttribute(attribute);
            if (instance == null) {
                continue;
            }
            List<UUID> toRemove = new ArrayList<>();
            for (AttributeModifier mod : instance.getModifiers()) {
                if (mod.getName() != null && mod.getName().startsWith(MODIFIER_NAME_PREFIX)) {
                    toRemove.add(mod.getId());
                }
            }
            for (UUID uuid : toRemove) {
                instance.removePermanentModifier(uuid);
            }
        }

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
                Optional<Attribute> attrOpt = resolveAttribute(binding.attributeId());
                if (attrOpt.isEmpty()) {
                    if (!binding.optional()) {
                        PlayerCodexConstants.LOGGER.warn(
                                "PlayerCodex stat '{}' references missing non-optional attribute '{}'",
                                stat.id(), binding.attributeId()
                        );
                    }
                    continue;
                }
                AttributeInstance instance = player.getAttribute(attrOpt.get());
                if (instance == null) {
                    continue;
                }
                UUID uuid = modifierUuid(stat.id(), i);
                String name = modifierName(stat.id(), i);
                AttributeModifier modifier = new AttributeModifier(uuid, name, amount, toMcOperation(binding.operation()));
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

    @SuppressWarnings("removal")
    public static Optional<Attribute> resolveAttribute(String rawId) {
        ResourceLocation parsed = ResourceLocation.tryParse(rawId);
        if (parsed == null) {
            return Optional.empty();
        }
        Optional<Attribute> direct = BuiltInRegistries.ATTRIBUTE.getOptional(parsed);
        if (direct.isPresent()) {
            return direct;
        }
        if ("minecraft".equals(parsed.getNamespace())) {
            String path = parsed.getPath();
            ResourceLocation alt = path.startsWith("generic.")
                    ? new ResourceLocation("minecraft", path.substring("generic.".length()))
                    : new ResourceLocation("minecraft", "generic." + path);
            return BuiltInRegistries.ATTRIBUTE.getOptional(alt);
        }
        return Optional.empty();
    }

    private static AttributeModifier.Operation toMcOperation(AttributeOperationType op) {
        return switch (op) {
            case ADD_VALUE -> AttributeModifier.Operation.ADDITION;
            case ADD_MULTIPLIED_BASE -> AttributeModifier.Operation.MULTIPLY_BASE;
            case ADD_MULTIPLIED_TOTAL -> AttributeModifier.Operation.MULTIPLY_TOTAL;
        };
    }
}
