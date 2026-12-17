package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import com.dougg865.element74.platform.Platform;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;

/** Sacudida de pantalla para un jugador. */
public record ImpactPayload(float strength) implements CustomPacketPayload {
    public static final Type<ImpactPayload> TYPE = new Type<>(Element74.id("impact"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ImpactPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.FLOAT, ImpactPayload::strength, ImpactPayload::new);

    public static void send(Entity entity, float strength) {
        if (entity instanceof ServerPlayer player) Platform.INSTANCE.sendToClient(player, new ImpactPayload(strength));
    }

    @Override
    public Type<ImpactPayload> type() {
        return TYPE;
    }
}
