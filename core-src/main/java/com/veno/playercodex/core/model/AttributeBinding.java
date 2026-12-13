package com.veno.playercodex.core.model;

import java.util.Objects;

public record AttributeBinding(
        String attributeId,
        double perPoint,
        AttributeOperationType operation,
        boolean optional
) {
    public AttributeBinding {
        Objects.requireNonNull(attributeId, "attributeId");
        Objects.requireNonNull(operation, "operation");
        if (attributeId.isBlank()) {
            throw new IllegalArgumentException("attributeId must not be blank");
        }
        if (!Double.isFinite(perPoint)) {
            throw new IllegalArgumentException("perPoint must be finite");
        }
    }

    public double valueAtLevel(int statLevel) {
        if (statLevel <= 0) {
            return 0.0d;
        }
        return perPoint * statLevel;
    }
}