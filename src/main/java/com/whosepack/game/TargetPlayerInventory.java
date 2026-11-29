package com.whosepack.game;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.Inventory;
import net.minecraft.item.ItemStack;
import net.minecraft.server.network.ServerPlayerEntity;

public class TargetPlayerInventory implements Inventory {
    private final ServerPlayerEntity target;

    public TargetPlayerInventory(ServerPlayerEntity target) {
        this.target = target;
    }

    @Override
    public int size() {
        return 36;
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < size(); i++) {
            if (!getStack(i).isEmpty()) {
                return false;
            }
        }
        return true;
    }

    @Override
    public ItemStack getStack(int slot) {
        return target.getInventory().getStack(slot);
    }

    @Override
    public ItemStack removeStack(int slot, int amount) {
        return target.getInventory().removeStack(slot, amount);
    }

    @Override
    public ItemStack removeStack(int slot) {
        ItemStack stack = getStack(slot);
        target.getInventory().setStack(slot, ItemStack.EMPTY);
        markDirty();
        return stack;
    }

    @Override
    public void setStack(int slot, ItemStack stack) {
        target.getInventory().setStack(slot, stack);
        markDirty();
    }

    @Override
    public void markDirty() {
        target.getInventory().markDirty();
        target.currentScreenHandler.sendContentUpdates();
    }

    @Override
    public boolean canPlayerUse(PlayerEntity player) {
        return target.isAlive() && !target.isDisconnected();
    }

    @Override
    public void clear() {
        for (int i = 0; i < size(); i++) {
            target.getInventory().setStack(i, ItemStack.EMPTY);
        }
        markDirty();
    }
}
