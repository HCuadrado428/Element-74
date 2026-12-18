package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;
import com.dougg865.element74.platform.Platform;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Sacudida de pantalla para un jugador. */
public record ImpactPayload(float strength) implements Payload {
    public static final ResourceLocation ID = Element74.id("impact");

    public static void send(Entity entity, float strength) {
        if (entity instanceof ServerPlayer player) Platform.INSTANCE.sendToClient(player, new ImpactPayload(strength));
    }

    public static ImpactPayload read(FriendlyByteBuf in) {
        return new ImpactPayload(in.readFloat());
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {
        out.writeFloat(strength);
    }
}
