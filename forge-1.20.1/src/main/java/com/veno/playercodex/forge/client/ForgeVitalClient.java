package com.veno.playercodex.forge.client;

import com.mojang.blaze3d.platform.InputConstants;
import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.client.gui.InventoryCrestWidget;
import com.veno.playercodex.client.gui.VitalCodexScreen;
import com.veno.playercodex.client.platform.VitalClientServices;
import com.veno.playercodex.client.state.ClientVitalCache;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.forge.PlayerCodexForge;
import com.veno.playercodex.forge.net.ForgeVitalPackets;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraftforge.client.event.ClientPlayerNetworkEvent;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;

public final class ForgeVitalClient {
    private static KeyMapping openCodexKey;

    private ForgeVitalClient() {}

    public static void init(IEventBus modBus) {
        VitalClientServices.registerNetwork(new VitalClientServices.ClientNetworkSender() {
            @Override
            public void requestSync() {
                if (canSend()) {
                    PlayerCodexForge.CHANNEL.sendToServer(new ForgeVitalPackets.C2SRequestSyncMsg());
                }
            }

            @Override
            public void sendLevelUp() {
                if (canSend()) {
                    PlayerCodexForge.CHANNEL.sendToServer(new ForgeVitalPackets.C2SLevelUpMsg());
                }
            }

            @Override
            public void sendAllocate(String statId) {
                if (canSend()) {
                    PlayerCodexForge.CHANNEL.sendToServer(new ForgeVitalPackets.C2SAllocateMsg(statId));
                }
            }

            @Override
            public void sendRefund(String statId) {
                if (canSend()) {
                    PlayerCodexForge.CHANNEL.sendToServer(new ForgeVitalPackets.C2SRefundMsg(statId));
                }
            }
        });

        modBus.addListener(ForgeVitalClient::onRegisterKeys);
        MinecraftForge.EVENT_BUS.register(ForgeClientEvents.class);
        PlayerCodexConstants.LOGGER.info("PlayerCodex Forge 1.20.1 client initialized (Full Codex UI).");
    }

    private static boolean canSend() {
        Minecraft mc = Minecraft.getInstance();
        return mc.getConnection() != null && PlayerCodexForge.CHANNEL.isRemotePresent(mc.getConnection().getConnection());
    }

    private static void onRegisterKeys(RegisterKeyMappingsEvent event) {
        openCodexKey = new KeyMapping(
                "key.playercodex.open_codex",
                InputConstants.Type.KEYSYM,
                InputConstants.UNKNOWN.getValue(),
                "category.playercodex"
        );
        event.register(openCodexKey);
    }

    public static final class ForgeClientEvents {
        private ForgeClientEvents() {}

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END || openCodexKey == null) {
                return;
            }
            Minecraft mc = Minecraft.getInstance();
            while (openCodexKey.consumeClick()) {
                if (mc.player != null) {
                    if (mc.screen instanceof VitalCodexScreen) {
                        mc.setScreen(null);
                    } else if (mc.screen == null) {
                        mc.setScreen(new VitalCodexScreen(null));
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onScreenInit(ScreenEvent.Init.Post event) {
            if (!VitalConfig.get().clientUi.showInventoryButton) {
                return;
            }
            if (event.getScreen() instanceof InventoryScreen || event.getScreen() instanceof CreativeModeInventoryScreen) {
                AbstractContainerScreen<?> containerScreen = (AbstractContainerScreen<?>) event.getScreen();
                event.addListener(new InventoryCrestWidget(containerScreen));
                VitalClientServices.network().requestSync();
            }
        }

        @SubscribeEvent
        public static void onLogout(ClientPlayerNetworkEvent.LoggingOut event) {
            ClientVitalCache.clear();
        }
    }
}
