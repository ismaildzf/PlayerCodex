package com.veno.playercodex.core.model;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable snapshot of a player's PlayerCodex RPG progression.
 * Kept immutable so Attachment/Capability updates are always explicit and atomic.
 */
public final class PlayerVitalData {
    public static final int CURRENT_SCHEMA_VERSION = 1;

    private final int schemaVersion;
    private final int rpgLevel;
    private final int unspentPoints;
    private final int refundPoints;
    private final Map<String, Integer> statLevels;

    public PlayerVitalData(int schemaVersion, int rpgLevel, int unspentPoints, int refundPoints, Map<String, Integer> statLevels) {
        this.schemaVersion = Math.max(1, schemaVersion);
        this.rpgLevel = Math.max(0, rpgLevel);
        this.unspentPoints = Math.max(0, unspentPoints);
        this.refundPoints = Math.max(0, refundPoints);
        Map<String, Integer> clean = new LinkedHashMap<>();
        if (statLevels != null) {
            for (Map.Entry<String, Integer> entry : statLevels.entrySet()) {
                if (entry.getKey() != null && !entry.getKey().isBlank() && entry.getValue() != null && entry.getValue() > 0) {
                    clean.put(entry.getKey(), entry.getValue());
                }
            }
        }
        this.statLevels = Collections.unmodifiableMap(clean);
    }

    public static PlayerVitalData empty() {
        return new PlayerVitalData(CURRENT_SCHEMA_VERSION, 0, 0, 0, Map.of());
    }

    public int schemaVersion() {
        return schemaVersion;
    }

    public int rpgLevel() {
        return rpgLevel;
    }

    public int unspentPoints() {
        return unspentPoints;
    }

    public int refundPoints() {
        return refundPoints;
    }

    public Map<String, Integer> statLevels() {
        return statLevels;
    }

    public int statLevel(String statId) {
        return statLevels.getOrDefault(statId, 0);
    }

    public int totalSpentPoints() {
        int sum = 0;
        for (int v : statLevels.values()) {
            sum += Math.max(0, v);
        }
        return sum;
    }

    public PlayerVitalData withLevelUp(int newRpgLevel, int extraPoints, int extraRefunds) {
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                newRpgLevel,
                unspentPoints + Math.max(0, extraPoints),
                refundPoints + Math.max(0, extraRefunds),
                statLevels
        );
    }

    public PlayerVitalData withStatAllocated(String statId, int newStatLevel) {
        Map<String, Integer> next = new LinkedHashMap<>(statLevels);
        next.put(statId, Math.max(0, newStatLevel));
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                rpgLevel,
                Math.max(0, unspentPoints - 1),
                refundPoints,
                next
        );
    }

    public PlayerVitalData withStatRefunded(String statId, int newStatLevel) {
        Map<String, Integer> next = new LinkedHashMap<>(statLevels);
        if (newStatLevel <= 0) {
            next.remove(statId);
        } else {
            next.put(statId, newStatLevel);
        }
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                rpgLevel,
                unspentPoints + 1,
                Math.max(0, refundPoints - 1),
                next
        );
    }

    public PlayerVitalData withAllStatsReset() {
        int refunded = totalSpentPoints();
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                rpgLevel,
                unspentPoints + refunded,
                refundPoints,
                Map.of()
        );
    }

    public PlayerVitalData withAddedPoints(int pointsToAdd) {
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                rpgLevel,
                Math.max(0, unspentPoints + pointsToAdd),
                refundPoints,
                statLevels
        );
    }

    public PlayerVitalData withSetRpgLevel(int targetLevel) {
        return new PlayerVitalData(
                CURRENT_SCHEMA_VERSION,
                Math.max(0, targetLevel),
                unspentPoints,
                refundPoints,
                statLevels
        );
    }
}
