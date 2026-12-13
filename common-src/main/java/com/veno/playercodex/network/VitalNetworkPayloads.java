package com.veno.playercodex.network;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.core.model.PlayerVitalData;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Strongly-typed C2S and S2C payloads for PlayerCodex.
 * All C2S packets carry minimal intent only; the server validates every rule authoritatively.
 */
public final class VitalNetworkPayloads {
    private VitalNetworkPayloads() {}

    // --- C2S: Request RPG Level-Up ---
    public record C2SLevelUpPayload() implements CustomPacketPayload {
        public static final Type<C2SLevelUpPayload> TYPE = new Type<>(PlayerCodexConstants.id("c2s_level_up"));
        public static final StreamCodec<RegistryFriendlyByteBuf, C2SLevelUpPayload> STREAM_CODEC =
                StreamCodec.unit(new C2SLevelUpPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- C2S: Allocate +1 point to a stat ---
    public record C2SAllocateStatPayload(String statId) implements CustomPacketPayload {
        public static final Type<C2SAllocateStatPayload> TYPE = new Type<>(PlayerCodexConstants.id("c2s_allocate_stat"));
        public static final StreamCodec<RegistryFriendlyByteBuf, C2SAllocateStatPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(64), C2SAllocateStatPayload::statId,
                        C2SAllocateStatPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- C2S: Refund -1 point from a stat ---
    public record C2SRefundStatPayload(String statId) implements CustomPacketPayload {
        public static final Type<C2SRefundStatPayload> TYPE = new Type<>(PlayerCodexConstants.id("c2s_refund_stat"));
        public static final StreamCodec<RegistryFriendlyByteBuf, C2SRefundStatPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.stringUtf8(64), C2SRefundStatPayload::statId,
                        C2SRefundStatPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- C2S: Request fresh state sync when opening Codex UI ---
    public record C2SRequestSyncPayload() implements CustomPacketPayload {
        public static final Type<C2SRequestSyncPayload> TYPE = new Type<>(PlayerCodexConstants.id("c2s_request_sync"));
        public static final StreamCodec<RegistryFriendlyByteBuf, C2SRequestSyncPayload> STREAM_CODEC =
                StreamCodec.unit(new C2SRequestSyncPayload());

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- S2C: Full authoritative PlayerCodex state snapshot ---
    public record S2CSyncVitalPayload(
            PlayerVitalData data,
            long currentXpPoints,
            long nextLevelCost,
            int maxRpgLevel,
            long respecCooldownTicks
    ) implements CustomPacketPayload {
        public static final Type<S2CSyncVitalPayload> TYPE = new Type<>(PlayerCodexConstants.id("s2c_sync_vital"));
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CSyncVitalPayload> STREAM_CODEC =
                StreamCodec.of(S2CSyncVitalPayload::encode, S2CSyncVitalPayload::decode);

        private static void encode(RegistryFriendlyByteBuf buf, S2CSyncVitalPayload payload) {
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

        private static S2CSyncVitalPayload decode(RegistryFriendlyByteBuf buf) {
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

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- S2C: Level-up toast notification ---
    public record S2CLevelUpToastPayload(
            int newRpgLevel,
            int unspentPoints,
            boolean earnedRefundPoint
    ) implements CustomPacketPayload {
        public static final Type<S2CLevelUpToastPayload> TYPE = new Type<>(PlayerCodexConstants.id("s2c_level_up_toast"));
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CLevelUpToastPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.VAR_INT, S2CLevelUpToastPayload::newRpgLevel,
                        ByteBufCodecs.VAR_INT, S2CLevelUpToastPayload::unspentPoints,
                        ByteBufCodecs.BOOL, S2CLevelUpToastPayload::earnedRefundPoint,
                        S2CLevelUpToastPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }

    // --- S2C: Client-only golden crit spark (zero server entities) ---
    public record S2CCritSparkPayload(double x, double y, double z) implements CustomPacketPayload {
        public static final Type<S2CCritSparkPayload> TYPE = new Type<>(PlayerCodexConstants.id("s2c_crit_spark"));
        public static final StreamCodec<RegistryFriendlyByteBuf, S2CCritSparkPayload> STREAM_CODEC =
                StreamCodec.composite(
                        ByteBufCodecs.DOUBLE, S2CCritSparkPayload::x,
                        ByteBufCodecs.DOUBLE, S2CCritSparkPayload::y,
                        ByteBufCodecs.DOUBLE, S2CCritSparkPayload::z,
                        S2CCritSparkPayload::new
                );

        @Override
        public Type<? extends CustomPacketPayload> type() {
            return TYPE;
        }
    }
}
