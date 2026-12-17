package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

/** Tecla del guantelete: pulsada (empieza a cargar) o soltada (golpea). */
public record PunchPayload(boolean pressed) implements CustomPacketPayload {
    public static final Type<PunchPayload> TYPE = new Type<>(Element74.id("punch"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PunchPayload> CODEC =
            StreamCodec.composite(ByteBufCodecs.BOOL, PunchPayload::pressed, PunchPayload::new);

    @Override
    public Type<PunchPayload> type() {
        return TYPE;
    }
}
