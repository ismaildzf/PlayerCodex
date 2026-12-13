package com.veno.playercodex.core.model;

import java.util.Objects;

public record StatMilestone(
        int requiredLevel,
        String perkId,
        String translationKey,
        double value
) {
    public StatMilestone {
        Objects.requireNonNull(perkId, "perkId");
        Objects.requireNonNull(translationKey, "translationKey");
        if (requiredLevel <= 0) {
            throw new IllegalArgumentException("requiredLevel must be > 0");
        }
        if (!Double.isFinite(value)) {
            throw new IllegalArgumentException("value must be finite");
        }
    }
}