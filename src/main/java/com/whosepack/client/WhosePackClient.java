package com.whosepack.client;

import com.whosepack.WhosePackMod;
import com.whosepack.client.screen.RobInventoryScreen;
import com.whosepack.net.WhosePackNetworking;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.gui.screen.ingame.HandledScreens;
import net.minecraft.client.MinecraftClient;

public class WhosePackClient implements ClientModInitializer {
    private boolean inventoryPressedLastTick = false;

    @Override
    public void onInitializeClient() {
        HandledScreens.register(WhosePackMod.ROB_INVENTORY_SCREEN_HANDLER_TYPE, RobInventoryScreen::new);
        ClientPlayConnectionEvents.JOIN.register((handler, sender, client) ->
                ClientPlayNetworking.send(new WhosePackNetworking.ClientHelloPayload()));
        ClientTickEvents.END_CLIENT_TICK.register(this::onEndClientTick);
    }

    private void onEndClientTick(MinecraftClient client) {
        if (client.player == null || client.options == null) {
            return;
        }

        boolean pressedNow = client.options.inventoryKey.isPressed();
        if (pressedNow && !inventoryPressedLastTick) {
            ClientPlayNetworking.send(new WhosePackNetworking.OpenRandomInventoryPayload());
        }
        inventoryPressedLastTick = pressedNow;
    }
}
