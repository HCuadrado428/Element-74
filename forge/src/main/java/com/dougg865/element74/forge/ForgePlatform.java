package com.dougg865.element74.forge;

import com.dougg865.element74.network.Payload;
import com.dougg865.element74.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.PacketDistributor;

import java.nio.file.Path;

public class ForgePlatform implements Platform {
    @Override
    public Path configDir() {
        return FMLPaths.CONFIGDIR.get();
    }

    @Override
    public void sendToServer(Payload payload) {
        ForgeNetwork.CHANNEL.sendToServer(payload);
    }

    @Override
    public void sendToClient(ServerPlayer player, Payload payload) {
        if (ForgeNetwork.CHANNEL.isRemotePresent(player.connection.connection)) ForgeNetwork.CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), payload);
    }

    @Override
    public void sendToTracking(ServerPlayer player, Payload payload) {
        ForgeNetwork.CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> player), payload);
    }
}
