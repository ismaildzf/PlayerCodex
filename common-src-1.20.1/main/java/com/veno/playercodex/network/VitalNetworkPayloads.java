package com.veno.playercodex.network;

import com.veno.playercodex.core.model.PlayerVitalData;
import net.minecraft.network.FriendlyByteBuf;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Minecraft 1.20.1 FriendlyByteBuf packet records for Forge SimpleChannel.
 */
public final class VitalNetworkPayloads {
    private VitalNetworkPayloads() {}

    public record C2SLevelUpPayload() {
        public static void encode(C2SLevelUpPayload msg, FriendlyByteBuf buf) {}
        public static C2SLevelUpPayload decode(FriendlyByteBuf buf) { return new C2SLevelUpPayload(); }
    }

    public record C2SAllocateStatPayload(String statId) {
        public static void encode(C2SAllocateStatPayload msg, FriendlyByteBuf buf) { buf.writeUtf(msg.statId(), 64); }
        public static C2SAllocateStatPayload decode(FriendlyByteBuf buf) { return new C2SAllocateStatPayload(buf.readUtf(64)); }
    }

    public record C2SRefundStatPayload(String statId) {
        public static void encode(C2SRefundStatPayload msg, FriendlyByteBuf buf) { buf.writeUtf(msg.statId(), 64); }
        public static C2SRefundStatPayload decode(FriendlyByteBuf buf) { return new C2SRefundStatPayload(buf.readUtf(64)); }
    }

    public record C2SRequestSyncPayload() {
        public static void encode(C2SRequestSyncPayload msg, FriendlyByteBuf buf) {}
        public static C2SRequestSyncPayload decode(FriendlyByteBuf buf) { return new C2SRequestSyncPayload(); }
    }

    public record S2CSyncVitalPayload(
            PlayerVitalData data,
            long currentXpPoints,
            long nextLevelCost,
            int maxRpgLevel,
            long respecCooldownTicks
    ) {
        public static void encode(S2CSyncVitalPayload payload, FriendlyByteBuf buf) {
            PlayerVitalData d = payload.data();
            buf.writeVarInt(d.schemaVersion());
            buf.writeVarInt(d.rpgLevel());
            buf.writeVarInt(d.unspentPoints());
            buf.writeVarInt(d.refundPoints());
            Map<String, Integer> stats = d.statLevels();
            buf.writeVarInt(stats.size());
            for (Map.Entry<String, Integer> e : stats.entrySet()) {
                buf.writeUtf(e.getKey(), 64);
                buf.writeVarInt(e.getValue());
            }
            buf.writeVarLong(payload.currentXpPoints());
            buf.writeVarLong(payload.nextLevelCost());
            buf.writeVarInt(payload.maxRpgLevel());
            buf.writeVarLong(payload.respecCooldownTicks());
        }

        public static S2CSyncVitalPayload decode(FriendlyByteBuf buf) {
            int schema = buf.readVarInt();
            int rpgLevel = buf.readVarInt();
            int unspent = buf.readVarInt();
            int refunds = buf.readVarInt();
            int count = Math.max(0, Math.min(128, buf.readVarInt()));
            Map<String, Integer> stats = new LinkedHashMap<>();
            for (int i = 0; i < count; i++) {
                String k = buf.readUtf(64);
                int v = buf.readVarInt();
                stats.put(k, v);
            }
            long currentXp = buf.readVarLong();
            long nextCost = buf.readVarLong();
            int maxLevel = buf.readVarInt();
            long cooldown = buf.readVarLong();
            return new S2CSyncVitalPayload(
                    new PlayerVitalData(schema, rpgLevel, unspent, refunds, stats),
                    currentXp,
                    nextCost,
                    maxLevel,
                    cooldown
            );
        }
    }

    public record S2CLevelUpToastPayload(
            int newRpgLevel,
            int unspentPoints,
            boolean earnedRefundPoint
    ) {
        public static void encode(S2CLevelUpToastPayload msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.newRpgLevel());
            buf.writeVarInt(msg.unspentPoints());
            buf.writeBoolean(msg.earnedRefundPoint());
        }

        public static S2CLevelUpToastPayload decode(FriendlyByteBuf buf) {
            return new S2CLevelUpToastPayload(buf.readVarInt(), buf.readVarInt(), buf.readBoolean());
        }
    }

    public record S2CCritSparkPayload(double x, double y, double z) {
        public static void encode(S2CCritSparkPayload msg, FriendlyByteBuf buf) {
            buf.writeDouble(msg.x());
            buf.writeDouble(msg.y());
            buf.writeDouble(msg.z());
        }

        public static S2CCritSparkPayload decode(FriendlyByteBuf buf) {
            return new S2CCritSparkPayload(buf.readDouble(), buf.readDouble(), buf.readDouble());
        }
    }
}
