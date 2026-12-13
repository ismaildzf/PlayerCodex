package com.veno.playercodex.neoforge.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.veno.playercodex.client.PlayerCodexClientInit;
import com.veno.playercodex.client.gui.InventoryCrestWidget;
import com.veno.playercodex.client.gui.VitalCodexScreen;
import com.veno.playercodex.client.platform.VitalClientServices;
import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.network.VitalNetworkPayloads;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.ConnectionProtocol;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.registration.NetworkRegistry;

public final class PlayerCodexNeoForgeClient {
    private static KeyMapping openCodexKey;

    private PlayerCodexNeoForgeClient() {}

    public static void init(IEventBus modBus) {
        PlayerCodexClientInit.init();

        VitalClientServices.registerNetwork(new VitalClientServices.ClientNetworkSender() {
            @Override
            public void requestSync() {
                if (canSendPlay()) {
                    PacketDistributor.sendToServer(new VitalNetworkPayloads.C2SRequestSyncPayload());
                }
            }

            @Override
            public void sendLevelUp() {
                if (canSendPlay()) {
                    PacketDistributor.sendToServer(new VitalNetworkPayloads.C2SLevelUpPayload());
                }
            }

            @Override
            public void sendAllocate(String statId) {
                if (canSendPlay()) {
                    PacketDistributor.sendToServer(new VitalNetworkPayloads.C2SAllocateStatPayload(statId));
                }
            }

            @Override
            public void sendRefund(String statId) {
                if (canSendPlay()) {
                    PacketDistributor.sendToServer(new VitalNetworkPayloads.C2SRefundStatPayload(statId));
                }
            }
        });

        modBus.addListener(PlayerCodexNeoForgeClient::onRegisterKeyMappings);
        NeoForge.EVENT_BUS.addListener(PlayerCodexNeoForgeClient::onClientTick);
        NeoForge.EVENT_BUS.addListener(PlayerCodexNeoForgeClient::onScreenInitPost);
        NeoForge.EVENT_BUS.addListener(PlayerCodexNeoForgeClient::onLoggingOut);
    }

    private static boolean canSendPlay() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.getSingleplayerServer() != null) {
            return true;
        }
        ClientPacketListener listener = mc.getConnection();
        return listener != null && NetworkRegistry.hasChannel(
                listener.getConnection(),
                ConnectionProtocol.PLAY,
                VitalNetworkPayloads.C2SRequestSyncPayload.TYPE.id()
        );
    }

    private static void onRegisterKeyMappings(RegisterKeyMappingsEvent event) {
        openCodexKey = new KeyMapping(
                "key.playercodex.open_codex",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                "category.playercodex"
        );
        event.register(openCodexKey);
    }

    private static void onClientTick(ClientTickEvent.Post event) {
        if (openCodexKey == null) {
            return;
        }
        Minecraft client = Minecraft.getInstance();
        while (openCodexKey.consumeClick()) {
            if (client.player != null) {
                if (client.screen instanceof VitalCodexScreen) {
                    client.setScreen(null);
                } else if (client.screen == null) {
                    client.setScreen(new VitalCodexScreen(null));
                }
            }
        }
    }

    private static void onScreenInitPost(ScreenEvent.Init.Post event) {
        if (!VitalConfig.get().clientUi.showInventoryButton) {
            return;
        }
        if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
            AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) event.getScreen();
            event.addListener(new InventoryCrestWidget(containerScreen));
            VitalClientServices.network().requestSync();
        }
    }

    private static void onLoggingOut(ClientPlayerNetworkEvent.LoggingOut event) {
        ClientVitalCache.clear();
    }
}
