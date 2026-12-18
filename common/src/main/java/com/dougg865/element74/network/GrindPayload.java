package com.dougg865.element74.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.FriendlyByteBuf;
import com.dougg865.element74.Element74;

public record GrindPayload() implements Payload {
    public static final ResourceLocation ID = Element74.id("grind");

    public static GrindPayload read(FriendlyByteBuf in) {
        return new GrindPayload();
    }

    @Override
    public ResourceLocation id() {
        return ID;
    }

    @Override
    public void write(FriendlyByteBuf out) {}
}
