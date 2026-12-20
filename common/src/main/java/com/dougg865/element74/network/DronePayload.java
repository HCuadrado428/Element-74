package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.DroneEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;

/** Tecla del dron: lleva una mina o sujeta una moneda donde mira el jugador. */
public record DronePayload() implements CustomPacketPayload {
    public static final Type<DronePayload> TYPE = new Type<>(Element74.id("drone"));
    public static final StreamCodec<RegistryFriendlyByteBuf, DronePayload> CODEC = StreamCodec.unit(new DronePayload());

    public static void handle(ServerPlayer player) {
        if (player.isAlive() && !player.isSpectator()) DroneEntity.command(player);
    }

    @Override
    public Type<DronePayload> type() {
        return TYPE;
    }
}
