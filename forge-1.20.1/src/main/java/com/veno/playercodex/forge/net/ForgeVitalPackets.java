package com.veno.playercodex.forge.net;

import com.veno.playercodex.network.VitalNetworkPayloads;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.network.NetworkEvent;

import java.util.function.Supplier;

public final class ForgeVitalPackets {
    private ForgeVitalPackets() {}

    public record C2SLevelUpMsg() {
        public static void encode(C2SLevelUpMsg msg, FriendlyByteBuf buf) {}
        public static C2SLevelUpMsg decode(FriendlyByteBuf buf) { return new C2SLevelUpMsg(); }
        public static void handle(C2SLevelUpMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                if (c.getSender() != null) {
                    com.veno.playercodex.server.VitalTransactionService.tryLevelUp(c.getSender());
                }
            });
            c.setPacketHandled(true);
        }
    }

    public record C2SAllocateMsg(String statId) {
        public static void encode(C2SAllocateMsg msg, FriendlyByteBuf buf) { buf.writeUtf(msg.statId(), 64); }
        public static C2SAllocateMsg decode(FriendlyByteBuf buf) { return new C2SAllocateMsg(buf.readUtf(64)); }
        public static void handle(C2SAllocateMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                if (c.getSender() != null) {
                    com.veno.playercodex.server.VitalTransactionService.tryAllocate(c.getSender(), msg.statId());
                }
            });
            c.setPacketHandled(true);
        }
    }

    public record C2SRefundMsg(String statId) {
        public static void encode(C2SRefundMsg msg, FriendlyByteBuf buf) { buf.writeUtf(msg.statId(), 64); }
        public static C2SRefundMsg decode(FriendlyByteBuf buf) { return new C2SRefundMsg(buf.readUtf(64)); }
        public static void handle(C2SRefundMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                if (c.getSender() != null) {
                    com.veno.playercodex.server.VitalTransactionService.tryRefund(c.getSender(), msg.statId());
                }
            });
            c.setPacketHandled(true);
        }
    }

    public record C2SRequestSyncMsg() {
        public static void encode(C2SRequestSyncMsg msg, FriendlyByteBuf buf) {}
        public static C2SRequestSyncMsg decode(FriendlyByteBuf buf) { return new C2SRequestSyncMsg(); }
        public static void handle(C2SRequestSyncMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> {
                if (c.getSender() != null) {
                    com.veno.playercodex.server.VitalTransactionService.syncPlayer(c.getSender());
                }
            });
            c.setPacketHandled(true);
        }
    }

    public record S2CSyncMsg(VitalNetworkPayloads.S2CSyncVitalPayload payload) {
        public static void encode(S2CSyncMsg msg, FriendlyByteBuf buf) {
            VitalNetworkPayloads.S2CSyncVitalPayload.encode(msg.payload(), buf);
        }
        public static S2CSyncMsg decode(FriendlyByteBuf buf) {
            return new S2CSyncMsg(VitalNetworkPayloads.S2CSyncVitalPayload.decode(buf));
        }
        public static void handle(S2CSyncMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.veno.playercodex.forge.client.ForgeVitalClientHandlers.onSync(msg.payload())));
            c.setPacketHandled(true);
        }
    }

    public record S2CToastMsg(VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
        public static void encode(S2CToastMsg msg, FriendlyByteBuf buf) {
            VitalNetworkPayloads.S2CLevelUpToastPayload.encode(msg.payload(), buf);
        }
        public static S2CToastMsg decode(FriendlyByteBuf buf) {
            return new S2CToastMsg(VitalNetworkPayloads.S2CLevelUpToastPayload.decode(buf));
        }
        public static void handle(S2CToastMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.veno.playercodex.forge.client.ForgeVitalClientHandlers.onToast(msg.payload())));
            c.setPacketHandled(true);
        }
    }

    public record S2CCritSparkMsg(VitalNetworkPayloads.S2CCritSparkPayload payload) {
        public static void encode(S2CCritSparkMsg msg, FriendlyByteBuf buf) {
            VitalNetworkPayloads.S2CCritSparkPayload.encode(msg.payload(), buf);
        }
        public static S2CCritSparkMsg decode(FriendlyByteBuf buf) {
            return new S2CCritSparkMsg(VitalNetworkPayloads.S2CCritSparkPayload.decode(buf));
        }
        public static void handle(S2CCritSparkMsg msg, Supplier<NetworkEvent.Context> ctx) {
            NetworkEvent.Context c = ctx.get();
            c.enqueueWork(() -> DistExecutor.unsafeRunWhenOn(Dist.CLIENT,
                    () -> () -> com.veno.playercodex.forge.client.ForgeVitalClientHandlers.onCritSpark(msg.payload())));
            c.setPacketHandled(true);
        }
    }
}
