package com.veno.playercodex.server;

import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.math.VanillaXpMath;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.perk.VitalPerkCalculator;
import com.veno.playercodex.network.VitalNetworkPayloads;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.xp.VanillaXpLedger;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * Server-side gameplay hooks implementing PlayerCodex secondary stat effects and Milestone Perks.
 * Every major mechanic respects server-side VitalConfig toggles.
 */
public final class VitalGameplayHooks {
    private static final int DEEP_BREATH_INTERVAL_TICKS = 60;

    private VitalGameplayHooks() {}

    /**
     * Constitution Milestone (10/20/30): Deep Breath subtle regeneration boost when well-fed.
     */
    public static void onServerTick(MinecraftServer server) {
        if (!VitalConfig.get().gameplay.enableMilestonePerks) {
            return;
        }
        if ((server.getTickCount() % DEEP_BREATH_INTERVAL_TICKS) != 0) {
            return;
        }
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (!player.isAlive() || player.isSpectator()) {
                continue;
            }
            if (player.getFoodData().getFoodLevel() < 18 || player.getHealth() >= player.getMaxHealth()) {
                continue;
            }
            PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
            float bonusHeal = VitalPerkCalculator.deepBreathHealAmount(data.statLevel("constitution"));
            if (bonusHeal > 0.0f) {
                player.heal(bonusHeal);
            }
        }
    }

    /**
     * Dexterity Milestone (10/20/30): Cat Step fall damage multiplier.
     */
    public static float modifyFallDamageMultiplier(LivingEntity entity, float originalMultiplier) {
        if (!VitalConfig.get().gameplay.enableMilestonePerks) {
            return originalMultiplier;
        }
        if (entity.level().isClientSide || !(entity instanceof ServerPlayer player)) {
            return originalMultiplier;
        }
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        float mult = VitalPerkCalculator.fallDamageMultiplier(data.statLevel("dexterity"));
        return originalMultiplier * mult;
    }

    /**
     * Combat hooks:
     * - Dexterity: +1.5% projectile damage per point.
     * - Luck + Strength: RPG Critical Strike chance, crit multiplier, Heavy Blow knockback, and client-only crit sparks.
     */
    public static float modifyIncomingDamage(LivingEntity target, DamageSource source, float amount) {
        if (target.level().isClientSide || amount <= 0.0f) {
            return amount;
        }
        if (!(source.getEntity() instanceof ServerPlayer attacker)) {
            return amount;
        }
        if (attacker == target) {
            return amount;
        }

        VitalConfig.Data cfg = VitalConfig.get();
        PlayerVitalData data = VitalPlatformServices.persistence().getData(attacker);

        if (source.is(DamageTypeTags.IS_PROJECTILE)) {
            if (!cfg.gameplay.enableProjectileBonus) {
                return amount;
            }
            int dex = data.statLevel("dexterity");
            if (dex > 0) {
                return amount * VitalPerkCalculator.projectileDamageMultiplier(dex);
            }
            return amount;
        }

        if (cfg.gameplay.enableCritSystem && source.getDirectEntity() == attacker) {
            int luck = data.statLevel("luck");
            int str = data.statLevel("strength");
            float critChance = VitalPerkCalculator.effectiveRpgCritChance(luck, str);
            if (critChance > 0.0f && attacker.getRandom().nextFloat() < critChance) {
                float critMult = VitalPerkCalculator.critDamageMultiplier(str);
                if (cfg.gameplay.enableMilestonePerks) {
                    double heavyBlow = VitalPerkCalculator.heavyBlowKnockbackImpulse(str);
                    if (heavyBlow > 0.0d) {
                        float yawRad = attacker.getYRot() * ((float) Math.PI / 180.0f);
                        target.knockback(heavyBlow, Mth.sin(yawRad), -Mth.cos(yawRad));
                    }
                }
                if (cfg.effects.enableCritSparks) {
                    VitalPlatformServices.network().sendCritSpark(
                            attacker,
                            target,
                            new VitalNetworkPayloads.S2CCritSparkPayload(
                                    target.getX(),
                                    target.getY() + target.getBbHeight() * 0.65d,
                                    target.getZ()
                            )
                    );
                }
                return amount * critMult;
            }
        }

        return amount;
    }

    /**
     * Intelligence passive: shortens harmful status effect duration (capped safely at 45% reduction).
     */
    public static MobEffectInstance modifyHarmfulEffect(LivingEntity entity, MobEffectInstance effect) {
        if (!VitalConfig.get().gameplay.enableHarmfulEffectReduction) {
            return effect;
        }
        if (entity.level().isClientSide || !(entity instanceof ServerPlayer player)) {
            return effect;
        }
        if (effect == null || effect.isInfiniteDuration() || effect.getDuration() <= 40) {
            return effect;
        }
        if (effect.getEffect().value().isBeneficial()) {
            return effect;
        }
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        int intel = data.statLevel("intelligence");
        if (intel <= 0) {
            return effect;
        }
        float mult = VitalPerkCalculator.harmfulEffectDurationMultiplier(intel);
        if (mult >= 0.999f) {
            return effect;
        }
        int reducedDuration = Math.max(40, Math.round(effect.getDuration() * mult));
        return new MobEffectInstance(
                effect.getEffect(),
                reducedDuration,
                effect.getAmplifier(),
                effect.isAmbient(),
                effect.isVisible(),
                effect.showIcon()
        );
    }

    /**
     * Intelligence Milestone (10/20/30): World Insight partial XP refund when taking an item from an Anvil.
     */
    public static void onAnvilTake(Player player, int levelCost) {
        VitalConfig.Gameplay gp = VitalConfig.get().gameplay;
        if (!gp.enableMilestonePerks || !gp.enableAnvilXpRefund) {
            return;
        }
        if (player.level().isClientSide || !(player instanceof ServerPlayer serverPlayer) || levelCost <= 0) {
            return;
        }
        if (serverPlayer.getAbilities().instabuild) {
            return;
        }
        PlayerVitalData data = VitalPlatformServices.persistence().getData(serverPlayer);
        int intel = data.statLevel("intelligence");
        long actualSpentPoints = VanillaXpMath.xpSpentForAnvilLevels(
                serverPlayer.experienceLevel,
                serverPlayer.experienceProgress,
                levelCost
        );
        long refundPoints = VitalPerkCalculator.anvilXpRefundPoints(actualSpentPoints, intel);
        if (refundPoints > 0L) {
            long current = VanillaXpLedger.getExactPoints(serverPlayer);
            VanillaXpLedger.setExactPoints(serverPlayer, current + refundPoints);
            VitalTransactionService.syncPlayer(serverPlayer);
        }
    }

    /**
     * Luck Milestone (10/20/30): Traveler's Star chance to preserve tool/weapon durability.
     */
    public static boolean shouldSaveDurability(ServerPlayer player) {
        VitalConfig.Gameplay gp = VitalConfig.get().gameplay;
        if (!gp.enableMilestonePerks || !gp.enableDurabilitySave) {
            return false;
        }
        if (player == null) {
            return false;
        }
        PlayerVitalData data = VitalPlatformServices.persistence().getData(player);
        float chance = VitalPerkCalculator.durabilitySaveChance(data.statLevel("luck"));
        return chance > 0.0f && player.getRandom().nextFloat() < chance;
    }
}
