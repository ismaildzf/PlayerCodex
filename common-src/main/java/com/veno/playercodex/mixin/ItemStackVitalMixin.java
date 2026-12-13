package com.veno.playercodex.mixin;

import com.veno.playercodex.server.VitalGameplayHooks;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.function.Consumer;

@Mixin(ItemStack.class)
public abstract class ItemStackVitalMixin {

    @Inject(
            method = "hurtAndBreak(ILnet/minecraft/server/level/ServerLevel;Lnet/minecraft/server/level/ServerPlayer;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private void playercodex$travelerStarDurabilitySave(
            int amount,
            ServerLevel level,
            ServerPlayer player,
            Consumer<Item> onBreak,
            CallbackInfo ci
    ) {
        if (amount > 0 && player != null && VitalGameplayHooks.shouldSaveDurability(player)) {
            ci.cancel();
        }
    }
}
