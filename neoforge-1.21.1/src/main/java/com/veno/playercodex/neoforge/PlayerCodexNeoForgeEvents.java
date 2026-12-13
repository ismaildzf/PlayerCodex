package com.veno.playercodex.neoforge;

import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.data.StatDataLoader;
import com.veno.playercodex.engine.DeterministicAttributeEngine;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.server.VitalCommands;
import com.veno.playercodex.server.VitalGameplayHooks;
import com.veno.playercodex.server.VitalTransactionService;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.RegisterCommandsEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

/**
 * Server/common NeoForge event subscribers (strictly zero client imports).
 * Note: Combat, fall damage, harmful effect reduction, anvil XP refund, and durability save
 * are handled via common playercodex.mixins.json (loaded in neoforge.mods.toml) for exact 1:1 parity with Fabric 1.21.1.
 */
public final class PlayerCodexNeoForgeEvents {
    private PlayerCodexNeoForgeEvents() {}

    @SubscribeEvent
    public static void onAddReloadListeners(AddReloadListenerEvent event) {
        event.addListener(new StatDataLoader());
    }

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        VitalCommands.register(event.getDispatcher());
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        VitalGameplayHooks.onServerTick(event.getServer());
    }

    @SubscribeEvent
    public static void onPlayerLoggedIn(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
            VitalTransactionService.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerLoggedOut(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            VitalTransactionService.clearPlayerSession(player.getUUID());
        }
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            DeterministicAttributeEngine.HealthSyncMode mode = event.isEndConquered()
                    ? DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP
                    : DeterministicAttributeEngine.HealthSyncMode.FULL_HEAL_ON_RESPAWN;
            DeterministicAttributeEngine.reapplyAll(player, data, mode);
            VitalTransactionService.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
            VitalTransactionService.syncPlayer(player);
        }
    }

    @SubscribeEvent
    public static void onDatapackSync(OnDatapackSyncEvent event) {
        if (event.getPlayer() == null) {
            for (ServerPlayer player : event.getPlayerList().getPlayers()) {
                PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
                DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
                VitalTransactionService.syncPlayer(player);
            }
        }
    }
}
