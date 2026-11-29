package com.whosepack.screen;

import com.whosepack.WhosePackMod;
import com.whosepack.game.TargetPlayerInventory;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.random.Random;

public class RobInventoryScreenHandler extends ScreenHandler {
    private static final int TARGET_SIZE = 36;

    private final Inventory targetInventory;
    private final ServerPlayerEntity opener;
    private final ServerPlayerEntity target;
    private final boolean selfTarget;

    public RobInventoryScreenHandler(int syncId, PlayerInventory playerInventory) {
        this(syncId, playerInventory, playerInventory.player instanceof ServerPlayerEntity serverPlayer ? serverPlayer : null, null);
    }

    public RobInventoryScreenHandler(int syncId, PlayerInventory playerInventory, ServerPlayerEntity opener, ServerPlayerEntity target) {
        super(WhosePackMod.ROB_INVENTORY_SCREEN_HANDLER_TYPE, syncId);
        this.opener = opener;
        this.target = target;
        this.selfTarget = opener != null && target != null && opener.getUuid().equals(target.getUuid());
        this.targetInventory = target == null ? new net.minecraft.inventory.SimpleInventory(TARGET_SIZE) : new TargetPlayerInventory(target);

        addTargetSlots(this.targetInventory);
        addPlayerSlots(playerInventory);
    }

    public Text getTitle() {
        return target == null ? Text.translatable("container.inventory") : Text.literal(target.getName().getString() + " 的背包");
    }

    private void addTargetSlots(Inventory inventory) {
        for (int row = 0; row < 4; row++) {
            for (int col = 0; col < 9; col++) {
                int slot = col + row * 9;
                this.addSlot(new Slot(inventory, slot, 8 + col * 18, 18 + row * 18));
            }
        }
    }

    private void addPlayerSlots(PlayerInventory playerInventory) {
        int yOffset = 18 + 4 * 18 + 14;
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, yOffset + row * 18));
            }
        }

        int hotbarY = yOffset + 58;
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarY));
        }
    }

    @Override
    public boolean canUse(PlayerEntity player) {
        return targetInventory.canPlayerUse(player);
    }

    @Override
    public void onSlotClick(int slotIndex, int button, net.minecraft.screen.slot.SlotActionType actionType, PlayerEntity player) {
        if (target == null || opener == null || !player.getUuid().equals(opener.getUuid())) {
            super.onSlotClick(slotIndex, button, actionType, player);
            return;
        }

        if (slotIndex >= 0 && slotIndex < TARGET_SIZE && !selfTarget) {
            tryRobFromSlot(slotIndex, opener, target);
            this.sendContentUpdates();
            return;
        }

        super.onSlotClick(slotIndex, button, actionType, player);
    }

    private void tryRobFromSlot(int slotIndex, ServerPlayerEntity robbingPlayer, ServerPlayerEntity robbedPlayer) {
        ItemStack targetStack = robbedPlayer.getInventory().getStack(slotIndex);
        if (targetStack.isEmpty()) {
            robbingPlayer.sendMessage(Text.literal("§7[WhosePack] 这个格子是空的。"), false);
            return;
        }

        Random random = robbingPlayer.getRandom();
        robbedPlayer.getInventory().setStack(slotIndex, ItemStack.EMPTY);
        String itemName = targetStack.getName().getString();
        int gainedCount = 0;

        if (targetStack.isStackable()) {
            int ratio = random.nextBetween(30, 90);
            int amount = Math.max(0, (targetStack.getCount() * ratio) / 100);
            if (amount > 0) {
                ItemStack gain = targetStack.copyWithCount(amount);
                robbingPlayer.getInventory().offerOrDrop(gain);
                gainedCount = amount;
            }
        } else if (targetStack.isDamageable()) {
            int ratio = random.nextBetween(30, 90);
            int oldRemainingDurability = targetStack.getMaxDamage() - targetStack.getDamage();
            int newRemainingDurability = (oldRemainingDurability * ratio) / 100;
            int clamped = Math.max(1, newRemainingDurability);
            ItemStack gain = targetStack.copy();
            gain.setDamage(Math.max(0, gain.getMaxDamage() - clamped));
            robbingPlayer.getInventory().offerOrDrop(gain);
            gainedCount = 1;
        } else {
            if (random.nextBoolean()) {
                robbingPlayer.getInventory().offerOrDrop(targetStack.copy());
                gainedCount = 1;
            }
        }

        if (gainedCount > 0) {
            robbingPlayer.sendMessage(Text.literal("§a[WhosePack] 抢到了 " + itemName + " x" + gainedCount), false);
            robbedPlayer.sendMessage(Text.literal("§c[WhosePack] 你的 " + itemName + " 被偷走了"), false);
            robbingPlayer.getServerWorld().playSound(null, robbingPlayer.getBlockPos(), SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, SoundCategory.PLAYERS, 0.8F, 1.2F);
            robbedPlayer.getServerWorld().playSound(null, robbedPlayer.getBlockPos(), SoundEvents.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 0.7F, 0.8F);
        } else {
            robbingPlayer.sendMessage(Text.literal("§7[WhosePack] 这次什么都没抢到"), false);
            robbingPlayer.getServerWorld().playSound(null, robbingPlayer.getBlockPos(), SoundEvents.ENTITY_VILLAGER_NO, SoundCategory.PLAYERS, 0.7F, 0.9F);
        }

        robbedPlayer.currentScreenHandler.sendContentUpdates();
        robbingPlayer.currentScreenHandler.sendContentUpdates();
    }

    @Override
    public ItemStack quickMove(PlayerEntity player, int slot) {
        return ItemStack.EMPTY;
    }
}
