package com.dougg865.element74.network;

import com.dougg865.element74.Element74;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record TriggerPayload() implements CustomPacketPayload {
    public static final Type<TriggerPayload> TYPE = new Type<>(Element74.id("trigger"));
    public static final StreamCodec<RegistryFriendlyByteBuf, TriggerPayload> CODEC = StreamCodec.unit(new TriggerPayload());

    @Override
    public Type<TriggerPayload> type() {
        return TYPE;
    }
}
