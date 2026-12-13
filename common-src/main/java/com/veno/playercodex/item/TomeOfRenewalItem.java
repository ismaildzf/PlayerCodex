package com.veno.playercodex.item;

import com.veno.playercodex.server.VitalTransactionService;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;

import java.util.List;

/**
 * Respec item: refunds all spent PlayerCodex stat points back into unspent points
 * while preserving RPG level and enforcing a configurable server cooldown.
 */
public class TomeOfRenewalItem extends Item {
    public TomeOfRenewalItem() {
        super(new Item.Properties().stacksTo(16).rarity(Rarity.RARE));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide) {
            return InteractionResultHolder.sidedSuccess(stack, true);
        }
        if (player instanceof ServerPlayer serverPlayer) {
            VitalTransactionService.Result res = VitalTransactionService.tryUseTomeOfRenewal(serverPlayer, stack);
            serverPlayer.displayClientMessage(res.message(), true);
            return res.success()
                    ? InteractionResultHolder.consume(stack)
                    : InteractionResultHolder.fail(stack);
        }
        return InteractionResultHolder.pass(stack);
    }

    @Override
    public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.playercodex.tome_of_renewal.tooltip").withStyle(ChatFormatting.GRAY));
    }
}
