package com.veno.playercodex.mixin;

import com.veno.playercodex.server.VitalGameplayHooks;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AnvilMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AnvilMenu.class)
public abstract class AnvilMenuVitalMixin {
    @Shadow
    @Final
    private DataSlot cost;

    @Unique
    private int playercodex$capturedCost;

    @Inject(
            method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("HEAD")
    )
    private void playercodex$captureAnvilCost(Player player, ItemStack stack, CallbackInfo ci) {
        this.playercodex$capturedCost = this.cost.get();
    }

    @Inject(
            method = "onTake(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/item/ItemStack;)V",
            at = @At("RETURN")
    )
    private void playercodex$refundAnvilInsight(Player player, ItemStack stack, CallbackInfo ci) {
        if (this.playercodex$capturedCost > 0) {
            VitalGameplayHooks.onAnvilTake(player, this.playercodex$capturedCost);
            this.playercodex$capturedCost = 0;
        }
    }
}
