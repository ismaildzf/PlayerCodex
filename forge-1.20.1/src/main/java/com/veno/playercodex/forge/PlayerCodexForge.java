package com.veno.playercodex.forge;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.data.StatDataLoader;
import com.veno.playercodex.engine.DeterministicAttributeEngine;
import com.veno.playercodex.forge.client.ForgeVitalClient;
import com.veno.playercodex.forge.net.ForgeVitalPackets;
import com.veno.playercodex.item.TomeOfRenewalItem;
import com.veno.playercodex.network.VitalNetworkPayloads;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.server.VitalCommands;
import com.veno.playercodex.server.VitalGameplayHooks;
import com.veno.playercodex.server.VitalTransactionService;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.common.capabilities.RegisterCapabilitiesEvent;
import net.minecraftforge.event.AddReloadListenerEvent;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.RegisterCommandsEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.event.entity.player.AnvilRepairEvent;
import net.minecraftforge.event.entity.player.PlayerDestroyItemEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.DistExecutor;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

@Mod(PlayerCodexConstants.MOD_ID)
public final class PlayerCodexForge {
    private static final String PROTOCOL = "1";

    @SuppressWarnings("removal")
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(PlayerCodexConstants.MOD_ID, "main"),
            () -> PROTOCOL,
            PROTOCOL::equals,
            PROTOCOL::equals
    );

    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, PlayerCodexConstants.MOD_ID);

    public static final RegistryObject<Item> TOME_OF_RENEWAL =
            ITEMS.register("tome_of_renewal", TomeOfRenewalItem::new);

    @SuppressWarnings("removal")
    private static final ResourceLocation CAP_ID = new ResourceLocation(PlayerCodexConstants.MOD_ID, "player_vital_data");

    public PlayerCodexForge() {
        VitalConfig.load(FMLPaths.CONFIGDIR.get());

        IEventBus modBus = FMLJavaModLoadingContext.get().getModEventBus();
        ITEMS.register(modBus);
        modBus.addListener(this::onRegisterCapabilities);
        modBus.addListener(this::onBuildCreativeTab);

        registerMessages();

        VitalPlatformServices.registerPersistence(new VitalPlatformServices.PersistenceAdapter() {
            @Override
            public PlayerVitalData getData(ServerPlayer player) {
                return player.getCapability(PlayerVitalCapability.CAPABILITY)
                        .map(PlayerVitalCapability::getData)
                        .orElseGet(PlayerVitalData::empty);
            }

            @Override
            public void setData(ServerPlayer player, PlayerVitalData data) {
                player.getCapability(PlayerVitalCapability.CAPABILITY).ifPresent(cap -> cap.setData(data));
            }
        });

        VitalPlatformServices.registerNetwork(new VitalPlatformServices.NetworkAdapter() {
            @Override
            public void sendSync(ServerPlayer player, VitalNetworkPayloads.S2CSyncVitalPayload payload) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ForgeVitalPackets.S2CSyncMsg(payload));
            }

            @Override
            public void sendLevelUpToast(ServerPlayer player, VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
                CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), new ForgeVitalPackets.S2CToastMsg(payload));
            }

            @Override
            public void sendCritSpark(ServerPlayer attacker, Entity target, VitalNetworkPayloads.S2CCritSparkPayload payload) {
                for (ServerPlayer viewer : attacker.getServer().getPlayerList().getPlayers()) {
                    if (viewer.level() == attacker.level() && viewer.distanceToSqr(target) <= 4096.0d) {
                        CHANNEL.send(PacketDistributor.PLAYER.with(() -> viewer), new ForgeVitalPackets.S2CCritSparkMsg(payload));
                    }
                }
            }
        });

        MinecraftForge.EVENT_BUS.register(ForgeEvents.class);

        DistExecutor.unsafeRunWhenOn(Dist.CLIENT, () -> () -> ForgeVitalClient.init(modBus));

        PlayerCodexConstants.LOGGER.info("PlayerCodex Forge 1.20.1 initialized.");
    }

    private void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
        event.register(PlayerVitalCapability.class);
    }

    private void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.TOOLS_AND_UTILITIES) {
            event.accept(TOME_OF_RENEWAL.get());
        }
    }

    private void registerMessages() {
        int id = 0;
        CHANNEL.messageBuilder(ForgeVitalPackets.C2SLevelUpMsg.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ForgeVitalPackets.C2SLevelUpMsg::encode)
                .decoder(ForgeVitalPackets.C2SLevelUpMsg::decode)
                .consumerMainThread(ForgeVitalPackets.C2SLevelUpMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.C2SAllocateMsg.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ForgeVitalPackets.C2SAllocateMsg::encode)
                .decoder(ForgeVitalPackets.C2SAllocateMsg::decode)
                .consumerMainThread(ForgeVitalPackets.C2SAllocateMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.C2SRefundMsg.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ForgeVitalPackets.C2SRefundMsg::encode)
                .decoder(ForgeVitalPackets.C2SRefundMsg::decode)
                .consumerMainThread(ForgeVitalPackets.C2SRefundMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.C2SRequestSyncMsg.class, id++, NetworkDirection.PLAY_TO_SERVER)
                .encoder(ForgeVitalPackets.C2SRequestSyncMsg::encode)
                .decoder(ForgeVitalPackets.C2SRequestSyncMsg::decode)
                .consumerMainThread(ForgeVitalPackets.C2SRequestSyncMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.S2CSyncMsg.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ForgeVitalPackets.S2CSyncMsg::encode)
                .decoder(ForgeVitalPackets.S2CSyncMsg::decode)
                .consumerMainThread(ForgeVitalPackets.S2CSyncMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.S2CToastMsg.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ForgeVitalPackets.S2CToastMsg::encode)
                .decoder(ForgeVitalPackets.S2CToastMsg::decode)
                .consumerMainThread(ForgeVitalPackets.S2CToastMsg::handle)
                .add();
        CHANNEL.messageBuilder(ForgeVitalPackets.S2CCritSparkMsg.class, id++, NetworkDirection.PLAY_TO_CLIENT)
                .encoder(ForgeVitalPackets.S2CCritSparkMsg::encode)
                .decoder(ForgeVitalPackets.S2CCritSparkMsg::decode)
                .consumerMainThread(ForgeVitalPackets.S2CCritSparkMsg::handle)
                .add();
    }

    public static final class ForgeEvents {
        private ForgeEvents() {}

        @SubscribeEvent
        public static void onAttachEntityCaps(AttachCapabilitiesEvent<Entity> event) {
            if (event.getObject() instanceof Player) {
                PlayerVitalCapability provider = new PlayerVitalCapability();
                event.addCapability(CAP_ID, provider);
                event.addListener(provider::invalidate);
            }
        }

        @SubscribeEvent
        public static void onPlayerClone(PlayerEvent.Clone event) {
            if (event.getEntity() instanceof ServerPlayer newPlayer) {
                event.getOriginal().reviveCaps();
                PlayerVitalData copied = event.getOriginal().getCapability(PlayerVitalCapability.CAPABILITY)
                        .map(PlayerVitalCapability::getData)
                        .orElseGet(PlayerVitalData::empty);
                event.getOriginal().invalidateCaps();
                VitalPlatformServices.persistence().setData(newPlayer, copied);
                DeterministicAttributeEngine.HealthSyncMode mode = event.isWasDeath()
                        ? DeterministicAttributeEngine.HealthSyncMode.FULL_HEAL_ON_RESPAWN
                        : DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP;
                DeterministicAttributeEngine.reapplyAll(newPlayer, copied, mode);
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
        public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
                DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
                VitalTransactionService.syncPlayer(player);
            }
        }

        @SubscribeEvent
        public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                VitalTransactionService.clearPlayerSession(player.getUUID());
            }
        }

        @SubscribeEvent
        public static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
            if (event.getEntity() instanceof ServerPlayer player) {
                PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
                DeterministicAttributeEngine.reapplyAll(player, data, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
                VitalTransactionService.syncPlayer(player);
            }
        }

        @SubscribeEvent
        public static void onAddReloadListeners(AddReloadListenerEvent event) {
            event.addListener(new StatDataLoader());
        }

        @SubscribeEvent
        public static void onRegisterCommands(RegisterCommandsEvent event) {
            VitalCommands.register(event.getDispatcher());
        }

        @SubscribeEvent
        public static void onServerTick(TickEvent.ServerTickEvent event) {
            if (event.phase == TickEvent.Phase.END && event.getServer() != null) {
                VitalGameplayHooks.onServerTick(event.getServer());
            }
        }

        @SubscribeEvent
        public static void onLivingFall(LivingFallEvent event) {
            if (!event.getEntity().level().isClientSide) {
                event.setDamageMultiplier(VitalGameplayHooks.modifyFallDamageMultiplier(
                        event.getEntity(), event.getDamageMultiplier()
                ));
            }
        }

        @SubscribeEvent
        public static void onLivingHurt(LivingHurtEvent event) {
            if (!event.getEntity().level().isClientSide) {
                event.setAmount(VitalGameplayHooks.modifyIncomingDamage(
                        event.getEntity(), event.getSource(), event.getAmount()
                ));
            }
        }

        private static final ThreadLocal<Boolean> APPLYING_MODIFIED_EFFECT = ThreadLocal.withInitial(() -> Boolean.FALSE);

        @SubscribeEvent
        public static void onEffectApplicable(MobEffectEvent.Applicable event) {
            if (!event.getEntity().level().isClientSide && !APPLYING_MODIFIED_EFFECT.get()) {
                var modified = VitalGameplayHooks.modifyHarmfulEffect(event.getEntity(), event.getEffectInstance());
                if (modified != event.getEffectInstance() && modified != null) {
                    event.setResult(net.minecraftforge.eventbus.api.Event.Result.DENY);
                    APPLYING_MODIFIED_EFFECT.set(Boolean.TRUE);
                    try {
                        event.getEntity().forceAddEffect(modified, null);
                    } finally {
                        APPLYING_MODIFIED_EFFECT.set(Boolean.FALSE);
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onAnvilRepair(AnvilRepairEvent event) {
            if (event.getEntity() instanceof ServerPlayer player && player.containerMenu instanceof net.minecraft.world.inventory.AnvilMenu anvil) {
                VitalGameplayHooks.onAnvilRepair(player, anvil.getCost());
            }
        }

        @SubscribeEvent
        public static void onItemDestroyed(PlayerDestroyItemEvent event) {
            if (event.getEntity() instanceof ServerPlayer player
                    && event.getHand() != null
                    && !event.getOriginal().isEmpty()
                    && event.getOriginal().isDamageableItem()
                    && player.getItemInHand(event.getHand()).isEmpty()
                    && VitalGameplayHooks.shouldSaveDurability(player)) {
                ItemStack restored = event.getOriginal().copy();
                restored.setCount(1);
                restored.setDamageValue(Math.max(0, restored.getMaxDamage() - 1));
                player.setItemInHand(event.getHand(), restored);
            }
        }
    }
}
