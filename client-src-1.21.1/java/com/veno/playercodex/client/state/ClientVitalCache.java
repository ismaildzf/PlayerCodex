package com.veno.playercodex.client.state;

import com.veno.playercodex.PlayerCodexConstants;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.model.StatDefinitionCodec;
import com.veno.playercodex.data.StatRegistry;
import com.veno.playercodex.network.VitalNetworkPayloads;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.SystemToast;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * Read-only client-side cache synchronized from server S2C packets.
 * Prepares clean state access for the Codex UI, including bundled stat fallback for remote multiplayer clients.
 */
public final class ClientVitalCache {
    private static final List<String> BUNDLED_STATS = List.of(
            "constitution", "strength", "dexterity", "intelligence", "luck"
    );

    private static volatile PlayerVitalData data = PlayerVitalData.empty();
    private static volatile long currentXpPoints = 0L;
    private static volatile long nextLevelCost = 75L;
    private static volatile int maxRpgLevel = 80;
    private static volatile long respecCooldownTicks = 0L;

    private ClientVitalCache() {}

    /**
     * Ensures remote multiplayer clients (where server datapack reload listeners do not run locally)
     * still have the bundled stat definitions loaded for the Codex UI.
     */
    public static void ensureClientStatsLoaded() {
        if (StatRegistry.size() > 0) {
            return;
        }
        List<StatDefinition> fallback = new ArrayList<>();
        for (String name : BUNDLED_STATS) {
            String path = "/data/playercodex/playercodex_stats/" + name + ".json";
            try (InputStream is = ClientVitalCache.class.getResourceAsStream(path)) {
                if (is != null) {
                    String json = new String(is.readAllBytes(), StandardCharsets.UTF_8);
                    fallback.add(StatDefinitionCodec.fromJsonString(json));
                }
            } catch (Exception ex) {
                PlayerCodexConstants.LOGGER.warn("Failed to load bundled client fallback stat {}: {}", name, ex.getMessage());
            }
        }
        if (!fallback.isEmpty()) {
            StatRegistry.replaceAll(fallback);
        }
    }

    public static void handleSync(VitalNetworkPayloads.S2CSyncVitalPayload payload) {
        ensureClientStatsLoaded();
        data = payload.data();
        currentXpPoints = payload.currentXpPoints();
        nextLevelCost = payload.nextLevelCost();
        maxRpgLevel = payload.maxRpgLevel();
        respecCooldownTicks = payload.respecCooldownTicks();
    }

    public static void handleLevelUpToast(VitalNetworkPayloads.S2CLevelUpToastPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && VitalConfig.get().effects.enableLevelUpSound) {
            mc.player.playSound(SoundEvents.PLAYER_LEVELUP, 0.75f, 1.25f);
        }
        Component title = Component.translatable("toast.playercodex.level_up.title", payload.newRpgLevel());
        Component body = payload.earnedRefundPoint()
                ? Component.translatable("toast.playercodex.level_up.body_refund")
                : Component.translatable("toast.playercodex.level_up.body");
        SystemToast.addOrUpdate(mc.getToasts(), SystemToast.SystemToastId.PERIODIC_NOTIFICATION, title, body);
    }

    public static void handleCritSpark(VitalNetworkPayloads.S2CCritSparkPayload payload) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null) {
            return;
        }
        for (int i = 0; i < 10; i++) {
            double ox = (mc.level.random.nextDouble() - 0.5d) * 0.7d;
            double oy = (mc.level.random.nextDouble() - 0.5d) * 0.6d;
            double oz = (mc.level.random.nextDouble() - 0.5d) * 0.7d;
            mc.level.addParticle(
                    ParticleTypes.ENCHANTED_HIT,
                    payload.x() + ox,
                    payload.y() + oy,
                    payload.z() + oz,
                    ox * 0.35d,
                    0.12d + Math.abs(oy) * 0.25d,
                    oz * 0.35d
            );
        }
    }

    public static void clear() {
        data = PlayerVitalData.empty();
        currentXpPoints = 0L;
        nextLevelCost = 75L;
        maxRpgLevel = 80;
        respecCooldownTicks = 0L;
    }

    public static PlayerVitalData data() {
        return data;
    }

    public static long currentXpPoints() {
        return currentXpPoints;
    }

    public static long nextLevelCost() {
        return nextLevelCost;
    }

    public static int maxRpgLevel() {
        return maxRpgLevel;
    }

    public static long respecCooldownTicks() {
        return respecCooldownTicks;
    }
}
