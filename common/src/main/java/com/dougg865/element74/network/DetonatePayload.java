package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.MineManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

public record DetonatePayload() implements CustomPacketPayload {
    public static final Type<DetonatePayload> TYPE = new Type<>(Element74.id("detonate"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DetonatePayload> CODEC = StreamCodec.unit(new DetonatePayload());

    public static void handle(ServerPlayer player) {
        if (player.isAlive() && !player.isSpectator()) MineManager.detonateAll(player);
    }

    @Override
    public Type<DetonatePayload> type() {
        return TYPE;
    }
}
