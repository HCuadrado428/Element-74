package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;
import com.dougg865.element74.entity.DroneEntity;
import net.minecraft.server.level.ServerPlayer;

/** Tecla del dron: lleva una mina o sujeta una ficha donde mira el jugador. */
public record DronePayload() implements Payload {
    public static final ResourceLocation ID = Element74.id("drone");

    public static void handle(ServerPlayer player) {
        if (player.isAlive() && !player.isSpectator()) DroneEntity.command(player);
    }

    public static DronePayload read(FriendlyByteBuf in) {
        return new DronePayload();
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {}
}
