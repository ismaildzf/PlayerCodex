package com.veno.playercodex.data;

import com.veno.playercodex.core.model.StatDefinition;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public final class StatRegistry {
    private static volatile Map<String, StatDefinition> stats = Map.of();

    private StatRegistry() {}

    public static void replaceAll(Collection<StatDefinition> loaded) {
        List<StatDefinition> sorted = loaded.stream()
                .sorted(Comparator.comparingInt(StatDefinition::sortOrder).thenComparing(StatDefinition::id))
                .toList();
        Map<String, StatDefinition> next = new LinkedHashMap<>();
        for (StatDefinition def : sorted) {
            next.put(def.id().toLowerCase(Locale.ROOT), def);
        }
        stats = Collections.unmodifiableMap(next);
    }

    public static Optional<StatDefinition> get(String statId) {
        if (statId == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(stats.get(statId.toLowerCase(Locale.ROOT)));
    }

    public static Collection<StatDefinition> all() {
        return stats.values();
    }

    public static int size() {
        return stats.size();
    }
}
