package com.whosepack.command;

import com.mojang.brigadier.CommandDispatcher;
import com.whosepack.game.RandomInventoryService;
import com.whosepack.game.WhosePackState;
import com.whosepack.net.WhosePackNetworking;
import net.minecraft.server.command.CommandManager;
import net.minecraft.server.command.ServerCommandSource;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

public final class WhosePackCommand {
    private WhosePackCommand() {
    }

    public static void register(CommandDispatcher<ServerCommandSource> dispatcher) {
        dispatcher.register(CommandManager.literal("whosepack")
                .requires(source -> source.hasPermissionLevel(2))
                .then(CommandManager.literal("start").executes(context -> {
                    WhosePackState.setEnabled(true);
                    context.getSource().getServer().getPlayerManager().broadcast(Text.literal("§a[WhosePack] 游戏已开始，按 E 随机开启玩家背包！"), false);
                    return 1;
                }))
                .then(CommandManager.literal("stop").executes(context -> {
                    WhosePackState.setEnabled(false);
                    context.getSource().getServer().getPlayerManager().broadcast(Text.literal("§c[WhosePack] 游戏已结束。"), false);
                    return 1;
                }))
                .then(CommandManager.literal("status").executes(context -> {
                    boolean enabled = WhosePackState.isEnabled();
                    boolean debug = WhosePackState.isDebug();
                    context.getSource().sendFeedback(() -> Text.literal("[WhosePack] 当前状态: " + (enabled ? "运行中" : "已停止") + " | debug: " + (debug ? "开" : "关")), false);
                    return enabled ? 1 : 0;
                }))
                .then(CommandManager.literal("force").executes(context -> {
                    ServerPlayerEntity player;
                    try {
                        player = context.getSource().getPlayerOrThrow();
                    } catch (com.mojang.brigadier.exceptions.CommandSyntaxException e) {
                        context.getSource().sendError(Text.literal("该命令只能由玩家执行"));
                        return 0;
                    }
                    RandomInventoryService.openRandomInventoryFor(player, "force_command");
                    return 1;
                }))
                .then(CommandManager.literal("diag").executes(context -> {
                    StringBuilder builder = new StringBuilder("[WhosePack] 客户端模组在线状态: ");
                    var players = context.getSource().getServer().getPlayerManager().getPlayerList();
                    if (players.isEmpty()) {
                        context.getSource().sendFeedback(() -> Text.literal("[WhosePack] 当前无在线玩家"), false);
                        return 0;
                    }

                    for (int i = 0; i < players.size(); i++) {
                        ServerPlayerEntity player = players.get(i);
                        builder.append(player.getName().getString())
                                .append("=")
                                .append(WhosePackNetworking.hasClientMod(player.getUuid()) ? "mod" : "vanilla?");
                        if (i < players.size() - 1) {
                            builder.append(", ");
                        }
                    }
                    context.getSource().sendFeedback(() -> Text.literal(builder.toString()), false);
                    return 1;
                }))
                .then(CommandManager.literal("debug")
                        .then(CommandManager.literal("on").executes(context -> {
                            WhosePackState.setDebug(true);
                            context.getSource().sendFeedback(() -> Text.literal("§e[WhosePack] Debug 已开启"), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("off").executes(context -> {
                            WhosePackState.setDebug(false);
                            context.getSource().sendFeedback(() -> Text.literal("§7[WhosePack] Debug 已关闭"), false);
                            return 1;
                        }))
                        .then(CommandManager.literal("status").executes(context -> {
                            context.getSource().sendFeedback(() -> Text.literal("[WhosePack] Debug: " + (WhosePackState.isDebug() ? "开" : "关")), false);
                            return WhosePackState.isDebug() ? 1 : 0;
                        }))));
    }
}
