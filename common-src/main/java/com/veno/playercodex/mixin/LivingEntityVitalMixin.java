package com.veno.playercodex.mixin;

import com.veno.playercodex.server.VitalGameplayHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityVitalMixin {

    @ModifyVariable(
            method = "causeFallDamage(FFLnet/minecraft/world/damagesource/DamageSource;)Z",
            at = @At("HEAD"),
            ordinal = 1,
            argsOnly = true
    )
    private float playercodex$modifyFallDamageMultiplier(float damageMultiplier) {
        return VitalGameplayHooks.modifyFallDamageMultiplier((LivingEntity) (Object) this, damageMultiplier);
    }

    @ModifyVariable(
            method = "hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z",
            at = @At("HEAD"),
            ordinal = 0,
            argsOnly = true
    )
    private float playercodex$modifyIncomingDamage(float amount, DamageSource source) {
        return VitalGameplayHooks.modifyIncomingDamage((LivingEntity) (Object) this, source, amount);
    }

    @ModifyVariable(
            method = "addEffect(Lnet/minecraft/world/effect/MobEffectInstance;Lnet/minecraft/world/entity/Entity;)Z",
            at = @At("HEAD"),
            ordinal = 0,
            argsOnly = true
    )
    private MobEffectInstance playercodex$modifyHarmfulEffect(MobEffectInstance effectInstance) {
        return VitalGameplayHooks.modifyHarmfulEffect((LivingEntity) (Object) this, effectInstance);
    }
}
