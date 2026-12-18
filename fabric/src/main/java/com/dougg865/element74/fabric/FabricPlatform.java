package com.dougg865.element74.fabric;

import net.fabricmc.fabric.api.networking.v1.PacketByteBufs;
import net.minecraft.network.FriendlyByteBuf;
import net.fabricmc.fabric.api.networking.v1.PlayerLookup;
import net.minecraft.server.level.ServerPlayer;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import com.dougg865.element74.platform.Platform;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import com.dougg865.element74.network.Payload;

import java.nio.file.Path;

public class FabricPlatform implements Platform {
    @Override
    public Path configDir() {
        return FabricLoader.getInstance().getConfigDir();
    }

    @Override
    public void sendToServer(Payload payload) {
        ClientPlayNetworking.send(payload.id(), encode(payload));
    }

    @Override
    public void sendToClient(ServerPlayer player, Payload payload) {
        if (ServerPlayNetworking.canSend(player, payload.id())) ServerPlayNetworking.send(player, payload.id(), encode(payload));
    }

    @Override
    public void sendToTracking(ServerPlayer player, Payload payload) {
        for (ServerPlayer other : PlayerLookup.tracking(player)) if (other != player) sendToClient(other, payload);
    }

    private static FriendlyByteBuf encode(Payload payload) {
        FriendlyByteBuf out = PacketByteBufs.create();
        payload.write(out);
        return out;
    }
}
