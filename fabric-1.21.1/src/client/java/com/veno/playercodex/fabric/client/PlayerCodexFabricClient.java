package com.veno.playercodex.fabric.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.veno.playercodex.client.PlayerCodexClientInit;
import com.veno.playercodex.client.gui.InventoryCrestWidget;
import com.veno.playercodex.client.gui.VitalCodexScreen;
import com.veno.playercodex.client.platform.VitalClientServices;
import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.network.VitalNetworkPayloads;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;

public final class PlayerCodexFabricClient implements ClientModInitializer {
    private static KeyMapping openCodexKey;

    @Override
    public void onInitializeClient() {
        PlayerCodexClientInit.init();

        VitalClientServices.registerNetwork(new VitalClientServices.ClientNetworkSender() {
            @Override
            public void requestSync() {
                if (ClientPlayNetworking.canSend(VitalNetworkPayloads.C2SRequestSyncPayload.TYPE)) {
                    ClientPlayNetworking.send(new VitalNetworkPayloads.C2SRequestSyncPayload());
                }
            }

            @Override
            public void sendLevelUp() {
                if (ClientPlayNetworking.canSend(VitalNetworkPayloads.C2SLevelUpPayload.TYPE)) {
                    ClientPlayNetworking.send(new VitalNetworkPayloads.C2SLevelUpPayload());
                }
            }

            @Override
            public void sendAllocate(String statId) {
                if (ClientPlayNetworking.canSend(VitalNetworkPayloads.C2SAllocateStatPayload.TYPE)) {
                    ClientPlayNetworking.send(new VitalNetworkPayloads.C2SAllocateStatPayload(statId));
                }
            }

            @Override
            public void sendRefund(String statId) {
                if (ClientPlayNetworking.canSend(VitalNetworkPayloads.C2SRefundStatPayload.TYPE)) {
                    ClientPlayNetworking.send(new VitalNetworkPayloads.C2SRefundStatPayload(statId));
                }
            }
        });

        openCodexKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.playercodex.open_codex",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                "category.playercodex"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openCodexKey.consumeClick()) {
                if (client.player != null) {
                    if (client.screen instanceof VitalCodexScreen) {
                        client.setScreen(null);
                    } else if (client.screen == null) {
                        client.setScreen(new VitalCodexScreen(null));
                    }
                }
            }
        });

        ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
            if (!VitalConfig.get().clientUi.showInventoryButton) {
                return;
            }
            if (screen instanceof InventoryScreen || screen instanceof CreativeModeInventoryScreen) {
                AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) screen;
                Screens.getButtons(screen).add(new InventoryCrestWidget(containerScreen));
                VitalClientServices.network().requestSync();
            }
        });

        ClientPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.S2CSyncVitalPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientVitalCache.handleSync(payload)));

        ClientPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.S2CLevelUpToastPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientVitalCache.handleLevelUpToast(payload)));

        ClientPlayNetworking.registerGlobalReceiver(VitalNetworkPayloads.S2CCritSparkPayload.TYPE, (payload, context) ->
                context.client().execute(() -> ClientVitalCache.handleCritSpark(payload)));

        ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> ClientVitalCache.clear());
    }
}
