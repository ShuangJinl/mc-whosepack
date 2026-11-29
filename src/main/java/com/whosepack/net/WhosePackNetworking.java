package com.whosepack.net;

import com.whosepack.WhosePackMod;
import com.whosepack.game.RandomInventoryService;
import com.whosepack.game.WhosePackState;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public final class WhosePackNetworking {
    public static final Identifier OPEN_RANDOM_INVENTORY_ID = Identifier.of(WhosePackMod.MOD_ID, "open_random_inventory");
    public static final CustomPayload.Id<OpenRandomInventoryPayload> OPEN_RANDOM_INVENTORY_PAYLOAD_ID =
            new CustomPayload.Id<>(OPEN_RANDOM_INVENTORY_ID);
    public static final Identifier CLIENT_HELLO_ID = Identifier.of(WhosePackMod.MOD_ID, "client_hello");
    public static final CustomPayload.Id<ClientHelloPayload> CLIENT_HELLO_PAYLOAD_ID =
            new CustomPayload.Id<>(CLIENT_HELLO_ID);
    private static final Set<UUID> CLIENT_MOD_ONLINE = ConcurrentHashMap.newKeySet();

    private WhosePackNetworking() {
    }

    public static void registerServer() {
        ServerPlayNetworking.registerGlobalReceiver(OPEN_RANDOM_INVENTORY_PAYLOAD_ID, (payload, context) ->
                context.server().execute(() -> {
                    if (WhosePackState.isDebug()) {
                        WhosePackMod.LOGGER.info("[WhosePackDebug] received C2S payload from {}", context.player().getName().getString());
                        context.player().sendMessage(Text.literal("§8[WhosePackDebug] 已收到客户端 E 键数据包"), false);
                    }
                    RandomInventoryService.openRandomInventoryFor(context.player(), "client_payload");
                }));

        ServerPlayNetworking.registerGlobalReceiver(CLIENT_HELLO_PAYLOAD_ID, (payload, context) ->
                context.server().execute(() -> {
                    CLIENT_MOD_ONLINE.add(context.player().getUuid());
                    if (WhosePackState.isDebug()) {
                        WhosePackMod.LOGGER.info("[WhosePackDebug] client hello from {}", context.player().getName().getString());
                        context.player().sendMessage(Text.literal("§8[WhosePackDebug] 客户端模组握手成功"), false);
                    }
                }));
    }

    public static boolean hasClientMod(UUID playerId) {
        return CLIENT_MOD_ONLINE.contains(playerId);
    }

    public record OpenRandomInventoryPayload() implements CustomPayload {
        public static final PacketCodec<RegistryByteBuf, OpenRandomInventoryPayload> CODEC =
                PacketCodec.unit(new OpenRandomInventoryPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return OPEN_RANDOM_INVENTORY_PAYLOAD_ID;
        }
    }

    public record ClientHelloPayload() implements CustomPayload {
        public static final PacketCodec<RegistryByteBuf, ClientHelloPayload> CODEC =
                PacketCodec.unit(new ClientHelloPayload());

        @Override
        public Id<? extends CustomPayload> getId() {
            return CLIENT_HELLO_PAYLOAD_ID;
        }
    }
}
