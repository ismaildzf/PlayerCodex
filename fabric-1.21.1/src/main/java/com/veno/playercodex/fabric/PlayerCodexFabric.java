package com.veno.playercodex.fabric;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.engine.DeterministicAttributeEngine;
import com.veno.playercodex.item.TomeOfRenewalItem;
import com.veno.playercodex.network.VitalNetworkPayloads;
import com.veno.playercodex.persistence.PlayerVitalDataCodec;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.server.VitalCommands;
import com.veno.playercodex.server.VitalGameplayHooks;
import com.veno.playercodex.server.VitalTransactionService;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerLifecycleEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.itemgroup.v1.ItemGroupEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.fabricmc.fabric.api.resource.ResourceManagerHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;

public final class PlayerCodexFabric implements ModInitializer {
    public static final Item TOME_OF_RENEWAL = Registry.register(
            BuiltInRegistries.ITEM,
            PlayerCodexConstants.id("tome_of_renewal"),
            new TomeOfRenewalItem()
    );

    public static final AttachmentType<PlayerVitalData> PLAYER_VITAL_DATA = AttachmentRegistry.<PlayerVitalData>builder()
            .persistent(PlayerVitalDataCodec.CODEC)
            .initializer(PlayerVitalData::empty)
            .copyOnDeath()
            .buildAndRegister(PlayerCodexConstants.id("player_vital_data"));

    @Override
    public void onInitialize() {
        VitalConfig.load(FabricLoader.getInstance().getConfigDir());

        VitalPlatformServices.registerPersistence(new VitalPlatformServices.PersistenceAdapter() {
            @Override
            public PlayerVitalData getData(ServerPlayer player) {
                PlayerVitalData data = player.getAttachedOrCreate(PLAYER_VITAL_DATA);
                return data != null ? data : PlayerVitalData.empty();
            }

            @Override
            public void setData(ServerPlayer player, PlayerVitalData data) {
                player.setAttached(PLAYER_VITAL_DATA, data != null ? data : PlayerVitalData.empty());
            }
        });

        registerNetworking();

        ItemGroupEvents.modifyEntriesEvent(CreativeModeTabs.TOOLS_AND_UTILITIES)
                .register(entries -> entries.accept(TOME_OF_RENEWAL));

        ResourceManagerHelper.get(PackType.SERVER_DATA).registerReloadListener(new FabricStatReloadListener());

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
                VitalCommands.register(dispatcher));

        ServerTickEvents.END_SERVER_TICK.register(VitalGameplayHooks::onServerTick);

        ServerPlayConnectionEvents.JOIN.register((handler, sender, server) -> {
            ServerPlayer player = handler.player;
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
            VitalTransactionService.syncPlayer(player);
        });

        ServerPlayConnectionEvents.DISCONNECT.register((handler, server) ->
                VitalTransactionService.clearPlayerSession(handler.player.getUUID()));

        ServerPlayerEvents.AFTER_RESPAWN.register((oldPlayer, newPlayer, alive) -> {
            PlayerVitalData data = VitalPlatformServices.persistence().getData(newPlayer);
            DeterministicAttributeEngine.HealthSyncMode mode = alive
                    ? DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP
                    : DeterministicAttributeEngine.HealthSyncMode.FULL_HEAL_ON_RESPAWN;
            DeterministicAttributeEngine.reapplyAll(newPlayer, data, mode);
            VitalTransactionService.syncPlayer(newPlayer);
        });

        ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((player, origin, destination) -> {
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
            VitalTransactionService.syncPlayer(player);
        });

        ServerLifecycleEvents.END_DATA_PACK_RELOAD.register((server, resourceManager, success) -> {
            if (!success) {
                return;
            }
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
                DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
                VitalTransactionService.syncPlayer(player);
            }
        });

        PlayerCodexConstants.LOGGER.info("PlayerCodex Fabric 1.21.1 initialized (Milestone 2: Network, Perks, Tome of Renewal).");
    }

    private static void registerNetworking() {
        PayloadTypeRegistry.playC2S().register(
                VitalNetworkPayloads.C2SLevelUpPayload.TYPE,
                VitalNetworkPayloads.C2SLevelUpPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                VitalNetworkPayloads.C2SAllocateStatPayload.TYPE,
                VitalNetworkPayloads.C2SAllocateStatPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                VitalNetworkPayloads.C2SRefundStatPayload.TYPE,
                VitalNetworkPayloads.C2SRefundStatPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playC2S().register(
                VitalNetworkPayloads.C2SRequestSyncPayload.TYPE,
                VitalNetworkPayloads.C2SRequestSyncPayload.STREAM_CODEC
        );

        PayloadTypeRegistry.playS2C().register(
                VitalNetworkPayloads.S2CSyncVitalPayload.TYPE,
                VitalNetworkPayloads.S2CSyncVitalPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                VitalNetworkPayloads.S2CLevelUpToastPayload.TYPE,
                VitalNetworkPayloads.S2CLevelUpToastPayload.STREAM_CODEC
        );
        PayloadTypeRegistry.playS2C().register(
                VitalNetworkPayloads.S2CCritSparkPayload.TYPE,
                VitalNetworkPayloads.S2CCritSparkPayload.STREAM_CODEC
        );

        VitalPlatformServices.registerNetwork(new VitalPlatformServices.NetworkAdapter() {
            @Override
            public void sendSync(ServerPlayer player, VitalNetworkPayloads.S2CSyncVitalPayload payload) {
                if (ServerPlayNetworking.canSend(player, VitalNetworkPayloads.S2CSyncVitalPayload.TYPE)) {
                    ServerPlayNetworking.send(player, payload);
                }
            }

            @Override
            public void sendLevelUpToast(ServerPlayer player, VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
                if (ServerPlayNetworking.canSend(player, VitalNetworkPayloads.S2CLevelUpToastPayload.TYPE)) {
                    ServerPlayNetworking.send(player, payload);
                }
            }

            @Override
            public void sendCritSpark(ServerPlayer attacker, Entity target, VitalNetworkPayloads.S2CCritSparkPayload payload) {
                for (ServerPlayer viewer : attacker.serverLevel().players()) {
                    if (viewer.distanceToSqr(target) <= 4096.0d
                            && ServerPlayNetworking.canSend(viewer, VitalNetworkPayloads.S2CCritSparkPayload.TYPE)) {
                        ServerPlayNetworking.send(viewer, payload);
                    }
                }
            }
        });

        ServerPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.C2SLevelUpPayload.TYPE, (payload, context) ->
                context.server().execute(() -> VitalTransactionService.tryLevelUp(context.player())));

        ServerPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.C2SAllocateStatPayload.TYPE, (payload, context) ->
                context.server().execute(() -> VitalTransactionService.tryAllocate(context.player(), payload.statId())));

        ServerPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.C2SRefundStatPayload.TYPE, (payload, context) ->
                context.server().execute(() -> VitalTransactionService.tryRefund(context.player(), payload.statId())));

        ServerPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.C2SRequestSyncPayload.TYPE, (payload, context) ->
                context.server().execute(() -> VitalTransactionService.syncPlayer(context.player())));
    }
}
