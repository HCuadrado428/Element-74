package com.dougg865.element74.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;

/** Mensaje entre cliente y servidor. */
public interface Payload {
    ResourceLocation id();

    void write(FriendlyByteBuf out);
}
