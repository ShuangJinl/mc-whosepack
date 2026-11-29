package com.whosepack.game;

import com.whosepack.WhosePackMod;
import com.whosepack.screen.RobInventoryScreenHandler;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.screen.NamedScreenHandlerFactory;
import net.minecraft.screen.SimpleNamedScreenHandlerFactory;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public final class RandomInventoryService {
    private static final int OPEN_COOLDOWN_TICKS = 8;
    private static final Map<UUID, Long> LAST_OPEN_TICK = new HashMap<>();

    private RandomInventoryService() {
    }

    public static void init() {
        // Static utility holder for now.
    }

    public static void openRandomInventoryFor(ServerPlayerEntity opener) {
        openRandomInventoryFor(opener, "unknown");
    }

    public static void openRandomInventoryFor(ServerPlayerEntity opener, String triggerSource) {
        debug(opener, "触发来源: " + triggerSource);
        if (!WhosePackState.isEnabled()) {
            opener.sendMessage(Text.literal("§7[WhosePack] 游戏未开始，使用 /whosepack start 开始。"), true);
            debug(opener, "已忽略：游戏未开始");
            return;
        }

        MinecraftServer server = opener.getServer();
        if (server == null) {
            debug(opener, "已忽略：server 为 null");
            return;
        }
        if (isCoolingDown(opener, server)) {
            debug(opener, "已忽略：触发冷却中");
            return;
        }

        List<ServerPlayerEntity> players = server.getPlayerManager().getPlayerList();
        if (players.isEmpty()) {
            debug(opener, "已忽略：在线玩家为空");
            return;
        }

        List<ServerPlayerEntity> candidates = players;
        if (players.size() > 1) {
            candidates = players.stream()
                    .filter(player -> !player.getUuid().equals(opener.getUuid()))
                    .toList();
        }

        ServerPlayerEntity target = candidates.get(opener.getRandom().nextInt(candidates.size()));
        boolean selfTarget = opener.getUuid().equals(target.getUuid());
        debug(opener, "目标玩家: " + target.getName().getString() + " | selfTarget=" + selfTarget + " | online=" + players.size());

        if (!selfTarget) {
            PenaltyService.PenaltyResult penaltyResult = PenaltyService.applyRandomPenalty(target);
            debug(opener, "惩罚结果: " + (penaltyResult.debuff() ? "debuff" : "mob") + " -> " + penaltyResult.detail());
            if (penaltyResult.debuff()) {
                target.sendMessage(Text.literal("§c[WhosePack] 你被翻包，受到了 " + penaltyResult.detail() + "（5秒）"), false);
            } else {
                target.sendMessage(Text.literal("§6[WhosePack] 你被翻包，附近生成了 " + penaltyResult.detail()), false);
            }
        }

        NamedScreenHandlerFactory factory = new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, player) -> new RobInventoryScreenHandler(syncId, playerInventory, opener, target),
                Text.literal(target.getName().getString() + " 的背包")
        );
        opener.openHandledScreen(factory);
        debug(opener, "已为开启者打开界面");
        opener.sendMessage(Text.literal("§b[WhosePack] 你打开了 " + target.getName().getString() + " 的背包"), false);
        opener.getServerWorld().playSound(null, opener.getBlockPos(), SoundEvents.BLOCK_ENDER_CHEST_OPEN, SoundCategory.PLAYERS, 0.8F, 1.0F);

        if (!selfTarget) {
            openOwnInventoryForTarget(target);
            debug(opener, "已为目标玩家同步打开其背包界面");
            target.getServerWorld().playSound(null, target.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 0.8F, 0.9F);
        }
    }

    private static void openOwnInventoryForTarget(ServerPlayerEntity target) {
        NamedScreenHandlerFactory targetOwnInventoryFactory = new SimpleNamedScreenHandlerFactory(
                (syncId, playerInventory, player) -> new RobInventoryScreenHandler(syncId, playerInventory, target, target),
                Text.translatable("container.inventory")
        );
        target.openHandledScreen(targetOwnInventoryFactory);
    }

    private static boolean isCoolingDown(ServerPlayerEntity opener, MinecraftServer server) {
        long now = server.getOverworld().getTime();
        Long last = LAST_OPEN_TICK.get(opener.getUuid());
        if (last != null && now - last < OPEN_COOLDOWN_TICKS) {
            return true;
        }
        LAST_OPEN_TICK.put(opener.getUuid(), now);
        return false;
    }

    private static void debug(ServerPlayerEntity opener, String msg) {
        if (!WhosePackState.isDebug()) {
            return;
        }
        WhosePackMod.LOGGER.info("[WhosePackDebug] {} -> {}", opener.getName().getString(), msg);
        opener.sendMessage(Text.literal("§8[WhosePackDebug] " + msg), false);
    }
}
