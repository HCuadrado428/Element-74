package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record GrindPayload() implements CustomPacketPayload {
    public static final Type<GrindPayload> TYPE = new Type<>(Element74.id("grind"));
    public static final StreamCodec<RegistryFriendlyByteBuf, GrindPayload> CODEC = StreamCodec.unit(new GrindPayload());

    @Override
    public Type<GrindPayload> type() {
        return TYPE;
    }
}
