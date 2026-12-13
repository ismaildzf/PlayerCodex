package com.veno.playercodex.server;

import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.model.StatMilestone;
import com.veno.playercodex.data.StatRegistry;
import com.veno.playercodex.engine.DeterministicAttributeEngine;
import com.veno.playercodex.network.VitalNetworkPayloads;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.xp.VanillaXpLedger;
import net.minecraft.ChatFormatting;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

/**
 * 100% server-authoritative transaction gate for level-ups, stat allocations,
 * single-point refunds, Tome of Renewal full resets, and state synchronization.
 * Uses only version-stable Vanilla SoundEvents and ParticleTypes so porting stays effortless.
 */
public final class VitalTransactionService {
    private static final long COOLDOWN_TICKS = 4L;
    private static final Map<UUID, Long> LAST_TRANSACTION_TICK = new ConcurrentHashMap<>();
    private static final Map<UUID, Long> LAST_RESPEC_TICK = new ConcurrentHashMap<>();

    private VitalTransactionService() {}

    public record Result(boolean success, Component message) {}

    public static void clearPlayerSession(UUID playerId) {
        LAST_TRANSACTION_TICK.remove(playerId);
        LAST_RESPEC_TICK.remove(playerId);
    }

    public static long getRemainingRespecCooldownTicks(ServerPlayer player) {
        int cooldownSec = VitalConfig.get().gameplay.respecCooldownSeconds;
        if (cooldownSec <= 0) {
            return 0L;
        }
        Long last = LAST_RESPEC_TICK.get(player.getUUID());
        if (last == null) {
            return 0L;
        }
        long now = player.serverLevel().getGameTime();
        if (now < last) {
            LAST_RESPEC_TICK.remove(player.getUUID());
            return 0L;
        }
        long cooldownTicks = cooldownSec * 20L;
        long elapsed = now - last;
        return Math.max(0L, cooldownTicks - elapsed);
    }

    public static void syncPlayer(ServerPlayer player) {
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        long currentXp = VanillaXpLedger.getExactPoints(player);
        long nextCost = VitalConfig.xpCostForNextLevel(data.rpgLevel());
        int maxLevel = VitalConfig.get().progression.maxRpgLevel;
        long respecRemaining = getRemainingRespecCooldownTicks(player);
        VitalPlatformServices.network().sendSync(
                player,
                new VitalNetworkPayloads.S2CSyncVitalPayload(data, currentXp, nextCost, maxLevel, respecRemaining)
        );
    }

    private static boolean checkAndStampCooldown(ServerPlayer player) {
        long now = player.serverLevel().getGameTime();
        Long last = LAST_TRANSACTION_TICK.get(player.getUUID());
        if (last != null && (now - last) < COOLDOWN_TICKS && now >= last) {
            return false;
        }
        LAST_TRANSACTION_TICK.put(player.getUUID(), now);
        return true;
    }

    public static Result tryLevelUp(ServerPlayer player) {
        if (!checkAndStampCooldown(player)) {
            return new Result(false, Component.translatable("command.playercodex.levelup.cooldown"));
        }
        VitalConfig.Data cfg = VitalConfig.get();
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        int maxLevel = cfg.progression.maxRpgLevel;
        if (data.rpgLevel() >= maxLevel) {
            return new Result(false, Component.translatable("command.playercodex.levelup.max_level", maxLevel));
        }

        long cost = VitalConfig.xpCostForNextLevel(data.rpgLevel());
        long currentXp = VanillaXpLedger.getExactPoints(player);
        if (currentXp < cost || !VanillaXpLedger.tryDeductPoints(player, cost)) {
            return new Result(false, Component.translatable("command.playercodex.levelup.not_enough_xp", currentXp, cost));
        }

        int newLevel = data.rpgLevel() + 1;
        boolean earnedRefund = VitalConfig.grantsRefundPointOnLevel(newLevel);
        int pointsGranted = cfg.progression.pointsPerLevel;
        PlayerVitalData updated = data.withLevelUp(newLevel, pointsGranted, earnedRefund ? 1 : 0);
        VitalPlatformServices.persistence().setData(player, updated);
        syncPlayer(player);

        if (cfg.effects.enableLevelUpParticles) {
            ServerLevel level = player.serverLevel();
            level.sendParticles(ParticleTypes.HAPPY_VILLAGER,
                    player.getX(), player.getY() + 1.0d, player.getZ(),
                    12, 0.45d, 0.55d, 0.45d, 0.05d);
            level.sendParticles(ParticleTypes.ENCHANT,
                    player.getX(), player.getY() + 1.2d, player.getZ(),
                    10, 0.35d, 0.45d, 0.35d, 0.25d);
        }

        VitalPlatformServices.network().sendLevelUpToast(
                player,
                new VitalNetworkPayloads.S2CLevelUpToastPayload(newLevel, updated.unspentPoints(), earnedRefund)
        );
        return new Result(true, Component.translatable("command.playercodex.levelup.success", newLevel));
    }

    public static Result tryAllocate(ServerPlayer player, String statId) {
        if (!checkAndStampCooldown(player)) {
            return new Result(false, Component.translatable("command.playercodex.levelup.cooldown"));
        }
        Optional<StatDefinition> statOpt = StatRegistry.get(statId);
        if (statOpt.isEmpty()) {
            return new Result(false, Component.translatable("command.playercodex.allocate.unknown", statId));
        }
        StatDefinition stat = statOpt.get();
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        if (data.unspentPoints() <= 0) {
            return new Result(false, Component.translatable("command.playercodex.allocate.no_points"));
        }
        int current = data.statLevel(stat.id());
        if (current >= stat.maxLevel()) {
            return new Result(false, Component.translatable(
                    "command.playercodex.allocate.maxed",
                    Component.translatable(stat.translationKey()),
                    stat.maxLevel()
            ));
        }

        int next = current + 1;
        PlayerVitalData updated = data.withStatAllocated(stat.id(), next);
        VitalPlatformServices.persistence().setData(player, updated);
        DeterministicAttributeEngine.reapplyAll(player, updated, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
        syncPlayer(player);

        playAllocateFeedback(player, stat, current, next);

        return new Result(true, Component.translatable(
                "command.playercodex.allocate.success",
                Component.translatable(stat.translationKey()),
                next,
                stat.maxLevel()
        ));
    }

    private static void playAllocateFeedback(ServerPlayer player, StatDefinition stat, int prevLevel, int nextLevel) {
        VitalConfig.Data cfg = VitalConfig.get();
        ServerLevel level = player.serverLevel();

        StatMilestone newlyUnlocked = null;
        if (cfg.gameplay.enableMilestonePerks) {
            for (StatMilestone m : stat.milestones()) {
                if (m.requiredLevel() > prevLevel && m.requiredLevel() <= nextLevel) {
                    newlyUnlocked = m;
                }
            }
        }

        if (newlyUnlocked != null && cfg.effects.enableMilestoneUnlockEffects) {
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.UI_TOAST_CHALLENGE_COMPLETE,
                    SoundSource.PLAYERS,
                    0.65f,
                    1.12f
            );
            level.sendParticles(
                    ParticleTypes.TOTEM_OF_UNDYING,
                    player.getX(),
                    player.getY() + 1.0d,
                    player.getZ(),
                    16,
                    0.45d,
                    0.55d,
                    0.45d,
                    0.15d
            );
            player.displayClientMessage(
                    Component.translatable(
                            "actionbar.playercodex.milestone_unlocked",
                            Component.translatable(newlyUnlocked.translationKey())
                    ).withStyle(ChatFormatting.GOLD),
                    true
            );
        } else if (cfg.effects.enableStatAllocateSound) {
            float pitch = 0.90f + Math.min(0.45f, nextLevel * 0.01f);
            level.playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.45f,
                    pitch
            );
        }
    }

    public static Result tryRefund(ServerPlayer player, String statId) {
        if (!checkAndStampCooldown(player)) {
            return new Result(false, Component.translatable("command.playercodex.levelup.cooldown"));
        }
        Optional<StatDefinition> statOpt = StatRegistry.get(statId);
        if (statOpt.isEmpty()) {
            return new Result(false, Component.translatable("command.playercodex.allocate.unknown", statId));
        }
        StatDefinition stat = statOpt.get();
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        if (data.refundPoints() <= 0) {
            return new Result(false, Component.translatable("command.playercodex.refund.no_refunds"));
        }
        int current = data.statLevel(stat.id());
        if (current <= 0) {
            return new Result(false, Component.translatable(
                    "command.playercodex.refund.already_zero",
                    Component.translatable(stat.translationKey())
            ));
        }

        int next = current - 1;
        PlayerVitalData updated = data.withStatRefunded(stat.id(), next);
        VitalPlatformServices.persistence().setData(player, updated);
        DeterministicAttributeEngine.reapplyAll(player, updated, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
        syncPlayer(player);

        if (VitalConfig.get().effects.enableStatAllocateSound) {
            player.serverLevel().playSound(
                    null,
                    player.getX(),
                    player.getY(),
                    player.getZ(),
                    SoundEvents.EXPERIENCE_ORB_PICKUP,
                    SoundSource.PLAYERS,
                    0.35f,
                    0.65f
            );
        }

        return new Result(true, Component.translatable(
                "command.playercodex.refund.success",
                Component.translatable(stat.translationKey()),
                next,
                updated.refundPoints()
        ));
    }

    public static Result tryUseTomeOfRenewal(ServerPlayer player, ItemStack stack) {
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        int refundedPoints = data.totalSpentPoints();
        if (refundedPoints <= 0) {
            return new Result(false, Component.translatable("item.playercodex.tome_of_renewal.nothing_to_reset"));
        }
        long remainingTicks = getRemainingRespecCooldownTicks(player);
        if (remainingTicks > 0L) {
            long seconds = (remainingTicks + 19L) / 20L;
            return new Result(false, Component.translatable("item.playercodex.tome_of_renewal.cooldown", seconds));
        }

        PlayerVitalData reset = data.withAllStatsReset();
        VitalPlatformServices.persistence().setData(player, reset);
        LAST_RESPEC_TICK.put(player.getUUID(), player.serverLevel().getGameTime());

        if (!player.getAbilities().instabuild) {
            stack.shrink(1);
        }

        DeterministicAttributeEngine.reapplyAll(player, reset, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
        ServerLevel level = player.serverLevel();
        level.playSound(
                null,
                player.getX(),
                player.getY(),
                player.getZ(),
                SoundEvents.ENCHANTMENT_TABLE_USE,
                SoundSource.PLAYERS,
                0.85f,
                1.15f
        );
        if (VitalConfig.get().effects.enableLevelUpParticles) {
            level.sendParticles(
                    ParticleTypes.ENCHANT,
                    player.getX(),
                    player.getY() + 1.1d,
                    player.getZ(),
                    20,
                    0.5d,
                    0.6d,
                    0.5d,
                    0.35d
            );
        }
        syncPlayer(player);
        return new Result(true, Component.translatable("item.playercodex.tome_of_renewal.success", refundedPoints));
    }

    public static void adminReset(ServerPlayer target) {
        PlayerVitalData empty = PlayerVitalData.empty();
        VitalPlatformServices.persistence().setData(target, empty);
        DeterministicAttributeEngine.reapplyAll(target, empty, DeterministicAttributeEngine.HealthSyncMode.PRESERVE_AND_CLAMP);
        syncPlayer(target);
    }

    public static void adminAddPoints(ServerPlayer target, int amount) {
        PlayerVitalData current = VitalPlatformServices.persistence().getData(target);
        VitalPlatformServices.persistence().setData(target, current.withAddedPoints(amount));
        syncPlayer(target);
    }

    public static void adminSetLevel(ServerPlayer target, int level) {
        PlayerVitalData current = VitalPlatformServices.persistence().getData(target);
        VitalPlatformServices.persistence().setData(target, current.withSetRpgLevel(level));
        syncPlayer(target);
    }
}
