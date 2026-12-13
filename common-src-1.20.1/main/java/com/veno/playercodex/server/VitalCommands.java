package com.veno.playercodex.server;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.arguments.IntegerArgumentType;
import com.mojang.brigadier.arguments.StringArgumentType;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import com.veno.playercodex.config.VitalConfig;
import com.veno.playercodex.core.model.PlayerVitalData;
import com.veno.playercodex.core.model.StatDefinition;
import com.veno.playercodex.core.title.DynamicTitleResolver;
import com.veno.playercodex.data.StatRegistry;
import com.veno.playercodex.platform.VitalPlatformServices;
import com.veno.playercodex.xp.VanillaXpLedger;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

public final class VitalCommands {
    private static final SuggestionProvider<CommandSourceStack> STAT_SUGGESTIONS = (ctx, builder) ->
            SharedSuggestionProvider.suggest(StatRegistry.all().stream().map(StatDefinition::id), builder);

    private VitalCommands() {}

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(Commands.literal("playercodex")
                .then(Commands.literal("info")
                        .executes(ctx -> showInfo(ctx.getSource(), ctx.getSource().getPlayerOrException()))
                        .then(Commands.argument("target", EntityArgument.player())
                                .executes(ctx -> showInfo(ctx.getSource(), EntityArgument.getPlayer(ctx, "target")))))
                .then(Commands.literal("levelup")
                        .executes(ctx -> {
                            ServerPlayer player = ctx.getSource().getPlayerOrException();
                            VitalTransactionService.Result res = VitalTransactionService.tryLevelUp(player);
                            if (res.success()) {
                                ctx.getSource().sendSuccess(() -> res.message(), false);
                                return 1;
                            }
                            ctx.getSource().sendFailure(res.message());
                            return 0;
                        }))
                .then(Commands.literal("allocate")
                        .then(Commands.argument("stat", StringArgumentType.word())
                                .suggests(STAT_SUGGESTIONS)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String stat = StringArgumentType.getString(ctx, "stat");
                                    VitalTransactionService.Result res = VitalTransactionService.tryAllocate(player, stat);
                                    if (res.success()) {
                                        ctx.getSource().sendSuccess(() -> res.message(), false);
                                        return 1;
                                    }
                                    ctx.getSource().sendFailure(res.message());
                                    return 0;
                                })))
                .then(Commands.literal("refund")
                        .then(Commands.argument("stat", StringArgumentType.word())
                                .suggests(STAT_SUGGESTIONS)
                                .executes(ctx -> {
                                    ServerPlayer player = ctx.getSource().getPlayerOrException();
                                    String stat = StringArgumentType.getString(ctx, "stat");
                                    VitalTransactionService.Result res = VitalTransactionService.tryRefund(player, stat);
                                    if (res.success()) {
                                        ctx.getSource().sendSuccess(() -> res.message(), false);
                                        return 1;
                                    }
                                    ctx.getSource().sendFailure(res.message());
                                    return 0;
                                })))
                .then(Commands.literal("admin")
                        .requires(src -> src.hasPermission(2))
                        .then(Commands.literal("reset")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .executes(ctx -> {
                                            ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                            VitalTransactionService.adminReset(target);
                                            ctx.getSource().sendSuccess(() -> Component.translatable(
                                                    "command.playercodex.admin.reset", target.getDisplayName()
                                            ), true);
                                            return 1;
                                        })))
                        .then(Commands.literal("addpoints")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("amount", IntegerArgumentType.integer(1, 1000))
                                                .executes(ctx -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    int amount = IntegerArgumentType.getInteger(ctx, "amount");
                                                    VitalTransactionService.adminAddPoints(target, amount);
                                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                                            "command.playercodex.admin.addpoints", amount, target.getDisplayName()
                                                    ), true);
                                                    return 1;
                                                }))))
                        .then(Commands.literal("setlevel")
                                .then(Commands.argument("target", EntityArgument.player())
                                        .then(Commands.argument("level", IntegerArgumentType.integer(0, 500))
                                                .executes(ctx -> {
                                                    ServerPlayer target = EntityArgument.getPlayer(ctx, "target");
                                                    int level = IntegerArgumentType.getInteger(ctx, "level");
                                                    VitalTransactionService.adminSetLevel(target, level);
                                                    ctx.getSource().sendSuccess(() -> Component.translatable(
                                                            "command.playercodex.admin.setlevel", target.getDisplayName(), level
                                                    ), true);
                                                    return 1;
                                                })))))
        );
    }

    private static int showInfo(CommandSourceStack source, ServerPlayer target) {
        PlayerVitalData data = VitalPlatformServices.persistence().getData(target);
        String titleKey = DynamicTitleResolver.resolveTitleKey(data);
        long currentXp = VanillaXpLedger.getExactPoints(target);
        long nextCost = VitalConfig.xpCostForNextLevel(data.rpgLevel());

        source.sendSuccess(() -> Component.translatable("command.playercodex.info.header", target.getDisplayName()), false);
        source.sendSuccess(() -> Component.translatable(
                "command.playercodex.info.summary",
                data.rpgLevel(),
                Component.translatable(titleKey),
                data.unspentPoints(),
                data.refundPoints()
        ), false);
        source.sendSuccess(() -> Component.translatable("command.playercodex.info.xp", currentXp, nextCost), false);
        for (StatDefinition stat : StatRegistry.all()) {
            int val = data.statLevel(stat.id());
            source.sendSuccess(() -> Component.translatable(
                    "command.playercodex.info.stat_line",
                    Component.translatable(stat.translationKey()),
                    val,
                    stat.maxLevel()
            ), false);
        }
        return 1;
    }
}
