package com.whosepack;

import com.whosepack.command.WhosePackCommand;
import com.whosepack.game.RandomInventoryService;
import com.whosepack.screen.RobInventoryScreenHandler;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import com.whosepack.net.WhosePackNetworking;
import net.minecraft.registry.Registries;
import net.minecraft.registry.Registry;
import net.minecraft.resource.featuretoggle.FeatureFlags;
import net.minecraft.screen.ScreenHandlerType;
import net.minecraft.util.Identifier;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class WhosePackMod implements ModInitializer {
    public static final String MOD_ID = "whosepack";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static final ScreenHandlerType<RobInventoryScreenHandler> ROB_INVENTORY_SCREEN_HANDLER_TYPE =
            Registry.register(
                    Registries.SCREEN_HANDLER,
                    Identifier.of(MOD_ID, "rob_inventory"),
                    new ScreenHandlerType<>(RobInventoryScreenHandler::new, FeatureFlags.DEFAULT_ENABLED_FEATURES)
            );

    @Override
    public void onInitialize() {
        PayloadTypeRegistry.playC2S().register(WhosePackNetworking.OPEN_RANDOM_INVENTORY_PAYLOAD_ID, WhosePackNetworking.OpenRandomInventoryPayload.CODEC);
        PayloadTypeRegistry.playC2S().register(WhosePackNetworking.CLIENT_HELLO_PAYLOAD_ID, WhosePackNetworking.ClientHelloPayload.CODEC);
        WhosePackNetworking.registerServer();
        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) -> WhosePackCommand.register(dispatcher));
        RandomInventoryService.init();
        LOGGER.info("WhosePack initialized");
    }
}
