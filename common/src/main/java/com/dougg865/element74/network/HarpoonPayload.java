package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record HarpoonPayload() implements CustomPacketPayload {
    public static final Type<HarpoonPayload> TYPE = new Type<>(Element74.id("harpoon_fire"));
    public static final StreamCodec<RegistryFriendlyByteBuf, HarpoonPayload> CODEC = StreamCodec.unit(new HarpoonPayload());

    @Override
    public Type<HarpoonPayload> type() {
        return TYPE;
    }
}
