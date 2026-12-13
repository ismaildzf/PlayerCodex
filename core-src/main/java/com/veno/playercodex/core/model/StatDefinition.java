package com.veno.playercodex.core.model;

import java.util.Comparator;
import java.util.List;
import java.util.Objects;

public record StatDefinition(
        String id,
        String icon,
        String iconItem,
        String translationKey,
        String descriptionKey,
        int maxLevel,
        int sortOrder,
        List<AttributeBinding> bindings,
        List<StatMilestone> milestones
) {
    public StatDefinition {
        Objects.requireNonNull(id, "id");
        Objects.requireNonNull(icon, "icon");
        Objects.requireNonNull(iconItem, "iconItem");
        Objects.requireNonNull(translationKey, "translationKey");
        Objects.requireNonNull(descriptionKey, "descriptionKey");
        if (id.isBlank()) {
            throw new IllegalArgumentException("stat id must not be blank");
        }
        if (maxLevel < 1) {
            throw new IllegalArgumentException("maxLevel must be >= 1");
        }
        bindings = List.copyOf(bindings == null ? List.of() : bindings);
        milestones = milestones == null
                ? List.of()
                : milestones.stream()
                        .sorted(Comparator.comparingInt(StatMilestone::requiredLevel))
                        .toList();
    }

    public int unlockedMilestoneTier(int currentStatLevel) {
        int tier = 0;
        for (StatMilestone m : milestones) {
            if (currentStatLevel >= m.requiredLevel()) {
                tier++;
            }
        }
        return tier;
    }
}
