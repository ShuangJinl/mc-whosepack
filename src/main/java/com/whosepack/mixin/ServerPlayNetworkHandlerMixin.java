package com.whosepack.mixin;

import com.whosepack.WhosePackMod;
import com.whosepack.game.RandomInventoryService;
import com.whosepack.game.WhosePackState;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.server.network.ServerPlayNetworkHandler;
import net.minecraft.server.network.ServerPlayerEntity;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerPlayNetworkHandler.class)
public class ServerPlayNetworkHandlerMixin {
    @Shadow
    public ServerPlayerEntity player;

    @Inject(method = "onClientCommand", at = @At("HEAD"), cancellable = true)
    private void whosepack$redirectOpenInventory(ClientCommandC2SPacket packet, CallbackInfo ci) {
        if (packet.getMode() == ClientCommandC2SPacket.Mode.OPEN_INVENTORY) {
            if (WhosePackState.isDebug()) {
                WhosePackMod.LOGGER.info("[WhosePackDebug] onClientCommand OPEN_INVENTORY from {}", player.getName().getString());
                player.sendMessage(Text.literal("§8[WhosePackDebug] 已捕获原版 OPEN_INVENTORY 指令包"), false);
            }
            RandomInventoryService.openRandomInventoryFor(player, "vanilla_open_inventory_packet");
            ci.cancel();
        }
    }
}
