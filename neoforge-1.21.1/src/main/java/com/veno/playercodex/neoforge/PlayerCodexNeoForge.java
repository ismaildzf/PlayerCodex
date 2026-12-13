package com.veno.playercodex.neoforge;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.item.TomeOfRenewalItem;
import com.veno.playercodex.neoforge.client.PlayerCodexNeoForgeClient;
import com.veno.playercodex.neoforge.client.PlayerCodexNeoForgeClientPayloads;
import com.veno.playercodex.network.VitalNetworkPayloads;
import com.veno.playercodex.persistence.PlayerVitalDataCodec;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.server.VitalTransactionService;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

import java.util.function.Supplier;

@Mod(PlayerCodexConstants.MOD_ID)
public final class PlayerCodexNeoForge {
    private static final DeferredRegister<AttachmentType<?>> ATTACHMENTS =
            DeferredRegister.create(NeoForgeRegistries.Keys.ATTACHMENT_TYPES, PlayerCodexConstants.MOD_ID);

    private static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(Registries.ITEM, PlayerCodexConstants.MOD_ID);

    public static final Supplier<AttachmentType<PlayerVitalData>> PLAYER_VITAL_DATA = ATTACHMENTS.register(
            "player_vital_data",
            () -> AttachmentType.builder(PlayerVitalData::empty)
                    .serialize(PlayerVitalDataCodec.CODEC)
                    .copyOnDeath()
                    .build()
    );

    public static final DeferredHolder<Item, TomeOfRenewalItem> TOME_OF_RENEWAL = ITEMS.register(
            "tome_of_renewal",
            TomeOfRenewalItem::new
    );

    public PlayerCodexNeoForge(IEventBus modBus) {
        VitalConfig.load(FMLPaths.CONFIGDIR.get());

        ATTACHMENTS.register(modBus);
        ITEMS.register(modBus);

        VitalPlatformServices.registerPersistence(new VitalPlatformServices.PersistenceAdapter() {
            @Override
            public PlayerVitalData getData(ServerPlayer player) {
                PlayerVitalData data = player.getData(PLAYER_VITAL_DATA);
                return data != null ? data : PlayerVitalData.empty();
            }

            @Override
            public void setData(ServerPlayer player, PlayerVitalData data) {
                player.setData(PLAYER_VITAL_DATA, data != null ? data : PlayerVitalData.empty());
            }
        });

        VitalPlatformServices.registerNetwork(new VitalPlatformServices.NetworkAdapter() {
            @Override
            public void sendSync(ServerPlayer player, VitalNetworkPayloads.S2CSyncVitalPayload payload) {
                PacketDistributor.sendToPlayer(player, payload);
            }

            @Override
            public void sendLevelUpToast(ServerPlayer player, VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
                PacketDistributor.sendToPlayer(player, payload);
            }

            @Override
            public void sendCritSpark(ServerPlayer attacker, Entity target, VitalNetworkPayloads.S2CCritSparkPayload payload) {
                for (ServerPlayer viewer : attacker.serverLevel().players()) {
                    if (viewer.distanceToSqr(target) <= 4096.0d) {
                        PacketDistributor.sendToPlayer(viewer, payload);
                    }
                }
            }
        });

        modBus.addListener(this::registerPayloads);
        modBus.addListener(this::addCreativeItems);
        NeoForge.EVENT_BUS.register(PlayerCodexNeoForgeEvents.class);

        if (FMLEnvironment.dist.isClient()) {
            PlayerCodexNeoForgeClient.init(modBus);
        }

        PlayerCodexConstants.LOGGER.info("PlayerCodex NeoForge 1.21.1 initialized.");
    }

    private void addCreativeItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(TOME_OF_RENEWAL.get());
        }
    }

    private void registerPayloads(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("1");

        registrar.playToServer(
                VitalNetworkPayloads.C2SLevelUpPayload.TYPE,
                VitalNetworkPayloads.C2SLevelUpPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        VitalTransactionService.tryLevelUp(player);
                    }
                })
        );

        registrar.playToServer(
                VitalNetworkPayloads.C2SAllocateStatPayload.TYPE,
                VitalNetworkPayloads.C2SAllocateStatPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        VitalTransactionService.tryAllocate(player, payload.statId());
                    }
                })
        );

        registrar.playToServer(
                VitalNetworkPayloads.C2SRefundStatPayload.TYPE,
                VitalNetworkPayloads.C2SRefundStatPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        VitalTransactionService.tryRefund(player, payload.statId());
                    }
                })
        );

        registrar.playToServer(
                VitalNetworkPayloads.C2SRequestSyncPayload.TYPE,
                VitalNetworkPayloads.C2SRequestSyncPayload.STREAM_CODEC,
                (payload, context) -> context.enqueueWork(() -> {
                    if (context.player() instanceof ServerPlayer player) {
                        VitalTransactionService.syncPlayer(player);
                    }
                })
        );

        registrar.playToClient(
                VitalNetworkPayloads.S2CSyncVitalPayload.TYPE,
                VitalNetworkPayloads.S2CSyncVitalPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (FMLEnvironment.dist.isClient()) {
                        context.enqueueWork(() -> PlayerCodexNeoForgeClientPayloads.onSync(payload));
                    }
                }
        );

        registrar.playToClient(
                VitalNetworkPayloads.S2CLevelUpToastPayload.TYPE,
                VitalNetworkPayloads.S2CLevelUpToastPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (FMLEnvironment.dist.isClient()) {
                        context.enqueueWork(() -> PlayerCodexNeoForgeClientPayloads.onLevelUpToast(payload));
                    }
                }
        );

        registrar.playToClient(
                VitalNetworkPayloads.S2CCritSparkPayload.TYPE,
                VitalNetworkPayloads.S2CCritSparkPayload.STREAM_CODEC,
                (payload, context) -> {
                    if (FMLEnvironment.dist.isClient()) {
                        context.enqueueWork(() -> PlayerCodexNeoForgeClientPayloads.onCritSpark(payload));
                    }
                }
        );
    }
}
