package com.veno.playercodex.core.model;

import java.util.Locale;

public enum AttributeOperationType {
    ADD_VALUE,
    ADD_MULTIPLIED_BASE,
    ADD_MULTIPLIED_TOTAL;

    public static AttributeOperationType parse(String raw) {
        if (raw == null || raw.isBlank()) {
            return ADD_VALUE;
        }
        String normalized = raw.trim().toUpperCase(Locale.ROOT);
        return switch (normalized) {
            case "ADD_VALUE", "ADDITION" -> ADD_VALUE;
            case "ADD_MULTIPLIED_BASE", "MULTIPLY_BASE" -> ADD_MULTIPLIED_BASE;
            case "ADD_MULTIPLIED_TOTAL", "MULTIPLY_TOTAL" -> ADD_MULTIPLIED_TOTAL;
            default -> throw new IllegalArgumentException("Unsupported attribute operation: " + raw);
        };
    }
}